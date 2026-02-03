package edu.ntnu.iir.bidata.ui;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import edu.ntnu.iir.bidata.controller.AuthController;

/**
 * Create account scene for the Millions application.
 * Handles user registration UI and account creation logic.
 */
public class CreateAccountScene {

  private final AuthController authController;
  private final Runnable onAccountCreated;
  private final Runnable onBackToLogin;

  /**
   * Creates a new CreateAccountScene.
   *
   * @param authController the authentication controller
   * @param onAccountCreated callback to execute when account is successfully created
   * @param onBackToLogin callback to execute when user wants to go back to login
   */
  public CreateAccountScene(AuthController authController, Runnable onAccountCreated, Runnable onBackToLogin) {
    this.authController = authController;
    this.onAccountCreated = onAccountCreated;
    this.onBackToLogin = onBackToLogin;
  }

  /**
   * Creates and returns the create account scene.
   *
   * @return the configured create account Scene
   */
  public Scene createScene() {
    // Create background
    StackPane backgroundPane = UIComponents.createBackground();

    // Create account container
    VBox createAccountBox = new VBox(18);
    createAccountBox.setAlignment(Pos.CENTER);
    createAccountBox.setPadding(new Insets(40));
    createAccountBox.setMaxWidth(420);
    createAccountBox.setMaxHeight(620);
    createAccountBox.setStyle(AppTheme.getPanelStyle());

    // Logo and title
    StackPane logo = UIComponents.createLogo();

    Label titleLabel = new Label("Create Account");
    titleLabel.setFont(Font.font("System", FontWeight.BOLD, 28));
    titleLabel.setTextFill(AppTheme.TEXT);

    Label subtitleLabel = new Label("Join the stock trading game");
    subtitleLabel.setFont(Font.font("System", 14));
    subtitleLabel.setTextFill(AppTheme.MUTED);

    // Display name field
    VBox displayNameBox = new VBox(6);
    Label displayNameLabel = new Label("Display Name");
    displayNameLabel.setFont(Font.font("System", 12));
    displayNameLabel.setTextFill(AppTheme.MUTED);

    TextField displayNameField = new TextField();
    displayNameField.setPromptText("Your full name");
    displayNameField.setPrefHeight(40);
    displayNameField.setStyle(getInputFieldStyle());
    displayNameBox.getChildren().addAll(displayNameLabel, displayNameField);

    // Username field
    VBox usernameBox = new VBox(6);
    Label usernameLabel = new Label("Username");
    usernameLabel.setFont(Font.font("System", 12));
    usernameLabel.setTextFill(AppTheme.MUTED);

    TextField usernameField = new TextField();
    usernameField.setPromptText("Choose a username");
    usernameField.setPrefHeight(40);
    usernameField.setStyle(getInputFieldStyle());
    usernameBox.getChildren().addAll(usernameLabel, usernameField);

    // Password field
    VBox passwordBox = new VBox(6);
    Label passwordLabel = new Label("Password");
    passwordLabel.setFont(Font.font("System", 12));
    passwordLabel.setTextFill(AppTheme.MUTED);

    PasswordField passwordField = new PasswordField();
    passwordField.setPromptText("Choose a strong password");
    passwordField.setPrefHeight(40);
    passwordField.setStyle(getInputFieldStyle());
    passwordBox.getChildren().addAll(passwordLabel, passwordField);

    // Confirm password field
    VBox confirmPasswordBox = new VBox(6);
    Label confirmPasswordLabel = new Label("Confirm Password");
    confirmPasswordLabel.setFont(Font.font("System", 12));
    confirmPasswordLabel.setTextFill(AppTheme.MUTED);

    PasswordField confirmPasswordField = new PasswordField();
    confirmPasswordField.setPromptText("Re-enter your password");
    confirmPasswordField.setPrefHeight(40);
    confirmPasswordField.setStyle(getInputFieldStyle());
    confirmPasswordBox.getChildren().addAll(confirmPasswordLabel, confirmPasswordField);

    // Starting money field
    VBox startingMoneyBox = new VBox(6);
    Label startingMoneyLabel = new Label("Starting Money (kr)");
    startingMoneyLabel.setFont(Font.font("System", 12));
    startingMoneyLabel.setTextFill(AppTheme.MUTED);

    TextField startingMoneyField = new TextField("100000");
    startingMoneyField.setPromptText("Starting capital (e.g., 100000)");
    startingMoneyField.setPrefHeight(40);
    startingMoneyField.setStyle(getInputFieldStyle());
    startingMoneyBox.getChildren().addAll(startingMoneyLabel, startingMoneyField);

    // Error/Success label
    Label messageLabel = new Label();
    messageLabel.setFont(Font.font("System", 12));
    messageLabel.setWrapText(true);
    messageLabel.setMaxWidth(380);
    messageLabel.setTextFill(AppTheme.BAD);
    messageLabel.setVisible(false);

    // Create account button
    Button createAccountBtn = new Button("✨ Create Account");
    createAccountBtn.setPrefWidth(220);
    createAccountBtn.setPrefHeight(42);
    createAccountBtn.setFont(Font.font("System", FontWeight.BOLD, 14));
    createAccountBtn.setTextFill(AppTheme.CYAN);
    createAccountBtn.setStyle("-fx-background-color: transparent; -fx-background-radius: 14; " +
        "-fx-border-color: rgba(0,229,255,0.60); -fx-border-radius: 14; -fx-border-width: 1.5; -fx-cursor: hand;");
    createAccountBtn.setOnMouseEntered(e -> createAccountBtn.setStyle("-fx-background-color: rgba(0,229,255,0.1); -fx-background-radius: 14; " +
        "-fx-border-color: #00E5FF; -fx-border-radius: 14; -fx-border-width: 1.5; -fx-cursor: hand;"));
    createAccountBtn.setOnMouseExited(e -> createAccountBtn.setStyle("-fx-background-color: transparent; -fx-background-radius: 14; " +
        "-fx-border-color: rgba(0,229,255,0.60); -fx-border-radius: 14; -fx-border-width: 1.5; -fx-cursor: hand;"));

    // Create account action
    Runnable createAction = () -> {
      String displayName = displayNameField.getText().trim();
      String username = usernameField.getText().trim();
      String password = passwordField.getText();
      String confirmPassword = confirmPasswordField.getText();
      String startingMoneyText = startingMoneyField.getText().trim();

      // Validation
      if (displayName.isEmpty()) {
        showError(messageLabel, createAccountBox, "Please enter your display name");
        return;
      }

      if (username.isEmpty()) {
        showError(messageLabel, createAccountBox, "Please enter a username");
        return;
      }

      if (username.length() < 3) {
        showError(messageLabel, createAccountBox, "Username must be at least 3 characters long");
        return;
      }

      if (password.isEmpty()) {
        showError(messageLabel, createAccountBox, "Please enter a password");
        return;
      }

      if (password.length() < 6) {
        showError(messageLabel, createAccountBox, "Password must be at least 6 characters long");
        return;
      }

      if (!password.equals(confirmPassword)) {
        showError(messageLabel, createAccountBox, "Passwords do not match");
        return;
      }

      double startingMoney;
      try {
        startingMoney = Double.parseDouble(startingMoneyText);
        if (startingMoney <= 0) {
          showError(messageLabel, createAccountBox, "Starting money must be greater than 0");
          return;
        }
        if (startingMoney > 10_000_000) {
          showError(messageLabel, createAccountBox, "Starting money cannot exceed 10 million");
          return;
        }
      } catch (NumberFormatException e) {
        showError(messageLabel, createAccountBox, "Please enter a valid number for starting money");
        return;
      }

      // Try to register
      if (authController.register(username, password, displayName, startingMoney)) {
        showSuccess(messageLabel, "Account created successfully! Logging you in...");
        // Delay to show success message
        Timeline timeline = new Timeline(
            new KeyFrame(Duration.millis(1500), e -> onAccountCreated.run())
        );
        timeline.play();
      } else {
        showError(messageLabel, createAccountBox, "Username already exists. Please choose another.");
      }
    };

    createAccountBtn.setOnAction(e -> createAction.run());
    confirmPasswordField.setOnAction(e -> createAction.run());

    // Back to login link
    Button backToLoginBtn = new Button("← Back to Login");
    backToLoginBtn.setFont(Font.font("System", 12));
    backToLoginBtn.setTextFill(AppTheme.MUTED2);
    backToLoginBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
    backToLoginBtn.setOnMouseEntered(e -> backToLoginBtn.setTextFill(AppTheme.CYAN));
    backToLoginBtn.setOnMouseExited(e -> backToLoginBtn.setTextFill(AppTheme.MUTED2));
    backToLoginBtn.setOnAction(e -> onBackToLogin.run());

    createAccountBox.getChildren().addAll(
        logo,
        titleLabel,
        subtitleLabel,
        displayNameBox,
        usernameBox,
        passwordBox,
        confirmPasswordBox,
        startingMoneyBox,
        messageLabel,
        createAccountBtn,
        backToLoginBtn
    );

    StackPane createAccountPane = new StackPane(backgroundPane, createAccountBox);
    createAccountPane.setAlignment(Pos.CENTER);

    Scene scene = new Scene(createAccountPane, 1400, 900);
    scene.setFill(Color.TRANSPARENT);
    scene.getStylesheets().add("data:text/css," + AppTheme.getGlobalStyles());

    return scene;
  }

  private String getInputFieldStyle() {
    return "-fx-background-color: rgba(255,255,255,0.06); -fx-background-radius: 10; " +
        "-fx-border-color: rgba(255,255,255,0.15); -fx-border-radius: 10; " +
        "-fx-text-fill: #F0F4FF; -fx-prompt-text-fill: rgba(200,212,240,0.5);";
  }

  private void showError(Label messageLabel, VBox container, String message) {
    messageLabel.setText(message);
    messageLabel.setTextFill(AppTheme.BAD);
    messageLabel.setVisible(true);

    // Shake animation for error feedback
    TranslateTransition shake = new TranslateTransition(Duration.millis(50), container);
    shake.setFromX(0);
    shake.setByX(10);
    shake.setCycleCount(6);
    shake.setAutoReverse(true);
    shake.play();
  }

  private void showSuccess(Label messageLabel, String message) {
    messageLabel.setText(message);
    messageLabel.setTextFill(AppTheme.GOOD);
    messageLabel.setVisible(true);
  }
}
