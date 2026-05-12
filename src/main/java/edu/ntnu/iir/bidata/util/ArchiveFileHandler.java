package edu.ntnu.iir.bidata.util;

import edu.ntnu.iir.bidata.model.Exchange;
import edu.ntnu.iir.bidata.model.Player;
import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.model.transaction.Purchase;
import edu.ntnu.iir.bidata.model.transaction.Sale;
import edu.ntnu.iir.bidata.model.transaction.Transaction;
import edu.ntnu.iir.bidata.controller.GameState;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Saves and loads player state and transaction history as separate JSON files
 * inside the {@code savedplayers/} folder.
 * <p>
 * This utility class provides a simple file-based persistence layer for the game,
 * enabling players to save their progress and load previous games. Data is stored
 * in human-readable JSON format for debugging and portability.
 * </p>
 * <p>Files written per player:</p>
 * <ul>
 *   <li>{@code <Name>_player.json} — name, cash, week, portfolio</li>
 *   <li>{@code <Name>_transactions.json} — full transaction history</li>
 *   <li>{@code <Name>_stocks.json} — historical stock prices for price change indicators</li>
 *   <li>{@code <Name>_history.json} — net worth snapshots for the portfolio graph</li>
 * </ul>
 * <p>Thread Safety: Not thread-safe. Multiple threads accessing the same player files simultaneously may cause data corruption.</p>
 */
public class ArchiveFileHandler {

    private ArchiveFileHandler() {}

    static final String SAVE_FOLDER = "savedplayers";

    /**
     * Saves the player state and transaction history to the {@code savedplayers/} folder.
     * <p>
     * This method writes three separate JSON files:
     * 1. Player data (name, cash, week, portfolio holdings)
     * 2. Transaction archive (all buy/sell transactions with fees and totals)
     * 3. Stock price history (for calculating weekly price change percentages)
     * </p>
     * <p>The folder is created automatically if it does not exist.</p>
     * 
     * @param state the current game state to save
     * @return the written player save file
     * @throws IOException if file writing fails
     */
    public static File saveToDefaultFolder(GameState state) throws IOException {
        File folder = ensureFolder();
        String base = safeName(state.getPlayerName());
        File playerFile = new File(folder, base + "_player.json");
        savePlayerJson(state, playerFile);
        saveTransactionsJson(state, new File(folder, base + "_transactions.json"));
        saveStocksJson(state, new File(folder, base + "_stocks.json"));
        saveNetWorthHistoryJson(state, new File(folder, base + "_history.json"));
        return playerFile;
    }

    /**
     * Checks if a save file exists for the given player display name.
     * <p>
     * Only checks for the presence of the player data file ({@code <Name>_player.json}).
     * </p>
     * @param playerName the player's display name (will be sanitized to filename-safe format)
     * @return true if a save file exists for this player, false otherwise
     */
    public static boolean hasSave(String playerName) {
        return new File(SAVE_FOLDER, safeName(playerName) + "_player.json").exists();
    }

    /**
     * Scans the {@code savedplayers/} folder and returns the display names of all saved players.
     * <p>
     * Names are extracted from the {@code "name"} field inside each {@code _player.json} file.
     * If a player file is malformed, it is silently skipped.
     * </p>
     * @return list of player display names (or empty list if folder does not exist)
     */
    public static List<String> listSavedPlayers() {
        File folder = new File(SAVE_FOLDER);
        if (!folder.exists()) return List.of();
        File[] files = folder.listFiles((dir, name) -> name.endsWith("_player.json"));
        if (files == null || files.length == 0) return List.of();
        List<String> names = new ArrayList<>();
        for (File playerFile : files) {
            try (BufferedReader fileReader = new BufferedReader(new FileReader(playerFile))) {
                fileReader.lines()
                    .map(String::trim)
                    .filter(l -> l.startsWith("\"name\""))
                    .findFirst()
                    .map(l -> strVal(l))
                    .filter(n -> !n.isBlank())
                    .ifPresent(names::add);
            } catch (IOException ignored) {}
        }
        return names;
    }

