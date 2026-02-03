package edu.ntnu.iir.bidata.ui;


import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.Map;

import edu.ntnu.iir.bidata.controller.AuthController;
import edu.ntnu.iir.bidata.controller.GameController;
import edu.ntnu.iir.bidata.controller.NavigationController;
import edu.ntnu.iir.bidata.controller.TradeController;

/**
 * Main game scene for the Millions application.
 * Handles the main game UI with sidebar, dashboard, market, portfolio, and transactions views.
 */
public class MainScene {

  // Game state and controllers
  private final GameState state;
  private final AuthController authController;
  private final GameController gameController;
  private final TradeController tradeController;
  private final NavigationController navigationController;
  private final Stage primaryStage;
  private final Runnable onLogout;

  // UI Elements
  private BorderPane root;
  private VBox sidebar;
  private Label viewTitle;
  private Label viewSubtitle;
  private VBox leftCard;
  private VBox rightCard;
  private TextField searchField;
  private StackPane toastContainer;
  private Label toastLabel;
  private StackPane dialogOverlay;

  // Sidebar labels
  private Label weekChip;
  private Label listedChip;
  private Label holdingsChip;
  private Label txChip;
  private Label cashLabel;
  private Label netLabel;

  // Navigation buttons
  private Map<String, Button> navButtons = new HashMap<>();

  // Helpers
  private ViewRenderer viewRenderer;
  private TradeDialog tradeDialog;

  /**
   * Creates a new MainScene.
   *
   * @param state the game state
   * @param authController the authentication controller
   * @param navigationController the navigation controller
   * @param primaryStage the primary stage
   * @param onLogout callback to execute on logout
   */
  public MainScene(GameState state, AuthController authController,
                   NavigationController navigationController, Stage primaryStage,
                   Runnable onLogout) {
    this.state = state;
    this.authController = authController;
    this.navigationController = navigationController;
    this.primaryStage = primaryStage;
    this.onLogout = onLogout;

    // Initialize game-related controllers
    this.gameController = new GameController(state);
    this.tradeController = new TradeController(state);
  }

  /**
   * Creates and returns the main game scene.
   *
   * @return the configured main Scene
   */
  public Scene createScene() {
    root = new BorderPane();
    root.setStyle("-fx-background-color: transparent;");

    // Create background with gradient orbs
    StackPane backgroundPane = UIComponents.createBackground();

    // Main app layout
    HBox appLayout = new HBox(14);
    appLayout.setPadding(new Insets(18));

    sidebar = createSidebar();
    VBox mainArea = createMainArea();

    HBox.setHgrow(mainArea, Priority.ALWAYS);
    appLayout.getChildren().addAll(sidebar, mainArea);

    // Toast container
    toastContainer = new StackPane();
    toastContainer.setPickOnBounds(false);
    toastContainer.setAlignment(Pos.BOTTOM_CENTER);
    toastContainer.setPadding(new Insets(0, 0, 18, 0));
    toastLabel = UIComponents.createToastLabel();
    toastLabel.setVisible(false);
    toastContainer.getChildren().add(toastLabel);

    // Dialog overlay (for in-app modals)
    dialogOverlay = new StackPane();
    dialogOverlay.setPickOnBounds(false);

    StackPane mainStack = new StackPane(backgroundPane, appLayout, dialogOverlay, toastContainer);

    Scene scene = new Scene(mainStack, 1400, 900);
    scene.setFill(Color.TRANSPARENT);

    // Add custom styles
    scene.getStylesheets().add("data:text/css," + AppTheme.getGlobalStyles());

    // Initialize helpers
    viewRenderer = new ViewRenderer(state, leftCard, rightCard,
        this::render, this::openTradeDialog, this::setView);
    tradeDialog = new TradeDialog(state, this::showToast, this::render, dialogOverlay);

    render();

    return scene;
  }

