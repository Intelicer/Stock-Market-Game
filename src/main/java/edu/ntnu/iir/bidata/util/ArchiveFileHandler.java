package edu.ntnu.iir.bidata.util;

import edu.ntnu.iir.bidata.model.Exchange;
import edu.ntnu.iir.bidata.model.Player;
import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.model.transaction.Purchase;
import edu.ntnu.iir.bidata.model.transaction.Sale;
import edu.ntnu.iir.bidata.model.transaction.Transaction;
import edu.ntnu.iir.bidata.ui.GameState;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads player state and transaction history as separate JSON files
 * inside the {@code savedplayers/} folder.
 *
 * <p>Files written per player:</p>
 * <ul>
 *   <li>{@code <Name>_player.json} — name, cash, week, portfolio</li>
 *   <li>{@code <Name>_transactions.json} — full transaction history</li>
 * </ul>
 */
public class ArchiveFileHandler {

    private ArchiveFileHandler() {}

    static final String SAVE_FOLDER = "savedplayers";

    // ─────────────────────────── PUBLIC API ───────────────────────────

    /**
     * Saves the player state and transaction history to the {@code savedplayers/} folder.
     * The folder is created automatically if it does not exist.
     * @return the written player save file
     */
    public static File saveToDefaultFolder(GameState state) throws IOException {
        File folder = ensureFolder();
        String base = safeName(state.getPlayerName());
        File playerFile = new File(folder, base + "_player.json");
        savePlayerJson(state, playerFile);
        saveTransactionsJson(state, new File(folder, base + "_transactions.json"));
        saveStocksJson(state, new File(folder, base + "_stocks.json"));
        return playerFile;
    }

    /** Returns true if a save file exists for the given player display name. */
    public static boolean hasSave(String playerName) {
        return new File(SAVE_FOLDER, safeName(playerName) + "_player.json").exists();
    }

    /**
     * Scans the {@code savedplayers/} folder and returns the display names of all saved players.
     * Names are read from the {@code "name"} field inside each {@code _player.json} file.
     */
    public static List<String> listSavedPlayers() {
        File folder = new File(SAVE_FOLDER);
        if (!folder.exists()) return List.of();
        File[] files = folder.listFiles((dir, name) -> name.endsWith("_player.json"));
        if (files == null || files.length == 0) return List.of();
        List<String> names = new ArrayList<>();
        for (File f : files) {
            try (BufferedReader r = new BufferedReader(new FileReader(f))) {
                String line;
                while ((line = r.readLine()) != null) {
                    line = line.trim();
                    if (line.startsWith("\"name\"")) {
                        String name = strVal(line);
                        if (!name.isBlank()) names.add(name);
                        break;
                    }
                }
            } catch (IOException ignored) {}
        }
        return names;
    }

    /**
     * Loads a previously saved player from disk.
     * Restores cash, portfolio, transaction archive, and the exchange week.
     *
     * @param playerName the player's display name
     * @param exchange   the live exchange; its week is updated to the saved value
     * @return the fully restored Player
     */
    public static Player loadSave(String playerName, Exchange exchange) throws IOException {
        File folder = new File(SAVE_FOLDER);
        String base = safeName(playerName);

        PlayerSave ps = parsePlayerJson(new File(folder, base + "_player.json"));
        List<TxRecord> txRecords = parseTransactionsJson(new File(folder, base + "_transactions.json"));

        // Restore player with saved cash
        Player player = new Player(ps.name, ps.startingMoney);
        BigDecimal diff = ps.currentCash.subtract(ps.startingMoney);
        if (diff.compareTo(BigDecimal.ZERO) > 0) {
            player.addMoney(diff);
        } else if (diff.compareTo(BigDecimal.ZERO) < 0) {
            player.withdrawMoney(diff.negate());
        }

        // Restore portfolio — look up live Stock from exchange
        for (ShareRecord sr : ps.portfolio) {
            Stock stock = exchange.hasStock(sr.symbol) ? exchange.getStock(sr.symbol)
                : new Stock(sr.symbol, sr.symbol, List.of(sr.purchasePrice));
            player.getPortfolio().addShare(new Share(stock, sr.quantity, sr.purchasePrice));
        }

        // Restore transaction archive (read-only history, do not re-commit)
        for (TxRecord tr : txRecords) {
            Transaction tx = reconstructTransaction(tr, exchange);
            if (tx != null) {
                tx.setCommitted(true);
                player.getTransactionArchive().addTransaction(tx);
            }
        }

        // Restore stock price histories so up/down percentages reflect saved state
        File stocksFile = new File(folder, base + "_stocks.json");
        loadStocksJson(stocksFile, exchange);

        // Restore week on the exchange
        exchange.setWeek(ps.week);

        return player;
    }

