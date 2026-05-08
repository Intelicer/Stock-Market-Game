package edu.ntnu.iir.bidata.ui;

import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import edu.ntnu.iir.bidata.controller.AuthController;

/**
 * Login scene for the Millions application.
 * Handles user authentication UI and login logic.
 */
public class LoginScene {

  private final AuthController authController;
  private final Runnable onLoginSuccess;
  private final Runnable onCreateAccount;

  /**
   * Creates a new LoginScene.
   *
   * @param authController the authentication controller
   * @param onLoginSuccess callback to execute when login is successful
   * @param onCreateAccount callback to execute when user wants to create an account
   */
  public LoginScene(AuthController authController, Runnable onLoginSuccess, Runnable onCreateAccount) {
    this.authController = authController;
    this.onLoginSuccess = onLoginSuccess;
    this.onCreateAccount = onCreateAccount;
  }

  /**
   * Creates and returns the login scene.
   *
   * @return the configured login Scene
   */
  public Scene createScene() {
    // Create background
    StackPane backgroundPane = UIComponents.createBackground();

    // Login container
    VBox loginBox = new VBox(20);
    loginBox.setAlignment(Pos.CENTER);
    loginBox.setPadding(new Insets(40));
    loginBox.setMaxWidth(400);
    loginBox.setMaxHeight(500);
    loginBox.setStyle(AppTheme.getPanelStyle());

    // Logo and title
    StackPane logo = UIComponents.createLogo();

    Label titleLabel = new Label("Millions");
    titleLabel.setFont(Font.font("System", FontWeight.BOLD, 32));
    titleLabel.setTextFill(AppTheme.TEXT);

    Label subtitleLabel = new Label("Stock Trading Game");
    subtitleLabel.setFont(Font.font("System", 14));
    subtitleLabel.setTextFill(AppTheme.MUTED);

    // Username field
    VBox usernameBox = new VBox(6);
    Label usernameLabel = new Label("Username");
    usernameLabel.setFont(Font.font("System", 12));
    usernameLabel.setTextFill(AppTheme.MUTED);

    TextField usernameField = new TextField();
    usernameField.setPromptText("Enter your username");
    usernameField.setPrefHeight(40);
    usernameField.setStyle("-fx-background-color: rgba(255,255,255,0.06); -fx-background-radius: 10; " +
        "-fx-border-color: rgba(255,255,255,0.15); -fx-border-radius: 10; " +
        "-fx-text-fill: #F0F4FF; -fx-prompt-text-fill: rgba(200,212,240,0.5);");
    usernameBox.getChildren().addAll(usernameLabel, usernameField);

    // Password field
    VBox passwordBox = new VBox(6);
    Label passwordLabel = new Label("Password");
    passwordLabel.setFont(Font.font("System", 12));
    passwordLabel.setTextFill(AppTheme.MUTED);

    PasswordField passwordField = new PasswordField();
    passwordField.setPromptText("Enter your password");
    passwordField.setPrefHeight(40);
    passwordField.setStyle("-fx-background-color: rgba(255,255,255,0.06); -fx-background-radius: 10; " +
        "-fx-border-color: rgba(255,255,255,0.15); -fx-border-radius: 10; " +
        "-fx-text-fill: #F0F4FF; -fx-prompt-text-fill: rgba(200,212,240,0.5);");
    passwordBox.getChildren().addAll(passwordLabel, passwordField);

    // Error label
    Label errorLabel = new Label();
    errorLabel.setFont(Font.font("System", 12));
    errorLabel.setTextFill(AppTheme.BAD);
    errorLabel.setVisible(false);

    // Login button
    Button loginBtn = new Button("Login");
    loginBtn.setPrefWidth(200);
    loginBtn.setPrefHeight(42);
    loginBtn.setFont(Font.font("System", FontWeight.BOLD, 14));
    loginBtn.setTextFill(AppTheme.CYAN);
    loginBtn.setStyle("-fx-background-color: transparent; -fx-background-radius: 14; " +
        "-fx-border-color: rgba(0,229,255,0.60); -fx-border-radius: 14; -fx-border-width: 1.5; -fx-cursor: hand;");
    loginBtn.setOnMouseEntered(e -> loginBtn.setStyle("-fx-background-color: rgba(0,229,255,0.1); -fx-background-radius: 14; " +
        "-fx-border-color: #00E5FF; -fx-border-radius: 14; -fx-border-width: 1.5; -fx-cursor: hand;"));
    loginBtn.setOnMouseExited(e -> loginBtn.setStyle("-fx-background-color: transparent; -fx-background-radius: 14; " +
        "-fx-border-color: rgba(0,229,255,0.60); -fx-border-radius: 14; -fx-border-width: 1.5; -fx-cursor: hand;"));

    // Login action
    Runnable loginAction = () -> {
      String username = usernameField.getText().trim();
      String password = passwordField.getText();

      if (username.isEmpty() || password.isEmpty()) {
        errorLabel.setText("Please enter both username and password");
        errorLabel.setVisible(true);
        return;
      }

      // Use AuthController for login validation
      if (authController.login(username, password)) {
        onLoginSuccess.run();
      } else {
        errorLabel.setText("Invalid username or password");
        errorLabel.setVisible(true);
        // Shake animation for error feedback
        TranslateTransition shake = new TranslateTransition(Duration.millis(50), loginBox);
        shake.setFromX(0);
        shake.setByX(10);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);
        shake.play();
      }
    };

    loginBtn.setOnAction(e -> loginAction.run());
    passwordField.setOnAction(e -> loginAction.run());
    usernameField.setOnAction(e -> passwordField.requestFocus());

    // Demo hint
    Label hintLabel = new Label("Demo accounts: ada/password123, demo/demo");
    hintLabel.setFont(Font.font("System", 11));
    hintLabel.setTextFill(AppTheme.MUTED2);

    // Create account link
    Button createAccountBtn = new Button("✨ Create New Account");
    createAccountBtn.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
    createAccountBtn.setTextFill(AppTheme.MUTED2);
    createAccountBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
    createAccountBtn.setOnMouseEntered(e -> createAccountBtn.setTextFill(AppTheme.CYAN));
    createAccountBtn.setOnMouseExited(e -> createAccountBtn.setTextFill(AppTheme.MUTED2));
    createAccountBtn.setOnAction(e -> onCreateAccount.run());

    loginBox.getChildren().addAll(
        logo,
        titleLabel,
        subtitleLabel,
        new Region() {{ setPrefHeight(10); }},
        usernameBox,
        passwordBox,
        errorLabel,
        loginBtn,
        hintLabel,
        createAccountBtn
    );

    StackPane loginPane = new StackPane(backgroundPane, loginBox);
    loginPane.setAlignment(Pos.CENTER);

    Scene loginScene = new Scene(loginPane, 1400, 900);
    loginScene.setFill(Color.TRANSPARENT);
    loginScene.getStylesheets().add("data:text/css," + AppTheme.getGlobalStyles());

    return loginScene;
  }
}
