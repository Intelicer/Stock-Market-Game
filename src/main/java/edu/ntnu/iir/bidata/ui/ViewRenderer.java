package edu.ntnu.iir.bidata.ui;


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

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;


/**
 * Renders the different views (dashboard, market, portfolio, transactions).
 * Uses MockData types for UI demonstration.
 */
public class ViewRenderer {
    
    private final GameState state;
    private final VBox leftCard;
    private final VBox rightCard;
    private final Runnable onRender;
    private final BiConsumer<String, MockData.StockData> onOpenTradeDialog;
    private final Consumer<String> onSetView;
    
    public ViewRenderer(GameState state, VBox leftCard, VBox rightCard, 
                        Runnable onRender,
                        java.util.function.BiConsumer<String, MockData.StockData> onOpenTradeDialog,
                        java.util.function.Consumer<String> onSetView) {
        this.state = state;
        this.leftCard = leftCard;
        this.rightCard = rightCard;
        this.onRender = onRender;
        this.onOpenTradeDialog = onOpenTradeDialog;
        this.onSetView = onSetView;
    }
    
    /**
     * Renders the current view based on state.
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
    
    // ==================== DASHBOARD ====================
    
    private void renderDashboardLeft() {
        VBox header = UIComponents.createCardHeader("Market movers", 
            "Top weekly performers. Prices update when you advance the week.",
            UIComponents.createPill("Week " + state.getWeek(), false, false));
        
        VBox tableBox = new VBox(8);
        
        HBox headerRow = new HBox();
        headerRow.setPadding(new Insets(0, 10, 6, 10));
        headerRow.getChildren().addAll(
            UIComponents.createTableHeader("Stock", 250),
            UIComponents.createTableHeader("Price", 100, true),
            UIComponents.createTableHeader("Δ week", 100, true),
            UIComponents.createTableHeader("Action", 80, true)
        );
        tableBox.getChildren().add(headerRow);
        
        List<MockData.StockData> winners = state.getMovers().get("winners");
        for (int i = 0; i < Math.min(4, winners.size()); i++) {
            MockData.StockData stock = winners.get(i);
            double price = stock.price;
            double delta = stock.delta;
            
            HBox row = UIComponents.createTableRow();
            
            VBox stockInfo = new VBox(2);
            Label symbolLabel = new Label(stock.symbol + " - " + stock.company);
            symbolLabel.setFont(Font.font("Monospace", 13));
            symbolLabel.setTextFill(AppTheme.TEXT);
            Label exchangeLabel = new Label("Listed on " + state.getExchangeName());
            exchangeLabel.setFont(Font.font("System", 11));
            exchangeLabel.setTextFill(AppTheme.MUTED2);
            stockInfo.getChildren().addAll(symbolLabel, exchangeLabel);
            stockInfo.setPrefWidth(250);
            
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
            final MockData.StockData finalStock = stock;
            buyBtn.setOnAction(e -> onOpenTradeDialog.accept("buy", finalStock));
            HBox actionsBox = new HBox(buyBtn);
            actionsBox.setAlignment(Pos.CENTER_RIGHT);
            actionsBox.setPrefWidth(80);
            
            
            row.getChildren().addAll(stockInfo, priceLabel, deltaBox, actionsBox);
            tableBox.getChildren().add(row);
        }
        
        leftCard.getChildren().addAll(header, tableBox);

    }
    
    private void renderDashboardRight() {
        HBox tabs = new HBox(8);
        tabs.setPadding(new Insets(6));
        tabs.setStyle(AppTheme.getTabsContainerStyle());
        
        Button overviewTab = UIComponents.createTabButton("Overview", true);
        Button statsTab = UIComponents.createTabButton("Stats", false);
        tabs.getChildren().addAll(overviewTab, statsTab);
        
        VBox header = UIComponents.createCardHeader("Player snapshot", 
            "Cash, holdings value, and net performance since week 1.", tabs);
        
        double holdingsValue = state.calculateNetWorth() - state.getCash();
        double pnl = state.calculateNetWorth() - state.getStartingMoney();
        double pnlPct = pnl / state.getStartingMoney();
        
        HBox metrics1 = new HBox(10);
        metrics1.getChildren().addAll(
            UIComponents.createMetricBox("Cash", GameState.formatCurrency(state.getCash())),
            UIComponents.createMetricBox("Holdings value", GameState.formatCurrency(holdingsValue)),
            UIComponents.createMetricBox("Net worth", GameState.formatCurrency(state.calculateNetWorth()))
        );
        
        Map<String, List<MockData.StockData>> movers = state.getMovers();
        MockData.StockData winner = movers.get("winners").isEmpty() ? null : movers.get("winners").get(0);
        MockData.StockData loser = movers.get("losers").isEmpty() ? null : movers.get("losers").get(0);
        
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
            UIComponents.createMetricBox("Top winner", winner != null ? winner.symbol + " (" + GameState.formatPercent(winner.delta) + ")" : "-"),
            UIComponents.createMetricBox("Top loser", loser != null ? loser.symbol + " (" + GameState.formatPercent(loser.delta) + ")" : "-")
        );
        
        Label hint = new Label("Tip: this mock uses simplified calculator rules (buy: 0.5% commission; sell: 1% commission + 30% tax on profit). " +
                              "Hook these cards up to your real TransactionCalculator classes when you build the actual app.");
        hint.setWrapText(true);
        hint.setFont(Font.font("System", 12));
        hint.setTextFill(AppTheme.MUTED2);
        VBox.setMargin(hint, new Insets(12, 0, 0, 0));
        
        rightCard.getChildren().addAll(header, metrics1, metrics2, hint);
    }
    
    // ==================== MARKET ====================
    
    private void renderMarketLeft() {
        List<MockData.StockData> filtered = state.getFilteredStocks();
        
        VBox header = UIComponents.createCardHeader("Listed stocks", 
            "Search checks both symbol and company name.",
            UIComponents.createPill("Matches " + filtered.size(), false, false));
        
        VBox tableBox = new VBox(8);
        
        HBox headerRow = new HBox();
        headerRow.setPadding(new Insets(0, 10, 6, 10));
        headerRow.getChildren().addAll(
            UIComponents.createTableHeader("Symbol", 80),
            UIComponents.createTableHeader("Company", 150),
            UIComponents.createTableHeader("Price", 100, true),
            UIComponents.createTableHeader("Δ week", 100, true),
            UIComponents.createTableHeader("Trade", 120, true)
        );
        tableBox.getChildren().add(headerRow);
        
        for (MockData.StockData stock : filtered) {
            double price = stock.price;
            double delta = stock.delta;
            
            HBox row = UIComponents.createTableRow();
            
            Label symbolLabel = new Label(stock.symbol);
            symbolLabel.setFont(Font.font("Monospace", 13));
            symbolLabel.setTextFill(AppTheme.TEXT);
            symbolLabel.setPrefWidth(80);
            
            Label companyLabel = new Label(stock.company);
            companyLabel.setFont(Font.font("System", 13));
            companyLabel.setTextFill(AppTheme.TEXT);
            companyLabel.setPrefWidth(150);
            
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
            final MockData.StockData finalStock = stock;
            buyBtn.setOnAction(e -> onOpenTradeDialog.accept("buy", finalStock));
            sellBtn.setOnAction(e -> onOpenTradeDialog.accept("sell", finalStock));
            actionsBox.getChildren().addAll(buyBtn, sellBtn);
            
            row.getChildren().addAll(symbolLabel, companyLabel, priceLabel, deltaBox, actionsBox);
            tableBox.getChildren().add(row);
        }
        
        ScrollPane scrollPane = new ScrollPane(tableBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        leftCard.getChildren().addAll(header, scrollPane);
    }
    
    private void renderMarketRight() {
        VBox header = UIComponents.createCardHeader("Market signals", 
            "A compact view for \"winners and losers\".",
            UIComponents.createPill("Demo feed", false, false));
        
        Map<String, List<MockData.StockData>> movers = state.getMovers();
        
        VBox winnersSection = createMoversSection("Top winners", "Weekly percentage change.", 
            movers.get("winners").subList(0, Math.min(3, movers.get("winners").size())), true);
        
        VBox losersSection = createMoversSection("Top losers", "Weekly percentage change.", 
            movers.get("losers").subList(0, Math.min(3, movers.get("losers").size())), false);
        
        Label hint = new Label("In your real solution, this panel could pull statistics from price history and transactions.");
        hint.setWrapText(true);
        hint.setFont(Font.font("System", 12));
        hint.setTextFill(AppTheme.MUTED2);
        VBox.setMargin(hint, new Insets(10, 0, 0, 0));
        
        rightCard.getChildren().addAll(header, winnersSection, losersSection, hint);
    }
    
    private VBox createMoversSection(String title, String subtitle, List<MockData.StockData> stocks, boolean isWinner) {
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
            for (MockData.StockData stock : stocks) {
                HBox item = new HBox();
                item.setAlignment(Pos.CENTER_LEFT);
                item.setPadding(new Insets(12));
                item.setStyle(AppTheme.getMoversItemStyle());
                
                VBox info = new VBox(2);
                Label symbolLabel = new Label(stock.symbol + " - " + stock.company);
                symbolLabel.setFont(Font.font("Monospace", 13));
                symbolLabel.setTextFill(AppTheme.TEXT);
                Label priceLabel = new Label(GameState.formatCurrency(stock.price) + " now");
                priceLabel.setFont(Font.font("System", 11));
                priceLabel.setTextFill(AppTheme.MUTED2);
                info.getChildren().addAll(symbolLabel, priceLabel);
                HBox.setHgrow(info, Priority.ALWAYS);
                
                double delta = stock.delta;
                Label pill = UIComponents.createPill((delta >= 0 ? "▲ " : "▼ ") + GameState.formatPercent(delta), isWinner, !isWinner);
                
                item.getChildren().addAll(info, pill);
                section.getChildren().add(item);
            }
        }
        
        return section;
    }
    
    // ==================== PORTFOLIO ====================
    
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
        headerRow.getChildren().addAll(
            UIComponents.createTableHeader("Share", 180),
            UIComponents.createTableHeader("Qty", 60, true),
            UIComponents.createTableHeader("Avg buy", 90, true),
            UIComponents.createTableHeader("Now", 90, true),
            UIComponents.createTableHeader("P/L", 120, true),
            UIComponents.createTableHeader("Action", 70, true)
        );
        tableBox.getChildren().add(headerRow);
        
        for (MockData.ShareData share : state.getPortfolio()) {
            MockData.StockData stock = state.findStock(share.symbol);
            double currentPrice = stock.price;
            double value = currentPrice * share.quantity;
            double cost = share.purchasePrice * share.quantity;
            double gain = value - cost;
            double gainPct = gain / cost;
            
            HBox row = UIComponents.createTableRow();
            
            VBox shareInfo = new VBox(2);
            Label symbolLabel = new Label(share.symbol + " - " + stock.company);
            symbolLabel.setFont(Font.font("Monospace", 13));
            symbolLabel.setTextFill(AppTheme.TEXT);
            Label valueLabel = new Label("Value: " + GameState.formatCurrency(value));
            valueLabel.setFont(Font.font("System", 11));
            valueLabel.setTextFill(AppTheme.MUTED2);
            shareInfo.getChildren().addAll(symbolLabel, valueLabel);
            shareInfo.setPrefWidth(180);
            
            Label qtyLabel = new Label(String.valueOf(share.quantity));
            qtyLabel.setFont(Font.font("Monospace", 13));
            qtyLabel.setTextFill(AppTheme.TEXT);
            qtyLabel.setPrefWidth(60);
            qtyLabel.setAlignment(Pos.CENTER_RIGHT);
            
            Label avgLabel = new Label(GameState.formatCurrency(share.purchasePrice));
            avgLabel.setFont(Font.font("Monospace", 13));
            avgLabel.setTextFill(AppTheme.TEXT);
            avgLabel.setPrefWidth(90);
            avgLabel.setAlignment(Pos.CENTER_RIGHT);
            
            Label nowLabel = new Label(GameState.formatCurrency(currentPrice));
            nowLabel.setFont(Font.font("Monospace", 13));
            nowLabel.setTextFill(AppTheme.TEXT);
            nowLabel.setPrefWidth(90);
            nowLabel.setAlignment(Pos.CENTER_RIGHT);
            
            Label plLabel = UIComponents.createPill((gain >= 0 ? "▲ " : "▼ ") + GameState.formatCurrency(Math.abs(gain)) + " (" + GameState.formatPercent(gainPct) + ")", 
                                       gain >= 0, gain < 0);
            HBox plBox = new HBox(plLabel);
            plBox.setAlignment(Pos.CENTER_RIGHT);
            plBox.setPrefWidth(120);
            
            Button sellBtn = UIComponents.createTinyButton("Sell", false);
            final MockData.StockData finalStock = stock;
            sellBtn.setOnAction(e -> onOpenTradeDialog.accept("sell", finalStock));
            HBox actionsBox = new HBox(sellBtn);
            actionsBox.setAlignment(Pos.CENTER_RIGHT);
            actionsBox.setPrefWidth(70);
            
            row.getChildren().addAll(shareInfo, qtyLabel, avgLabel, nowLabel, plBox, actionsBox);
            tableBox.getChildren().add(row);
        }
        
        leftCard.getChildren().addAll(header, tableBox);
    }
    
    private void renderPortfolioRight() {
        VBox header = UIComponents.createCardHeader("Portfolio summary", 
            "A \"status\" card you can show after each week.",
            UIComponents.createPill("Week " + state.getWeek(), false, false));
        
        double holdingsValue = state.calculateNetWorth() - state.getCash();
        double invested = 0;
        for (MockData.ShareData s : state.getPortfolio()) {
            invested += s.purchasePrice * s.quantity;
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
        
        Label hint = new Label("In the real assignment, \"advance week\" updates each Stock's sales price.");
        hint.setWrapText(true);
        hint.setFont(Font.font("System", 12));
        hint.setTextFill(AppTheme.MUTED2);
        VBox.setMargin(hint, new Insets(10, 0, 0, 0));
        
        rightCard.getChildren().addAll(header, metrics, quickActions, hint);
    }
    
    // ==================== TRANSACTIONS ====================
    
    private void renderTransactionsLeft() {
        VBox header = UIComponents.createCardHeader("Transaction archive", 
            "Purchase & Sale entries, each tied to a week.",
            UIComponents.createPill("Records " + state.getTransactions().size(), false, false));
        
        if (state.getTransactions().isEmpty()) {
            Label emptyLabel = new Label("No transactions yet. Buy or sell from the Market tab.");
            emptyLabel.setFont(Font.font("System", 12));
            emptyLabel.setTextFill(AppTheme.MUTED2);
            leftCard.getChildren().addAll(header, emptyLabel);
            return;
        }
        
        VBox tableBox = new VBox(8);
        
        HBox headerRow = new HBox();
        headerRow.setPadding(new Insets(0, 10, 6, 10));
        headerRow.getChildren().addAll(
            UIComponents.createTableHeader("Type", 80),
            UIComponents.createTableHeader("Stock", 100),
            UIComponents.createTableHeader("Qty", 80, true),
            UIComponents.createTableHeader("Total", 120, true),
            UIComponents.createTableHeader("Week", 60, true)
        );
        tableBox.getChildren().add(headerRow);
        
        List<MockData.TransactionData> reversed = new ArrayList<>(state.getTransactions());
        Collections.reverse(reversed);
        
        for (MockData.TransactionData tx : reversed) {
            HBox row = UIComponents.createTableRow();
            
            Label typeLabel = UIComponents.createPill(tx.type, tx.type.equals("BUY"), tx.type.equals("SELL"));
            HBox typeBox = new HBox(typeLabel);
            typeBox.setPrefWidth(80);
            
            Label symbolLabel = new Label(tx.symbol);
            symbolLabel.setFont(Font.font("Monospace", 13));
            symbolLabel.setTextFill(AppTheme.TEXT);
            symbolLabel.setPrefWidth(100);
            
            Label qtyLabel = new Label(String.valueOf(tx.quantity));
            qtyLabel.setFont(Font.font("Monospace", 13));
            qtyLabel.setTextFill(AppTheme.TEXT);
            qtyLabel.setPrefWidth(80);
            qtyLabel.setAlignment(Pos.CENTER_RIGHT);
            
            Label totalLabel = new Label(GameState.formatCurrency(tx.total));
            totalLabel.setFont(Font.font("Monospace", 13));
            totalLabel.setTextFill(AppTheme.TEXT);
            totalLabel.setPrefWidth(120);
            totalLabel.setAlignment(Pos.CENTER_RIGHT);
            
            Label weekLabel = new Label(String.valueOf(tx.week));
            weekLabel.setFont(Font.font("Monospace", 13));
            weekLabel.setTextFill(AppTheme.TEXT);
            weekLabel.setPrefWidth(60);
            weekLabel.setAlignment(Pos.CENTER_RIGHT);
            
            row.getChildren().addAll(typeBox, symbolLabel, qtyLabel, totalLabel, weekLabel);
            tableBox.getChildren().add(row);
        }
        
        leftCard.getChildren().addAll(header, tableBox);
    }
    
    private void renderTransactionsRight() {
        long buys = 0, sells = 0;
        double totalCommission = 0, totalTax = 0;
        Set<Integer> weeks = new HashSet<>();
        
        for (MockData.TransactionData t : state.getTransactions()) {
            if (t.type.equals("BUY")) buys++;
            else sells++;
            totalCommission += t.commission;
            totalTax += t.tax;
            weeks.add(t.week);
        }
        
        VBox header = UIComponents.createCardHeader("Fees & activity", 
            "A compact analytics panel for your report screenshots.",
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
        
        Label hint = new Label("This is where you could add \"count distinct weeks\" and other archive queries.");
        hint.setWrapText(true);
        hint.setFont(Font.font("System", 12));
        hint.setTextFill(AppTheme.MUTED2);
        VBox.setMargin(hint, new Insets(10, 0, 0, 0));
        
        rightCard.getChildren().addAll(header, metrics1, metrics2, hint);
    }
}
