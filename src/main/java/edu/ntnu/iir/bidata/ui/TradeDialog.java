package edu.ntnu.iir.bidata.ui;

import edu.ntnu.iir.bidata.controller.TradeController;
import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.util.FormatUtils;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.scene.control.Spinner;
import javafx.util.Duration;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextFormatter;

import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;

import java.util.function.Consumer;

/**
 * In-app modal dialog for executing buy and sell stock trades.
 *
 * <p>Renders as a backdrop overlay with a centered modal card. The dialog shows
 * a quantity spinner (digits only), live-updated price/commission/total metrics,
 * and a rule hint summarising the applicable fee and tax model. All trade
 * calculations and execution are delegated to {@link TradeController};
 * currency formatting is handled by {@link FormatUtils}. After a confirmed trade
 * the Exchange observer in MainScene refreshes the UI automatically — this class
 * does not need an explicit render callback.
 * </p>
 *
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class TradeDialog {

  private final TradeController tradeController;
  private final Consumer<String> showToast;
  private final StackPane overlayContainer;

  private StackPane currentOverlay;

  /**
   * Creates a TradeDialog bound to the given controller, toast callback, and overlay container.
   *
   * @param tradeController  performs trade calculations and executes buy/sell operations
   * @param showToast        callback that displays a short notification message to the player
   * @param overlayContainer the root {@link StackPane} into which the dialog backdrop is injected
   */
  public TradeDialog(TradeController tradeController, Consumer<String> showToast,
      StackPane overlayContainer) {
    this.tradeController = tradeController;
    this.showToast = showToast;
    this.overlayContainer = overlayContainer;
  }

  /**
   * Dismisses the active dialog with a 150 ms fade-out, then removes it from the overlay container.
   * Has no effect if no dialog is currently open.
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
   * Opens the trade dialog for the given stock, configured for either a buy or sell operation.
   *
   * <p>If a dialog is already open it is replaced immediately. The modal presents a
   * digits-only quantity spinner with live commission and total calculations, a contextual
   * rule hint, and confirm/cancel actions. A successful trade fires the {@code showToast}
   * callback and closes the dialog; a failed trade shows the error message and leaves
   * the dialog open.
   * </p>
   *
   * @param type  {@code "buy"} to purchase shares, {@code "sell"} to liquidate a holding
   * @param stock the stock to be traded
   */
  public void open(String type, Stock stock) {
    if (currentOverlay != null) {
      overlayContainer.getChildren().remove(currentOverlay);
    }

    StackPane backdrop = new StackPane();
    backdrop.getStyleClass().add("trade-backdrop");
    backdrop.setAlignment(Pos.CENTER);
    backdrop.setOnMouseClicked(e -> {
      if (e.getTarget() == backdrop) {
        closeDialog();
      }
    });

    VBox modal = new VBox(10);
    modal.setMinWidth(400);
    modal.setMaxWidth(500);
    modal.setMinHeight(240);
    modal.setMaxHeight(280);
    modal.getStyleClass().add("modal");

    // Header
    HBox header = new HBox();
    header.setAlignment(Pos.TOP_LEFT);

    VBox headerLeft = new VBox(2);
    Label titleLabel = new Label(type.equals("buy")
        ? "Buy " + stock.getStockLabel()
        : "Sell " + stock.getStockLabel());
    titleLabel.getStyleClass().add("label-dialog-title");

    Share holding = tradeController.findHolding(stock.getStockLabel());
    Label descLabel = new Label(type.equals("buy")
        ? stock.getName() + " - current sales price."
        : (holding != null
            ? "Selling from holdings bought at " 
            + FormatUtils.formatCurrency(holding.getPurchasePrice()) + "."
            : "No holdings found for this stock."));
    descLabel.getStyleClass().add("label-dialog-muted");
    headerLeft.getChildren().addAll(titleLabel, descLabel);
    HBox.setHgrow(headerLeft, Priority.ALWAYS);

    Button closeBtn = ButtonFactory.createTinyButton("✕", false);
    closeBtn.setOnAction(e -> closeDialog());

    header.getChildren().addAll(headerLeft, closeBtn);

    // Quantity spinner
    VBox qtyField = new VBox(6);
    Label qtyLabel = new Label("Quantity");
    qtyLabel.getStyleClass().add("label-dialog-key");
    Spinner<Integer> qtySpinner = new Spinner<>(1, 1_000_000, 1);
    qtySpinner.setEditable(true);
    qtySpinner.setPrefWidth(200);
    qtySpinner.getStyleClass().add("trade-spinner");
    qtySpinner.getEditor().setTextFormatter(new TextFormatter<>(change ->
        change.getControlNewText().matches("\\d*") ? change : null));
    qtyField.getChildren().addAll(qtyLabel, qtySpinner);

    // Metrics
    Label priceValue = new Label(FormatUtils.formatCurrency(stock.getSalesPrice()));
    Label commissionValue = new Label("-");
    Label totalValue = new Label("-");

    HBox metrics = new HBox(10);
    metrics.getChildren().addAll(
        CardFactory.createDialogMetric("Price", priceValue),
        CardFactory.createDialogMetric("Commission", commissionValue),
        CardFactory.createDialogMetric("Total", totalValue)
    );

    // Rule hint
    Label ruleLabel = new Label(type.equals("buy")
        ? "Buy rule: commission = 0.5% of gross, no tax. Total = gross + commission."
        : "Sell rule: commission = 1% of gross, tax = 30% of profit (if any). Total = gross − commission − tax.");
    ruleLabel.getStyleClass().add("label-dialog-muted");
    ruleLabel.setWrapText(true);

    // Live calculation using TradeController calculators
    Runnable updateCalc = () -> {
      int qty = qtySpinner.getValue();
      if (type.equals("buy")) {
        TradeController.TradeCalculation calc = tradeController.calculateBuyCost(stock, qty);
        commissionValue.setText(FormatUtils.formatCurrency(calc.getCommission()));
        totalValue.setText(FormatUtils.formatCurrency(calc.getTotalAmount()));
      } else {
        TradeController.TradeCalculation calc = tradeController.calculateSellRevenue(stock, qty);
        commissionValue.setText(FormatUtils.formatCurrency(calc.getCommission()));
        totalValue.setText(FormatUtils.formatCurrency(calc.getTotalAmount()));
      }
    };

    qtySpinner.valueProperty().addListener((obs, old, newVal) -> updateCalc.run());
    qtySpinner.getEditor().textProperty().addListener((obs, oldText, newText) -> {
      if (newText == null || newText.isBlank()) {
        return;
      }

      try {
        int typedQuantity = Integer.parseInt(newText);
        SpinnerValueFactory.IntegerSpinnerValueFactory valueFactory =
            (SpinnerValueFactory.IntegerSpinnerValueFactory) qtySpinner.getValueFactory();
        int clampedQuantity = Math.max(valueFactory.getMin(), Math.min(valueFactory.getMax(), typedQuantity));
        if (qtySpinner.getValue() != clampedQuantity) {
          qtySpinner.getValueFactory().setValue(clampedQuantity);
        } else {
          updateCalc.run();
        }
      } catch (NumberFormatException ignored) {
        // Keep the current calculation while the user is typing an incomplete value.
      }
    });
    updateCalc.run();

    // Footer
    HBox footer = new HBox(10);
    footer.setAlignment(Pos.CENTER_RIGHT);

    Button cancelBtn = ButtonFactory.createButton("Cancel", false, false);
    cancelBtn.setOnAction(e -> closeDialog());

    Button confirmBtn = ButtonFactory.createButton(
        type.equals("buy") ? "Confirm purchase" : "Confirm sale", true, false);
    confirmBtn.setOnAction(e -> {
      int qty = qtySpinner.getValue();
      if (type.equals("buy")) {
        TradeController.TradeResult result = tradeController.executeBuy(stock, qty);
        if (result.isSuccess()) {
          showToast.accept("Bought " + qty + "× " + stock.getStockLabel());
        } else {
          showToast.accept(result.getMessage());
          return;
        }
      } else {
        TradeController.TradeResult result = tradeController.executeSell(stock, qty);
        if (result.isSuccess()) {
          showToast.accept("Sold " + qty + "× " + stock.getStockLabel());
        } else {
          showToast.accept(result.getMessage());
          return;
        }
      }
      closeDialog();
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
