package edu.ntnu.iir.bidata.util;

import edu.ntnu.iir.bidata.controller.GameState;
import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.model.transaction.Purchase;
import edu.ntnu.iir.bidata.model.transaction.Transaction;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * Serializes game state to JSON files.
 */
class ArchiveSerializer {

    private static final String PLAYER_JSON_PREFIX = "  \"player\": \"";
    private static final String QUOTE_COMMA_NEWLINE = "\",\n";
    private static final String ARRAY_END = "  ]\n";

    private ArchiveSerializer() {}

    /**
     * Serializes the player state to a JSON file.
     *
     * @param state the current game state
     * @param file  the file to write to
     * @throws IOException if an I/O error occurs
     */
    static void savePlayerJson(GameState state, File file) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"name\": \"").append(escape(state.getPlayerName())).append(QUOTE_COMMA_NEWLINE);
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

        sb.append(ARRAY_END).append("}");
        write(file, sb.toString());
    }

    /**
     * Serializes the transaction history to a JSON file.
     *
     * @param state the current game state
     * @param file  the file to write to
     * @throws IOException if an I/O error occurs
     */
    static void saveTransactionsJson(GameState state, File file) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append(PLAYER_JSON_PREFIX).append(escape(state.getPlayerName())).append(QUOTE_COMMA_NEWLINE);
        sb.append("  \"transactions\": [\n");

        List<Transaction> txs = state.getTransactions();
        for (int i = 0; i < txs.size(); i++) {
            appendTxJson(sb, txs.get(i));
            if (i < txs.size() - 1) sb.append(",");
            sb.append("\n");
        }

        sb.append(ARRAY_END).append("}");
        write(file, sb.toString());
    }

    /**
     * Serializes the stock price history to a JSON file.
     *
     * @param state the current game state
     * @param file  the file to write to
     * @throws IOException if an I/O error occurs
     */
    static void saveStocksJson(GameState state, File file) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append(PLAYER_JSON_PREFIX).append(escape(state.getPlayerName())).append(QUOTE_COMMA_NEWLINE);
        sb.append("  \"stocks\": [\n");

        List<Stock> stocks = state.getStocks();
        for (int i = 0; i < stocks.size(); i++) {
            Stock stock = stocks.get(i);
            List<BigDecimal> prices = stock.getHistoricalPrices();
            sb.append("    { \"symbol\": \"").append(escape(stock.getStockLabel())).append("\", \"prices\": [");
            for (int j = 0; j < prices.size(); j++) {
                sb.append(prices.get(j).toPlainString());
                if (j < prices.size() - 1) sb.append(",");
            }
            sb.append("] }");
            if (i < stocks.size() - 1) sb.append(",");
            sb.append("\n");
        }

        sb.append(ARRAY_END).append("}");
        write(file, sb.toString());
    }

    /**
     * Serializes the net worth history to a JSON file.
     *
     * @param state the current game state
     * @param file  the file to write to
     * @throws IOException if an I/O error occurs
     */
    static void saveNetWorthHistoryJson(GameState state, File file) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append(PLAYER_JSON_PREFIX).append(escape(state.getPlayerName())).append(QUOTE_COMMA_NEWLINE);
        sb.append("  \"history\": [\n");

        List<double[]> history = state.getNetWorthHistory();
        for (int i = 0; i < history.size(); i++) {
            double[] point = history.get(i);
            sb.append("    [").append((long) point[0]).append(",").append(point[1]).append("]");
            if (i < history.size() - 1) sb.append(",");
            sb.append("\n");
        }

        sb.append(ARRAY_END).append("}");
        write(file, sb.toString());
    }

    private static void appendTxJson(StringBuilder sb, Transaction tx) {
        String type = tx instanceof Purchase ? "BUY" : "SELL";
        Share share = tx.getShare();
        var calc = tx.getCalculator();

        sb.append("    {\n");
        sb.append("      \"type\": \"").append(type).append(QUOTE_COMMA_NEWLINE);
        sb.append("      \"week\": ").append(tx.getWeek()).append(QUOTE_COMMA_NEWLINE);
        sb.append("      \"symbol\": \"").append(escape(share.getStock().getStockLabel())).append(QUOTE_COMMA_NEWLINE);
        sb.append("      \"stockName\": \"").append(escape(share.getStock().getName())).append(QUOTE_COMMA_NEWLINE);
        sb.append("      \"quantity\": ").append(share.getQuantity().toPlainString()).append(",\n");
        sb.append("      \"purchasePrice\": ").append(share.getPurchasePrice().toPlainString()).append(",\n");
        sb.append("      \"gross\": ").append(calc.calculateGross().toPlainString()).append(",\n");
        sb.append("      \"commission\": ").append(calc.calculateCommission().toPlainString()).append(",\n");
        sb.append("      \"tax\": ").append(calc.calculateTax().toPlainString()).append(",\n");
        sb.append("      \"total\": ").append(calc.calculateTotal().toPlainString()).append("\n");
        sb.append("    }");
    }

    private static void write(File file, String content) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(content);
        }
    }

    /**
     * Escapes backslashes and quotes in a string for JSON output.
     *
     * @param value the string to escape
     * @return the escaped string
     */
    static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
