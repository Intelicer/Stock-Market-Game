package edu.ntnu.iir.bidata.ui.view;

import edu.ntnu.iir.bidata.controller.GameState;
import edu.ntnu.iir.bidata.controller.NavigationController;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.ui.BadgeFactory;
import edu.ntnu.iir.bidata.ui.ButtonFactory;
import edu.ntnu.iir.bidata.ui.CardFactory;
import edu.ntnu.iir.bidata.ui.TableFactory;
import edu.ntnu.iir.bidata.util.FormatUtils;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Renders the dashboard view.
 *
 * <p>Left panel: top market movers table. Right panel: player snapshot with optional net-worth chart.
 * </p>
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class DashboardView {

  private static final String KEY_WINNERS = "winners";
  private static final String KEY_LOSERS = "losers";

  private final GameState state;
  private final NavigationController navigationController;
  private final VBox leftCard;
  private final VBox rightCard;
  private final Runnable onRender;
  private final BiConsumer<String, Stock> onOpenTradeDialog;

  /**
   * Constructs a DashboardView that renders the dashboard panels and handles user actions.
   *
   * @param state                the current game state
   * @param navigationController source of UI state (active dashboard tab)
   * @param leftCard             container for left panel content
   * @param rightCard            container for right panel content
   * @param onRender             callback to re-render the scene
   * @param onOpenTradeDialog    callback to open the trade dialog
   */
  public DashboardView(GameState state, NavigationController navigationController,
                       VBox leftCard, VBox rightCard,
                       Runnable onRender, BiConsumer<String, Stock> onOpenTradeDialog) {
    this.state = state;
    this.navigationController = navigationController;
    this.leftCard = leftCard;
    this.rightCard = rightCard;
    this.onRender = onRender;
    this.onOpenTradeDialog = onOpenTradeDialog;
  }

  /**
   * Renders both panels of the dashboard view.
   */
  public void render() {
    renderLeft();
    renderRight();
  }

  /**
   * Populates the left card with the market movers table.
   *
   * <p>Shows up to four top weekly winners from {@link GameState#getMovers()}, each row
   * displaying the stock symbol, current price, one-week delta badge, and a Buy button.</p>
   */
  private void renderLeft() {
    VBox header = CardFactory.createCardHeader("Market movers",
        "Top weekly performers. Prices update when you advance the week.",
        BadgeFactory.createPill("Week " + state.getWeek(), false, false));

    VBox tableBox = new VBox(8);

    HBox headerRow = new HBox();
    headerRow.getStyleClass().add("table-header-row");
    Label stockHeader = TableFactory.createTableHeader("Stock", 250);
    HBox.setHgrow(stockHeader, Priority.ALWAYS);
    stockHeader.setMaxWidth(Double.MAX_VALUE);
    headerRow.getChildren().addAll(
        stockHeader,
        TableFactory.createTableHeader("Price", 100, true),
        TableFactory.createTableHeader("1W Change", 100, true),
        TableFactory.createTableHeader("Action", 80, true)
    );
    tableBox.getChildren().add(headerRow);

    List<Stock> winners = state.getMovers().get(KEY_WINNERS);
    for (int i = 0; i < Math.min(4, winners.size()); i++) {
      Stock stock = winners.get(i);
      double price = stock.getSalesPrice().doubleValue();
      double delta = FormatUtils.getPriceDeltaPercent(stock);

      HBox row = TableFactory.createTableRow();

      VBox stockInfo = new VBox(2);
      Label symbolLabel = new Label(stock.getStockLabel() + " - " + stock.getName());
      symbolLabel.getStyleClass().add("label-mono");
      Label exchangeLabel = new Label("Listed on " + state.getExchangeName());
      exchangeLabel.getStyleClass().add("label-sub");
      stockInfo.getChildren().addAll(symbolLabel, exchangeLabel);
      stockInfo.setPrefWidth(250);
      stockInfo.setMaxWidth(Double.MAX_VALUE);
      HBox.setHgrow(stockInfo, Priority.ALWAYS);

      Label priceLabel = new Label(FormatUtils.formatCurrency(price));
      priceLabel.getStyleClass().addAll("label-mono", "label-right");
      priceLabel.setPrefWidth(100);

      Label deltaLabel = BadgeFactory.createPill(
          (delta >= 0 ? "▲ " : "▼ ") + FormatUtils.formatPercent(delta), delta >= 0, delta < 0);
      HBox deltaBox = new HBox(deltaLabel);
      deltaBox.setAlignment(Pos.CENTER_RIGHT);
      deltaBox.setPrefWidth(100);

      Button buyBtn = ButtonFactory.createTinyButton("Buy", true);
      final Stock finalStock = stock;
      buyBtn.setOnAction(e -> onOpenTradeDialog.accept("buy", finalStock));
      HBox actionsBox = new HBox(buyBtn);
      actionsBox.setAlignment(Pos.CENTER_RIGHT);
      actionsBox.setPrefWidth(80);

      row.getChildren().addAll(stockInfo, priceLabel, deltaBox, actionsBox);
      tableBox.getChildren().add(row);
    }

    leftCard.getChildren().addAll(header, tableBox);
  }

  /**
   * Populates the right card with the player snapshot panel.
   *
   * <p>Renders one of two tabs driven by {@link NavigationController#getDashboardTab()}:
   * <ul>
   *   <li><b>Overview</b> — cash, holdings value, net worth, P/L, top winner, and top loser.</li>
   *   <li><b>Graph</b> — net-worth history line chart via {@link #buildStatsChart()}.</li>
   * </ul>
   * Tab buttons re-invoke {@code onRender} so the card is rebuilt on each switch.</p>
   */
  private void renderRight() {
    HBox tabs = new HBox(8);
    tabs.setPadding(new Insets(6));
    tabs.getStyleClass().add("tabs-container");

    boolean isStats = "stats".equals(navigationController.getDashboardTab());
    Button overviewTab = ButtonFactory.createTabButton("Overview", !isStats);
    Button graphTab = ButtonFactory.createTabButton("Graph", isStats);
    overviewTab.setOnAction(e -> {
      navigationController.setDashboardTab("overview");
      onRender.run();
    });
    graphTab.setOnAction(e -> {
      navigationController.setDashboardTab("stats");
      onRender.run();
    });
    tabs.getChildren().addAll(overviewTab, graphTab);

    VBox header = CardFactory.createCardHeader("Player snapshot",
        isStats
            ? "Net worth over time, one snapshot per week."
            : "Cash, holdings value, and net performance since week 1.",
        tabs);

    if (isStats) {
      rightCard.getChildren().addAll(header, buildStatsChart());
      return;
    }

    double netWorth = state.calculateNetWorth().doubleValue();
    double cash = state.getCash().doubleValue();
    double startMoney = state.getStartingMoney().doubleValue();
    double holdingsValue = netWorth - cash;
    double pnl = netWorth - startMoney;
    double pnlPct = startMoney > 0 ? pnl / startMoney : 0;

    HBox metrics1 = new HBox(10);
    metrics1.getChildren().addAll(
        CardFactory.createMetricBox("Cash", FormatUtils.formatCurrency(cash)),
        CardFactory.createMetricBox("Holdings value", FormatUtils.formatCurrency(holdingsValue)),
        CardFactory.createMetricBox("Net worth", FormatUtils.formatCurrency(netWorth))
    );

    Map<String, List<Stock>> movers = state.getMovers();
    Stock winner = movers.get(KEY_WINNERS).isEmpty() ? null : movers.get(KEY_WINNERS).get(0);
    Stock loser = movers.get(KEY_LOSERS).isEmpty() ? null : movers.get(KEY_LOSERS).get(0);

    HBox metrics2 = new HBox(10);
    VBox.setMargin(metrics2, new Insets(10, 0, 0, 0));

    VBox pnlBox = CardFactory.createMetricBox("P/L", "");
    HBox pnlContent = new HBox(8);
    pnlContent.setAlignment(Pos.CENTER_LEFT);
    Label pnlValue = new Label(FormatUtils.formatCurrency(pnl));
    pnlValue.getStyleClass().add("label-mono");
    Label pnlPill = BadgeFactory.createPill(
        (pnl >= 0 ? "▲ " : "▼ ") + FormatUtils.formatPercent(pnlPct), pnl >= 0, pnl < 0);
    pnlContent.getChildren().addAll(pnlValue, pnlPill);
    pnlBox.getChildren().set(1, pnlContent);

    metrics2.getChildren().addAll(
        pnlBox,
        CardFactory.createMetricBox("Top winner", winner != null
            ? winner.getStockLabel() + " (" + FormatUtils.formatPercent(FormatUtils.getPriceDeltaPercent(winner)) + ")"
            : "-"),
        CardFactory.createMetricBox("Top loser", loser != null
            ? loser.getStockLabel() + " (" + FormatUtils.formatPercent(FormatUtils.getPriceDeltaPercent(loser)) + ")"
            : "-")
    );

    Label hint = new Label(
        "Calculations use PurchaseCalculator (0.5% commission) and "
            + "SaleCalculator (1% commission + 30% tax on profit).");
    hint.setWrapText(true);
    hint.getStyleClass().add("label-muted");
    VBox.setMargin(hint, new Insets(12, 0, 0, 0));

    rightCard.getChildren().addAll(header, metrics1, metrics2, hint);
  }

  /**
   * Builds the net-worth history chart for the Graph tab.
   *
   * <p>Plots two series: the player's weekly net worth and a flat reference line at starting
   * capital. If fewer than two history snapshots exist, returns a placeholder message instead.
   * Data points come from {@link GameState#getNetWorthHistory()} where each {@code double[]}
   * entry is {@code {week, netWorth}}.</p>
   *
   * @return a {@link VBox} containing the {@link LineChart} (or placeholder), a P/L summary,
   *         and a footnote label
   */
  private VBox buildStatsChart() {
    List<double[]> history = state.getNetWorthHistory();
    double startMoney = state.getStartingMoney().doubleValue();
    double currentNetWorth = state.calculateNetWorth().doubleValue();
    double pnl = currentNetWorth - startMoney;
    double pnlPct = startMoney > 0 ? pnl / startMoney : 0;

    HBox summary = new HBox(10);
    VBox.setMargin(summary, new Insets(10, 0, 0, 0));
    summary.getChildren().addAll(
        CardFactory.createMetricBox("P/L",
            (pnl >= 0 ? "▲ " : "▼ ") + FormatUtils.formatCurrency(Math.abs(pnl))
                + "  " + FormatUtils.formatPercent(pnlPct)),
        CardFactory.createMetricBox("Net worth", FormatUtils.formatCurrency(currentNetWorth))
    );

    if (history.size() < 2) {
      Label noData = new Label("Advance the week to start building your net worth chart.");
      noData.getStyleClass().add("label-muted");
      noData.setWrapText(true);
      return new VBox(12, noData, summary);
    }

    NumberAxis xAxis = new NumberAxis();
    xAxis.setLabel("Week");
    xAxis.setMinorTickCount(0);
    xAxis.setAutoRanging(true);

    NumberAxis yAxis = new NumberAxis();
    yAxis.setAutoRanging(true);
    yAxis.setForceZeroInRange(false);

    LineChart<Number, Number> chart = new LineChart<>(xAxis, yAxis);
    chart.getStyleClass().add("net-worth-chart");
    chart.setAnimated(false);
    chart.setCreateSymbols(history.size() <= 12);
    chart.setLegendVisible(true);
    chart.setPrefHeight(220);
    chart.setMinHeight(160);
    VBox.setVgrow(chart, Priority.ALWAYS);

    XYChart.Series<Number, Number> worthSeries = new XYChart.Series<>();
    worthSeries.setName("Net Worth");
    for (double[] pt : history) {
      worthSeries.getData().add(new XYChart.Data<>((int) pt[0], pt[1]));
    }

    double firstWeek = history.get(0)[0];
    double lastWeek = history.get(history.size() - 1)[0];
    XYChart.Series<Number, Number> refSeries = new XYChart.Series<>();
    refSeries.setName("Starting (" + FormatUtils.formatCurrency(startMoney) + ")");
    refSeries.getData().add(new XYChart.Data<>((int) firstWeek, startMoney));
    refSeries.getData().add(new XYChart.Data<>((int) lastWeek, startMoney));

    chart.getData().add(worthSeries);
    chart.getData().add(refSeries);

    Label note = new Label("One snapshot per week advance — intra-week trades are not plotted.");
    note.getStyleClass().add("label-sub");
    VBox.setMargin(note, new Insets(4, 0, 0, 0));

    VBox container = new VBox(chart, summary, note);
    VBox.setVgrow(chart, Priority.ALWAYS);
    return container;
  }
}
