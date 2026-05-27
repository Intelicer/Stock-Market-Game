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
 * Writes the four save files that together capture a complete player session.
 *
 * <p>Each {@code save*} method accepts the current {@link GameState} and a target
 * {@link File}, builds the output string with a {@link StringBuilder}, and flushes it
 * in one write. No JSON library is used; all formatting is done inline to keep the
 * dependency footprint small. The counterpart deserializer is {@link ArchiveParser}.
 * </p>
 *
 * <p>Files produced per player:</p>
 * <ul>
 *   <li>{@code _player.json} — name, starting money, current cash, week, portfolio</li>
 *   <li>{@code _transactions.json} — buy/sell history with fee and tax breakdown</li>
 *   <li>{@code _stocks.csv} — price series per stock, columns: symbol, name, week0…weekN</li>
 *   <li>{@code _history.json} — net-worth snapshots as {@code [timestamp, netWorth]} pairs</li>
 * </ul>
 *
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
class ArchiveSerializer {

  private static final String PLAYER_JSON_PREFIX = "  \"player\": \"";
  private static final String QUOTE_COMMA_NEWLINE = "\",\n";
  private static final String ARRAY_END = "  ]\n";

  private ArchiveSerializer() {}

  /**
   * Writes the player's core state — name, starting money, current cash, week,
   * and portfolio holdings — to a {@code _player.json} file.
   *
   * @param state the current game state to read from
   * @param file  the {@code _player.json} destination file
   * @throws IOException if the file cannot be created or written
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
      if (i < shares.size() - 1) {
        sb.append(",");
      }
      sb.append("\n");
    }

    sb.append(ARRAY_END).append("}");
    write(file, sb.toString());
  }

  /**
   * Writes the full buy/sell transaction history to a {@code _transactions.json} file.
   * Each entry includes type, week, symbol, quantity, purchase price, gross, commission,
   * tax, and total. Formatting of individual transactions is delegated to
   * {@link #appendTxJson}.
   *
   * @param state the current game state to read transactions from
   * @param file  the {@code _transactions.json} destination file
   * @throws IOException if the file cannot be created or written
   */
  static void saveTransactionsJson(GameState state, File file) throws IOException {
    StringBuilder sb = new StringBuilder();
    sb.append("{\n");
    sb.append(PLAYER_JSON_PREFIX).append(escape(state.getPlayerName())).append(QUOTE_COMMA_NEWLINE);
    sb.append("  \"transactions\": [\n");

    List<Transaction> txs = state.getTransactions();
    for (int i = 0; i < txs.size(); i++) {
      appendTxJson(sb, txs.get(i));
      if (i < txs.size() - 1) {
        sb.append(",");
      }
      sb.append("\n");
    }

    sb.append(ARRAY_END).append("}");
    write(file, sb.toString());
  }

  /**
   * Writes the historical price series for every stock to a {@code _stocks.csv} file.
   *
   * <p>The header row is generated dynamically: {@code symbol,name,week0,week1,...,weekN},
   * where {@code week0} is the original starting price and subsequent columns are the
   * price recorded after each game week. Each data row follows the same column order.
   * </p>
   *
   * @param state the current game state to read stocks from
   * @param file  the {@code _stocks.csv} destination file
   * @throws IOException if the file cannot be created or written
   */
  static void saveStocksCsv(GameState state, File file) throws IOException {
    StringBuilder sb = new StringBuilder();

    List<Stock> stocks = state.getStocks();
    int weekCount = stocks.isEmpty() ? 0 : stocks.get(0).getHistoricalPrices().size();
    sb.append("symbol,name");
    for (int w = 0; w < weekCount; w++) {
      sb.append(",week").append(w);
    }
    sb.append("\n");

    for (Stock stock : stocks) {
      sb.append(stock.getStockLabel()).append(",").append(stock.getName());
      for (BigDecimal price : stock.getHistoricalPrices()) {
        sb.append(",").append(price.toPlainString());
      }
      sb.append("\n");
    }

    write(file, sb.toString());
  }

  /**
   * Writes the player's net-worth timeline to a {@code _history.json} file as an array
   * of {@code [timestamp, netWorth]} pairs, used to render the portfolio graph on load.
   *
   * @param state the current game state to read history from
   * @param file  the {@code _history.json} destination file
   * @throws IOException if the file cannot be created or written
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
      if (i < history.size() - 1) {
        sb.append(",");
      }
      sb.append("\n");
    }

    sb.append(ARRAY_END).append("}");
    write(file, sb.toString());
  }

  /**
   * Appends a single transaction as a formatted JSON object block to {@code sb}.
   * The type is determined by whether {@code tx} is a {@link Purchase} ({@code "BUY"})
   * or a sale ({@code "SELL"}). Commission, tax, and total are computed on the fly
   * via the transaction's calculator.
   *
   * @param sb the buffer to append to
   * @param tx the transaction to serialise
   */
  private static void appendTxJson(StringBuilder sb, Transaction tx) {
    String type = tx instanceof Purchase ? "BUY" : "SELL";
    Share share = tx.getShare();
    var calc = tx.getCalculator();

    sb.append("    {\n");
    sb.append("      \"type\": \"").append(type).append(QUOTE_COMMA_NEWLINE);
    sb.append("      \"week\": ").append(tx.getWeek()).append(",\n");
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

  /**
   * Writes {@code content} to {@code file}, replacing any existing content.
   *
   * @param file    the destination file
   * @param content the complete string to write
   * @throws IOException if the file cannot be opened or written
   */
  private static void write(File file, String content) throws IOException {
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
      writer.write(content);
    }
  }

  /**
   * Escapes a string for safe embedding inside a JSON double-quoted value by replacing
   * every backslash with {@code \\} and every double-quote with {@code \"}.
   *
   * @param value the raw string to escape
   * @return a JSON-safe escaped copy of {@code value}
   */
  static String escape(String value) {
    return value.replace("\\", "\\\\").replace("\"", "\\\"");
  }
}
