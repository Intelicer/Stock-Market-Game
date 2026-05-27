package edu.ntnu.iir.bidata.ui.view;

import edu.ntnu.iir.bidata.controller.GameState;
import edu.ntnu.iir.bidata.controller.NavigationController;
import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.ui.BadgeFactory;
import edu.ntnu.iir.bidata.ui.ButtonFactory;
import edu.ntnu.iir.bidata.ui.CardFactory;
import edu.ntnu.iir.bidata.ui.TableFactory;
import edu.ntnu.iir.bidata.util.FormatUtils;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Renders the portfolio view.
 *
 * <p>Left panel: holdings table with unrealized P/L per share.
 * Right panel: portfolio summary and quick-navigation actions.
 * </p>
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class PortfolioView {

  private final GameState state;
  private final NavigationController navigationController;
  private final VBox leftCard;
  private final VBox rightCard;
  private final BiConsumer<String, Stock> onOpenTradeDialog;
  private final Consumer<String> onSetView;

  /**
   * @param state                the current game state
   * @param navigationController source of UI state (search query)
   * @param leftCard             container for left panel content
   * @param rightCard            container for right panel content
   * @param onOpenTradeDialog    callback to open the trade dialog
   * @param onSetView            callback to switch the active view
   */
  public PortfolioView(GameState state, NavigationController navigationController,
                       VBox leftCard, VBox rightCard,
                       BiConsumer<String, Stock> onOpenTradeDialog, Consumer<String> onSetView) {
    this.state = state;
    this.navigationController = navigationController;
    this.leftCard = leftCard;
    this.rightCard = rightCard;
    this.onOpenTradeDialog = onOpenTradeDialog;
    this.onSetView = onSetView;
  }

  /**
   * Renders both panels of the portfolio view.
   */
  public void render() {
    renderLeft();
    renderRight();
  }

  /**
   * Populates the left card with the holdings table.
   *
   * <p>Filters the portfolio via {@link NavigationController#getSearchQuery()} (matches symbol or
   * company name). Each row shows the share's symbol, quantity, average purchase price, current
   * price, unrealized P/L (amount and percentage in green/red), and a Sell button.
   * Renders an empty-state label when the portfolio is empty, and a no-results label when the
   * search query matches nothing.</p>
   */
  private void renderLeft() {
    VBox header = CardFactory.createCardHeader("Your holdings",
        "Each holding is a Share (symbol + quantity + purchase price).",
        BadgeFactory.createPill("Items " + state.getPortfolio().size(), false, false));

    if (state.getPortfolio().isEmpty()) {
      Label emptyLabel = new Label("No holdings yet. Go to Market and buy a share to get started.");
      emptyLabel.getStyleClass().add("label-muted");
      leftCard.getChildren().addAll(header, emptyLabel);
      return;
    }

    VBox tableBox = new VBox(8);

    HBox headerRow = new HBox();
    headerRow.getStyleClass().add("table-header-row");
    Label shareHeader = TableFactory.createTableHeader("Share", 180);
    HBox.setHgrow(shareHeader, Priority.ALWAYS);
    shareHeader.setMaxWidth(Double.MAX_VALUE);
    headerRow.getChildren().addAll(
        shareHeader,
        TableFactory.createTableHeader("Qty", 60, true),
        TableFactory.createTableHeader("Avg buy", 90, true),
        TableFactory.createTableHeader("Now", 90, true),
        TableFactory.createTableHeader("P/L", 160, true),
        TableFactory.createTableHeader("Action", 70, true)
    );
    tableBox.getChildren().add(headerRow);

    String searchQuery = navigationController.getSearchQuery().toLowerCase().trim();
    int matchCount = 0;

    for (Share share : state.getPortfolio()) {
      Stock stock = share.getStock();
      String symbol = stock.getStockLabel().toLowerCase();
      String name = stock.getName().toLowerCase();

      if (!searchQuery.isEmpty() && !symbol.contains(searchQuery) && !name.contains(searchQuery)) {
        continue;
      }

      matchCount++;

      double currentPrice = stock.getSalesPrice().doubleValue();
      double quantity = share.getQuantity().doubleValue();
      double purchasePrice = share.getPurchasePrice().doubleValue();
      double value = currentPrice * quantity;
      double cost = purchasePrice * quantity;
      double gain = value - cost;
      double gainPct = cost > 0 ? gain / cost : 0;

      HBox row = TableFactory.createTableRow();

      VBox shareInfo = new VBox(2);
      Label symbolLabel = new Label(stock.getStockLabel() + " - " + stock.getName());
      symbolLabel.getStyleClass().add("label-mono");
      Label valueLabel = new Label("Value: " + FormatUtils.formatCurrency(value));
      valueLabel.getStyleClass().add("label-sub");
      shareInfo.getChildren().addAll(symbolLabel, valueLabel);
      shareInfo.setPrefWidth(180);
      shareInfo.setMaxWidth(Double.MAX_VALUE);
      HBox.setHgrow(shareInfo, Priority.ALWAYS);

      Label qtyLabel = new Label(String.valueOf(share.getQuantity().intValue()));
      qtyLabel.getStyleClass().addAll("label-mono", "label-right");
      qtyLabel.setPrefWidth(60);

      Label avgLabel = new Label(FormatUtils.formatCurrency(purchasePrice));
      avgLabel.getStyleClass().addAll("label-mono", "label-right");
      avgLabel.setPrefWidth(90);

      Label nowLabel = new Label(FormatUtils.formatCurrency(currentPrice));
      nowLabel.getStyleClass().addAll("label-mono", "label-right");
      nowLabel.setPrefWidth(90);

      // P/L labels use dynamic colour (GOOD/BAD) applied via CSS helper classes
      Label plAmountLabel = new Label((gain >= 0 ? "▲ " : "▼ ") + FormatUtils.formatCurrency(Math.abs(gain)));
      plAmountLabel.getStyleClass().addAll("label-mono", gain >= 0 ? "text-good" : "text-bad");
      Label plPctLabel = new Label(FormatUtils.formatPercent(Math.abs(gainPct)));
      plPctLabel.getStyleClass().addAll("label-sub", gain >= 0 ? "text-good" : "text-bad");
      VBox plBox = new VBox(1, plAmountLabel, plPctLabel);
      plBox.setAlignment(Pos.CENTER_RIGHT);
      plBox.setPrefWidth(160);

      Button sellBtn = ButtonFactory.createTinyButton("Sell", false);
      final Stock finalStock = stock;
      sellBtn.setOnAction(e -> onOpenTradeDialog.accept("sell", finalStock));
      HBox actionsBox = new HBox(sellBtn);
      actionsBox.setAlignment(Pos.CENTER_RIGHT);
      actionsBox.setPrefWidth(70);

      row.getChildren().addAll(shareInfo, qtyLabel, avgLabel, nowLabel, plBox, actionsBox);
      tableBox.getChildren().add(row);
    }

    if (matchCount == 0 && !searchQuery.isEmpty()) {
      Label noResultsLabel = new Label("No holdings match \"" + navigationController.getSearchQuery() + "\"");
      noResultsLabel.getStyleClass().add("label-muted");
      leftCard.getChildren().addAll(header, noResultsLabel);
      return;
    }

    leftCard.getChildren().addAll(header, tableBox);
  }

  /**
   * Populates the right card with the portfolio summary panel.
   *
   * <p>Aggregates invested cost, current holdings value, and unrealized P/L across whichever
   * shares pass the active search filter. Also renders a Quick actions row with buttons that
   * navigate to the Market and Transactions views via {@code onSetView}.</p>
   */
  private void renderRight() {
    VBox header = CardFactory.createCardHeader("Portfolio summary",
        "A status card you can review after each week.",
        BadgeFactory.createPill("Week " + state.getWeek(), false, false));

    String searchQuery = navigationController.getSearchQuery().toLowerCase().trim();
    double invested = 0;
    double holdingsValue = 0;

    for (Share s : state.getPortfolio()) {
      Stock stock = s.getStock();
      String symbol = stock.getStockLabel().toLowerCase();
      String name = stock.getName().toLowerCase();

      if (!searchQuery.isEmpty() && !symbol.contains(searchQuery) && !name.contains(searchQuery)) {
        continue;
      }

      invested += s.getPurchasePrice().multiply(s.getQuantity()).doubleValue();
      holdingsValue += stock.getSalesPrice().doubleValue() * s.getQuantity().doubleValue();
    }

    double unrealized = holdingsValue - invested;

    HBox metrics = new HBox(10);
    metrics.getChildren().addAll(
        CardFactory.createMetricBox("Invested cost", FormatUtils.formatCurrency(invested)),
        CardFactory.createMetricBox("Holdings value", FormatUtils.formatCurrency(holdingsValue)),
        CardFactory.createMetricBox("Unrealized P/L",
            FormatUtils.formatCurrency(unrealized) + (unrealized >= 0 ? " ▲" : " ▼"))
    );

    VBox quickActions = CardFactory.createMetricBox("Quick actions", "");
    HBox buttons = new HBox(10);
    buttons.setPadding(new Insets(10, 0, 0, 0));
    Button marketBtn = ButtonFactory.createTinyButton("Go to Market", true);
    marketBtn.setOnAction(e -> onSetView.accept("market"));
    Button txBtn = ButtonFactory.createTinyButton("View Transactions", false);
    txBtn.setOnAction(e -> onSetView.accept("transactions"));
    buttons.getChildren().addAll(marketBtn, txBtn);
    quickActions.getChildren().add(buttons);
    VBox.setMargin(quickActions, new Insets(10, 0, 0, 0));

    Label hint = new Label("\"Advance week\" updates each Stock's sales price history.");
    hint.setWrapText(true);
    hint.getStyleClass().add("label-muted");
    VBox.setMargin(hint, new Insets(10, 0, 0, 0));

    rightCard.getChildren().addAll(header, metrics, quickActions, hint);
  }
}
