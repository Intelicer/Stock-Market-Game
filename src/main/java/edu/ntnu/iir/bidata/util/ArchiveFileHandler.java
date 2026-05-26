package edu.ntnu.iir.bidata.util;

import edu.ntnu.iir.bidata.controller.GameState;
import edu.ntnu.iir.bidata.model.Exchange;
import edu.ntnu.iir.bidata.model.Player;
import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.model.transaction.Transaction;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads player state and transaction history as separate JSON files
 * inside the {@code savedplayers/} folder.
 *
 * <p>This utility class provides a simple file-based persistence layer for the game,
 * enabling players to save their progress and load previous games. Data is stored
 * in human-readable JSON format for debugging and portability.
 * </p>
 *
 * <p>Files written per player:</p>
 * <ul>
 *   <li>{@code <Name>_player.json} — name, cash, week, portfolio</li>
 *   <li>{@code <Name>_transactions.json} — full transaction history</li>
 *   <li>{@code <Name>_stocks.json} — historical stock prices for price change indicators</li>
 *   <li>{@code <Name>_history.json} — net worth snapshots for the portfolio graph</li>
 * </ul>
 *
 * <p>Serialization is handled by {@link ArchiveSerializer}; parsing by {@link ArchiveParser}.</p>
 *
 * <p>Thread Safety: Not thread-safe. Multiple threads accessing the same player files
 * simultaneously may cause data corruption.</p>
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class ArchiveFileHandler {

  private ArchiveFileHandler() {}

  static final String SAVE_FOLDER = "savedplayers";
  static final String PLAYER_SUFFIX = "_player.json";

  /**
   * Saves the player state and transaction history to the {@code savedplayers/} folder.
   *
   * @param state the current game state to save
   * @return the written player save file
   * @throws IOException if file writing fails
   */
  public static File saveToDefaultFolder(GameState state) throws IOException {
    File folder = ensureFolder();
    String base = safeName(state.getPlayerName());
    File playerFile = new File(folder, base + PLAYER_SUFFIX);
    ArchiveSerializer.savePlayerJson(state, playerFile);
    ArchiveSerializer.saveTransactionsJson(state, new File(folder, base + "_transactions.json"));
    ArchiveSerializer.saveStocksJson(state, new File(folder, base + "_stocks.json"));
    ArchiveSerializer.saveNetWorthHistoryJson(state, new File(folder, base + "_history.json"));
    return playerFile;
  }

  /**
   * Checks if a save file exists for the given player display name.
   *
   * @param playerName the player's display name
   * @return true if a save file exists for this player, false otherwise
   */
  public static boolean hasSave(String playerName) {
    return new File(SAVE_FOLDER, safeName(playerName) + PLAYER_SUFFIX).exists();
  }

  /**
   * Scans the {@code savedplayers/} folder and returns the display names of all saved players.
   *
   * @return list of player display names (or empty list if folder does not exist)
   * @throws IOException if a player file cannot be read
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
   * Loads a previously saved player from disk.
   *
   * @param playerName the player's display name
   * @param exchange   the live Exchange instance to update with loaded data
   * @return the fully restored Player with all saved data and transaction history
   * @throws IOException if file reading or parsing fails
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

    File txFile = new File(folder, base + "_transactions.json");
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

    File stocksFile = new File(folder, base + "_stocks.json");
    if (stocksFile.exists()) {
      ArchiveParser.loadStocksJson(stocksFile, exchange);
    }

    exchange.setWeek(ps.week);

    return player;
  }

  /**
   * Loads the saved net worth history for the given player.
   *
   * @param playerName the player's display name
   * @return list of {@code [timestamp, netWorth]} pairs, or empty list if no save exists
   * @throws IOException if the history file cannot be read
   */
  public static List<double[]> loadNetWorthHistory(String playerName) throws IOException {
    File file = new File(SAVE_FOLDER, safeName(playerName) + "_history.json");
    if (!file.exists()) {
      return new ArrayList<>();
    }
    return ArchiveParser.parseNetWorthHistory(file);
  }

  /**
   * Sanitizes a player name for use as a file name by replacing all non-alphanumeric,
   * non-underscore, and non-hyphen characters with underscores.
   *
   * @param name the original player name
   * @return a safe file name string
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
   * Permanently deletes all save files associated with a player.
   *
   * @param playerName the player's display name
   * @return true if the main player file was successfully deleted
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
      success = playerFile.delete();
    }

    new File(folder, base + "_transactions.json").delete();
    new File(folder, base + "_stocks.json").delete();
    new File(folder, base + "_history.json").delete();

    return success;
  }
}
