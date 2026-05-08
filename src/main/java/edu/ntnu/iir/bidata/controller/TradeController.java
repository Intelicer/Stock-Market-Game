package edu.ntnu.iir.bidata.controller;

import edu.ntnu.iir.bidata.ui.GameState;
import edu.ntnu.iir.bidata.ui.MockData;

/**
 * Controller for trading operations (buy/sell stocks).
 * Handles trade validation, execution, and fee calculations.
 * 
 * TODO: Replace with actual backend service calls for:
 * - Executing real trades
 * - Fetching real-time prices
 * - Validating trading rules
 */
public class TradeController {
    
    private GameState gameState;
    
    // Commission rates
    private static final double BUY_COMMISSION_RATE = 0.005;  // 0.5%
    private static final double SELL_COMMISSION_RATE = 0.01;  // 1%
    private static final double PROFIT_TAX_RATE = 0.30;       // 30%
    
    /**
     * Creates a new TradeController with the specified game state.
     * 
     * @param gameState the game state to use for trades
     */
    public TradeController(GameState gameState) {
        this.gameState = gameState;
    }
    
    /**
     * Sets the game state for this controller.
     * 
     * @param gameState the new game state
     */
    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }
    
    /**
     * Result object for trade operations.
     */
    public static class TradeResult {
        private final boolean success;
        private final String message;
        private final double totalAmount;
        private final double commission;
        private final double tax;
        
        public TradeResult(boolean success, String message, double totalAmount, double commission, double tax) {
            this.success = success;
            this.message = message;
            this.totalAmount = totalAmount;
            this.commission = commission;
            this.tax = tax;
        }
        
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public double getTotalAmount() { return totalAmount; }
        public double getCommission() { return commission; }
        public double getTax() { return tax; }
    }
    
    /**
     * Result object for trade cost/revenue calculations.
     */
    public static class TradeCalculation {
        private final double grossAmount;
        private final double commission;
        private final double tax;
        private final double totalAmount;
        
        public TradeCalculation(double grossAmount, double commission, double tax, double totalAmount) {
            this.grossAmount = grossAmount;
            this.commission = commission;
            this.tax = tax;
            this.totalAmount = totalAmount;
        }
        
        public double getGrossAmount() { return grossAmount; }
        public double getCommission() { return commission; }
        public double getTax() { return tax; }
        public double getTotalAmount() { return totalAmount; }
    }
    
    /**
     * Calculates the cost of buying a stock.
     * 
     * @param stock the stock to buy
     * @param quantity the quantity to buy
     * @return the trade calculation with costs
     */
    public TradeCalculation calculateBuyCost(MockData.StockData stock, int quantity) {
        double gross = stock.price * quantity;
        double commission = gross * BUY_COMMISSION_RATE;
        double total = gross + commission;
        
        return new TradeCalculation(gross, commission, 0, total);
    }
    
    /**
     * Calculates the revenue from selling a stock.
     * 
     * @param stock the stock to sell
     * @param quantity the quantity to sell
     * @return the trade calculation with revenue
     */
    public TradeCalculation calculateSellRevenue(MockData.StockData stock, int quantity) {
        MockData.ShareData holding = findHolding(stock.symbol);
        double purchasePrice = holding != null ? holding.purchasePrice : stock.price;
        
        double gross = stock.price * quantity;
        double commission = gross * SELL_COMMISSION_RATE;
        double profit = (stock.price - purchasePrice) * quantity - commission;
        double tax = Math.max(0, profit) * PROFIT_TAX_RATE;
        double total = gross - commission - tax;
        
        return new TradeCalculation(gross, commission, tax, total);
    }
    
    /**
     * Validates if a buy order can be executed.
     * 
     * @param stock the stock to buy
     * @param quantity the quantity to buy
     * @return error message or null if valid
     */
    public String validateBuyOrder(MockData.StockData stock, int quantity) {
        if (gameState == null) {
            return "Game state not initialized";
        }
        if (stock == null) {
            return "Invalid stock";
        }
        if (quantity <= 0) {
            return "Quantity must be positive";
        }
        
        TradeCalculation calc = calculateBuyCost(stock, quantity);
        if (gameState.getCash() < calc.getTotalAmount()) {
            return "Insufficient funds. You need " + GameState.formatCurrency(calc.getTotalAmount()) + 
                   " but only have " + GameState.formatCurrency(gameState.getCash());
        }
        
        return null; // Valid
    }
    
    /**
     * Validates if a sell order can be executed.
     * 
     * @param stock the stock to sell
     * @param quantity the quantity to sell
     * @return error message or null if valid
     */
    public String validateSellOrder(MockData.StockData stock, int quantity) {
        if (gameState == null) {
            return "Game state not initialized";
        }
        if (stock == null) {
            return "Invalid stock";
        }
        if (quantity <= 0) {
            return "Quantity must be positive";
        }
        
        MockData.ShareData holding = findHolding(stock.symbol);
        if (holding == null) {
            return "You don't own any shares of " + stock.symbol;
        }
        if (quantity > holding.quantity) {
            return "You only own " + holding.quantity + " shares of " + stock.symbol;
        }
        
        return null; // Valid
    }
    
    /**
     * Executes a buy order.
     * 
     * @param stock the stock to buy
     * @param quantity the quantity to buy
     * @return the trade result
     */
    public TradeResult executeBuy(MockData.StockData stock, int quantity) {
        String validationError = validateBuyOrder(stock, quantity);
        if (validationError != null) {
            return new TradeResult(false, validationError, 0, 0, 0);
        }
        
        // TODO: Replace with backend call to:
        // 1. Execute buy order on server
        // 2. Record transaction
        // 3. Update portfolio
        // Example: return tradingService.executeBuy(sessionId, stock.symbol, quantity);
        
        TradeCalculation calc = calculateBuyCost(stock, quantity);
        boolean success = gameState.buyStock(stock, quantity);
        
        if (success) {
            return new TradeResult(true, 
                "Successfully bought " + quantity + " shares of " + stock.symbol,
                calc.getTotalAmount(), calc.getCommission(), 0);
        } else {
            return new TradeResult(false, "Buy order failed", 0, 0, 0);
        }
    }
    
    /**
     * Executes a sell order.
     * 
     * @param stock the stock to sell
     * @param quantity the quantity to sell
     * @return the trade result
     */
    public TradeResult executeSell(MockData.StockData stock, int quantity) {
        String validationError = validateSellOrder(stock, quantity);
        if (validationError != null) {
            return new TradeResult(false, validationError, 0, 0, 0);
        }
        
        // TODO: Replace with backend call to:
        // 1. Execute sell order on server
        // 2. Record transaction with tax calculation
        // 3. Update portfolio
        // Example: return tradingService.executeSell(sessionId, stock.symbol, quantity);
        
        TradeCalculation calc = calculateSellRevenue(stock, quantity);
        boolean success = gameState.sellStock(stock, quantity);
        
        if (success) {
            return new TradeResult(true,
                "Successfully sold " + quantity + " shares of " + stock.symbol,
                calc.getTotalAmount(), calc.getCommission(), calc.getTax());
        } else {
            return new TradeResult(false, "Sell order failed", 0, 0, 0);
        }
    }
    
    /**
     * Finds a holding in the portfolio by symbol.
     * 
     * @param symbol the stock symbol
     * @return the holding or null if not found
     */
    public MockData.ShareData findHolding(String symbol) {
        return gameState != null ? gameState.findHolding(symbol) : null;
    }
    
    /**
     * Finds a stock in the market by symbol.
     * 
     * @param symbol the stock symbol
     * @return the stock or null if not found
     */
    public MockData.StockData findStock(String symbol) {
        return gameState != null ? gameState.findStock(symbol) : null;
    }
    
    /**
     * Gets the current buy commission rate.
     * 
     * @return the buy commission rate (e.g., 0.005 for 0.5%)
     */
    public static double getBuyCommissionRate() {
        return BUY_COMMISSION_RATE;
    }
    
    /**
     * Gets the current sell commission rate.
     * 
     * @return the sell commission rate (e.g., 0.01 for 1%)
     */
    public static double getSellCommissionRate() {
        return SELL_COMMISSION_RATE;
    }
    
    /**
     * Gets the current profit tax rate.
     * 
     * @return the profit tax rate (e.g., 0.30 for 30%)
     */
    public static double getProfitTaxRate() {
        return PROFIT_TAX_RATE;
    }
}
