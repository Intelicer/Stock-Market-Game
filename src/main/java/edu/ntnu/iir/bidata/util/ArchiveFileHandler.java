package edu.ntnu.iir.bidata.util;

import edu.ntnu.iir.bidata.controller.GameState;
import edu.ntnu.iir.bidata.model.Exchange;
import edu.ntnu.iir.bidata.model.Player;
import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.model.transaction.Transaction;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Public facade for all file-based save and load operations in the game.
 *
 * <p>Persists and restores a complete player session by reading and writing four
 * files per player inside the {@code savedplayers/} directory:
 * </p>
 * <ul>
 *   <li>{@code <name>_player.json} — display name, cash balance, current week, and portfolio</li>
 *   <li>{@code <name>_transactions.json} — full buy/sell transaction history</li>
 *   <li>{@code <name>_stocks.csv} — historical price series used for change indicators and graphs</li>
 *   <li>{@code <name>_history.json} — net-worth snapshots used for the portfolio chart</li>
 * </ul>
 *
 * <p>Raw serialization is delegated to {@link ArchiveSerializer}; deserialization to
 * {@link ArchiveParser}. This class owns only the file-path logic, folder management,
 * and the reassembly of domain objects from parsed records.
 * </p>
 *
 * <p>Not thread-safe — concurrent access to the same player's files may corrupt save data.</p>
 *
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class ArchiveFileHandler {

  private static final Logger LOGGER = Logger.getLogger(ArchiveFileHandler.class.getName());

  private ArchiveFileHandler() {}

  private static final String SAVE_FOLDER = "savedplayers";
  private static final String PLAYER_SUFFIX = "_player.json";
  private static final String STOCKS_SUFFIX = "_stocks.csv";
  private static final String TRANSACTIONS_SUFFIX = "_transactions.json";
  private static final String HISTORY_SUFFIX = "_history.json";

  /**
   * Persists the full game state to the {@code savedplayers/} folder, writing all four
   * save files (player, transactions, stocks, net-worth history) in one call.
   *
   * @param state the current game state to persist
   * @return the written {@code _player.json} file (used as a save-file handle by callers)
   * @throws IOException if any file cannot be created or written
   */
  public static File saveToDefaultFolder(GameState state) throws IOException {
    File folder = ensureFolder();
    String base = safeName(state.getPlayerName());
    File playerFile = new File(folder, base + PLAYER_SUFFIX);
    ArchiveSerializer.savePlayerJson(state, playerFile);
    ArchiveSerializer.saveTransactionsJson(state, new File(folder, base + TRANSACTIONS_SUFFIX));
    ArchiveSerializer.saveStocksCsv(state, new File(folder, base + STOCKS_SUFFIX));
    ArchiveSerializer.saveNetWorthHistoryJson(state, new File(folder, base + HISTORY_SUFFIX));
    return playerFile;
  }

  /**
   * Returns whether a save already exists on disk for the given player name.
   *
   * @param playerName the player's display name to check
   * @return {@code true} if the corresponding {@code _player.json} file is present
   */
  public static boolean hasSave(String playerName) {
    return new File(SAVE_FOLDER, safeName(playerName) + PLAYER_SUFFIX).exists();
  }

  /**
   * Scans the {@code savedplayers/} folder and returns the display name stored inside
   * each {@code _player.json} file found there.
   *
   * @return list of player display names; empty if the folder does not exist or contains no saves
   * @throws IOException if any player file cannot be read
   */
  public static List<String> listSavedPlayers() throws IOException {
    File folder = new File(SAVE_FOLDER);
    if (!folder.exists()) {
      return List.of();
    }
    File[] files = folder.listFiles((dir, name) -> name.endsWith(PLAYER_SUFFIX));
    if (files == null || files.length == 0) {
      return List.of();
    }
    List<String> names = new ArrayList<>();
    for (File playerFile : files) {
      String name = ArchiveParser.readPlayerName(playerFile);
      if (!name.isBlank()) {
        names.add(name);
      }
    }
    return names;
  }

  /**
   * Restores a complete player session from disk, including cash balance, portfolio,
   * transaction history, and historical stock prices.
   *
   * <p>Stock price history is applied to the provided exchange so that price-change
   * indicators and graphs reflect the player's previous session. The exchange week
   * counter is also advanced to match the saved week.
   * </p>
   *
   * @param playerName the display name of the player to load
   * @param exchange   the live {@link Exchange} instance to populate with saved stock data
   * @return a fully reconstructed {@link Player} ready to resume play
   * @throws IOException if any save file cannot be read or parsed
   */
  public static Player loadSave(String playerName, Exchange exchange) throws IOException {
    File folder = new File(SAVE_FOLDER);
    String base = safeName(playerName);

    ArchiveParser.PlayerSave ps = ArchiveParser.parsePlayerJson(new File(folder,
            base + PLAYER_SUFFIX));

    Player player = new Player(ps.name, ps.startingMoney);
    BigDecimal diff = ps.currentCash.subtract(ps.startingMoney);
    if (diff.compareTo(BigDecimal.ZERO) > 0) {
      player.addMoney(diff);
    } else if (diff.compareTo(BigDecimal.ZERO) < 0) {
      player.withdrawMoney(diff.negate());
    }

    if (ps.portfolio != null) {
      for (ArchiveParser.ShareRecord sr : ps.portfolio) {
        Stock stock = exchange.hasStock(sr.symbol) ? exchange.getStock(sr.symbol)
            : new Stock(sr.symbol, sr.symbol, List.of(sr.purchasePrice));
        player.getPortfolio().addShare(new Share(stock, sr.quantity, sr.purchasePrice));
      }
    }

    File txFile = new File(folder, base + TRANSACTIONS_SUFFIX);
    if (txFile.exists()) {
      List<ArchiveParser.TxRecord> txRecords = ArchiveParser.parseTransactionsJson(txFile);
      if (txRecords != null) {
        for (ArchiveParser.TxRecord tr : txRecords) {
          Transaction tx = ArchiveParser.reconstructTransaction(tr, exchange);
          tx.setCommitted(true);
          player.getTransactionArchive().addTransaction(tx);
        }
      }
    }

    File stocksFile = new File(folder, base + STOCKS_SUFFIX);
    if (stocksFile.exists()) {
      ArchiveParser.loadStocksCsv(stocksFile, exchange);
    }

    exchange.setWeek(ps.week);

    return player;
  }

  /**
   * Reads the net-worth history for a player from their {@code _history.json} file.
   *
   * @param playerName the player's display name
   * @return list of {@code [timestamp, netWorth]} data points in chronological order;
   *         empty list if no history file exists yet
   * @throws IOException if the history file exists but cannot be read or parsed
   */
  public static List<double[]> loadNetWorthHistory(String playerName) throws IOException {
    File file = new File(SAVE_FOLDER, safeName(playerName) + HISTORY_SUFFIX);
    if (!file.exists()) {
      return new ArrayList<>();
    }
    return ArchiveParser.parseNetWorthHistory(file);
  }

  /**
   * Converts a player display name into a filesystem-safe string by replacing every
   * character that is not alphanumeric, an underscore, or a hyphen with an underscore.
   *
   * @param name the raw player display name
   * @return a sanitised string suitable for use as a file-name prefix
   */
  static String safeName(String name) {
    return name.replaceAll("[^a-zA-Z0-9_\\-]", "_");
  }

  private static File ensureFolder() throws IOException {
    File folder = new File(SAVE_FOLDER);
    if (!folder.exists() && !folder.mkdirs()) {
      throw new IOException("Could not create folder: " + folder.getAbsolutePath());
    }
    return folder;
  }

  /**
   * Loads stock price history from a user-supplied external CSV into the given exchange.
   *
   * <p>The CSV must follow the format produced by {@link ArchiveSerializer#saveStocksCsv}:
   * a header row of {@code symbol,name,week0,week1,...} followed by one data row per stock.
   * Symbols not present in the exchange are silently skipped; only known stocks are updated.
   * </p>
   *
   * @param file     the external CSV file to read
   * @param exchange the live {@link Exchange} instance whose stocks will be updated
   * @throws IllegalArgumentException if {@code file} does not exist
   * @throws IOException              if the file cannot be read
   */
  public static void loadExternalStocksCsv(File file, Exchange exchange) throws IOException {
    if (!file.exists()) {
      throw new IllegalArgumentException("File not found: " + file.getAbsolutePath());
    }
    ArchiveParser.loadStocksCsv(file, exchange);
  }

  /**
   * Permanently removes all files belonging to the given player from the
   * {@code savedplayers/} folder: the main {@code <name>_player.json} file and the
   * companion {@code <name>_transactions.json}, {@code <name>_stocks.csv} and
   * {@code <name>_history.json} files.
   *
   * <p>Behavior:</p>
   * <ul>
   *   <li>The method attempts to delete the main player file first. The boolean
   *       return value reflects whether that main file was present and successfully
   *       deleted.</li>
   *   <li>Companion files are attempted unconditionally. Failures deleting them are
   *       logged at {@link java.util.logging.Level#WARNING} but do not change the
   *       returned value.</li>
   *   <li>If the save folder does not exist the method returns {@code false}.
   *   </li>
   * </ul>
   *
   * <p>Notes:</p>
   * <ul>
   *   <li>IOExceptions raised when deleting individual companion files are caught and
   *       logged; callers should not expect exceptions for missing or locked companion
   *       files.</li>
   *   <li>This method is not thread-safe. Concurrent access to the same player's files
   *       may cause races or inconsistent results.</li>
   * </ul>
   *
   * @param playerName the display name of the player whose save should be erased
   * @return {@code true} if the main {@code _player.json} file was present and deleted;
   *         {@code false} if the main file did not exist or could not be removed
   */
  public static boolean deletePlayerSave(String playerName) {
    File folder = new File(SAVE_FOLDER);
    if (!folder.exists()) {
      return false;
    }

    String base = safeName(playerName);
    boolean success = false;

    File playerFile = new File(folder, base + PLAYER_SUFFIX);
    if (playerFile.exists()) {
      try {
        success = Files.deleteIfExists(playerFile.toPath());
      } catch (IOException _) {
        success = false;
      }
    }

    // Attempt to remove companion files. Log failures to stderr.
    Path tx = new File(folder, base + TRANSACTIONS_SUFFIX).toPath();
    try {
      boolean deleted = Files.deleteIfExists(tx);
      if (!deleted) {
        // not present; nothing to do
      }
    } catch (IOException e) {
      LOGGER.log(Level.WARNING, e, () -> "Failed to delete transactions file: " + tx);
    }

    Path stocks = new File(folder, base + STOCKS_SUFFIX).toPath();
    try {
      boolean deleted = Files.deleteIfExists(stocks);
      if (!deleted) {
        // not present; nothing to do
      }
    } catch (IOException e) {
      LOGGER.log(Level.WARNING, e, () -> "Failed to delete stocks file: " + stocks);
    }

    Path hist = new File(folder, base + HISTORY_SUFFIX).toPath();
    try {
      boolean deleted = Files.deleteIfExists(hist);
      if (!deleted) {
        // not present; nothing to do
      }
    } catch (IOException e) {
      LOGGER.log(Level.WARNING, e, () -> "Failed to delete history file: " + hist);
    }

    return success;
  }
}