    /**
     * Loads a previously saved player from disk.
     * <p>
     * Restores:
     * - Player name, starting money, and current cash balance
     * - All portfolio holdings (shares with purchase prices)
     * - Complete transaction archive (read-only history, not re-committed)
     * - Stock price histories (for accurate weekly price change calculations)
     * - Exchange week number
     * </p>
     * <p>
     * Cash is restored by calculating the difference between saved cash and starting money,
     * then adjusting the fresh player instance accordingly.
     * </p>
     * 
     * @param playerName the player's display name
     * @param exchange   the live exchange; its week is updated to the saved value
     * @return the fully restored Player with all saved data and transaction history
     * @throws IOException if file reading fails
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


    /**
     * Saves player data (name, cash, week, portfolio) to a JSON file.
     * <p>
     * Output format:
     * <pre>
     * {
     *   "name": "PlayerName",
     *   "startingMoney": 100000.00,
     *   "currentCash": 95000.50,
     *   "week": 10,
     *   "portfolio": [
     *     { "symbol": "AAPL", "stockName": "Apple", "quantity": 10, "purchasePrice": 150.00 }
     *   ]
     * }
     * </pre>
     * </p>
     * 
     * @param state the game state containing player data
     * @param file  the file to write to
     * @throws IOException if file writing fails
     */
    private static void savePlayerJson(GameState state, File file) throws IOException {
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("{\n");
        jsonBuilder.append("  \"name\": \"").append(escape(state.getPlayerName())).append("\",\n");
        jsonBuilder.append("  \"startingMoney\": ").append(state.getStartingMoney().toPlainString()).append(",\n");
        jsonBuilder.append("  \"currentCash\": ").append(state.getCash().toPlainString()).append(",\n");
        jsonBuilder.append("  \"week\": ").append(state.getWeek()).append(",\n");
        jsonBuilder.append("  \"portfolio\": [\n");

        List<Share> shares = state.getPortfolio();
        for (int i = 0; i < shares.size(); i++) {
            Share currentShare = shares.get(i);
            jsonBuilder.append("    {")
              .append(" \"symbol\": \"").append(escape(currentShare.getStock().getStockLabel())).append("\",")
              .append(" \"stockName\": \"").append(escape(currentShare.getStock().getName())).append("\",")
              .append(" \"quantity\": ").append(currentShare.getQuantity().toPlainString()).append(",")
              .append(" \"purchasePrice\": ").append(currentShare.getPurchasePrice().toPlainString())
              .append(" }");
            if (i < shares.size() - 1) jsonBuilder.append(",");
            jsonBuilder.append("\n");
        }

        jsonBuilder.append("  ]\n").append("}");
        write(file, jsonBuilder.toString());
    }

    /**
     * Saves transaction history to a JSON file.
     * <p>
     * Includes all buy and sell transactions with calculated fees and totals.
     * Transactions are stored in the order they occurred (read from GameState.getTransactions()).
     * </p>
     * 
     * @param state the game state containing transaction archive
     * @param file  the file to write to
     * @throws IOException if file writing fails
     */
    private static void saveTransactionsJson(GameState state, File file) throws IOException {
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("{\n");
        jsonBuilder.append("  \"player\": \"").append(escape(state.getPlayerName())).append("\",\n");
        jsonBuilder.append("  \"transactions\": [\n");

        List<Transaction> transactions = state.getTransactions();
        for (int i = 0; i < transactions.size(); i++) {
            appendTxJson(jsonBuilder, transactions.get(i));
            if (i < transactions.size() - 1) jsonBuilder.append(",");
            jsonBuilder.append("\n");
        }

        jsonBuilder.append("  ]\n").append("}");
        write(file, jsonBuilder.toString());
    }

    /**
     * Saves historical stock price data to a JSON file.
     * <p>
     * Stores the complete price history for each stock on the exchange.
     * This enables accurate reconstruction of weekly price change percentages
     * when a saved game is loaded, even though prices are randomly regenerated.
     * </p>
     * 
     * @param state the game state containing the exchange with stocks
     * @param file  the file to write to
     * @throws IOException if file writing fails
     */
    private static void saveStocksJson(GameState state, File file) throws IOException {
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("{\n");
        jsonBuilder.append("  \"player\": \"").append(escape(state.getPlayerName())).append("\",\n");
        jsonBuilder.append("  \"stocks\": [\n");

        List<Stock> stocks = state.getStocks();
        for (int i = 0; i < stocks.size(); i++) {
            Stock currentStock = stocks.get(i);
            List<BigDecimal> prices = currentStock.getHistoricalPrices();
            jsonBuilder.append("    { \"symbol\": \"").append(escape(currentStock.getStockLabel())).append("\", \"prices\": [");
            for (int j = 0; j < prices.size(); j++) {
                jsonBuilder.append(prices.get(j).toPlainString());
                if (j < prices.size() - 1) jsonBuilder.append(",");
            }
            jsonBuilder.append("] }");
            if (i < stocks.size() - 1) jsonBuilder.append(",");
            jsonBuilder.append("\n");
        }

        jsonBuilder.append("  ]\n").append("}");
        write(file, jsonBuilder.toString());
    }

