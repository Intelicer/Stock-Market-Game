package edu.ntnu.iir.bidata.ui;


import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.model.transaction.Purchase;
import edu.ntnu.iir.bidata.model.transaction.Transaction;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;


/**
 * Renders the different views (dashboard, market, portfolio, transactions).
 * <p>
 * This class is responsible for dynamically rendering the UI based on the current game state.
 * It manages rendering of four main views: dashboard, market, portfolio, and transactions.
 * Each view is split into left and right sections displayed in separate card containers.
 * </p>
 */
public class ViewRenderer {

    private final GameState state;
    private final VBox leftCard;
    private final VBox rightCard;
    private final Runnable onRender;
    private final BiConsumer<String, Stock> onOpenTradeDialog;
    private final Consumer<String> onSetView;

    /**
     * Constructs a ViewRenderer with all necessary dependencies.
     *
     * @param state               the GameState containing game data and view state
     * @param leftCard            the VBox container for left column content
     * @param rightCard           the VBox container for right column content
     * @param onRender            callback to refresh the view
     * @param onOpenTradeDialog   callback to open trade dialog with type and stock parameters
     * @param onSetView           callback to change the current view
     */
    public ViewRenderer(GameState state, VBox leftCard, VBox rightCard,
                        Runnable onRender,
                        BiConsumer<String, Stock> onOpenTradeDialog,
                        Consumer<String> onSetView) {
        this.state = state;
        this.leftCard = leftCard;
        this.rightCard = rightCard;
        this.onRender = onRender;
        this.onOpenTradeDialog = onOpenTradeDialog;
        this.onSetView = onSetView;
    }

    /**
     * Renders the current view based on the state's view selector.
     * <p>
     * This method clears both the left and right card containers and then renders
     * the appropriate view content based on the current view state.
     * Supported views are: dashboard, market, portfolio, and transactions.
     * </p>
     */
    public void render() {
        leftCard.getChildren().clear();
        rightCard.getChildren().clear();

        switch (state.getCurrentView()) {
            case "dashboard":
                renderDashboardLeft();
                renderDashboardRight();
                break;
            case "market":
                renderMarketLeft();
                renderMarketRight();
                break;
            case "portfolio":
                renderPortfolioLeft();
                renderPortfolioRight();
                break;
            case "transactions":
                renderTransactionsLeft();
                renderTransactionsRight();
                break;
        }
    }


