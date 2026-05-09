package edu.ntnu.iir.bidata.ui;

import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.Stock;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.scene.control.Spinner;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.function.Consumer;

/**
 * Handles the trade dialog for buying and selling stocks.
 * <p>
 * This dialog is displayed as an in-app modal overlay when the player initiates a buy or sell action.
 * It provides a quantity spinner and live calculation of fees (commission, tax) based on the
 * selected quantity. Integrates with Exchange via GameState for actual trade execution.
 * </p>
 * <p>
 * Buy rule: Commission = 0.5% of gross price. Total = gross + commission.<br>
 * Sell rule: Commission = 1% of gross price, Tax = 30% of profit (if any). Total = gross - commission - tax.
 * </p>
 */
public class TradeDialog {

  private final GameState state;
  private final Consumer<String> showToast;
  private final Runnable onRender;
  private final StackPane overlayContainer;

  private StackPane currentOverlay;

  /**
   * Constructs a TradeDialog with all necessary dependencies.
   * <p>
   * Does not display the dialog immediately; call open() to show it.
   * </p>
   * @param state the GameState containing player data and exchange interactions
   * @param showToast callback to display toast notifications (feedback messages)
   * @param onRender callback to refresh the main view after trade completion
   * @param overlayContainer the StackPane container where the dialog overlay will be added
   */
  public TradeDialog(GameState state, Consumer<String> showToast, Runnable onRender, StackPane overlayContainer) {
    this.state = state;
    this.showToast = showToast;
    this.onRender = onRender;
    this.overlayContainer = overlayContainer;
  }

  /**
   * Closes the current trade dialog with a fade-out animation.
   * <p>
   * Removes the dialog overlay from the container after 150ms fade transition.
   * Safe to call when no dialog is open (does nothing if currentOverlay is null).
   * </p>
   */
  private void closeDialog() {
    if (currentOverlay != null) {
      FadeTransition fadeOut = new FadeTransition(Duration.millis(150), currentOverlay);
      fadeOut.setFromValue(1);
      fadeOut.setToValue(0);
      fadeOut.setOnFinished(e -> {
        overlayContainer.getChildren().remove(currentOverlay);
        currentOverlay = null;
      });
      fadeOut.play();
    }
  }

