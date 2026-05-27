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
      if (e.getTarget() == backdrop) closeDialog();
    });

    VBox modal = new VBox(10);
    modal.setMinWidth(400);
    modal.setMaxWidth(500);
    modal.setMinHeight(240);
    modal.setMaxHeight(280);
    modal.getStyleClass().add("modal");

    Spinner<Integer> qtySpinner = new Spinner<>(1, 1_000_000, 1);
    qtySpinner.setEditable(true);
    qtySpinner.setPrefWidth(200);
    qtySpinner.getStyleClass().add("trade-spinner");
    qtySpinner.getEditor().setTextFormatter(new TextFormatter<>(change ->
        change.getControlNewText().matches("\\d*") ? change : null));

    VBox qtyField = new VBox(6);
    Label qtyLabel = new Label("Quantity");
    qtyLabel.getStyleClass().add("label-dialog-key");
    qtyField.getChildren().addAll(qtyLabel, qtySpinner);

    Label priceValue = new Label(FormatUtils.formatCurrency(stock.getSalesPrice()));
    Label commissionValue = new Label("-");
    Label totalValue = new Label("-");

    HBox metrics = new HBox(10);
    metrics.getChildren().addAll(
        CardFactory.createDialogMetric("Price", priceValue),
        CardFactory.createDialogMetric("Commission", commissionValue),
        CardFactory.createDialogMetric("Total", totalValue)
    );

    Runnable updateCalc = buildUpdateCalc(type, stock, qtySpinner, commissionValue, totalValue);
    qtySpinner.valueProperty().addListener((obs, old, newVal) -> updateCalc.run());
    wireSpinnerTextListener(qtySpinner, updateCalc);
    updateCalc.run();

    Button cancelBtn = ButtonFactory.createButton("Cancel", false, false);
    cancelBtn.setOnAction(e -> closeDialog());

    Button confirmBtn = ButtonFactory.createButton(
        type.equals("buy") ? "Confirm purchase" : "Confirm sale", true, false);
    confirmBtn.setOnAction(e -> handleConfirm(type, stock, qtySpinner.getValue()));

    HBox footer = new HBox(10);
    footer.setAlignment(Pos.CENTER_RIGHT);
    footer.getChildren().addAll(cancelBtn, confirmBtn);

    modal.getChildren().addAll(buildHeader(type, stock), qtyField, metrics, buildRuleLabel(type), footer);
    backdrop.getChildren().add(modal);

    currentOverlay = backdrop;
    overlayContainer.getChildren().add(backdrop);

    playOpenAnimation(backdrop, modal);
  }

  /**
   * Builds the modal header containing the trade title, a contextual subtitle, and a close button.
   *
   * @param type  {@code "buy"} or {@code "sell"}, used to set the title prefix
   * @param stock the stock being traded, supplies the ticker label for the title
   * @return an {@link HBox} with the left-aligned title/subtitle block and a right-aligned close button
   */
  private HBox buildHeader(String type, Stock stock) {
    VBox headerLeft = new VBox(2);
    Label titleLabel = new Label((type.equals("buy") ? "Buy " : "Sell ") + stock.getStockLabel());
    titleLabel.getStyleClass().add("label-dialog-title");

    Share holding = tradeController.findHolding(stock.getStockLabel());
    Label descLabel = new Label(buildDescText(type, stock, holding));
    descLabel.getStyleClass().add("label-dialog-muted");
    headerLeft.getChildren().addAll(titleLabel, descLabel);
    HBox.setHgrow(headerLeft, Priority.ALWAYS);

    Button closeBtn = ButtonFactory.createTinyButton("✕", false);
    closeBtn.setOnAction(e -> closeDialog());

    HBox header = new HBox();
    header.setAlignment(Pos.TOP_LEFT);
    header.getChildren().addAll(headerLeft, closeBtn);
    return header;
  }

  /**
   * Returns a one-line subtitle describing the trade context.
   *
   * <p>For buys, returns the stock name with a "current sales price" note.
   * For sells, returns the purchase price from the player's holding, or a
   * "no holdings found" message when the holding is {@code null}.
   * </p>
   *
   * @param type    {@code "buy"} or {@code "sell"}
   * @param stock   the stock being traded
   * @param holding the player's existing holding for this stock, or {@code null} if none
   * @return a non-null description string suitable for the muted subtitle label
   */
  private String buildDescText(String type, Stock stock, Share holding) {
    if (type.equals("buy")) {
      return stock.getName() + " - current sales price.";
    }
    if (holding != null) {
      return "Selling from holdings bought at "
          + FormatUtils.formatCurrency(holding.getPurchasePrice()) + ".";
    }
    return "No holdings found for this stock.";
  }

  /**
   * Builds a word-wrapped label that summarises the fee and tax rule for the given trade type.
   *
   * <p>Buy rule: 0.5% commission, no tax, total = gross + commission.
   * Sell rule: 1% commission, 30% profit tax, total = gross − commission − tax.
   * </p>
   *
   * @param type {@code "buy"} or {@code "sell"}
   * @return a styled, word-wrapped {@link Label} with the applicable rule text
   */
  private Label buildRuleLabel(String type) {
    Label label = new Label(type.equals("buy")
        ? "Buy rule: commission = 0.5% of gross, no tax. Total = gross + commission."
        : "Sell rule: commission = 1% of gross, tax = 30% of profit (if any). Total = gross − commission − tax.");
    label.getStyleClass().add("label-dialog-muted");
    label.setWrapText(true);
    return label;
  }

  /**
   * Returns a {@link Runnable} that reads the spinner's current value, delegates to
   * {@link TradeController} for cost/revenue calculation, and updates the commission
   * and total labels with formatted currency strings.
   *
   * @param type            {@code "buy"} or {@code "sell"}, selects the calculation path
   * @param stock           the stock being traded
   * @param spinner         quantity spinner whose current value is read on each invocation
   * @param commissionValue label to update with the formatted commission amount
   * @param totalValue      label to update with the formatted net total amount
   * @return a runnable that can be called whenever the quantity changes
   */
  private Runnable buildUpdateCalc(String type, Stock stock, Spinner<Integer> spinner,
      Label commissionValue, Label totalValue) {
    return () -> {
      int qty = spinner.getValue();
      TradeController.TradeCalculation calc = type.equals("buy")
          ? tradeController.calculateBuyCost(stock, qty)
          : tradeController.calculateSellRevenue(stock, qty);
      commissionValue.setText(FormatUtils.formatCurrency(calc.getCommission()));
      totalValue.setText(FormatUtils.formatCurrency(calc.getTotalAmount()));
    };
  }

  /**
   * Attaches a text-property listener to the spinner's editor so that manually typed values
   * trigger a recalculation immediately, without waiting for the spinner to commit.
   *
   * <p>Blank input is ignored. Values outside the spinner's min/max range are clamped before
   * being committed; if the clamped value equals the current value the update runnable is invoked
   * directly to refresh the labels. Incomplete numeric strings (e.g. a lone minus sign)
   * are silently swallowed via {@link NumberFormatException}.
   * </p>
   *
   * @param spinner    the editable quantity spinner to observe
   * @param updateCalc the runnable that refreshes commission and total labels
   */
  private void wireSpinnerTextListener(Spinner<Integer> spinner, Runnable updateCalc) {
    spinner.getEditor().textProperty().addListener((obs, oldText, newText) -> {
      if (newText == null || newText.isBlank()) {
        return;
      }
      try {
        int typed = Integer.parseInt(newText);
        SpinnerValueFactory.IntegerSpinnerValueFactory vf =
            (SpinnerValueFactory.IntegerSpinnerValueFactory) spinner.getValueFactory();
        int clamped = Math.clamp(typed, vf.getMin(), vf.getMax());
        if (spinner.getValue() != clamped) {
          spinner.getValueFactory().setValue(clamped);
        } else {
          updateCalc.run();
        }
      } catch (NumberFormatException _) {
        // Keep the current calculation while the user is typing an incomplete value.
      }
    });
  }

  /**
   * Executes the trade and handles the result.
   *
   * <p>Delegates to {@link TradeController#executeBuy} or {@link TradeController#executeSell}
   * based on {@code type}. On success, fires {@code showToast} with a summary message and
   * closes the dialog. On failure, fires {@code showToast} with the error message and leaves
   * the dialog open so the player can adjust the quantity.
   * </p>
   *
   * @param type  {@code "buy"} or {@code "sell"}
   * @param stock the stock to trade
   * @param qty   the number of shares to buy or sell
   */
  private void handleConfirm(String type, Stock stock, int qty) {
    boolean buying = type.equals("buy");
    TradeController.TradeResult result = buying
        ? tradeController.executeBuy(stock, qty)
        : tradeController.executeSell(stock, qty);
    String action = buying ? "Bought" : "Sold";
    if (result.isSuccess()) {
      showToast.accept(action + " " + qty + "× " + stock.getStockLabel());
      closeDialog();
    } else {
      showToast.accept(result.getMessage());
    }
  }

  /**
   * Plays a 180 ms parallel open animation: the backdrop fades in from transparent,
   * and the modal card scales up from 95% to 100%.
   *
   * @param backdrop the full-screen overlay pane to fade in
   * @param modal    the centered modal card to scale up
   */
  private void playOpenAnimation(StackPane backdrop, VBox modal) {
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
