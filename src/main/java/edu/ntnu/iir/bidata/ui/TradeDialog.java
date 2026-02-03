package edu.ntnu.iir.bidata.ui;

import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.util.Duration;

import java.util.function.Consumer;

/**
 * Handles the trade dialog for buying and selling stocks.
 * Displays as an in-app overlay instead of a separate window.
 * Uses MockData types for UI demonstration.
 */
public class TradeDialog {
    
    private final GameState state;
    private final Consumer<String> showToast;
    private final Runnable onRender;
    private final StackPane overlayContainer;
    
    private StackPane currentOverlay;
    
    public TradeDialog(GameState state, Consumer<String> showToast, Runnable onRender, StackPane overlayContainer) {
        this.state = state;
        this.showToast = showToast;
        this.onRender = onRender;
        this.overlayContainer = overlayContainer;
    }
    
    /**
     * Closes the current dialog overlay.
     */
    private void closeDialog() {
        if (currentOverlay != null) {
            // Fade out animation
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
     */
    public void open(String type, MockData.StockData stock) {
        // Close any existing dialog first
        if (currentOverlay != null) {
            overlayContainer.getChildren().remove(currentOverlay);
        }
        
        StackPane backdrop = new StackPane();
        backdrop.setStyle("-fx-background-color: rgba(0,0,0,0.55);");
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
        modal.setStyle(AppTheme.getModalStyle());
        
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.web("#000000", 0.65));
        shadow.setRadius(45);
        shadow.setOffsetY(15);
        modal.setEffect(shadow);
        
        // Header
        HBox header = new HBox();
        header.setAlignment(Pos.TOP_LEFT);
        
        VBox headerLeft = new VBox(2);
        Label titleLabel = new Label(type.equals("buy") ? "Buy " + stock.symbol : "Sell " + stock.symbol);
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        titleLabel.setTextFill(AppTheme.TEXT);
        
        MockData.ShareData holding = state.findHolding(stock.symbol);
        Label descLabel = new Label(type.equals("buy") ? 
            stock.company + " — current sales price." :
            (holding != null ? "Selling from holdings bought at " + GameState.formatCurrency(holding.purchasePrice) + "." : 
                              "No holding found — this will fail in demo."));
        descLabel.setFont(Font.font("System", 12));
        descLabel.setTextFill(AppTheme.MUTED2);
        headerLeft.getChildren().addAll(titleLabel, descLabel);
        HBox.setHgrow(headerLeft, Priority.ALWAYS);
        
        Button closeBtn = UIComponents.createTinyButton("✕", false);
        closeBtn.setOnAction(e -> closeDialog());
        
        header.getChildren().addAll(headerLeft, closeBtn);
        
        // Quantity field
        VBox qtyField = new VBox(6);
        Label qtyLabel = new Label("Quantity");
        qtyLabel.setFont(Font.font("System", 11));
        qtyLabel.setTextFill(AppTheme.MUTED2);
        Spinner<Integer> qtySpinner = new Spinner<>(1, 1000000, 1);
        qtySpinner.setEditable(true);
        qtySpinner.setPrefWidth(200);
        qtySpinner.setStyle("-fx-background-color: rgba(0,0,0,0.18); -fx-background-radius: 14;");
        qtyField.getChildren().addAll(qtyLabel, qtySpinner);
        
        // Metrics
        Label priceValue = new Label(GameState.formatCurrency(stock.price));
        Label commissionValue = new Label("—");
        Label totalValue = new Label("—");
        
        HBox metrics = new HBox(10);
        metrics.getChildren().addAll(
            UIComponents.createDialogMetric("Price", priceValue),
            UIComponents.createDialogMetric("Commission", commissionValue),
            UIComponents.createDialogMetric("Total", totalValue)
        );
        
        // Rule hint
        Label ruleLabel = new Label(type.equals("buy") ? 
            "Buy rule: commission = 0.5% of gross, no tax. Total = gross + commission." :
            "Sell rule: commission = 1% of gross, tax = 30% of profit (if any). Total = gross − commission − tax.");
        ruleLabel.setFont(Font.font("System", 12));
        ruleLabel.setTextFill(AppTheme.MUTED2);
        ruleLabel.setWrapText(true);
        
        // Update calculations
        Runnable updateCalc = () -> {
            int qty = qtySpinner.getValue();
            double price = stock.price;
            
            if (type.equals("buy")) {
                double gross = price * qty;
                double commission = gross * 0.005;
                double total = gross + commission;
                commissionValue.setText(GameState.formatCurrency(commission));
                totalValue.setText(GameState.formatCurrency(total));
            } else {
                double purchasePrice = holding != null ? holding.purchasePrice : price;
                double gross = price * qty;
                double commission = gross * 0.01;
                double purchaseCost = purchasePrice * qty;
                double profit = gross - commission - purchaseCost;
                double tax = Math.max(0, profit) * 0.30;
                double total = gross - commission - tax;
                commissionValue.setText(GameState.formatCurrency(commission));
                totalValue.setText(GameState.formatCurrency(total));
            }
        };
        
        qtySpinner.valueProperty().addListener((obs, old, newVal) -> updateCalc.run());
        updateCalc.run();
        
        // Footer
        HBox footer = new HBox(10);
        footer.setAlignment(Pos.CENTER_RIGHT);
        
        Button cancelBtn = UIComponents.createButton("Cancel", false, false);
        cancelBtn.setOnAction(e -> closeDialog());
        
        Button confirmBtn = UIComponents.createButton(type.equals("buy") ? "Confirm purchase" : "Confirm sale", true, false);
        confirmBtn.setOnAction(e -> {
            int qty = qtySpinner.getValue();
            
            if (type.equals("buy")) {
                if (state.buyStock(stock, qty)) {
                    showToast.accept("Bought " + qty + "× " + stock.symbol);
                } else {
                    showToast.accept("Not enough cash for this purchase.");
                    return;
                }
            } else {
                if (holding == null) {
                    showToast.accept("You do not own this share (demo rule).");
                    return;
                }
                if (qty > holding.quantity) {
                    showToast.accept("Quantity exceeds holding (demo rule).");
                    return;
                }
                
                state.sellStock(stock, qty);
                showToast.accept("Sold " + qty + "× " + stock.symbol);
            }
            
            closeDialog();
            onRender.run();
        });
        
        footer.getChildren().addAll(cancelBtn, confirmBtn);
        
        modal.getChildren().addAll(header, qtyField, metrics, ruleLabel, footer);
        backdrop.getChildren().add(modal);
        
        // Add to overlay container
        currentOverlay = backdrop;
        overlayContainer.getChildren().add(backdrop);
        
        // Fade in animation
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
        
        ParallelTransition showAnim = new ParallelTransition(fadeIn, scaleIn);
        showAnim.play();
    }
}