  private VBox createSidebar() {
    VBox sidebar = new VBox(16);
    sidebar.setPrefWidth(280);
    sidebar.setPadding(new Insets(18));
    sidebar.setStyle(AppTheme.getPanelStyle());

    // Brand
    HBox brand = new HBox(12);
    brand.setAlignment(Pos.CENTER_LEFT);
    brand.setPadding(new Insets(10, 10, 14, 10));

    StackPane logo = UIComponents.createLogo();
    VBox brandText = new VBox(2);
    Label brandTitle = new Label("Millions");
    brandTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
    brandTitle.setTextFill(AppTheme.TEXT);
    Label brandSub = new Label("Stock game • UI mock");
    brandSub.setFont(Font.font("System", 12));
    brandSub.setTextFill(AppTheme.MUTED2);
    brandText.getChildren().addAll(brandTitle, brandSub);
    brand.getChildren().addAll(logo, brandText);

    // Navigation
    VBox nav = new VBox(8);

    weekChip = UIComponents.createChip("W1");
    listedChip = UIComponents.createChip("-");
    holdingsChip = UIComponents.createChip("0");
    txChip = UIComponents.createChip("0");

    Button dashBtn = UIComponents.createNavButton("📈", "Dashboard", weekChip);
    Button marketBtn = UIComponents.createNavButton("🏛️", "Market", listedChip);
    Button portfolioBtn = UIComponents.createNavButton("💼", "Portfolio", holdingsChip);
    Button txBtn = UIComponents.createNavButton("🧾", "Transactions", txChip);

    navButtons.put("dashboard", dashBtn);
    navButtons.put("market", marketBtn);
    navButtons.put("portfolio", portfolioBtn);
    navButtons.put("transactions", txBtn);

    dashBtn.setOnAction(e -> setView("dashboard"));
    marketBtn.setOnAction(e -> setView("market"));
    portfolioBtn.setOnAction(e -> setView("portfolio"));
    txBtn.setOnAction(e -> setView("transactions"));

    nav.getChildren().addAll(dashBtn, marketBtn, portfolioBtn, txBtn);

    // Meta info
    VBox meta = createMetaPanel();



    Region spacer = new Region();
    VBox.setVgrow(spacer, Priority.ALWAYS);

    // Bottom action buttons (fullscreen & logout)
    HBox bottomActions = new HBox(8);
    bottomActions.setAlignment(Pos.CENTER_LEFT);
    bottomActions.setPadding(new Insets(10, 0, 0, 0));

    Button fullscreenBtn = new Button("⛶");
    fullscreenBtn.setFont(Font.font("System", 16));
    fullscreenBtn.setTextFill(AppTheme.CYAN);
    fullscreenBtn.setPrefSize(38, 38);
    fullscreenBtn.setStyle("-fx-background-color: transparent; -fx-background-radius: 10; " +
        "-fx-border-color: rgba(0,229,255,0.40); -fx-border-radius: 10; -fx-cursor: hand;");
    fullscreenBtn.setOnMouseEntered(e -> fullscreenBtn.setStyle("-fx-background-color: rgba(0,229,255,0.1); -fx-background-radius: 10; " +
        "-fx-border-color: #00E5FF; -fx-border-radius: 10; -fx-cursor: hand;"));
    fullscreenBtn.setOnMouseExited(e -> fullscreenBtn.setStyle("-fx-background-color: transparent; -fx-background-radius: 10; " +
        "-fx-border-color: rgba(0,229,255,0.40); -fx-border-radius: 10; -fx-cursor: hand;"));
    fullscreenBtn.setOnAction(e -> toggleFullscreen());

    Button logoutBtn = new Button("🚪 Logout");
    logoutBtn.setFont(Font.font("System", 12));
    logoutBtn.setTextFill(AppTheme.ORANGE);
    logoutBtn.setPadding(new Insets(8, 14, 8, 14));
    logoutBtn.setStyle("-fx-background-color: transparent; -fx-background-radius: 10; " +
        "-fx-border-color: rgba(255,159,67,0.40); -fx-border-radius: 10; -fx-cursor: hand;");
    logoutBtn.setOnMouseEntered(e -> logoutBtn.setStyle("-fx-background-color: rgba(255,159,67,0.1); -fx-background-radius: 10; " +
        "-fx-border-color: #FF9F43; -fx-border-radius: 10; -fx-cursor: hand;"));
    logoutBtn.setOnMouseExited(e -> logoutBtn.setStyle("-fx-background-color: transparent; -fx-background-radius: 10; " +
        "-fx-border-color: rgba(255,159,67,0.40); -fx-border-radius: 10; -fx-cursor: hand;"));
    logoutBtn.setOnAction(e -> logout());

    bottomActions.getChildren().addAll(fullscreenBtn, logoutBtn);

    sidebar.getChildren().addAll(brand, nav, spacer, meta, bottomActions);

    return sidebar;
  }