    /**
     * Renders the left section of the dashboard view.
     * <p>
     * Displays a table containing the top 4 weekly market movers (winning stocks) with columns for:
     * - Stock symbol and name
     * - Current sales price
     * - Weekly price change (delta)
     * - Buy action button for each stock
     * </p>
     */
    private void renderDashboardLeft() {
        VBox header = UIComponents.createCardHeader("Market movers",
            "Top weekly performers. Prices update when you advance the week.",
            UIComponents.createPill("Week " + state.getWeek(), false, false));

        VBox tableBox = new VBox(8);

        HBox headerRow = new HBox();
        headerRow.setPadding(new Insets(0, 10, 6, 10));
        Label stockHeader = UIComponents.createTableHeader("Stock", 250);
        HBox.setHgrow(stockHeader, Priority.ALWAYS);
        stockHeader.setMaxWidth(Double.MAX_VALUE);
        headerRow.getChildren().addAll(
            stockHeader,
            UIComponents.createTableHeader("Price", 100, true),
            UIComponents.createTableHeader("1W Change", 100, true),
            UIComponents.createTableHeader("Action", 80, true)
        );
        tableBox.getChildren().add(headerRow);

        List<Stock> winners = state.getMovers().get("winners");
        for (int i = 0; i < Math.min(4, winners.size()); i++) {
            Stock stock = winners.get(i);
            double price = stock.getSalesPrice().doubleValue();
            double delta = GameState.getPriceDeltaPercent(stock);

            HBox row = UIComponents.createTableRow();

            VBox stockInfo = new VBox(2);
            Label symbolLabel = new Label(stock.getStockLabel() + " - " + stock.getName());
            symbolLabel.setFont(Font.font("Monospace", 13));
            symbolLabel.setTextFill(AppTheme.TEXT);
            Label exchangeLabel = new Label("Listed on " + state.getExchangeName());
            exchangeLabel.setFont(Font.font("System", 11));
            exchangeLabel.setTextFill(AppTheme.MUTED2);
            stockInfo.getChildren().addAll(symbolLabel, exchangeLabel);
            stockInfo.setPrefWidth(250);
            stockInfo.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(stockInfo, Priority.ALWAYS);

            Label priceLabel = new Label(GameState.formatCurrency(price));
            priceLabel.setFont(Font.font("Monospace", 13));
            priceLabel.setTextFill(AppTheme.TEXT);
            priceLabel.setPrefWidth(100);
            priceLabel.setAlignment(Pos.CENTER_RIGHT);

            Label deltaLabel = UIComponents.createPill((delta >= 0 ? "▲ " : "▼ ") + GameState.formatPercent(delta), delta >= 0, delta < 0);
            HBox deltaBox = new HBox(deltaLabel);
            deltaBox.setAlignment(Pos.CENTER_RIGHT);
            deltaBox.setPrefWidth(100);

            Button buyBtn = UIComponents.createTinyButton("Buy", true);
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
     * Renders the right section of the dashboard view.
     * <p>
     * Displays a comprehensive player snapshot including:
     * - Cash balance
     * - Holdings value
     * - Net worth (total player value)
     * - Profit/Loss (P/L) metrics with percentage change
     * - Top weekly winner stock
     * - Top weekly loser stock
     * Calculations use PurchaseCalculator (0.5% commission) and SaleCalculator (1% commission + 30% tax).
     * </p>
     */
    private void renderDashboardRight() {
        HBox tabs = new HBox(8);
        tabs.setPadding(new Insets(6));
        tabs.getStyleClass().add("tabs-container");

        Button overviewTab = UIComponents.createTabButton("Overview", true);
        Button statsTab = UIComponents.createTabButton("Stats", false);
        tabs.getChildren().addAll(overviewTab, statsTab);

        VBox header = UIComponents.createCardHeader("Player snapshot",
            "Cash, holdings value, and net performance since week 1.", tabs);

        double netWorth = state.calculateNetWorth().doubleValue();
        double cash = state.getCash().doubleValue();
        double startMoney = state.getStartingMoney().doubleValue();
        double holdingsValue = netWorth - cash;
        double pnl = netWorth - startMoney;
        double pnlPct = startMoney > 0 ? pnl / startMoney : 0;

        HBox metrics1 = new HBox(10);
        metrics1.getChildren().addAll(
            UIComponents.createMetricBox("Cash", GameState.formatCurrency(cash)),
            UIComponents.createMetricBox("Holdings value", GameState.formatCurrency(holdingsValue)),
            UIComponents.createMetricBox("Net worth", GameState.formatCurrency(netWorth))
        );

        Map<String, List<Stock>> movers = state.getMovers();
        Stock winner = movers.get("winners").isEmpty() ? null : movers.get("winners").get(0);
        Stock loser  = movers.get("losers").isEmpty()  ? null : movers.get("losers").get(0);

        HBox metrics2 = new HBox(10);
        VBox.setMargin(metrics2, new Insets(10, 0, 0, 0));

        VBox pnlBox = UIComponents.createMetricBox("P/L", "");
        HBox pnlContent = new HBox(8);
        pnlContent.setAlignment(Pos.CENTER_LEFT);
        Label pnlValue = new Label(GameState.formatCurrency(pnl));
        pnlValue.setFont(Font.font("Monospace", 13));
        pnlValue.setTextFill(AppTheme.TEXT);
        Label pnlPill = UIComponents.createPill((pnl >= 0 ? "▲ " : "▼ ") + GameState.formatPercent(pnlPct), pnl >= 0, pnl < 0);
        pnlContent.getChildren().addAll(pnlValue, pnlPill);
        pnlBox.getChildren().set(1, pnlContent);

        metrics2.getChildren().addAll(
            pnlBox,
            UIComponents.createMetricBox("Top winner", winner != null
                ? winner.getStockLabel() + " (" + GameState.formatPercent(GameState.getPriceDeltaPercent(winner)) + ")" : "-"),
            UIComponents.createMetricBox("Top loser", loser != null
                ? loser.getStockLabel() + " (" + GameState.formatPercent(GameState.getPriceDeltaPercent(loser)) + ")" : "-")
        );

        Label hint = new Label("Calculations use PurchaseCalculator (0.5% commission) and SaleCalculator (1% commission + 30% tax on profit).");
        hint.setWrapText(true);
        hint.setFont(Font.font("System", 12));
        hint.setTextFill(AppTheme.MUTED2);
        VBox.setMargin(hint, new Insets(12, 0, 0, 0));

        rightCard.getChildren().addAll(header, metrics1, metrics2, hint);
    }


    /**
     * Renders the left section of the market view.
     * <p>
     * Displays all available stocks (filtered by search query) in a scrollable table with columns for:
     * - Stock symbol
     * - Company name
     * - Current sales price
     * - Weekly price change (delta)
     * - Buy and Sell action buttons
     * The search functionality checks both stock symbol and company name for matching.
     * </p>
     */
    private void renderMarketLeft() {
        List<Stock> filtered = state.getFilteredStocks();

        VBox header = UIComponents.createCardHeader("Listed stocks",
            "Search checks both symbol and company name.",
            UIComponents.createPill("Matches " + filtered.size(), false, false));

        VBox tableBox = new VBox(8);

        HBox headerRow = new HBox();
        headerRow.setPadding(new Insets(0, 10, 6, 10));
        Label companyHeader = UIComponents.createTableHeader("Company", 150);
        HBox.setHgrow(companyHeader, Priority.ALWAYS);
        companyHeader.setMaxWidth(Double.MAX_VALUE);
        headerRow.getChildren().addAll(
            UIComponents.createTableHeader("Symbol", 80),
            companyHeader,
            UIComponents.createTableHeader("Price", 100, true),
            UIComponents.createTableHeader("1W Change", 100, true),
            UIComponents.createTableHeader("Trade", 120, true)
        );
        tableBox.getChildren().add(headerRow);

        for (Stock stock : filtered) {
            double price = stock.getSalesPrice().doubleValue();
            double delta = GameState.getPriceDeltaPercent(stock);

            HBox row = UIComponents.createTableRow();

            Label symbolLabel = new Label(stock.getStockLabel());
            symbolLabel.setFont(Font.font("Monospace", 13));
            symbolLabel.setTextFill(AppTheme.TEXT);
            symbolLabel.setPrefWidth(80);

            Label companyLabel = new Label(stock.getName());
            companyLabel.setFont(Font.font("System", 13));
            companyLabel.setTextFill(AppTheme.TEXT);
            companyLabel.setPrefWidth(150);
            companyLabel.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(companyLabel, Priority.ALWAYS);

            Label priceLabel = new Label(GameState.formatCurrency(price));
            priceLabel.setFont(Font.font("Monospace", 13));
            priceLabel.setTextFill(AppTheme.TEXT);
            priceLabel.setPrefWidth(100);
            priceLabel.setAlignment(Pos.CENTER_RIGHT);

            Label deltaLabel = UIComponents.createPill((delta >= 0 ? "▲ " : "▼ ") + GameState.formatPercent(delta), delta >= 0, delta < 0);
            HBox deltaBox = new HBox(deltaLabel);
            deltaBox.setAlignment(Pos.CENTER_RIGHT);
            deltaBox.setPrefWidth(100);

            HBox actionsBox = new HBox(8);
            actionsBox.setAlignment(Pos.CENTER_RIGHT);
            actionsBox.setPrefWidth(120);
            Button buyBtn = UIComponents.createTinyButton("Buy", true);
            Button sellBtn = UIComponents.createTinyButton("Sell", false);
            final Stock finalStock = stock;
            buyBtn.setOnAction(e -> onOpenTradeDialog.accept("buy", finalStock));
            sellBtn.setOnAction(e -> onOpenTradeDialog.accept("sell", finalStock));
            actionsBox.getChildren().addAll(buyBtn, sellBtn);

            row.getChildren().addAll(symbolLabel, companyLabel, priceLabel, deltaBox, actionsBox);
            tableBox.getChildren().add(row);
        }

        ScrollPane scrollPane = new ScrollPane(tableBox);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("modern-scroll");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        leftCard.getChildren().addAll(header, scrollPane);
    }

    /**
     * Renders the right section of the market view.
     * <p>
     * Displays market signals including:
     * - Top 3 weekly winning stocks (gainers) with their percentage changes
     * - Top 3 weekly losing stocks (losers) with their percentage changes
     * The data is sourced from Exchange.getGainers() and Exchange.getLosers() methods.
     * </p>
     */
    private void renderMarketRight() {
        VBox header = UIComponents.createCardHeader("Market signals",
            "A compact view for \"winners and losers\".",
            UIComponents.createPill("Live feed", false, false));

        Map<String, List<Stock>> movers = state.getMovers();

        VBox winnersSection = createMoversSection("Top winners", "Weekly percentage change.",
            movers.get("winners").subList(0, Math.min(3, movers.get("winners").size())), true);

        VBox losersSection = createMoversSection("Top losers", "Weekly percentage change.",
            movers.get("losers").subList(0, Math.min(3, movers.get("losers").size())), false);

        Label hint = new Label("This panel draws gainers and losers.");
        hint.setWrapText(true);
        hint.setFont(Font.font("System", 12));
        hint.setTextFill(AppTheme.MUTED2);
        VBox.setMargin(hint, new Insets(10, 0, 0, 0));

        rightCard.getChildren().addAll(header, winnersSection, losersSection, hint);
    }

    /**
     * Creates a formatted section displaying a list of market movers (winners or losers).
     * <p>
     * This is a helper method used by renderMarketRight() to display stocks with their
     * current prices and weekly percentage changes. Each stock item shows:
     * - Stock symbol and name
     * - Current sales price
     * - Weekly price change with visual indicator (▲ for gain, ▼ for loss)
     * </p>
     * @param title the section title (e.g., "Top winners" or "Top losers")
     * @param subtitle descriptive subtitle for the section
     * @param stocks list of Stock objects to display
     * @param isWinner true if showing winner stocks (green highlight), false for loser stocks (red highlight)
     * @return a VBox containing the formatted movers section
     */
    private VBox createMoversSection(String title, String subtitle, List<Stock> stocks, boolean isWinner) {
        VBox section = new VBox(10);
        VBox.setMargin(section, new Insets(10, 0, 0, 0));

        VBox headerBox = new VBox(2);
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        titleLabel.setTextFill(AppTheme.TEXT);
        Label subLabel = new Label(subtitle);
        subLabel.setFont(Font.font("System", 12));
        subLabel.setTextFill(AppTheme.MUTED2);
        headerBox.getChildren().addAll(titleLabel, subLabel);

        section.getChildren().add(headerBox);

        if (stocks.isEmpty()) {
            Label emptyLabel = new Label("Advance the week to create movers.");
            emptyLabel.setFont(Font.font("System", 12));
            emptyLabel.setTextFill(AppTheme.MUTED2);
            section.getChildren().add(emptyLabel);
        } else {
            for (Stock stock : stocks) {
                HBox item = new HBox();
                item.setAlignment(Pos.CENTER_LEFT);
                item.setPadding(new Insets(12));
                item.getStyleClass().add("movers-item");

                VBox info = new VBox(2);
                Label symbolLabel = new Label(stock.getStockLabel() + " - " + stock.getName());
                symbolLabel.setFont(Font.font("Monospace", 13));
                symbolLabel.setTextFill(AppTheme.TEXT);
                Label priceLabel = new Label(GameState.formatCurrency(stock.getSalesPrice().doubleValue()) + " now");
                priceLabel.setFont(Font.font("System", 11));
                priceLabel.setTextFill(AppTheme.MUTED2);
                info.getChildren().addAll(symbolLabel, priceLabel);
                HBox.setHgrow(info, Priority.ALWAYS);

                double delta = GameState.getPriceDeltaPercent(stock);
                Label pill = UIComponents.createPill((delta >= 0 ? "▲ " : "▼ ") + GameState.formatPercent(delta), isWinner, !isWinner);

                item.getChildren().addAll(info, pill);
                section.getChildren().add(item);
            }
        }

        return section;
    }


    /**
     * Renders the left section of the portfolio view.
     * <p>
     * Displays the player's holdings (shares) in a table with columns for:
     * - Share symbol and company name with current value
     * - Quantity held
     * - Average purchase price
     * - Current market price
     * - Unrealized profit/loss (P/L) with percentage change
     * - Sell action button for each share
     * Table can be filtered by search query (checks symbol and company name).
     * Shows empty state message if no holdings exist.
     * </p>
     */
    private void renderPortfolioLeft() {
        VBox header = UIComponents.createCardHeader("Your holdings",
            "Each holding is a Share (symbol + quantity + purchase price).",
            UIComponents.createPill("Items " + state.getPortfolio().size(), false, false));

        if (state.getPortfolio().isEmpty()) {
            Label emptyLabel = new Label("No holdings yet. Go to Market and buy a share to get started.");
            emptyLabel.setFont(Font.font("System", 12));
            emptyLabel.setTextFill(AppTheme.MUTED2);
            leftCard.getChildren().addAll(header, emptyLabel);
            return;
        }

        VBox tableBox = new VBox(8);

        HBox headerRow = new HBox();
        headerRow.setPadding(new Insets(0, 10, 6, 10));
        Label shareHeader = UIComponents.createTableHeader("Share", 180);
        HBox.setHgrow(shareHeader, Priority.ALWAYS);
        shareHeader.setMaxWidth(Double.MAX_VALUE);
        headerRow.getChildren().addAll(
            shareHeader,
            UIComponents.createTableHeader("Qty", 60, true),
            UIComponents.createTableHeader("Avg buy", 90, true),
            UIComponents.createTableHeader("Now", 90, true),
            UIComponents.createTableHeader("P/L", 160, true),
            UIComponents.createTableHeader("Action", 70, true)
        );
        tableBox.getChildren().add(headerRow);

        String searchQuery = state.getSearchQuery().toLowerCase().trim();
        int matchCount = 0;

        for (Share share : state.getPortfolio()) {
            Stock stock = share.getStock();
            String symbol = stock.getStockLabel().toLowerCase();
            String name = stock.getName().toLowerCase();
            
            // Filter by search query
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

            HBox row = UIComponents.createTableRow();

            VBox shareInfo = new VBox(2);
            Label symbolLabel = new Label(stock.getStockLabel() + " - " + stock.getName());
            symbolLabel.setFont(Font.font("Monospace", 13));
            symbolLabel.setTextFill(AppTheme.TEXT);
            Label valueLabel = new Label("Value: " + GameState.formatCurrency(value));
            valueLabel.setFont(Font.font("System", 11));
            valueLabel.setTextFill(AppTheme.MUTED2);
            shareInfo.getChildren().addAll(symbolLabel, valueLabel);
            shareInfo.setPrefWidth(180);
            shareInfo.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(shareInfo, Priority.ALWAYS);

            Label qtyLabel = new Label(String.valueOf(share.getQuantity().intValue()));
            qtyLabel.setFont(Font.font("Monospace", 13));
            qtyLabel.setTextFill(AppTheme.TEXT);
            qtyLabel.setPrefWidth(60);
            qtyLabel.setAlignment(Pos.CENTER_RIGHT);

            Label avgLabel = new Label(GameState.formatCurrency(purchasePrice));
            avgLabel.setFont(Font.font("Monospace", 13));
            avgLabel.setTextFill(AppTheme.TEXT);
            avgLabel.setPrefWidth(90);
            avgLabel.setAlignment(Pos.CENTER_RIGHT);

            Label nowLabel = new Label(GameState.formatCurrency(currentPrice));
            nowLabel.setFont(Font.font("Monospace", 13));
            nowLabel.setTextFill(AppTheme.TEXT);
            nowLabel.setPrefWidth(90);
            nowLabel.setAlignment(Pos.CENTER_RIGHT);

            Label plAmountLabel = new Label((gain >= 0 ? "▲ " : "▼ ") + GameState.formatCurrency(Math.abs(gain)));
            plAmountLabel.setFont(Font.font("Monospace", 13));
            plAmountLabel.setTextFill(gain >= 0 ? AppTheme.GOOD : AppTheme.BAD);
            Label plPctLabel = new Label(GameState.formatPercent(Math.abs(gainPct)));
            plPctLabel.setFont(Font.font("Monospace", 11));
            plPctLabel.setTextFill(gain >= 0 ? AppTheme.GOOD : AppTheme.BAD);
            VBox plBox = new VBox(1, plAmountLabel, plPctLabel);
            plBox.setAlignment(Pos.CENTER_RIGHT);
            plBox.setPrefWidth(160);

            Button sellBtn = UIComponents.createTinyButton("Sell", false);
            final Stock finalStock = stock;
            sellBtn.setOnAction(e -> onOpenTradeDialog.accept("sell", finalStock));
            HBox actionsBox = new HBox(sellBtn);
            actionsBox.setAlignment(Pos.CENTER_RIGHT);
            actionsBox.setPrefWidth(70);

            row.getChildren().addAll(shareInfo, qtyLabel, avgLabel, nowLabel, plBox, actionsBox);
            tableBox.getChildren().add(row);
        }

        // Show message if no results match search
        if (matchCount == 0 && !searchQuery.isEmpty()) {
            Label noResultsLabel = new Label("No holdings match \"" + state.getSearchQuery() + "\"");
            noResultsLabel.setFont(Font.font("System", 12));
            noResultsLabel.setTextFill(AppTheme.MUTED2);
            leftCard.getChildren().addAll(header, noResultsLabel);
            return;
        }

        leftCard.getChildren().addAll(header, tableBox);
    }

    /**
     * Renders the right section of the portfolio view.
     * <p>
     * Displays a portfolio summary including:
     * - Total invested cost (sum of all purchase prices * quantities)
     * - Current holdings value (sum of all current prices * quantities)
     * - Unrealized profit/loss (holdings value - invested cost)
     * - Quick action buttons to navigate to Market or Transactions tabs
     * Summary statistics are calculated based on search-filtered shares.
     * Also includes information about Exchange.advance() and stock price history.
     * </p>
     */
    private void renderPortfolioRight() {
        VBox header = UIComponents.createCardHeader("Portfolio summary",
            "A status card you can review after each week.",
            UIComponents.createPill("Week " + state.getWeek(), false, false));

        String searchQuery = state.getSearchQuery().toLowerCase().trim();
        double invested = 0;
        double holdingsValue = 0;
        
        // Calculate stats for filtered shares only
        for (Share s : state.getPortfolio()) {
            Stock stock = s.getStock();
            String symbol = stock.getStockLabel().toLowerCase();
            String name = stock.getName().toLowerCase();
            
            // Filter by search query
            if (!searchQuery.isEmpty() && !symbol.contains(searchQuery) && !name.contains(searchQuery)) {
                continue;
            }
            
            invested += s.getPurchasePrice().multiply(s.getQuantity()).doubleValue();
            double currentPrice = stock.getSalesPrice().doubleValue();
            holdingsValue += currentPrice * s.getQuantity().doubleValue();
        }
        
        double unrealized = holdingsValue - invested;

        HBox metrics = new HBox(10);
        metrics.getChildren().addAll(
            UIComponents.createMetricBox("Invested cost", GameState.formatCurrency(invested)),
            UIComponents.createMetricBox("Holdings value", GameState.formatCurrency(holdingsValue)),
            UIComponents.createMetricBox("Unrealized P/L", GameState.formatCurrency(unrealized) + (unrealized >= 0 ? " ▲" : " ▼"))
        );

        VBox quickActions = UIComponents.createMetricBox("Quick actions", "");
        HBox buttons = new HBox(10);
        buttons.setPadding(new Insets(10, 0, 0, 0));
        Button marketBtn = UIComponents.createTinyButton("Go to Market", true);
        marketBtn.setOnAction(e -> onSetView.accept("market"));
        Button txBtn = UIComponents.createTinyButton("View Transactions", false);
        txBtn.setOnAction(e -> onSetView.accept("transactions"));
        buttons.getChildren().addAll(marketBtn, txBtn);
        quickActions.getChildren().add(buttons);
        VBox.setMargin(quickActions, new Insets(10, 0, 0, 0));

        Label hint = new Label("\"Advance week\" updates each Stock's sales price history.");
        hint.setWrapText(true);
        hint.setFont(Font.font("System", 12));
        hint.setTextFill(AppTheme.MUTED2);
        VBox.setMargin(hint, new Insets(10, 0, 0, 0));

        rightCard.getChildren().addAll(header, metrics, quickActions, hint);
    }

    // TRANSACTIONS

    /**
     * Renders the left section of the transactions view.
     * <p>
     * Displays a transaction archive in reverse chronological order (newest first) with columns for:
     * - Transaction type (BUY or SELL)
     * - Stock symbol
     * - Quantity traded
     * - Total transaction amount (including commissions/taxes)
     * - Week number when transaction occurred
     * Filters by the current search query (matches stock symbol, company name, or "buy"/"sell").
     * Shows empty state message if no transactions exist.
     * </p>
     */
    private void renderTransactionsLeft() {
        String searchQuery = state.getSearchQuery().toLowerCase().trim();

        List<Transaction> reversed = new ArrayList<>(state.getTransactions());
        Collections.reverse(reversed);

        List<Transaction> filtered = new ArrayList<>();
        for (Transaction tx : reversed) {
            String txType = tx instanceof Purchase ? "buy" : "sell";
            String symbol = tx.getShare().getStock().getStockLabel().toLowerCase();
            String name = tx.getShare().getStock().getName().toLowerCase();
            if (searchQuery.isEmpty()
                    || symbol.contains(searchQuery)
                    || name.contains(searchQuery)
                    || txType.contains(searchQuery)) {
                filtered.add(tx);
            }
        }

        VBox header = UIComponents.createCardHeader("Transaction archive",
            "Search by symbol, company name, or type (buy/sell).",
            UIComponents.createPill("Matches " + filtered.size(), false, false));

        if (state.getTransactions().isEmpty()) {
            Label emptyLabel = new Label("No transactions yet. Buy or sell from the Market tab.");
            emptyLabel.setFont(Font.font("System", 12));
            emptyLabel.setTextFill(AppTheme.MUTED2);
            leftCard.getChildren().addAll(header, emptyLabel);
            return;
        }

        if (filtered.isEmpty()) {
            Label noResultsLabel = new Label("No transactions match \"" + state.getSearchQuery() + "\"");
            noResultsLabel.setFont(Font.font("System", 12));
            noResultsLabel.setTextFill(AppTheme.MUTED2);
            leftCard.getChildren().addAll(header, noResultsLabel);
            return;
        }

        VBox tableBox = new VBox(8);

        HBox headerRow = new HBox();
        headerRow.setPadding(new Insets(0, 10, 6, 10));
        Label txStockHeader = UIComponents.createTableHeader("Stock", 100);
        HBox.setHgrow(txStockHeader, Priority.ALWAYS);
        txStockHeader.setMaxWidth(Double.MAX_VALUE);
        headerRow.getChildren().addAll(
            UIComponents.createTableHeader("Type", 80),
            txStockHeader,
            UIComponents.createTableHeader("Qty", 80, true),
            UIComponents.createTableHeader("Total", 120, true),
            UIComponents.createTableHeader("Week", 60, true)
        );
        tableBox.getChildren().add(headerRow);

        for (Transaction tx : filtered) {
            String txType = tx instanceof Purchase ? "BUY" : "SELL";
            HBox row = UIComponents.createTableRow();

            Label typeLabel = UIComponents.createPill(txType, txType.equals("BUY"), txType.equals("SELL"));
            HBox typeBox = new HBox(typeLabel);
            typeBox.setPrefWidth(80);

            Label symbolLabel = new Label(tx.getShare().getStock().getStockLabel());
            symbolLabel.setFont(Font.font("Monospace", 13));
            symbolLabel.setTextFill(AppTheme.TEXT);
            symbolLabel.setPrefWidth(100);
            symbolLabel.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(symbolLabel, Priority.ALWAYS);

            Label qtyLabel = new Label(String.valueOf(tx.getShare().getQuantity().intValue()));
            qtyLabel.setFont(Font.font("Monospace", 13));
            qtyLabel.setTextFill(AppTheme.TEXT);
            qtyLabel.setPrefWidth(80);
            qtyLabel.setAlignment(Pos.CENTER_RIGHT);

            Label totalLabel = new Label(GameState.formatCurrency(tx.getCalculator().calculateTotal().doubleValue()));
            totalLabel.setFont(Font.font("Monospace", 13));
            totalLabel.setTextFill(AppTheme.TEXT);
            totalLabel.setPrefWidth(120);
            totalLabel.setAlignment(Pos.CENTER_RIGHT);

            Label weekLabel = new Label(String.valueOf(tx.getWeek()));
            weekLabel.setFont(Font.font("Monospace", 13));
            weekLabel.setTextFill(AppTheme.TEXT);
            weekLabel.setPrefWidth(60);
            weekLabel.setAlignment(Pos.CENTER_RIGHT);

            row.getChildren().addAll(typeBox, symbolLabel, qtyLabel, totalLabel, weekLabel);
            tableBox.getChildren().add(row);
        }

        ScrollPane scrollPane = new ScrollPane(tableBox);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("modern-scroll");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        leftCard.getChildren().addAll(header, scrollPane);
    }

    /**
     * Renders the right section of the transactions view.
     * <p>
     * Displays transaction fees and activity summary including:
     * - Total number of purchases and sales
     * - Total transaction records count
     * - Total commission paid (from TransactionCalculator)
     * - Total tax paid (from TransactionCalculator)
     * - Current net worth
     * - Number of distinct weeks with trades
     * Data is sourced from TransactionArchive.
     * </p>
     */
    private void renderTransactionsRight() {
        long buys = 0, sells = 0;
        double totalCommission = 0, totalTax = 0;
        Set<Integer> weeks = new HashSet<>();

        for (Transaction t : state.getTransactions()) {
            if (t instanceof Purchase) buys++;
            else sells++;
            totalCommission += t.getCalculator().calculateCommission().doubleValue();
            totalTax += t.getCalculator().calculateTax().doubleValue();
            weeks.add(t.getWeek());
        }

        VBox header = UIComponents.createCardHeader("Fees & activity",
            "Commission and tax totals from TransactionCalculator.",
            UIComponents.createPill("Weeks " + weeks.size(), false, false));

        HBox metrics1 = new HBox(10);
        metrics1.getChildren().addAll(
            UIComponents.createMetricBox("Purchases", String.valueOf(buys)),
            UIComponents.createMetricBox("Sales", String.valueOf(sells)),
            UIComponents.createMetricBox("Total records", String.valueOf(state.getTransactions().size()))
        );

        HBox metrics2 = new HBox(10);
        VBox.setMargin(metrics2, new Insets(10, 0, 0, 0));
        metrics2.getChildren().addAll(
            UIComponents.createMetricBox("Commission paid", GameState.formatCurrency(totalCommission)),
            UIComponents.createMetricBox("Tax paid", GameState.formatCurrency(totalTax)),
            UIComponents.createMetricBox("Net worth", GameState.formatCurrency(state.calculateNetWorth()))
        );

        Label hint = new Label("Distinct weeks with trades: " + weeks.size() + ". Data sourced from TransactionArchive.");
        hint.setWrapText(true);
        hint.setFont(Font.font("System", 12));
        hint.setTextFill(AppTheme.MUTED2);
        VBox.setMargin(hint, new Insets(10, 0, 0, 0));

        rightCard.getChildren().addAll(header, metrics1, metrics2, hint);
    }
}