  /**
   * Opens the trade dialog for buying or selling a stock.
   * <p>
   * Displays a modal dialog with the following elements:
   * <ul>
   *   <li>Header: Trade type and stock information, close button</li>
   *   <li>Quantity spinner: Integer input (1-1,000,000)</li>
   *   <li>Live metrics: Shows current price, commission, and total cost/proceeds</li>
   *   <li>Rule hint: Explains buy/sell calculation rules</li>
   *   <li>Footer: Cancel and Confirm buttons</li>
   * </ul>
   * </p>
   * <p>
   * Calculations update dynamically as the user changes quantity.
   * On confirmation:
   * <ul>
   *   <li>Buy: Checks cash sufficiency, calls GameState.buyStock(), shows toast</li>
   *   <li>Sell: Validates holding quantity, calls GameState.sellStock(), shows toast</li>
   * </ul>
   * </p>
   * <p>
   * Dialog animates in with fade-in (180ms) and scale (0.95 to 1.0) transitions.
   * Clicking the backdrop or close button closes the dialog.
   * </p>
   * @param type "buy" to open a buy dialog, "sell" to open a sell dialog
   * @param stock the Stock to trade
   */
  public void open(String type, Stock stock) {
    if (currentOverlay != null) {
      overlayContainer.getChildren().remove(currentOverlay);
    }

    StackPane backdrop = new StackPane();
    backdrop.getStyleClass().add("trade-backdrop");
    backdrop.setAlignment(Pos.CENTER);
    backdrop.setOnMouseClicked(e -> {
      if (e.getTarget() == backdrop) closeDialog();
    });

    VBox modal = new VBox(10);
    modal.setMinWidth(400);
    modal.setMaxWidth(500);
    modal.setMinHeight(240);
    modal.setMaxHeight(280);
    modal.setPadding(new Insets(16));
    modal.getStyleClass().add("modal");

    DropShadow shadow = new DropShadow();
    shadow.setColor(Color.web("#000000", 0.65));
    shadow.setRadius(45);
    shadow.setOffsetY(15);
    modal.setEffect(shadow);

    // Header
    HBox header = new HBox();
    header.setAlignment(Pos.TOP_LEFT);

    VBox headerLeft = new VBox(2);
    Label titleLabel = new Label(type.equals("buy") ? "Buy " + stock.getStockLabel() : "Sell " + stock.getStockLabel());
    titleLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
    titleLabel.setTextFill(AppTheme.TEXT);

    Share holding = state.findHolding(stock.getStockLabel());
    Label descLabel = new Label(type.equals("buy")
        ? stock.getName() + " - current sales price."
        : (holding != null
            ? "Selling from holdings bought at " + GameState.formatCurrency(holding.getPurchasePrice()) + "."
            : "No holdings found for this stock."));
    descLabel.setFont(Font.font("System", 12));
    descLabel.setTextFill(AppTheme.MUTED2);
    headerLeft.getChildren().addAll(titleLabel, descLabel);
    HBox.setHgrow(headerLeft, Priority.ALWAYS);

    Button closeBtn = UIComponents.createTinyButton("✕", false);
    closeBtn.setOnAction(e -> closeDialog());

    header.getChildren().addAll(headerLeft, closeBtn);

    // Quantity spinner
    VBox qtyField = new VBox(6);
    Label qtyLabel = new Label("Quantity");
    qtyLabel.setFont(Font.font("System", 11));
    qtyLabel.setTextFill(AppTheme.MUTED2);
    Spinner<Integer> qtySpinner = new Spinner<>(1, 1_000_000, 1);
    qtySpinner.setEditable(true);
    qtySpinner.setPrefWidth(200);
    qtySpinner.getStyleClass().add("trade-spinner");
    qtyField.getChildren().addAll(qtyLabel, qtySpinner);

    // Metrics
    Label priceValue = new Label(GameState.formatCurrency(stock.getSalesPrice()));
    Label commissionValue = new Label("-");
    Label totalValue = new Label("-");

    HBox metrics = new HBox(10);
    metrics.getChildren().addAll(
        UIComponents.createDialogMetric("Price", priceValue),
        UIComponents.createDialogMetric("Commission", commissionValue),
        UIComponents.createDialogMetric("Total", totalValue)
    );

    // Rule hint
    Label ruleLabel = new Label(type.equals("buy")
        ? "Buy rule: commission = 0.5% of gross, no tax. Total = gross + commission."
        : "Sell rule: commission = 1% of gross, tax = 30% of profit (if any). Total = gross − commission − tax.");
    ruleLabel.setFont(Font.font("System", 12));
    ruleLabel.setTextFill(AppTheme.MUTED2);
    ruleLabel.setWrapText(true);

    // Live calculation
    double currentPrice = stock.getSalesPrice().doubleValue();
    double holdingPurchasePrice = holding != null ? holding.getPurchasePrice().doubleValue() : currentPrice;

    Runnable updateCalc = () -> {
      int qty = qtySpinner.getValue();
      if (type.equals("buy")) {
        double gross = currentPrice * qty;
        double commission = gross * 0.005;
        commissionValue.setText(GameState.formatCurrency(commission));
        totalValue.setText(GameState.formatCurrency(gross + commission));
      } else {
        double gross = currentPrice * qty;
        double commission = gross * 0.01;
        double profit = gross - commission - holdingPurchasePrice * qty;
        double tax = Math.max(0, profit) * 0.30;
        commissionValue.setText(GameState.formatCurrency(commission));
        totalValue.setText(GameState.formatCurrency(gross - commission - tax));
      }
    };

    qtySpinner.valueProperty().addListener((obs, old, newVal) -> updateCalc.run());
    updateCalc.run();

    // Footer
    HBox footer = new HBox(10);
    footer.setAlignment(Pos.CENTER_RIGHT);

    Button cancelBtn = UIComponents.createButton("Cancel", false, false);
    cancelBtn.setOnAction(e -> closeDialog());

    Button confirmBtn = UIComponents.createButton(
        type.equals("buy") ? "Confirm purchase" : "Confirm sale", true, false);
    confirmBtn.setOnAction(e -> {
      int qty = qtySpinner.getValue();

      if (type.equals("buy")) {
        if (state.buyStock(stock, qty)) {
          showToast.accept("Bought " + qty + "× " + stock.getStockLabel());
        } else {
          showToast.accept("Not enough cash for this purchase.");
          return;
        }
      } else {
        int totalOwned = state.getHoldingQuantity(stock.getStockLabel());
        if (totalOwned == 0) {
          showToast.accept("You do not own this stock.");
          return;
        }
        if (qty > totalOwned) {
          showToast.accept("Quantity exceeds your holding of " + totalOwned + " shares.");
          return;
        }
        state.sellStock(stock, qty);
        showToast.accept("Sold " + qty + "× " + stock.getStockLabel());
      }

      closeDialog();
      onRender.run();
    });

    footer.getChildren().addAll(cancelBtn, confirmBtn);

    modal.getChildren().addAll(header, qtyField, metrics, ruleLabel, footer);
    backdrop.getChildren().add(modal);

    currentOverlay = backdrop;
    overlayContainer.getChildren().add(backdrop);

    // Fade-in animation
    backdrop.setOpacity(0);
    modal.setScaleX(0.95);
    modal.setScaleY(0.95);

    FadeTransition fadeIn = new FadeTransition(Duration.millis(180), backdrop);
    fadeIn.setFromValue(0);
    fadeIn.setToValue(1);

    ScaleTransition scaleIn = new ScaleTransition(Duration.millis(180), modal);
    scaleIn.setFromX(0.95);
    scaleIn.setFromY(0.95);
    scaleIn.setToX(1);
    scaleIn.setToY(1);

    new ParallelTransition(fadeIn, scaleIn).play();
  }
}
