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

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.logging.Logger;

/**
 * Main application class for the Millions stock trading game.
 *
 * <p>This is the entry point for the JavaFX desktop application. It manages the overall
 * application lifecycle, including initialization of controllers, loading/saving game state,
 * and switching between the login scene and main game scene.
 * </p>
 *
 * <p>Application Flow:
 * 1. start() → shows LoginScene
 * 2. User creates or loads player → showMainScene()
 * 3. Player plays game with full UI (dashboard, market, portfolio, transactions)
 * 4. Player logs out → showLoginScene() (returns to step 2)
 * </p>
 *
 * <p>Responsibilities:
 * - Initialize JavaFX stage and manage scene transitions
 * - Create and manage Exchange (market) and Player models
 * - Load initial stock data from S&P 500 CSV
 * - Coordinate with AuthController (authentication) and NavigationController (navigation)
 * - Persist game state via ArchiveFileHandler (save/load)
 * - Preserve window dimensions across scene transitions
 * </p>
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
   * Initializes and starts the JavaFX application.
   *
   * <p>Called by JavaFX runtime after stage initialization.
   * Sets up controllers and displays the login scene.
   * </p>
   *
   * @param primaryStage the primary stage provided by JavaFX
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
   * Displays the login scene where players can create a new character or load an existing one.
   *
   * <p>Preserves window width/height from previous scene if available.
   * LoginScene provides callbacks to showMainScene() when a player is authenticated.
   * </p>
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
   * Displays the main game scene with full UI after successful authentication.
   *
   * <p>This method orchestrates the transition from login to gameplay by:
   * 1. Retrieving player info from AuthController
   * 2. Creating/loading Exchange with S&P 500 stocks from CSV
   * 3. Loading or creating Player model (persists save files if available)
   * 4. Wrapping models in GameState for UI consumption
   * 5. Initializing controllers with current GameState
   * 6. Creating and displaying MainScene
   * 7. Preserving window dimensions from previous scene
   * </p>
   *
   * <p>Game State Lifecycle:
   * - Exchange initialized fresh each game (prices randomized on advanceWeek)
   * - Player data loaded from ArchiveFileHandler if save exists, otherwise created new
   * - GameState acts as facade binding Player, Exchange, and UI together
   * </p>
   */
  private void showMainScene() {
    double savedWidth  = primaryStage.isShowing() ? primaryStage.getWidth()  : -1;
    double savedHeight = primaryStage.isShowing() ? primaryStage.getHeight() : -1;

    String displayName = authController.isLoggedIn() ? authController.getDisplayName() : "Guest";
    BigDecimal startingMoney = authController.getStartingMoney();

    Exchange exchange = new Exchange("Millions", createInitialStocks());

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
        LOGGER.info("Auto-generated initial save file for new player: " + displayName);
      } catch (IOException e) {
        LOGGER.warning("Failed to auto-generate initial save file for " + displayName + ": " + e.getMessage());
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

  /**
   * Loads the initial list of stocks from the S&P 500 CSV resource file.
   *
   * <p>The CSV file is located at src/main/resources/data/sp500.csv and contains
   * stock symbol, company name, and other market data.
   * All stocks are created with the same initial price and are ready for trading.
   * </p>
   *
   * <p>If loading fails, prints error to stderr and terminates the application.
   * This is intentional because the game cannot function without market data.
   * </p>
   *
   * @return list of Stock objects loaded from sp500.csv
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
   * Entry point for the application.
   *
   * <p>Launches the JavaFX application, which triggers the start() method.
   * </p>
   *
   * @param args command-line arguments (unused)
   */
  public static void main(String[] args) {
    launch(args);
  }
}