  private VBox createMetaPanel() {
    VBox meta = new VBox(8);
    meta.setPadding(new Insets(16));
    meta.setStyle(AppTheme.getMetaPanelStyle());

    cashLabel = new Label("-");
    netLabel = new Label("-");

    meta.getChildren().addAll(
        UIComponents.createMetaRow("Player", state.getPlayerName()),
        UIComponents.createMetaRow("Cash", cashLabel),
        UIComponents.createMetaRow("Net worth", netLabel),
        UIComponents.createMetaRow("Exchange", state.getExchangeName()),
        UIComponents.createMetaRow("Mode", "demo")
    );

    return meta;
  }

  private VBox createMainArea() {
    VBox main = new VBox(14);
    main.setFillWidth(true);

    // Top bar
    HBox topbar = createTopbar();

    // Content grid
    HBox grid = new HBox(14);
    leftCard = new VBox();
    leftCard.setStyle(AppTheme.getPanelStyle());
    leftCard.setPadding(new Insets(18));
    HBox.setHgrow(leftCard, Priority.ALWAYS);

    rightCard = new VBox();
    rightCard.setStyle(AppTheme.getPanelStyle());
    rightCard.setPadding(new Insets(18));
    rightCard.setPrefWidth(700);
    rightCard.setMinWidth(650);

    grid.getChildren().addAll(leftCard, rightCard);
    VBox.setVgrow(grid, Priority.ALWAYS);

    main.getChildren().addAll(topbar, grid);

    return main;
  }

  private HBox createTopbar() {
    HBox topbar = new HBox(12);
    topbar.setAlignment(Pos.CENTER_LEFT);
    topbar.setPadding(new Insets(14, 16, 14, 16));
    topbar.setStyle(AppTheme.getPanelStyle());

    VBox title = new VBox(2);
    viewTitle = new Label("Dashboard");
    viewTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
    viewTitle.setTextFill(AppTheme.TEXT);
    viewSubtitle = new Label("Quick overview of your money, holdings, and market movers.");
    viewSubtitle.setFont(Font.font("System", 12));
    viewSubtitle.setTextFill(AppTheme.MUTED2);
    title.getChildren().addAll(viewTitle, viewSubtitle);

    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    // Search
    HBox searchBox = new HBox(10);
    searchBox.setAlignment(Pos.CENTER_LEFT);
    searchBox.setPadding(new Insets(10, 12, 10, 12));
    searchBox.setStyle(AppTheme.getSearchBoxStyle());
    searchBox.setPrefWidth(360);

    Label searchIcon = new Label("🔎");
    searchField = new TextField();
    searchField.setPromptText("Search symbol or company… (e.g. GO, AAPL, Fargo)");
    searchField.setStyle("-fx-background-color: transparent; -fx-text-fill: #EAF0FF; " +
        "-fx-prompt-text-fill: rgba(234,240,255,0.45);");
    searchField.setPrefWidth(300);
    searchField.textProperty().addListener((obs, oldVal, newVal) -> {
      state.setSearchQuery(newVal);
      if (state.getCurrentView().equals("market") || state.getCurrentView().equals("dashboard")) {
        render();
      }
    });

    searchBox.getChildren().addAll(searchIcon, searchField);

    // Buttons
    Button advanceBtn = UIComponents.createButton("⏩ Advance week", true, false);
    advanceBtn.setOnAction(e -> advanceWeek());

    Button liquidateBtn = UIComponents.createButton("🧨 Liquidate", false, true);
    liquidateBtn.setOnAction(e -> liquidateAll());

    topbar.getChildren().addAll(title, spacer, searchBox, advanceBtn, liquidateBtn);

    return topbar;
  }

