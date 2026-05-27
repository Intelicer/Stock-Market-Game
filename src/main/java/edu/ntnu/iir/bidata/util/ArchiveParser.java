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
 * Deserializes the save files written by {@link ArchiveSerializer} back into game objects.
 *
 * <p>Each {@code parse*} / {@code load*} method reads one file type and returns either a
 * plain data record (inner classes below) or populates an existing domain object directly.
 * Domain object reconstruction from those records is handled by
 * {@link #reconstructTransaction} and by {@link ArchiveFileHandler#loadSave}.
 * </p>
 *
 * <p>Parsing is intentionally line-by-line rather than via a JSON library to keep the
 * dependency footprint small. The private helper methods ({@code strVal}, {@code numVal},
 * {@code inlineStrVal}, {@code inlineNumVal}) encapsulate all string extraction logic.
 * </p>
 *
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
class ArchiveParser {

  private ArchiveParser() {}

  /** Flat data record holding the fields parsed from a {@code _player.json} file. */
  static class PlayerSave {
    String name;
    BigDecimal startingMoney;
    BigDecimal currentCash;
    int week;
    final List<ShareRecord> portfolio = new ArrayList<>();
  }

  /** Flat data record for a single portfolio entry parsed from a {@code _player.json} file. */
  static class ShareRecord {
    String symbol;
    BigDecimal quantity;
    BigDecimal purchasePrice;
  }

  /** Flat data record for a single transaction entry parsed from a {@code _transactions.json} file. */
  static class TxRecord {
    String type;
    int week;
    String symbol;
    String stockName;
    BigDecimal quantity;
    BigDecimal purchasePrice;
    BigDecimal gross;
  }

  /**
   * Reads only the {@code "name"} field from a {@code _player.json} file without
   * parsing the rest of the document. Used by the load-game screen to list saved players.
   *
   * @param file the {@code _player.json} file to inspect
   * @return the stored player display name, or an empty string if the field is absent
   * @throws IOException if the file cannot be opened or read
   */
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

  /**
   * Parses a {@code _player.json} file into a {@link PlayerSave} record containing the
   * player's name, money balances, current week, and portfolio holdings.
   *
   * @param file the {@code _player.json} file to parse
   * @return a populated {@link PlayerSave} ready for domain-object reconstruction
   * @throws IOException if the file cannot be read
   */
  static PlayerSave parsePlayerJson(File file) throws IOException {
    PlayerSave ps = new PlayerSave();
    boolean inPortfolio = false;
    for (String rawLine : readLines(file)) {
      String line = rawLine.trim();
      if (line.startsWith("\"name\"")) {
        ps.name = strVal(line);
      } else if (line.startsWith("\"startingMoney\"")) {
        ps.startingMoney = numVal(line);
      } else if (line.startsWith("\"currentCash\"")) {
        ps.currentCash = numVal(line);
      } else if (line.startsWith("\"week\"")) {
        ps.week = numVal(line).intValue();
      } else if (line.startsWith("\"portfolio\"")) {
        inPortfolio = true;
      } else if (inPortfolio && line.startsWith("{")) {
        ShareRecord sr = new ShareRecord();
        sr.symbol        = inlineStrVal(line, "symbol");
        sr.quantity      = inlineNumVal(line, "quantity");
        sr.purchasePrice = inlineNumVal(line, "purchasePrice");
        ps.portfolio.add(sr);
      }
    }
    return ps;
  }

  /**
   * Parses a {@code _transactions.json} file into a list of flat {@link TxRecord} objects,
   * one per transaction entry. Records with a missing {@code type} field are discarded.
   *
   * @param file the {@code _transactions.json} file to parse
   * @return list of parsed transaction records; empty list if the file does not exist
   * @throws IOException if the file exists but cannot be read
   */
  static List<TxRecord> parseTransactionsJson(File file) throws IOException {
    if (!file.exists()) {
      return List.of();
    }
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
        if (current.type != null) {
          records.add(current);
        }
        current = null;
      } else if (current != null) {
        parseTransactionField(current, line);
      }
    }
    return records;
  }

  /**
   * Populates a single field on {@code current} by matching the key at the start of {@code line}.
   * Called once per line while iterating inside a transaction object block.
   *
   * @param current the in-progress {@link TxRecord} being assembled
   * @param line    a single trimmed JSON line from the transactions file
   */
  private static void parseTransactionField(TxRecord current, String line) {
    if (line.startsWith("\"type\"")) {
      current.type = strVal(line);
    } else if (line.startsWith("\"week\"")) {
      current.week = numVal(line).intValue();
    } else if (line.startsWith("\"symbol\"")) {
      current.symbol = strVal(line);
    } else if (line.startsWith("\"stockName\"")) {
      current.stockName = strVal(line);
    } else if (line.startsWith("\"quantity\"")) {
      current.quantity = numVal(line);
    } else if (line.startsWith("\"purchasePrice\"")) {
      current.purchasePrice = numVal(line);
    } else if (line.startsWith("\"gross\"")) {
      current.gross = numVal(line);
    }
  }

  /**
   * Applies historical price data from a stocks CSV file to the matching stocks in the exchange.
   *
   * <p>Supports both the legacy format ({@code symbol,prices,...}) and the current format
   * ({@code symbol,name,week0,week1,...}); the starting column for prices is detected from
   * the header row automatically. Symbols not present in the exchange are skipped silently.
   * </p>
   *
   * @param file     the stocks CSV file to read
   * @param exchange the {@link Exchange} whose stocks will have their price history replaced
   * @throws IOException if the file cannot be read
   */
  static void loadStocksCsv(File file, Exchange exchange) throws IOException {
    if (!file.exists()) {
      return;
    }
    List<String> lines = readLines(file);
    if (lines.isEmpty()) {
      return;
    }
    // New format: symbol,name,week1,week2,... — prices start at column C (index 2)
    // Old format: symbol,prices              — prices start at column B (index 1)
    int priceStart = lines.get(0).trim().startsWith("symbol,name,") ? 2 : 1;
    for (int i = 1; i < lines.size(); i++) {
      String line = lines.get(i).trim();
      String[] parts = line.split(",");
      if (line.isEmpty() || parts.length < priceStart + 1) {
        continue;
      }
      String symbol = parts[0];
      List<BigDecimal> prices = new ArrayList<>();
      for (int j = priceStart; j < parts.length; j++) {
        prices.add(new BigDecimal(parts[j].trim()));
      }
      if (!symbol.isBlank() && !prices.isEmpty() && exchange.hasStock(symbol)) {
        exchange.getStock(symbol).setPrice(new ArrayList<>(prices));
      }
    }
  }

  /**
   * Reconstructs a {@link Transaction} domain object from a parsed {@link TxRecord}.
   *
   * <p>For a {@code BUY} record the live exchange stock is used when available; otherwise a
   * temporary {@link Stock} is created from the saved symbol and purchase price. For a
   * {@code SELL} record the sale price per share is derived from {@code gross / quantity}
   * and a temporary stock is always used since the original price may have changed.
   * </p>
   *
   * @param tr       the flat transaction record to reconstruct from
   * @param exchange the live {@link Exchange} used for stock lookup on buy transactions
   * @return a fully constructed {@link Purchase} or {@link Sale} transaction
   * @throws IOException if any field is missing or the object cannot be instantiated
   */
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

  /**
   * Parses a {@code _history.json} file and returns the net-worth timeline as a list of
   * two-element arrays {@code [timestamp, netWorth]}.
   *
   * @param file the {@code _history.json} file to parse
   * @return chronologically ordered list of {@code [timestamp, netWorth]} data points;
   *         empty if no array entries are found in the file
   * @throws IOException if the file cannot be read
   */
  static List<double[]> parseNetWorthHistory(File file) throws IOException {
    List<double[]> history = new ArrayList<>();
    for (String rawLine : readLines(file)) {
      String line = rawLine.trim();
      if (!line.startsWith("[")) {
        continue;
      }
      String inner = line.replaceAll("[\\[\\],]", " ").trim();
      String[] parts = inner.split("\\s+");
      if (parts.length >= 2) {
        history.add(new double[]{Double.parseDouble(parts[0]), Double.parseDouble(parts[1])});
      }
    }
    return history;
  }

  /**
   * Reads every line of a file into a list, preserving order and including blank lines.
   *
   * @param file the file to read
   * @return all lines in the file, in order
   * @throws IOException if the file cannot be opened or read
   */
  private static List<String> readLines(File file) throws IOException {
    List<String> lines = new ArrayList<>();
    try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
      String line;
      while ((line = reader.readLine()) != null) {
        lines.add(line);
      }
    }
    return lines;
  }

  /**
   * Extracts the string value from a JSON key-value line of the form {@code "key": "value"}.
   *
   * @param line a single trimmed JSON line
   * @return the extracted string value, or an empty string if no quoted value is found
   */
  private static String strVal(String line) {
    int colon = line.indexOf(':');
    if (colon < 0) {
      return "";
    }
    int open  = line.indexOf('"', colon + 1);
    if (open < 0) {
      return "";
    }
    int close = line.indexOf('"', open + 1);
    if (close < 0) {
      return "";
    }
    return line.substring(open + 1, close);
  }

  /**
   * Extracts the numeric value from a JSON key-value line of the form {@code "key": 123.45}.
   *
   * @param line a single trimmed JSON line
   * @return the extracted value as a {@link BigDecimal}, or {@link BigDecimal#ZERO} if absent
   */
  private static BigDecimal numVal(String line) {
    int colon = line.indexOf(':');
    if (colon < 0) {
      return BigDecimal.ZERO;
    }
    String val = line.substring(colon + 1).trim().replaceAll("[,}\\]].*", "").trim();
    val = val.replaceAll("[^0-9eE.\\-]", "");
    if (val.isEmpty()) {
      return BigDecimal.ZERO;
    }
    return new BigDecimal(val);
  }

  /**
   * Extracts a string value for the given key from a single-line JSON object
   * (e.g. a portfolio entry written as one line).
   *
   * @param line the full inline JSON object line
   * @param key  the JSON key whose string value should be extracted
   * @return the extracted string value, or an empty string if the key is not found
   */
  private static String inlineStrVal(String line, String key) {
    int keyIdx = line.indexOf("\"" + key + "\"");
    if (keyIdx < 0) {
      return "";
    }
    int colon = line.indexOf(':', keyIdx);
    int open  = line.indexOf('"', colon + 1);
    if (open < 0) {
      return "";
    }
    int close = line.indexOf('"', open + 1);
    if (close < 0) {
      return "";
    }
    return line.substring(open + 1, close);
  }

  /**
   * Extracts a numeric value for the given key from a single-line JSON object.
   *
   * @param line the full inline JSON object line
   * @param key  the JSON key whose numeric value should be extracted
   * @return the extracted value as a {@link BigDecimal}, or {@link BigDecimal#ZERO} if absent
   */
  private static BigDecimal inlineNumVal(String line, String key) {
    int keyIdx = line.indexOf("\"" + key + "\"");
    if (keyIdx < 0) {
      return BigDecimal.ZERO;
    }
    int colon = line.indexOf(':', keyIdx);
    String val = line.substring(colon + 1).trim();
    int end = IntStream.of(val.indexOf(','), val.indexOf('}'), val.indexOf(' '))
            .filter(i -> i >= 0)
            .min()
            .orElse(val.length());
    return new BigDecimal(val.substring(0, end));
  }

}