    private static void saveNetWorthHistoryJson(GameState state, File file) throws IOException {
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("{\n");
        jsonBuilder.append("  \"player\": \"").append(escape(state.getPlayerName())).append("\",\n");
        jsonBuilder.append("  \"history\": [\n");
        List<double[]> history = state.getNetWorthHistory();
        for (int i = 0; i < history.size(); i++) {
            double[] point = history.get(i);
            jsonBuilder.append("    [").append((long) point[0]).append(",").append(point[1]).append("]");
            if (i < history.size() - 1) jsonBuilder.append(",");
            jsonBuilder.append("\n");
        }
        jsonBuilder.append("  ]\n").append("}");
        write(file, jsonBuilder.toString());
    }

    public static List<double[]> loadNetWorthHistory(String playerName) {
        File file = new File(SAVE_FOLDER, safeName(playerName) + "_history.json");
        if (!file.exists()) return new ArrayList<>();
        List<double[]> history = new ArrayList<>();
        try {
            for (String rawLine : readLines(file)) {
                String line = rawLine.trim();
                if (!line.startsWith("[")) continue;
                String inner = line.replaceAll("[\\[\\],]", " ").trim();
                String[] parts = inner.trim().split("\\s+");
                if (parts.length >= 2) {
                    try {
                        history.add(new double[]{Double.parseDouble(parts[0]), Double.parseDouble(parts[1])});
                    } catch (NumberFormatException ignored) {}
                }
            }
        } catch (IOException ignored) {}
        return history;
    }

    /**
     * Formats and appends a single transaction as JSON to the builder.
     * <p>
     * For each transaction, includes:
     * - Type ("BUY" or "SELL")
     * - Week when transaction occurred
     * - Stock symbol and name
     * - Quantity and purchase price
     * - Calculated gross, commission, tax, and total amounts
     * </p>
     * 
     * @param jsonBuilder the StringBuilder to append JSON to
     * @param transaction the transaction to format
     */
    private static void appendTxJson(StringBuilder jsonBuilder, Transaction transaction) {
        String type = transaction instanceof Purchase ? "BUY" : "SELL";
        Share share = transaction.getShare();
        var calc = transaction.getCalculator();

        jsonBuilder.append("    {\n");
        jsonBuilder.append("      \"type\": \"").append(type).append("\",\n");
        jsonBuilder.append("      \"week\": ").append(transaction.getWeek()).append(",\n");
        jsonBuilder.append("      \"symbol\": \"").append(escape(share.getStock().getStockLabel())).append("\",\n");
        jsonBuilder.append("      \"stockName\": \"").append(escape(share.getStock().getName())).append("\",\n");
        jsonBuilder.append("      \"quantity\": ").append(share.getQuantity().toPlainString()).append(",\n");
        jsonBuilder.append("      \"purchasePrice\": ").append(share.getPurchasePrice().toPlainString()).append(",\n");
        jsonBuilder.append("      \"gross\": ").append(calc.calculateGross().toPlainString()).append(",\n");
        jsonBuilder.append("      \"commission\": ").append(calc.calculateCommission().toPlainString()).append(",\n");
        jsonBuilder.append("      \"tax\": ").append(calc.calculateTax().toPlainString()).append(",\n");
        jsonBuilder.append("      \"total\": ").append(calc.calculateTotal().toPlainString()).append("\n");
        jsonBuilder.append("    }");
    }


