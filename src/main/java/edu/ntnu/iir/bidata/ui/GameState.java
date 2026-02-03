package edu.ntnu.iir.bidata.ui;

import java.util.*;

/**
 * Manages the UI state for the application.
 * Business logic is commented out - uses MockData for UI demonstration.
 * 
 * TODO: Replace MockData references with your actual entity classes:
 * - Player
 * - Stock
 * - Share
 * - Transaction
 */
public class GameState {
    
    private int week = 1;
    private String currentView = "dashboard";
    private String searchQuery = "";
    private String playerName;
    
    // Using MockData instead of entity classes
    private List<MockData.StockData> stocks;
    private List<MockData.ShareData> portfolio;
    private List<MockData.TransactionData> transactions;
    private double cash;
    
    public GameState() {
        // Load mock data
        stocks = new ArrayList<>(MockData.getStocks());
        portfolio = new ArrayList<>(MockData.getPortfolio());
        transactions = new ArrayList<>(MockData.getTransactions());
        cash = MockData.getCash();
        playerName = MockData.getPlayerName();
    }
    
    // ==================== GETTERS ====================
    
    public int getWeek() { return week; }
    public String getExchangeName() { return MockData.getExchangeName(); }
    public String getPlayerName() { return playerName; }
    public double getStartingMoney() { return MockData.getStartingMoney(); }
    public double getCash() { return cash; }
    public List<MockData.StockData> getStocks() { return stocks; }
    public List<MockData.ShareData> getPortfolio() { return portfolio; }
    public List<MockData.TransactionData> getTransactions() { return transactions; }
    public String getCurrentView() { return currentView; }
    public String getSearchQuery() { return searchQuery; }
    
    // ==================== SETTERS ====================
    
    public void setCurrentView(String view) { this.currentView = view; }
    public void setSearchQuery(String query) { this.searchQuery = query; }
    public void setPlayerName(String name) { this.playerName = name; }
    public void setCash(double cash) { this.cash = cash; }
    
    // ==================== UI ACTIONS (Mock implementations) ====================
    
    /**
     * Advances the game to the next week and updates stock prices (mock).
     */
    public void advanceWeek() {
        week++;
        Random random = new Random();
        
        // Mock price updates
        for (MockData.StockData stock : stocks) {
            double change = (random.nextDouble() * 0.10) - 0.05; // -5% to +5%
            stock.delta = change;
            stock.price = Math.max(0.10, stock.price * (1 + change));
        }
    }
    
    /**
     * Mock liquidate all holdings.
     */
    public boolean liquidateAll() {
        if (portfolio.isEmpty()) {
            return false;
        }
        
        // Mock: just add some cash and clear portfolio
        for (MockData.ShareData share : portfolio) {
            MockData.StockData stock = findStock(share.symbol);
            if (stock != null) {
                double value = stock.price * share.quantity * 0.99; // 1% fee
                cash += value;
                transactions.add(new MockData.TransactionData("SELL", share.symbol, share.quantity, week, value, value * 0.01, 0));
            }
        }
        portfolio.clear();
        return true;
    }
    
    /**
     * Mock buy stock.
     */
    public boolean buyStock(MockData.StockData stock, int quantity) {
        double gross = stock.price * quantity;
        double commission = gross * 0.005;
        double total = gross + commission;
        
        if (cash < total) {
            return false;
        }
        
        cash -= total;
        portfolio.add(new MockData.ShareData(stock.symbol, quantity, stock.price));
        transactions.add(new MockData.TransactionData("BUY", stock.symbol, quantity, week, total, commission, 0));
        return true;
    }
    
    /**
     * Mock sell stock.
     */
    public boolean sellStock(MockData.StockData stock, int quantity) {
        MockData.ShareData holding = findHolding(stock.symbol);
        if (holding == null || quantity > holding.quantity) {
            return false;
        }
        
        double gross = stock.price * quantity;
        double commission = gross * 0.01;
        double profit = (stock.price - holding.purchasePrice) * quantity - commission;
        double tax = Math.max(0, profit) * 0.30;
        double total = gross - commission - tax;
        
        cash += total;
        holding.quantity -= quantity;
        if (holding.quantity == 0) {
            portfolio.remove(holding);
        }
        transactions.add(new MockData.TransactionData("SELL", stock.symbol, quantity, week, total, commission, tax));
        return true;
    }
    
    // ==================== UTILITY METHODS ====================
    
    /**
     * Calculates the total net worth (cash + holdings value).
     */
    public double calculateNetWorth() {
        double holdingsValue = 0;
        for (MockData.ShareData share : portfolio) {
            MockData.StockData stock = findStock(share.symbol);
            if (stock != null) {
                holdingsValue += stock.price * share.quantity;
            }
        }
        return cash + holdingsValue;
    }
    
    /**
     * Gets stocks filtered by search query.
     */
    public List<MockData.StockData> getFilteredStocks() {
        if (searchQuery.isEmpty()) {
            return stocks;
        }
        String query = searchQuery.toLowerCase();
        List<MockData.StockData> filtered = new ArrayList<>();
        for (MockData.StockData s : stocks) {
            if (s.symbol.toLowerCase().contains(query) || s.company.toLowerCase().contains(query)) {
                filtered.add(s);
            }
        }
        return filtered;
    }
    
    /**
     * Gets top winners and losers.
     */
    public Map<String, List<MockData.StockData>> getMovers() {
        List<MockData.StockData> sorted = new ArrayList<>(stocks);
        sorted.sort((a, b) -> Double.compare(b.delta, a.delta));
        
        List<MockData.StockData> winners = new ArrayList<>();
        List<MockData.StockData> losers = new ArrayList<>();
        
        for (MockData.StockData s : sorted) {
            if (s.delta >= 0) winners.add(s);
            else losers.add(s);
        }
        
        // Sort losers by most negative first
        losers.sort((a, b) -> Double.compare(a.delta, b.delta));
        
        Map<String, List<MockData.StockData>> result = new HashMap<>();
        result.put("winners", winners);
        result.put("losers", losers);
        return result;
    }
    
    /**
     * Finds a stock by symbol.
     */
    public MockData.StockData findStock(String symbol) {
        for (MockData.StockData s : stocks) {
            if (s.symbol.equals(symbol)) return s;
        }
        return null;
    }
    
    /**
     * Finds a holding by symbol.
     */
    public MockData.ShareData findHolding(String symbol) {
        for (MockData.ShareData s : portfolio) {
            if (s.symbol.equals(symbol)) return s;
        }
        return null;
    }
    
    // Formatting utilities (delegate to MockData)
    public static String formatCurrency(double value) {
        return MockData.formatCurrency(value);
    }
    
    public static String formatPercent(double value) {
        return MockData.formatPercent(value);
    }
}

