package edu.ntnu.iir.bidata.ui;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import edu.ntnu.iir.bidata.controller.AuthController;
import edu.ntnu.iir.bidata.controller.GameController;
import edu.ntnu.iir.bidata.controller.GameState;
import edu.ntnu.iir.bidata.controller.NavigationController;
import edu.ntnu.iir.bidata.controller.TradeController;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.util.ArchiveFileHandler;
import edu.ntnu.iir.bidata.util.FormatUtils;

/**
 * Main game scene for the Millions application.
 *
 * <p>This class orchestrates the primary game UI, including:
 * - Sidebar navigation with player info and action buttons
 * - Main content area with dynamic view rendering (dashboard, market, portfolio, transactions)
 * - Top bar with view titles, search functionality, and game action buttons
 * - Toast notifications, trade dialogs, and fullscreen toggle
 * </p>
 *
 * <p>Works with GameController for game logic, ViewRenderer for content rendering,
 * and TradeDialog for buy/sell interactions.
 * </p>
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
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
  private StackPane dialogOverlay;
  private VBox sidebar;
  private Label viewTitle;
  private Label viewSubtitle;
  private VBox leftCard;
  private VBox rightCard;
  private HBox searchBox;
  private Label toastLabel;

  // Sidebar labels
  private Label weekChip;
  private Label listedChip;
  private Label holdingsChip;
  private Label txChip;
  private Label cashLabel;
  private Label netLabel;

  // Navigation buttons
  private Map<String, Button> navButtons = new HashMap<>();

  // Navbar visibility state
  private boolean sidebarVisible = true;
  private Button toggleNavbarBtn;

  // Helpers
  private ViewRenderer viewRenderer;
  private TradeDialog tradeDialog;

  /**
   * Constructs a MainScene with all necessary dependencies.
   *
   * <p>Initializes the GameController and stores references to state, controllers, and stage.
   * Does not create the UI until createScene() is called.
   * </p>
   *
   * @param state the GameState containing all game data
   * @param authController the authentication controller for logout
   * @param navigationController the navigation controller for view management
   * @param primaryStage the primary JavaFX stage
   * @param onLogout callback to invoke when logout is completed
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
   * <p>Constructs the complete UI layout including:
   * - Animated background with gradient orbs
   * - Sidebar with navigation, player info, and controls
   * - Main area with top bar and dual-panel content grid
   * - Toast notification container
   * - Dialog overlay for modals
   * </p>
   *
   * <p>Initializes ViewRenderer, TradeDialog, and loads CSS stylesheet.
   * Calls render() once to display initial state.
   * </p>
   *
   * @return the configured main Scene
   */
  public Scene createScene() {
    BorderPane root = new BorderPane();
    root.getStyleClass().add("transparent-root");

    // Create background with gradient orbs
    StackPane backgroundPane = BackgroundFactory.createBackground();

    // Main app layout
    HBox appLayout = new HBox(14);
    appLayout.setPadding(new Insets(18));

    sidebar = createSidebar();
    VBox mainArea = createMainArea();

    HBox.setHgrow(mainArea, Priority.ALWAYS);
    appLayout.getChildren().addAll(sidebar, mainArea);

    // Toast container
    StackPane toastContainer = new StackPane();
    toastContainer.setPickOnBounds(false);
    toastContainer.setAlignment(Pos.BOTTOM_CENTER);
    toastContainer.setPadding(new Insets(0, 0, 18, 0));
    toastLabel = BadgeFactory.createToastLabel();
    toastLabel.setVisible(false);
    toastContainer.getChildren().add(toastLabel);

    // Dialog overlay (for in-app modals)
    this.dialogOverlay = new StackPane();
    dialogOverlay.setPickOnBounds(false);

    StackPane mainStack = new StackPane(backgroundPane, appLayout, dialogOverlay, toastContainer);

    Scene scene = new Scene(mainStack, 1400, 900);
    scene.setFill(Color.TRANSPARENT);

    // Add custom styles
    scene.getStylesheets().add(MainScene.class.getResource("/styles/app.css").toExternalForm());

    // Initialize helpers
    viewRenderer = new ViewRenderer(state, navigationController, leftCard, rightCard,
        this::render, this::openTradeDialog, this::setView);
    tradeDialog = new TradeDialog(tradeController, this::showToast, dialogOverlay);

    // Reactive rendering: re-render whenever the Exchange changes (buy, sell, advance week)
    state.getExchange().addObserver(event -> Platform.runLater(this::render));

    render();

    return scene;
  }

  /**
   * Creates the sidebar navigation panel.
   *
   * <p>Includes:
   * - Brand header (logo and "Millions" title)
   * - Navigation buttons (Dashboard, Market, Portfolio, Transactions) with dynamic chips
   * - Meta panel showing player name, cash, net worth, and status
   * - Bottom action buttons (fullscreen toggle, logout)
   * </p>
   *
   * @return a VBox containing the sidebar content
   */
  private VBox createSidebar() {
    sidebar = new VBox(16);
    sidebar.setPrefWidth(280);
    sidebar.setPadding(new Insets(18));
    sidebar.getStyleClass().add("panel");

    // Brand
    HBox brand = new HBox(12);
    brand.setAlignment(Pos.CENTER_LEFT);
    brand.setPadding(new Insets(10, 10, 14, 10));

    StackPane logo = BackgroundFactory.createLogo();
    VBox brandText = new VBox(2);
    Label brandTitle = new Label("Millions");
    brandTitle.getStyleClass().add("label-brand-title");
    Label brandSub = new Label("Stock trading game");
    brandSub.getStyleClass().add("label-muted");
    brandText.getChildren().addAll(brandTitle, brandSub);
    brand.getChildren().addAll(logo, brandText);

    // Navigation
    VBox nav = new VBox(8);

    weekChip = BadgeFactory.createChip("W1");
    listedChip = BadgeFactory.createChip("-");
    holdingsChip = BadgeFactory.createChip("0");
    txChip = BadgeFactory.createChip("0");

    Button dashBtn = ButtonFactory.createNavButton("/images/dashboard.png",
            "Dashboard", weekChip);
    Button marketBtn = ButtonFactory.createNavButton("/images/shopping-cart.png",
            "Market", listedChip);
    Button portfolioBtn = ButtonFactory.createNavButton("/images/briefcase.png",
            "Portfolio", holdingsChip);
    Button txBtn = ButtonFactory.createNavButton("/images/transaction.png",
            "Transactions", txChip);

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
    fullscreenBtn.getStyleClass().add("fullscreen-btn");
    fullscreenBtn.setOnAction(e -> toggleFullscreen());

    Button logoutBtn = new Button("🚪 Logout");
    logoutBtn.getStyleClass().add("logout-btn");
    logoutBtn.setOnAction(e -> logout());

    bottomActions.getChildren().addAll(fullscreenBtn, logoutBtn);

    sidebar.getChildren().addAll(brand, nav, spacer, meta, bottomActions);

    return sidebar;
  }

  /**
   * Creates the meta information panel for the sidebar.
   *
   * <p>Displays player information including:
   * - Player name
   * - Current cash balance
   * - Net worth (total portfolio value)
   * - Player status
   * </p>
   *
   * @return a VBox containing the formatted meta panel
   */
  private VBox createMetaPanel() {
    VBox meta = new VBox(8);
    meta.setPadding(new Insets(16));
    meta.getStyleClass().add("meta-panel");

    cashLabel = new Label("-");
    netLabel = new Label("-");

    meta.getChildren().addAll(
        CardFactory.createMetaRow("Player", state.getPlayerName()),
        CardFactory.createMetaRow("Cash", cashLabel),
        CardFactory.createMetaRow("Net worth", netLabel),
        CardFactory.createMetaRow("status", state.getPlayer().getStatus().toString())
    );

    return meta;
  }

  /**
   * Creates the main content area with top bar and dual-panel grid.
   *
   * <p>Layout structure:
   * - Top bar: view title, subtitle, search box, and action buttons
   * - Content grid: left card (primary content), right card (secondary/summary content)
   * Both cards grow to fill available space vertically.
   * </p>
   *
   * @return a VBox containing the main area layout
   */
  private VBox createMainArea() {
    VBox main = new VBox(14);
    main.setFillWidth(true);

    // Top bar
    HBox topbar = createTopbar();

    // Content grid
    HBox grid = new HBox(14);
    leftCard = new VBox();
    leftCard.getStyleClass().add("panel");
    leftCard.setPadding(new Insets(18));
    HBox.setHgrow(leftCard, Priority.ALWAYS);

    rightCard = new VBox();
    rightCard.getStyleClass().add("panel");
    rightCard.setPadding(new Insets(18));
    rightCard.setPrefWidth(700);
    rightCard.setMinWidth(650);

    grid.getChildren().addAll(leftCard, rightCard);
    VBox.setVgrow(grid, Priority.ALWAYS);

    main.getChildren().addAll(topbar, grid);

    return main;
  }

  /**
   * Creates the top bar with view title, search, and action buttons.
   *
   * <p>Top bar includes:
   * - View title and subtitle (changes based on current view)
   * - Search box (only visible in Market, Portfolio, Transactions views)
   * - Toggle sidebar button (☰)
   * - Game action buttons: Advance week, Liquidate, Save
   * Search field updates GameState and re-renders applicable views.
   * </p>
   *
   * @return an HBox containing the top bar layout
   */
  private HBox createTopbar() {
    HBox topbar = new HBox(12);
    topbar.setAlignment(Pos.CENTER_LEFT);
    topbar.setPadding(new Insets(14, 16, 14, 16));
    topbar.getStyleClass().add("panel");

    VBox title = new VBox(2);
    viewTitle = new Label("creationOfValidExchangeTestcreationOfValidExchangeTest");
    viewTitle.getStyleClass().add("label-view-title");
    viewSubtitle = new Label("Quick overview of your money, holdings, and market movers.");
    viewSubtitle.getStyleClass().add("label-muted");
    title.getChildren().addAll(viewTitle, viewSubtitle);

    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    // Search
    this.searchBox = new HBox(10);
    searchBox.setAlignment(Pos.CENTER_LEFT);
    searchBox.setPadding(new Insets(10, 12, 10, 12));
    searchBox.getStyleClass().add("search-box");
    searchBox.setPrefWidth(360);
    // Hide search in dashboard, show in other views
    searchBox.setVisible(!navigationController.getCurrentViewId().equals("dashboard"));
    searchBox.setManaged(searchBox.isVisible());

    Label searchIcon = new Label("🔎");
    TextField searchField = new TextField();
    searchField.setPromptText("Search symbol or company… (e.g. GO, AAPL, Fargo)");
    searchField.getStyleClass().add("search-field");
    searchField.setPrefWidth(300);
    searchField.textProperty().addListener((obs, oldVal, newVal) -> {
      navigationController.setSearchQuery(newVal);
      String viewId = navigationController.getCurrentViewId();
      if (viewId.equals("market") || viewId.equals("portfolio") || viewId.equals("transactions")) {
        render();
      }
    });

    searchBox.getChildren().addAll(searchIcon, searchField);

    // Buttons
    toggleNavbarBtn = new Button("✕");
    toggleNavbarBtn.getStyleClass().addAll("toggle-navbar-btn", "open");
    toggleNavbarBtn.setOnAction(e -> toggleSidebar());

    Button advanceBtn = ButtonFactory.createButtonWithIcon("/images/forward.png", "Advance week",
            true, false);
    advanceBtn.setOnAction(e -> advanceWeek());

    Button liquidateBtn = ButtonFactory.createButtonWithIcon("/images/cash-flow.png", "Liquidate",
            false, true);
    liquidateBtn.setOnAction(e -> liquidateAll());

    Button saveBtn = ButtonFactory.createButtonWithIcon("/images/save-file.png", "Save",
            false, false);
    saveBtn.setOnAction(e -> saveArchive());

    topbar.getChildren().addAll(title, spacer, searchBox, toggleNavbarBtn, advanceBtn,
            liquidateBtn, saveBtn);

    return topbar;
  }

  /**
   * Displays a temporary toast notification message.
   *
   * <p>The toast animates in over 180ms, stays visible for 2.2 seconds, then fades out.
   * Animation: slide up + fade in, then fade out.
   * </p>
   *
   * @param message the notification message to display
   */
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

  /**
   * Switches the current view and updates UI accordingly.
   *
   * <p>Uses NavigationController to manage view state.
   * Updates navigation button styles (adds/removes 'active' class).
   * Calls render() to update content based on new view.
   * </p>
   *
   * @param view the view to switch to ("dashboard", "market", "portfolio", "transactions")
   */
  private void setView(String view) {
    // Use NavigationController for view management
    navigationController.navigateTo(view);

    // Update nav button styles
    navButtons.forEach((key, btn) -> {
      if (navigationController.isViewActive(key)) {
        btn.getStyleClass().add("active");
      } else {
        btn.getStyleClass().remove("active");
      }
    });

    render();
  }

  /**
   * Refreshes the entire UI to reflect current game state.
   *
   * <p>Updates:
   * - Sidebar chips (week, listed stocks, holdings, transactions)
   * - Player info (cash, net worth)
   * - Top bar title and subtitle based on current view
   * - Search box visibility
   * - Main content via ViewRenderer
   * </p>
   */
  private void render() {
    // Update sidebar chips
    weekChip.setText("W" + state.getWeek());
    listedChip.setText(String.valueOf(state.getStocks().size()));
    holdingsChip.setText(String.valueOf(state.getPortfolio().size()));
    txChip.setText(String.valueOf(state.getTransactions().size()));

    cashLabel.setText(FormatUtils.formatCurrency(state.getCash()));
    netLabel.setText(FormatUtils.formatCurrency(state.calculateNetWorth()));

    // Update titles
    switch (navigationController.getCurrentViewId()) {
      case "dashboard":
        viewTitle.setText("Dashboard");
        viewSubtitle.setText("Quick overview of your money, holdings, and market movers.");
        searchBox.setVisible(false);
        searchBox.setManaged(false);
        break;
      case "market":
        viewTitle.setText("Market");
        viewSubtitle.setText("Browse stocks, search, and open a trade ticket.");
        searchBox.setVisible(true);
        searchBox.setManaged(true);
        break;
      case "portfolio":
        viewTitle.setText("Portfolio");
        viewSubtitle.setText("Your shares, purchase price, and current value.");
        searchBox.setVisible(true);
        searchBox.setManaged(true);
        break;
      case "transactions":
        viewTitle.setText("Transactions");
        viewSubtitle.setText("Every buy/sell recorded with fees and totals.");
        searchBox.setVisible(true);
        searchBox.setManaged(true);
        break;
      default:
        break;
    }

    // Render view content
    viewRenderer.render();
  }

  /**
   * Opens the trade dialog for buying or selling a stock.
   *
   * <p>Delegates to TradeDialog.open() with trade type and stock details.
   * </p>
   *
   * @param type "buy" to open buy dialog, "sell" to open sell dialog
   * @param stock the Stock to trade
   */
  private void openTradeDialog(String type, Stock stock) {
    tradeDialog.open(type, stock);
  }

  /**
   * Advances the game to the next week.
   *
   * <p>Uses GameController.advanceWeek() to update game state.
   * Shows toast notification with new week number.
   * Calls render() to refresh UI with updated prices and data.
   * </p>
   */
  private void advanceWeek() {
    int newWeek = gameController.advanceWeek();
    showToast("Advanced to week " + newWeek);
    // render() is triggered automatically by the Exchange observer
  }

  /**
   * Liquidates all current holdings (sells all shares at market price).
   *
   * <p>Uses GameController.liquidateAll() to execute the liquidation.
   * Shows appropriate toast message (success or "nothing to liquidate").
   * Calls render() to refresh UI with updated portfolio and cash.
   * </p>
   */
  private void liquidateAll() {
    if (gameController.liquidateAll()) {
      showToast("Liquidated all holdings.");
    } else {
      showToast("Nothing to liquidate.");
    }
    // render() is triggered automatically by the Exchange observer
  }

  /**
   * Saves the current game state to a JSON archive file.
   *
   * <p>Uses ArchiveFileHandler.saveToDefaultFolder() to persist player data.
   * Saves to the "savedplayers/" directory.
   * Shows success or error message via toast notification.
   * </p>
   */
  private void saveArchive() {
    try {
      File file = ArchiveFileHandler.saveToDefaultFolder(state);
      state.setUnsavedChanges(false);
      showToast("Saved to savedplayers/" + file.getName());
    } catch (IOException ex) {
      showToast("Save failed: " + ex.getMessage());
    }
  }

  /**
   * Toggles the stage between normal and fullscreen mode.
   *
   * <p>Uses Stage.setFullScreen() to switch states.</p>
   */
  private void toggleFullscreen() {
    primaryStage.setFullScreenExitHint("");
    primaryStage.setFullScreen(!primaryStage.isFullScreen());
  }

  /**
   * Toggles the sidebar visibility with smooth animation.
   *
   * <p>Animation duration: 300ms for both show and hide.
   * When hiding, sidebar is set to unmanaged to prevent layout gaps.
   * When showing, sidebar is set to managed again.
   * </p>
   */
  private void toggleSidebar() {
    sidebarVisible = !sidebarVisible;

    if (sidebarVisible) {
      toggleNavbarBtn.setText("✕");
      toggleNavbarBtn.getStyleClass().add("open");
      Timeline showTimeline = new Timeline(
          new KeyFrame(Duration.ZERO,
              new KeyValue(sidebar.prefWidthProperty(), 0),
              new KeyValue(sidebar.opacityProperty(), 0)),
          new KeyFrame(Duration.millis(300),
              new KeyValue(sidebar.prefWidthProperty(), 280),
              new KeyValue(sidebar.opacityProperty(), 1))
      );
      showTimeline.play();
      sidebar.setManaged(true);
    } else {
      toggleNavbarBtn.setText("☰");
      toggleNavbarBtn.getStyleClass().remove("open");
      Timeline hideTimeline = new Timeline(
          new KeyFrame(Duration.ZERO,
              new KeyValue(sidebar.prefWidthProperty(), 280),
              new KeyValue(sidebar.opacityProperty(), 1)),
          new KeyFrame(Duration.millis(300),
              new KeyValue(sidebar.prefWidthProperty(), 0),
              new KeyValue(sidebar.opacityProperty(), 0))
      );
      hideTimeline.setOnFinished(e -> sidebar.setManaged(false));
      hideTimeline.play();
    }
  }

  /**
   * Initiates the logout process for the current player.
   *
   * <p>If there are unsaved changes, displays a warning dialog with options to cancel,
   * discard changes, or save before logging out. Otherwise, logs out immediately.
   * </p>
   */
  private void logout() {
    if (state.hasUnsavedChanges()) {
      showLogoutWarning();
    } else {
      performLogout();
    }
  }

  /**
   * Performs the actual logout operation.
   *
   * <p>Calls AuthController to log out, shows a confirmation toast,
   * and invokes the onLogout callback to return to the login scene.
   * </p>
   */
  private void performLogout() {
    authController.logout();
    showToast("Logged out successfully");
    onLogout.run();
  }

  /**
   * Displays a modal warning dialog for unsaved changes on logout.
   *
   * <p>Provides options to:
   * - Cancel logout and return to the game
   * - Discard unsaved changes and log out
   * - Save progress and log out
   * </p>
   */
  private void showLogoutWarning() {
    StackPane backdrop = new StackPane();
    backdrop.setStyle("-fx-background-color: rgba(0,0,0,0.65);");
    backdrop.setAlignment(Pos.CENTER);

    VBox modal = new VBox(15);
    modal.setMaxWidth(420);
    modal.setMaxHeight(185);
    modal.setPadding(new Insets(24));
    modal.getStyleClass().add("warning-modal");

    javafx.scene.effect.DropShadow shadow = new javafx.scene.effect.DropShadow();
    shadow.setColor(javafx.scene.paint.Color.web("#FF4D6A", 0.4));
    shadow.setRadius(30);
    modal.setEffect(shadow);

    Label title = new Label("Unsaved Changes!");
    title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
    title.setTextFill(AppTheme.ORANGE);

    Label desc = new Label("You have made trades or advanced the week without saving. If you logout now, your progress will be lost.");
    desc.setWrapText(true);
    desc.setTextFill(AppTheme.MUTED);

    HBox buttons = new HBox(10);
    buttons.setAlignment(Pos.CENTER_RIGHT);

    Button cancelBtn = ButtonFactory.createButton("Cancel", false, false);
    cancelBtn.setOnAction(e -> dialogOverlay.getChildren().remove(backdrop));

    Button discardBtn = ButtonFactory.createButton("Discard & Logout", false, true);
    discardBtn.setOnAction(e -> {
      dialogOverlay.getChildren().remove(backdrop);
      performLogout();
    });

    Button saveBtn = ButtonFactory.createButton("Save & Logout", true, false);
    saveBtn.setOnAction(e -> {
      saveArchive();
      dialogOverlay.getChildren().remove(backdrop);
      performLogout();
    });

    buttons.getChildren().addAll(cancelBtn, discardBtn, saveBtn);
    modal.getChildren().addAll(title, desc, buttons);
    backdrop.getChildren().add(modal);

    dialogOverlay.getChildren().add(backdrop);
  }
}