    /**
     * Reconstructs a transaction for the archive from a saved record.
     * For BUY: uses purchasePrice so PurchaseCalculator reproduces the original amounts.
     * For SELL: creates a temporary stock at the saved sale price per share
     *           so SaleCalculator reproduces the original amounts.
     */
    /**
     * Reconstructs a transaction object for the archive from a saved record.
     * <p>
     * For BUY transactions: Uses the saved purchasePrice so PurchaseCalculator
     * reproduces the original commission and total amounts.
     * </p>
     * <p>
     * For SELL transactions: Creates a temporary stock at the saved sale price per share
     * so SaleCalculator reproduces the original gross, commission, tax, and total amounts.
     * This is necessary because stock prices are randomized on each game load.
     * </p>
     * 
     * @param transactionRecord the saved transaction data
     * @param exchange          the live exchange (used to look up real stocks)
     * @return the reconstructed Transaction, or null if reconstruction fails
     */
    private static Transaction reconstructTransaction(TxRecord transactionRecord, Exchange exchange) {
        try {
            if ("BUY".equals(transactionRecord.type)) {
                Stock stock = exchange.hasStock(transactionRecord.symbol)
                    ? exchange.getStock(transactionRecord.symbol)
                    : new Stock(transactionRecord.stockName, transactionRecord.symbol, List.of(transactionRecord.purchasePrice));
                Share share = new Share(stock, transactionRecord.quantity, transactionRecord.purchasePrice);
                return new Purchase(share, transactionRecord.week);
            } else {
                // Create a temporary stock whose current price equals the original sale price per share,
                // so SaleCalculator.calculateGross() reproduces the saved gross value.
                BigDecimal salePricePerShare = transactionRecord.gross.divide(transactionRecord.quantity, 4, RoundingMode.HALF_UP);
                Stock tempStock = new Stock(transactionRecord.stockName, transactionRecord.symbol, List.of(salePricePerShare));
                Share share = new Share(tempStock, transactionRecord.quantity, transactionRecord.purchasePrice);
                return new Sale(share, transactionRecord.week);
            }
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Loads stock price histories from a JSON file and restores them to the exchange.
     * <p>
     * Populates each stock's historical price list, which is used to calculate
     * the weekly price change percentages displayed in the UI.
     * </p>
     * 
     * @param file     the file to read from (ignored if file does not exist)
     * @param exchange the exchange to update with loaded price histories
     * @throws IOException if file reading fails
     */
    private static void loadStocksJson(File file, Exchange exchange) throws IOException {
        if (!file.exists()) return;
        for (String rawLine : readLines(file)) {
            String line = rawLine.trim();
            if (!line.startsWith("{") || !line.contains("\"symbol\"")) continue;
            String symbol = inlineStrVal(line, "symbol");
            List<BigDecimal> prices = inlinePriceArray(line, "prices");
            if (!symbol.isBlank() && !prices.isEmpty() && exchange.hasStock(symbol)) {
                exchange.getStock(symbol).setPrice(new ArrayList<>(prices));
            }
        }
    }

    /**
     * Inner class representing the data structure of a saved player (from _player.json).
     * <p>
     * Used during JSON parsing to hold intermediate player state before
     * constructing the actual Player object.
     * </p>
     */
    private static class PlayerSave {
        String name;
        BigDecimal startingMoney;
        BigDecimal currentCash;
        int week;
        final List<ShareRecord> portfolio = new ArrayList<>();
    }

    /**
     * Inner class representing a share record from the portfolio (from _player.json).
     * <p>
     * Holds stock symbol, quantity, and purchase price for each share lot.
     * </p>
     */
    private static class ShareRecord {
        String symbol;
        BigDecimal quantity;
        BigDecimal purchasePrice;
    }

    /**
     * Inner class representing a transaction record from the archive (from _transactions.json).
     * <p>
     * Holds all data needed to reconstruct a buy or sell transaction,
     * including type, timing, stock info, quantity, prices, and calculated amounts.
     * </p>
     */
    private static class TxRecord {
        String type;
        int week;
        String symbol;
        String stockName;
        BigDecimal quantity;
        BigDecimal purchasePrice;
        BigDecimal gross;
    }

    /**
     * Parses player data from a JSON file.
     * <p>
     * Reads name, starting money, current cash, week, and portfolio holdings.
     * Lines are parsed individually using simple string matching (not a full JSON parser).
     * </p>
     * 
     * @param file the player data JSON file to parse
     * @return the parsed PlayerSave object (may have partial data if parsing fails)
     * @throws IOException if file reading fails
     */
    private static PlayerSave parsePlayerJson(File file) throws IOException {
        PlayerSave playerSave = new PlayerSave();
        boolean inPortfolio = false;
        for (String rawLine : readLines(file)) {
            String line = rawLine.trim();
            if (line.startsWith("\"name\""))          playerSave.name = strVal(line);
            else if (line.startsWith("\"startingMoney\"")) playerSave.startingMoney = numVal(line);
            else if (line.startsWith("\"currentCash\""))   playerSave.currentCash = numVal(line);
            else if (line.startsWith("\"week\""))          playerSave.week = numVal(line).intValue();
            else if (line.startsWith("\"portfolio\""))     inPortfolio = true;
            else if (inPortfolio && line.startsWith("{")) {
                ShareRecord shareRecord = new ShareRecord();
                shareRecord.symbol       = inlineStrVal(line, "symbol");
                shareRecord.quantity     = inlineNumVal(line, "quantity");
                shareRecord.purchasePrice = inlineNumVal(line, "purchasePrice");
                playerSave.portfolio.add(shareRecord);
            }
        }
        return playerSave;
    }

    /**
     * Parses transaction history from a JSON file.
     * <p>
     * Reads all buy/sell transactions with their metadata and calculated amounts.
     * Returns an empty list if the file does not exist.
     * </p>
     * 
     * @param file the transactions JSON file to parse
     * @return list of parsed transaction records (or empty list if file missing)
     * @throws IOException if file reading fails
     */
    private static List<TxRecord> parseTransactionsJson(File file) throws IOException {
        if (!file.exists()) return List.of();
        List<TxRecord> records = new ArrayList<>();
        boolean inTransactions = false;
        TxRecord currentTransaction = null;

        for (String rawLine : readLines(file)) {
            String line = rawLine.trim();
            if (line.startsWith("\"transactions\"")) {
                inTransactions = true;
            } else if (inTransactions && line.equals("{")) {
                currentTransaction = new TxRecord();
            } else if (inTransactions && line.startsWith("}") && currentTransaction != null) {
                if (currentTransaction.type != null) records.add(currentTransaction);
                currentTransaction = null;
            } else if (currentTransaction != null) {
                if (line.startsWith("\"type\""))          currentTransaction.type = strVal(line);
                else if (line.startsWith("\"week\""))     currentTransaction.week = numVal(line).intValue();
                else if (line.startsWith("\"symbol\""))   currentTransaction.symbol = strVal(line);
                else if (line.startsWith("\"stockName\"")) currentTransaction.stockName = strVal(line);
                else if (line.startsWith("\"quantity\"")) currentTransaction.quantity = numVal(line);
                else if (line.startsWith("\"purchasePrice\"")) currentTransaction.purchasePrice = numVal(line);
                else if (line.startsWith("\"gross\""))    currentTransaction.gross = numVal(line);
            }
        }
        return records;
    }


    /**
     * Ensures the savedplayers folder exists, creating it if necessary.
     * 
     * @return the savedplayers folder
     * @throws IOException if folder creation fails
     */
    private static File ensureFolder() throws IOException {
        File folder = new File(SAVE_FOLDER);
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Could not create folder: " + folder.getAbsolutePath());
        }
        return folder;
    }

    /**
     * Writes content to a file, overwriting if it exists.
     * 
     * @param file    the file to write to
     * @param content the content to write
     * @throws IOException if file writing fails
     */
    private static void write(File file, String content) throws IOException {
        try (BufferedWriter fileWriter = new BufferedWriter(new FileWriter(file))) {
            fileWriter.write(content);
        }
    }

    /**
     * Reads all lines from a file into a list.
     * 
     * @param file the file to read
     * @return list of all lines (empty list if file is empty)
     * @throws IOException if file reading fails
     */
    private static List<String> readLines(File file) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader fileReader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = fileReader.readLine()) != null) lines.add(line);
        }
        return lines;
    }

    /**
     * Extracts a string value from a JSON line like: {@code "key": "value",}
     * <p>
     * Simple line-based parsing without full JSON validation.
     * Returns empty string if parsing fails.
     * </p>
     * 
     * @param line the JSON line to parse
     * @return the extracted string value, or empty string if not found
     */
    private static String strVal(String line) {
        int colonIndex = line.indexOf(':');
        if (colonIndex < 0) return "";
        int openQuoteIndex = line.indexOf('"', colonIndex + 1);
        if (openQuoteIndex < 0) return "";
        int closeQuoteIndex = line.indexOf('"', openQuoteIndex + 1);
        if (closeQuoteIndex < 0) return "";
        return line.substring(openQuoteIndex + 1, closeQuoteIndex);
    }

    /**
     * Extracts a numeric value from a JSON line like: {@code "key": 123.45,}
     * <p>
     * Parses the value as BigDecimal for arbitrary precision.
     * Returns BigDecimal.ZERO if parsing fails.
     * </p>
     * 
     * @param line the JSON line to parse
     * @return the extracted numeric value, or BigDecimal.ZERO if not found
     */
    private static BigDecimal numVal(String line) {
        int colonIndex = line.indexOf(':');
        if (colonIndex < 0) return BigDecimal.ZERO;
        String valueString = line.substring(colonIndex + 1).trim().replaceAll("[,}\\]].*", "").trim();
        return new BigDecimal(valueString);
    }

    /**
     * Extracts a string value for a key from a single-line inline JSON object.
     * <p>
     * Used for parsing compact JSON stored on a single line.
     * Returns empty string if key or value is not found.
     * </p>
     * 
     * @param line the JSON line containing the key-value pair
     * @param key  the key to search for (without quotes)
     * @return the extracted string value, or empty string if not found
     */
    private static String inlineStrVal(String line, String key) {
        int keyIndex = line.indexOf("\"" + key + "\"");
        if (keyIndex < 0) return "";
        int colonIndex = line.indexOf(':', keyIndex);
        int openQuoteIndex  = line.indexOf('"', colonIndex + 1);
        if (openQuoteIndex < 0) return "";
        int closeQuoteIndex = line.indexOf('"', openQuoteIndex + 1);
        if (closeQuoteIndex < 0) return "";
        return line.substring(openQuoteIndex + 1, closeQuoteIndex);
    }

    /**
     * Extracts a numeric value for a key from a single-line inline JSON object.
     * <p>
     * Finds the delimiter that ends the value (comma, brace, or space) and parses
     * the value as BigDecimal. Returns BigDecimal.ZERO if key or value is not found.
     * </p>
     * 
     * @param line the JSON line containing the key-value pair
     * @param key  the key to search for (without quotes)
     * @return the extracted numeric value, or BigDecimal.ZERO if not found
     */
    private static BigDecimal inlineNumVal(String line, String key) {
        int keyIndex = line.indexOf("\"" + key + "\"");
        if (keyIndex < 0) return BigDecimal.ZERO;
        int colonIndex = line.indexOf(':', keyIndex);
        String valueString = line.substring(colonIndex + 1).trim();
        int valueEndIndex = IntStream.of(valueString.indexOf(','), valueString.indexOf('}'), valueString.indexOf(' '))
                .filter(i -> i >= 0)
                .min()
                .orElse(valueString.length());
        return new BigDecimal(valueString.substring(0, valueEndIndex));
    }

    /**
     * Extracts a JSON array of numbers for a key from a single-line inline object.
     * <p>
     * Finds the square brackets enclosing the array, splits by commas,
     * and parses each element as BigDecimal.
     * Invalid elements are silently skipped.
     * Returns empty list if key or array is not found.
     * </p>
     * 
     * @param line the JSON line containing the array
     * @param key  the key to search for (without quotes)
     * @return list of extracted numeric values, or empty list if not found
     */
    private static List<BigDecimal> inlinePriceArray(String line, String key) {
        int keyIndex = line.indexOf("\"" + key + "\"");
        if (keyIndex < 0) return List.of();
        int openBracketIndex = line.indexOf('[', keyIndex);
        int closeBracketIndex = line.indexOf(']', openBracketIndex < 0 ? 0 : openBracketIndex);
        if (openBracketIndex < 0 || closeBracketIndex < 0) return List.of();
        String arrayContent = line.substring(openBracketIndex + 1, closeBracketIndex).trim();
        if (arrayContent.isEmpty()) return List.of();
        List<BigDecimal> prices = new ArrayList<>();
        for (String part : arrayContent.split(",")) {
            try { prices.add(new BigDecimal(part.trim())); } catch (NumberFormatException ignored) {}
        }
        return prices;
    }

    /**
     * Converts a player name to a filename-safe format.
     * <p>
     * Replaces any characters that are not alphanumeric, underscore, or hyphen with underscores.
     * This ensures the filename is valid on all operating systems.
     * </p>
     * 
     * @param name the player name to sanitize
     * @return the filename-safe name
     */
    private static String safeName(String name) {
        return name.replaceAll("[^a-zA-Z0-9_\\-]", "_");
    }

    /**
     * Escapes special JSON characters in a string.
     * <p>
     * Converts backslashes to double backslashes and quotes to escaped quotes.
     * This ensures the string can be safely embedded in JSON values.
     * </p>
     * 
     * @param value the string to escape
     * @return the escaped string
     */
    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