    // ─────────────────────────── SAVE ───────────────────────────

    private static void savePlayerJson(GameState state, File file) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"name\": \"").append(escape(state.getPlayerName())).append("\",\n");
        sb.append("  \"startingMoney\": ").append(state.getStartingMoney().toPlainString()).append(",\n");
        sb.append("  \"currentCash\": ").append(state.getCash().toPlainString()).append(",\n");
        sb.append("  \"week\": ").append(state.getWeek()).append(",\n");
        sb.append("  \"portfolio\": [\n");

        List<Share> shares = state.getPortfolio();
        for (int i = 0; i < shares.size(); i++) {
            Share s = shares.get(i);
            sb.append("    {")
              .append(" \"symbol\": \"").append(escape(s.getStock().getStockLabel())).append("\",")
              .append(" \"stockName\": \"").append(escape(s.getStock().getName())).append("\",")
              .append(" \"quantity\": ").append(s.getQuantity().toPlainString()).append(",")
              .append(" \"purchasePrice\": ").append(s.getPurchasePrice().toPlainString())
              .append(" }");
            if (i < shares.size() - 1) sb.append(",");
            sb.append("\n");
        }

        sb.append("  ]\n").append("}");
        write(file, sb.toString());
    }

    private static void saveTransactionsJson(GameState state, File file) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"player\": \"").append(escape(state.getPlayerName())).append("\",\n");
        sb.append("  \"transactions\": [\n");

        List<Transaction> txs = state.getTransactions();
        for (int i = 0; i < txs.size(); i++) {
            appendTxJson(sb, txs.get(i));
            if (i < txs.size() - 1) sb.append(",");
            sb.append("\n");
        }

        sb.append("  ]\n").append("}");
        write(file, sb.toString());
    }

    private static void saveStocksJson(GameState state, File file) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"player\": \"").append(escape(state.getPlayerName())).append("\",\n");
        sb.append("  \"stocks\": [\n");

        List<Stock> stocks = state.getStocks();
        for (int i = 0; i < stocks.size(); i++) {
            Stock s = stocks.get(i);
            List<BigDecimal> prices = s.getHistoricalPrices();
            sb.append("    { \"symbol\": \"").append(escape(s.getStockLabel())).append("\", \"prices\": [");
            for (int j = 0; j < prices.size(); j++) {
                sb.append(prices.get(j).toPlainString());
                if (j < prices.size() - 1) sb.append(",");
            }
            sb.append("] }");
            if (i < stocks.size() - 1) sb.append(",");
            sb.append("\n");
        }

        sb.append("  ]\n").append("}");
        write(file, sb.toString());
    }

    private static void appendTxJson(StringBuilder sb, Transaction tx) {
        String type = tx instanceof Purchase ? "BUY" : "SELL";
        Share share = tx.getShare();
        var calc = tx.getCalculator();

        sb.append("    {\n");
        sb.append("      \"type\": \"").append(type).append("\",\n");
        sb.append("      \"week\": ").append(tx.getWeek()).append(",\n");
        sb.append("      \"symbol\": \"").append(escape(share.getStock().getStockLabel())).append("\",\n");
        sb.append("      \"stockName\": \"").append(escape(share.getStock().getName())).append("\",\n");
        sb.append("      \"quantity\": ").append(share.getQuantity().toPlainString()).append(",\n");
        sb.append("      \"purchasePrice\": ").append(share.getPurchasePrice().toPlainString()).append(",\n");
        sb.append("      \"gross\": ").append(calc.calculateGross().toPlainString()).append(",\n");
        sb.append("      \"commission\": ").append(calc.calculateCommission().toPlainString()).append(",\n");
        sb.append("      \"tax\": ").append(calc.calculateTax().toPlainString()).append(",\n");
        sb.append("      \"total\": ").append(calc.calculateTotal().toPlainString()).append("\n");
        sb.append("    }");
    }

    // ─────────────────────────── LOAD ───────────────────────────

    /**
     * Reconstructs a transaction for the archive from a saved record.
     * For BUY: uses purchasePrice so PurchaseCalculator reproduces the original amounts.
     * For SELL: creates a temporary stock at the saved sale price per share
     *           so SaleCalculator reproduces the original amounts.
     */
    private static Transaction reconstructTransaction(TxRecord tr, Exchange exchange) {
        try {
            if ("BUY".equals(tr.type)) {
                Stock stock = exchange.hasStock(tr.symbol)
                    ? exchange.getStock(tr.symbol)
                    : new Stock(tr.stockName, tr.symbol, List.of(tr.purchasePrice));
                Share share = new Share(stock, tr.quantity, tr.purchasePrice);
                return new Purchase(share, tr.week);
            } else {
                // Create a temporary stock whose current price equals the original sale price per share,
                // so SaleCalculator.calculateGross() reproduces the saved gross value.
                BigDecimal salePricePerShare = tr.gross.divide(tr.quantity, 4, RoundingMode.HALF_UP);
                Stock tempStock = new Stock(tr.stockName, tr.symbol, List.of(salePricePerShare));
                Share share = new Share(tempStock, tr.quantity, tr.purchasePrice);
                return new Sale(share, tr.week);
            }
        } catch (Exception e) {
            return null;
        }
    }

    private static void loadStocksJson(File file, Exchange exchange) throws IOException {
        if (!file.exists()) return;
        for (String raw : readLines(file)) {
            String line = raw.trim();
            if (!line.startsWith("{") || !line.contains("\"symbol\"")) continue;
            String symbol = inlineStrVal(line, "symbol");
            List<BigDecimal> prices = inlinePriceArray(line, "prices");
            if (!symbol.isBlank() && !prices.isEmpty() && exchange.hasStock(symbol)) {
                exchange.getStock(symbol).setPrice(new ArrayList<>(prices));
            }
        }
    }

    // ─────────────────────────── PARSE ───────────────────────────

    private static class PlayerSave {
        String name;
        BigDecimal startingMoney;
        BigDecimal currentCash;
        int week;
        final List<ShareRecord> portfolio = new ArrayList<>();
    }

    private static class ShareRecord {
        String symbol;
        BigDecimal quantity;
        BigDecimal purchasePrice;
    }

    private static class TxRecord {
        String type;
        int week;
        String symbol;
        String stockName;
        BigDecimal quantity;
        BigDecimal purchasePrice;
        BigDecimal gross;
    }

    private static PlayerSave parsePlayerJson(File file) throws IOException {
        PlayerSave ps = new PlayerSave();
        boolean inPortfolio = false;
        for (String raw : readLines(file)) {
            String line = raw.trim();
            if (line.startsWith("\"name\""))          ps.name = strVal(line);
            else if (line.startsWith("\"startingMoney\"")) ps.startingMoney = numVal(line);
            else if (line.startsWith("\"currentCash\""))   ps.currentCash = numVal(line);
            else if (line.startsWith("\"week\""))          ps.week = numVal(line).intValue();
            else if (line.startsWith("\"portfolio\""))     inPortfolio = true;
            else if (inPortfolio && line.startsWith("{")) {
                ShareRecord sr = new ShareRecord();
                sr.symbol       = inlineStrVal(line, "symbol");
                sr.quantity     = inlineNumVal(line, "quantity");
                sr.purchasePrice = inlineNumVal(line, "purchasePrice");
                ps.portfolio.add(sr);
            }
        }
        return ps;
    }

    private static List<TxRecord> parseTransactionsJson(File file) throws IOException {
        if (!file.exists()) return List.of();
        List<TxRecord> records = new ArrayList<>();
        boolean inTransactions = false;
        TxRecord current = null;

        for (String raw : readLines(file)) {
            String line = raw.trim();
            if (line.startsWith("\"transactions\"")) {
                inTransactions = true;
            } else if (inTransactions && line.equals("{")) {
                current = new TxRecord();
            } else if (inTransactions && line.startsWith("}") && current != null) {
                if (current.type != null) records.add(current);
                current = null;
            } else if (current != null) {
                if (line.startsWith("\"type\""))          current.type = strVal(line);
                else if (line.startsWith("\"week\""))     current.week = numVal(line).intValue();
                else if (line.startsWith("\"symbol\""))   current.symbol = strVal(line);
                else if (line.startsWith("\"stockName\"")) current.stockName = strVal(line);
                else if (line.startsWith("\"quantity\"")) current.quantity = numVal(line);
                else if (line.startsWith("\"purchasePrice\"")) current.purchasePrice = numVal(line);
                else if (line.startsWith("\"gross\""))    current.gross = numVal(line);
            }
        }
        return records;
    }

    // ─────────────────────────── IO / UTIL ───────────────────────────

    private static File ensureFolder() throws IOException {
        File folder = new File(SAVE_FOLDER);
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Could not create folder: " + folder.getAbsolutePath());
        }
        return folder;
    }

    private static void write(File file, String content) throws IOException {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(file))) {
            w.write(content);
        }
    }

    private static List<String> readLines(File file) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = r.readLine()) != null) lines.add(line);
        }
        return lines;
    }

    /** Extracts a string value from a line like: {@code "key": "value",} */
    private static String strVal(String line) {
        int colon = line.indexOf(':');
        if (colon < 0) return "";
        int open = line.indexOf('"', colon + 1);
        if (open < 0) return "";
        int close = line.indexOf('"', open + 1);
        if (close < 0) return "";
        return line.substring(open + 1, close);
    }

    /** Extracts a numeric value from a line like: {@code "key": 123.45,} */
    private static BigDecimal numVal(String line) {
        int colon = line.indexOf(':');
        if (colon < 0) return BigDecimal.ZERO;
        String rest = line.substring(colon + 1).trim().replaceAll("[,}\\]].*", "").trim();
        return new BigDecimal(rest);
    }

    /** Extracts a string value for a key from a single-line inline JSON object. */
    private static String inlineStrVal(String line, String key) {
        int idx = line.indexOf("\"" + key + "\"");
        if (idx < 0) return "";
        int colon = line.indexOf(':', idx);
        int open  = line.indexOf('"', colon + 1);
        if (open < 0) return "";
        int close = line.indexOf('"', open + 1);
        if (close < 0) return "";
        return line.substring(open + 1, close);
    }

    /** Extracts a numeric value for a key from a single-line inline JSON object. */
    private static BigDecimal inlineNumVal(String line, String key) {
        int idx = line.indexOf("\"" + key + "\"");
        if (idx < 0) return BigDecimal.ZERO;
        int colon = line.indexOf(':', idx);
        String rest = line.substring(colon + 1).trim();
        int end = rest.length();
        for (int i = 0; i < rest.length(); i++) {
            char c = rest.charAt(i);
            if (c == ',' || c == '}' || c == ' ') { end = i; break; }
        }
        return new BigDecimal(rest.substring(0, end));
    }

    /** Extracts a JSON array of numbers for a key from a single-line inline object. */
    private static List<BigDecimal> inlinePriceArray(String line, String key) {
        int idx = line.indexOf("\"" + key + "\"");
        if (idx < 0) return List.of();
        int open = line.indexOf('[', idx);
        int close = line.indexOf(']', open < 0 ? 0 : open);
        if (open < 0 || close < 0) return List.of();
        String content = line.substring(open + 1, close).trim();
        if (content.isEmpty()) return List.of();
        List<BigDecimal> prices = new ArrayList<>();
        for (String part : content.split(",")) {
            try { prices.add(new BigDecimal(part.trim())); } catch (NumberFormatException ignored) {}
        }
        return prices;
    }

    private static String safeName(String name) {
        return name.replaceAll("[^a-zA-Z0-9_\\-]", "_");
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
