package edu.ntnu.iir.bidata.util;

import edu.ntnu.iir.bidata.model.Exchange;
import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.model.transaction.Purchase;
import edu.ntnu.iir.bidata.model.transaction.Sale;
import edu.ntnu.iir.bidata.model.transaction.Transaction;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Parses JSON save files back into game objects.
 */
class ArchiveParser {

    private ArchiveParser() {}

    static class PlayerSave {
        String name;
        BigDecimal startingMoney;
        BigDecimal currentCash;
        int week;
        final List<ShareRecord> portfolio = new ArrayList<>();
    }

    static class ShareRecord {
        String symbol;
        BigDecimal quantity;
        BigDecimal purchasePrice;
    }

    static class TxRecord {
        String type;
        int week;
        String symbol;
        String stockName;
        BigDecimal quantity;
        BigDecimal purchasePrice;
        BigDecimal gross;
    }

    static String readPlayerName(File file) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            return reader.lines()
                .map(String::trim)
                .filter(l -> l.startsWith("\"name\""))
                .findFirst()
                .map(ArchiveParser::strVal)
                .orElse("");
        }
    }

    static PlayerSave parsePlayerJson(File file) throws IOException {
        PlayerSave ps = new PlayerSave();
        boolean inPortfolio = false;
        for (String rawLine : readLines(file)) {
            String line = rawLine.trim();
            if (line.startsWith("\"name\""))               ps.name = strVal(line);
            else if (line.startsWith("\"startingMoney\"")) ps.startingMoney = numVal(line);
            else if (line.startsWith("\"currentCash\""))   ps.currentCash = numVal(line);
            else if (line.startsWith("\"week\""))          ps.week = numVal(line).intValue();
            else if (line.startsWith("\"portfolio\""))     inPortfolio = true;
            else if (inPortfolio && line.startsWith("{")) {
                ShareRecord sr = new ShareRecord();
                sr.symbol        = inlineStrVal(line, "symbol");
                sr.quantity      = inlineNumVal(line, "quantity");
                sr.purchasePrice = inlineNumVal(line, "purchasePrice");
                ps.portfolio.add(sr);
            }
        }
        return ps;
    }

    static List<TxRecord> parseTransactionsJson(File file) throws IOException {
        if (!file.exists()) return List.of();
        List<TxRecord> records = new ArrayList<>();
        boolean inTransactions = false;
        TxRecord current = null;

        for (String rawLine : readLines(file)) {
            String line = rawLine.trim();
            if (line.startsWith("\"transactions\"")) {
                inTransactions = true;
            } else if (inTransactions && line.equals("{")) {
                current = new TxRecord();
            } else if (inTransactions && line.startsWith("}") && current != null) {
                if (current.type != null) records.add(current);
                current = null;
            } else if (current != null) {
                parseTransactionField(current, line);
            }
        }
        return records;
    }

    private static void parseTransactionField(TxRecord current, String line) {
        if (line.startsWith("\"type\""))               current.type = strVal(line);
        else if (line.startsWith("\"week\""))          current.week = numVal(line).intValue();
        else if (line.startsWith("\"symbol\""))        current.symbol = strVal(line);
        else if (line.startsWith("\"stockName\""))     current.stockName = strVal(line);
        else if (line.startsWith("\"quantity\""))      current.quantity = numVal(line);
        else if (line.startsWith("\"purchasePrice\"")) current.purchasePrice = numVal(line);
        else if (line.startsWith("\"gross\""))         current.gross = numVal(line);
    }

    static void loadStocksJson(File file, Exchange exchange) throws IOException {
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

    static Transaction reconstructTransaction(TxRecord tr, Exchange exchange) throws IOException {
        try {
            if ("BUY".equals(tr.type)) {
                Stock stock = exchange.hasStock(tr.symbol)
                    ? exchange.getStock(tr.symbol)
                    : new Stock(tr.stockName, tr.symbol, List.of(tr.purchasePrice));
                return new Purchase(new Share(stock, tr.quantity, tr.purchasePrice), tr.week);
            } else {
                BigDecimal salePricePerShare = tr.gross.divide(tr.quantity, 4, RoundingMode.HALF_UP);
                Stock tempStock = new Stock(tr.stockName, tr.symbol, List.of(salePricePerShare));
                return new Sale(new Share(tempStock, tr.quantity, tr.purchasePrice), tr.week);
            }
        } catch (Exception e) {
            throw new IOException("Failed to reconstruct transaction '" + tr.symbol + "': " + e.getMessage(), e);
        }
    }

    static List<double[]> parseNetWorthHistory(File file) throws IOException {
        List<double[]> history = new ArrayList<>();
        for (String rawLine : readLines(file)) {
            String line = rawLine.trim();
            if (!line.startsWith("[")) continue;
            String inner = line.replaceAll("[\\[\\],]", " ").trim();
            String[] parts = inner.split("\\s+");
            if (parts.length >= 2) {
                history.add(new double[]{Double.parseDouble(parts[0]), Double.parseDouble(parts[1])});
            }
        }
        return history;
    }

    private static List<String> readLines(File file) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) lines.add(line);
        }
        return lines;
    }

    private static String strVal(String line) {
        int colon = line.indexOf(':');
        if (colon < 0) return "";
        int open  = line.indexOf('"', colon + 1);
        if (open < 0) return "";
        int close = line.indexOf('"', open + 1);
        if (close < 0) return "";
        return line.substring(open + 1, close);
    }

    private static BigDecimal numVal(String line) {
        int colon = line.indexOf(':');
        if (colon < 0) return BigDecimal.ZERO;
        String val = line.substring(colon + 1).trim().replaceAll("[,}\\]].*", "").trim();
        return new BigDecimal(val);
    }

    private static String inlineStrVal(String line, String key) {
        int keyIdx = line.indexOf("\"" + key + "\"");
        if (keyIdx < 0) return "";
        int colon = line.indexOf(':', keyIdx);
        int open  = line.indexOf('"', colon + 1);
        if (open < 0) return "";
        int close = line.indexOf('"', open + 1);
        if (close < 0) return "";
        return line.substring(open + 1, close);
    }

    private static BigDecimal inlineNumVal(String line, String key) {
        int keyIdx = line.indexOf("\"" + key + "\"");
        if (keyIdx < 0) return BigDecimal.ZERO;
        int colon = line.indexOf(':', keyIdx);
        String val = line.substring(colon + 1).trim();
        int end = IntStream.of(val.indexOf(','), val.indexOf('}'), val.indexOf(' '))
                .filter(i -> i >= 0)
                .min()
                .orElse(val.length());
        return new BigDecimal(val.substring(0, end));
    }

    private static List<BigDecimal> inlinePriceArray(String line, String key) {
        int keyIdx = line.indexOf("\"" + key + "\"");
        if (keyIdx < 0) return List.of();
        int open  = line.indexOf('[', keyIdx);
        int close = line.indexOf(']', open < 0 ? 0 : open);
        if (open < 0 || close < 0) return List.of();
        String content = line.substring(open + 1, close).trim();
        if (content.isEmpty()) return List.of();
        List<BigDecimal> prices = new ArrayList<>();
        for (String part : content.split(",")) {
            prices.add(new BigDecimal(part.trim()));
        }
        return prices;
    }
}
