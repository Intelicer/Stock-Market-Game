package edu.ntnu.iir.bidata;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import edu.ntnu.iir.bidata.controller.AuthController;
import edu.ntnu.iir.bidata.controller.NavigationController;
import edu.ntnu.iir.bidata.model.Exchange;
import edu.ntnu.iir.bidata.model.Player;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.controller.GameState;
import edu.ntnu.iir.bidata.ui.LoginScene;
import edu.ntnu.iir.bidata.ui.MainScene;
import edu.ntnu.iir.bidata.util.ArchiveFileHandler;
import edu.ntnu.iir.bidata.util.StockFileHandler;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JavaFX {@link Application} entry point for the Millions stock trading game.
 *
 * <p>Owns the top-level application lifecycle: it initialises the shared controllers,
 * builds the {@link Exchange} and {@link Player} models at session start, wraps them in
 * a {@link GameState}, and drives the two scene transitions — login ↔ main game.
 * Window dimensions are preserved across transitions so the player does not lose
 * their resized layout when logging out and back in.
 * </p>
 *
 * <p>Session start-up sequence inside {@link #showMainScene}:</p>
 * <ol>
 *   <li>Load stock data from the user-supplied CSV or fall back to the built-in S&amp;P 500 list.</li>
 *   <li>Restore a saved player from disk if one exists; otherwise create a fresh {@link Player}.</li>
 *   <li>Wrap everything in a {@link GameState} and hand it to {@link MainScene}.</li>
 *   <li>Auto-save an initial save file for brand-new players so a slot always exists on disk.</li>
 * </ol>
 *
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class MillionsApp extends Application {

  private static final Logger LOGGER = Logger.getLogger(MillionsApp.class.getName());

  // (GameState is created per-session in showMainScene())

  // Controllers
  private AuthController authController;
  private NavigationController navigationController;

  // UI
  private Stage primaryStage;


  /**
   * JavaFX lifecycle entry point, called by the runtime after the stage is ready.
   * Instantiates the shared controllers, loads the application icon, and shows the login scene.
   *
   * @param primaryStage the primary {@link Stage} provided by the JavaFX runtime
   */
  @Override
  public void start(Stage primaryStage) {
    this.primaryStage = primaryStage;

    // Initialize controllers
    authController = new AuthController();
    navigationController = new NavigationController();

    // Set application icon
    try {
      Image icon = new Image(getClass().getResourceAsStream("/images/stock-market.png"));
      primaryStage.getIcons().add(icon);
    } catch (Exception e) {
      LOGGER.warning("Failed to load application icon: " + e.getMessage());
    }

    showLoginScene();
  }

  /**
   * Builds and displays the {@link LoginScene}, restoring the current window dimensions
   * if the stage was already showing. Passes a callback so the login cards can trigger
   * {@link #showMainScene} once a player is authenticated.
   */
  private void showLoginScene() {
    double savedWidth  = primaryStage.isShowing() ? primaryStage.getWidth()  : -1;
    double savedHeight = primaryStage.isShowing() ? primaryStage.getHeight() : -1;

    LoginScene loginScene = new LoginScene(authController, this::showMainScene);
    Scene scene = loginScene.createScene();

    primaryStage.setTitle("Millions");
    primaryStage.setScene(scene);
    if (savedWidth > 0) {
      primaryStage.setWidth(savedWidth);
      primaryStage.setHeight(savedHeight);
    }
    primaryStage.show();
  }

  /**
   * Builds the full game session and transitions to {@link MainScene}.
   *
   * <p>Stock data is read from {@code stocksCsvFile} when provided; on failure or when
   * {@code null}, the built-in S&amp;P 500 resource is used. If a save file exists for
   * the authenticated player it is restored via {@link ArchiveFileHandler#loadSave};
   * otherwise a fresh {@link Player} is created and an initial save file is written
   * automatically. The current window dimensions are preserved across the transition.
   * </p>
   *
   * @param stocksCsvFile an external stocks CSV file chosen on the login screen,
   *                      or {@code null} to use the built-in stock data
   */
  private void showMainScene(File stocksCsvFile) {
    double savedWidth  = primaryStage.isShowing() ? primaryStage.getWidth()  : -1;
    double savedHeight = primaryStage.isShowing() ? primaryStage.getHeight() : -1;

    String displayName = authController.isLoggedIn() ? authController.getDisplayName() : "Guest";
    BigDecimal startingMoney = authController.getStartingMoney();

    Exchange exchange = new Exchange("Millions", loadStocks(stocksCsvFile));

    Player player;
    List<double[]> savedHistory = List.of();
    if (ArchiveFileHandler.hasSave(displayName)) {
      try {
        player = ArchiveFileHandler.loadSave(displayName, exchange);
        savedHistory = ArchiveFileHandler.loadNetWorthHistory(displayName);
      } catch (IOException e) {
        LOGGER.warning("Failed to load save for " + displayName + ": " + e.getMessage());
        player = new Player(displayName, startingMoney);
      }
    } else {
      player = new Player(displayName, startingMoney);
    }

    GameState state = new GameState(player, exchange, savedHistory.isEmpty() ? null : savedHistory);

    if (!ArchiveFileHandler.hasSave(displayName)) {
      try {
        ArchiveFileHandler.saveToDefaultFolder(state);
        if (LOGGER.isLoggable(Level.INFO)) {
          LOGGER.log(Level.INFO, "Auto-generated initial save file for new player: {0}", displayName);
        }
      } catch (IOException e) {
        LOGGER.warning(String.format("Failed to auto-generate initial save file for %s: %s", displayName, e.getMessage()));
      }
    }

    MainScene mainScene = new MainScene(state, authController, navigationController,
        primaryStage, this::showLoginScene);
    Scene scene = mainScene.createScene();

    primaryStage.setTitle("Millions - Stock Trading Game (" + authController.getDisplayName() + ")");
    primaryStage.setScene(scene);
    if (savedWidth > 0) {
      primaryStage.setWidth(savedWidth);
      primaryStage.setHeight(savedHeight);
    }
    primaryStage.show();
  }

  private List<Stock> loadStocks(File stocksCsvFile) {
    if (stocksCsvFile != null) {
      try {
        return StockFileHandler.readStocks(stocksCsvFile.getAbsolutePath());
      } catch (Exception e) {
        LOGGER.warning("Failed to load external stocks CSV, falling back to built-in: " + e.getMessage());
      }
    }
    return createInitialStocks();
  }

  /**
   * Reads the built-in S&amp;P 500 stock list from {@code data/sp500.csv} on the classpath.
   * Terminates the application via {@link System#exit} if loading fails, because the
   * game cannot start without market data.
   *
   * @return the list of {@link Stock} objects parsed from the bundled CSV resource
   */
  private List<Stock> createInitialStocks() {
    try {
      return StockFileHandler.readStocksFromResource("data/sp500.csv");
    } catch (Exception e) {
      LOGGER.severe("Failed to load stocks from CSV: " + e.getMessage());
      e.printStackTrace();
      System.exit(1);
      return List.of(); // Never reached
    }
  }

  /**
   * Process entry point — delegates immediately to {@link Application#launch}.
   *
   * @param args command-line arguments (not used by the application)
   */
  public static void main(String[] args) {
    launch(args);
  }
}
