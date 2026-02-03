package edu.ntnu.iir.bidata;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import edu.ntnu.iir.bidata.controller.AuthController;
import edu.ntnu.iir.bidata.controller.NavigationController;
import edu.ntnu.iir.bidata.ui.CreateAccountScene;
import edu.ntnu.iir.bidata.ui.GameState;
import edu.ntnu.iir.bidata.ui.LoginScene;
import edu.ntnu.iir.bidata.ui.MainScene;

/**
 * Main application class for the Millions stock trading game.
 *
 * This file is organized into the following classes:
 * - MillionsApp.java (this file) - Main application entry point and UI layout
 * - AppTheme.java - Color scheme and style constants
 * - UIComponents.java - Reusable UI component factory methods
 * - ViewRenderer.java - View rendering for dashboard, market, portfolio, transactions
 * - TradeDialog.java - Buy/Sell dialog logic
 * - GameState.java - Game state management
 * - Player.java - Player model
 * - Stock.java - Stock model
 * - Share.java - Share/holding model
 * - Transaction.java - Transaction model
 */
public class MillionsApp extends Application {

  // Game state
  private GameState state;

  // Controllers
  private AuthController authController;
  private NavigationController navigationController;

  // UI
  private Stage primaryStage;


  @Override
  public void start(Stage primaryStage) {
    this.primaryStage = primaryStage;

    // Initialize controllers
    authController = new AuthController();
    navigationController = new NavigationController();

    showLoginScene();
  }

  private void showLoginScene() {
    LoginScene loginScene = new LoginScene(authController, this::showMainScene, this::showCreateAccountScene);
    Scene scene = loginScene.createScene();

    primaryStage.setTitle("Millions Login");
    primaryStage.setScene(scene);
    primaryStage.show();
  }

  private void showCreateAccountScene() {
    CreateAccountScene createAccountScene = new CreateAccountScene(
        authController, this::showMainScene, this::showLoginScene);
    Scene scene = createAccountScene.createScene();

    primaryStage.setTitle("Millions - Create Account");
    primaryStage.setScene(scene);
    primaryStage.show();
  }

  private void showMainScene() {
    state = new GameState();

    // Set player name from logged in user via AuthController
    if (authController.isLoggedIn()) {
      state.setPlayerName(authController.getDisplayName());
      state.setCash(authController.getStartingMoney());
    }

    navigationController.setGameState(state);

    MainScene mainScene = new MainScene(state, authController, navigationController,
        primaryStage, this::showLoginScene);
    Scene scene = mainScene.createScene();

    primaryStage.setTitle("Millions - Stock Trading Game (" + authController.getDisplayName() + ")");
    primaryStage.setScene(scene);
    primaryStage.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