  private void showToast(String message) {
    toastLabel.setText(message);
    toastLabel.setVisible(true);
    toastLabel.setOpacity(0);
    toastLabel.setTranslateY(10);

    Timeline timeline = new Timeline(
        new KeyFrame(Duration.ZERO,
            new KeyValue(toastLabel.opacityProperty(), 0),
            new KeyValue(toastLabel.translateYProperty(), 10)),
        new KeyFrame(Duration.millis(180),
            new KeyValue(toastLabel.opacityProperty(), 1),
            new KeyValue(toastLabel.translateYProperty(), 0)),
        new KeyFrame(Duration.millis(2200),
            new KeyValue(toastLabel.opacityProperty(), 1)),
        new KeyFrame(Duration.millis(2400),
            new KeyValue(toastLabel.opacityProperty(), 0))
    );
    timeline.setOnFinished(e -> toastLabel.setVisible(false));
    timeline.play();
  }

  private void setView(String view) {
    // Use NavigationController for view management
    navigationController.navigateTo(view);

    // Update nav button styles
    navButtons.forEach((key, btn) -> {
      if (navigationController.isViewActive(key)) {
        btn.setStyle(AppTheme.getNavButtonActiveStyle());
        btn.getStyleClass().add("active");
      } else {
        btn.setStyle(AppTheme.getNavButtonStyle());
        btn.getStyleClass().remove("active");
      }
    });

    render();
  }

  private void render() {
    // Update sidebar chips
    weekChip.setText("W" + state.getWeek());
    listedChip.setText(String.valueOf(state.getStocks().size()));
    holdingsChip.setText(String.valueOf(state.getPortfolio().size()));
    txChip.setText(String.valueOf(state.getTransactions().size()));

    cashLabel.setText(GameState.formatCurrency(state.getCash()));
    netLabel.setText(GameState.formatCurrency(state.calculateNetWorth()));

    // Update titles
    switch (state.getCurrentView()) {
      case "dashboard":
        viewTitle.setText("Dashboard");
        viewSubtitle.setText("Quick overview of your money, holdings, and market movers.");
        break;
      case "market":
        viewTitle.setText("Market");
        viewSubtitle.setText("Browse stocks, search, and open a trade ticket.");
        break;
      case "portfolio":
        viewTitle.setText("Portfolio");
        viewSubtitle.setText("Your shares, purchase price, and current value.");
        break;
      case "transactions":
        viewTitle.setText("Transactions");
        viewSubtitle.setText("Every buy/sell recorded with fees and totals.");
        break;
    }

    // Render view content
    viewRenderer.render();
  }

  private void openTradeDialog(String type, MockData.StockData stock) {
    tradeDialog.open(type, stock);
  }

  private void advanceWeek() {
    // Use GameController for advancing weeks
    int newWeek = gameController.advanceWeek();
    showToast("Advanced to week " + newWeek);
    render();
  }

  private void liquidateAll() {
    // Use GameController for liquidation
    if (gameController.liquidateAll()) {
      showToast("Liquidated all holdings.");
    } else {
      showToast("Nothing to liquidate.");
    }
    render();
  }

  private void toggleFullscreen() {
    primaryStage.setFullScreen(!primaryStage.isFullScreen());
  }

  private void logout() {
    // Use AuthController for logout
    authController.logout();
    showToast("Logged out successfully");
    onLogout.run();
  }
}
