package edu.ntnu.iir.bidata.controller;

import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.model.calculator.PurchaseCalculator;
import edu.ntnu.iir.bidata.model.calculator.SaleCalculator;
import edu.ntnu.iir.bidata.util.FormatUtils;

import java.math.BigDecimal;

/**
 * Controller for trading operations (buy/sell stocks).
 * Delegates execution to GameState, which uses Exchange and Player.
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class TradeController {

  private GameState gameState;

  /**
   * Constructs a TradeController with the given GameState.
   *
   * @param gameState the game state to use for trade operations
   */
  public TradeController(GameState gameState) {
    this.gameState = gameState;
  }

  /**
   * Sets or updates the GameState used for trade operations.
   *
   * @param gameState the new game state
   */
  public void setGameState(GameState gameState) {
    this.gameState = gameState;
  }

  /**
   * Result object for trade cost/revenue calculations.
   */
  public static class TradeCalculation {
    private final double grossAmount;
    private final double commission;
    private final double tax;
    private final double totalAmount;

    /**
     * Constructs a TradeCalculation with the specified values.
     *
     * @param grossAmount the gross amount
     * @param commission the commission fee
     * @param tax the tax amount
     * @param totalAmount the total amount
     */
    public TradeCalculation(double grossAmount, double commission, double tax, double totalAmount) {
      this.grossAmount = grossAmount;
      this.commission = commission;
      this.tax = tax;
      this.totalAmount = totalAmount;
    }

    /**
     * Returns the gross amount (price × quantity without fees).
     *
     * @return the gross amount
     */
    public double getGrossAmount() {
      return grossAmount;
    }

    /**
     * Returns the commission fee for this trade.
     *
     * @return the commission amount
     */
    public double getCommission() {
      return commission;
    }

    /**
     * Returns the tax amount for this trade (applicable to sales).
     *
     * @return the tax amount
     */
    public double getTax() {
      return tax;
    }

    /**
     * Returns the total amount (gross ± fees).
     *
     * @return the total amount
     */
    public double getTotalAmount() {
      return totalAmount;
    }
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

    /**
     * Constructs a TradeResult with the specified values.
     *
     * @param success whether the trade was successful
     * @param message the result message
     * @param totalAmount the total amount
     * @param commission the commission fee
     * @param tax the tax amount
     */
    public TradeResult(boolean success, String message, double totalAmount, double commission, double tax) {
      this.success = success;
      this.message = message;
      this.totalAmount = totalAmount;
      this.commission = commission;
      this.tax = tax;
    }

    /**
     * Checks if the trade result was successful.
     *
     * @return true if the trade succeeded
     */
    public boolean isSuccess() {
      return success;
    }

    /**
     * Returns the message associated with the trade result.
     *
     * @return the message (error message if failed, confirmation if succeeded)
     */
    public String getMessage() {
      return message;
    }

    /**
     * Returns the total amount from the trade result.
     *
     * @return the total amount
     */
    public double getTotalAmount() {
      return totalAmount;
    }

    /**
     * Returns the commission from the trade result.
     *
     * @return the commission amount
     */
    public double getCommission() {
      return commission;
    }

    /**
     * Returns the tax from the trade result.
     *
     * @return the tax amount
     */
    public double getTax() {
      return tax;
    }
  }

  /**
   * Calculates the cost of buying a stock using PurchaseCalculator.
   */
  public TradeCalculation calculateBuyCost(Stock stock, int quantity) {
    Share tempShare = new Share(stock, BigDecimal.valueOf(quantity), stock.getSalesPrice());
    PurchaseCalculator calc = new PurchaseCalculator(tempShare);
    return new TradeCalculation(
       calc.calculateGross().doubleValue(),
       calc.calculateCommission().doubleValue(),
       0,
       calc.calculateTotal().doubleValue()
    );
  }

  /**
   * Calculates the revenue from selling a stock using SaleCalculator.
   */
  public TradeCalculation calculateSellRevenue(Stock stock, int quantity) {
    Share holding = findHolding(stock.getStockLabel());
    BigDecimal purchasePrice = holding != null ? holding.getPurchasePrice() : stock.getSalesPrice();
    Share tempShare = new Share(stock, BigDecimal.valueOf(quantity), purchasePrice);
    SaleCalculator calc = new SaleCalculator(tempShare);
    return new TradeCalculation(
       calc.calculateGross().doubleValue(),
       calc.calculateCommission().doubleValue(),
       calc.calculateTax().doubleValue(),
       calc.calculateTotal().doubleValue()
    );
  }

  /**
   * Validates if a buy order can be executed.
   *
   * @return error message, or null if the order is valid
   */
  public String validateBuyOrder(Stock stock, int quantity) {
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
    if (gameState.getCash().doubleValue() < calc.getTotalAmount()) {
      return "Insufficient funds. You need " + FormatUtils.formatCurrency(calc.getTotalAmount())
              + " but only have " + FormatUtils.formatCurrency(gameState.getCash());
    }
    return null;
  }

  /**
   * Validates if a sell order can be executed.
   *
   * @return error message, or null if the order is valid
   */
  public String validateSellOrder(Stock stock, int quantity) {
    if (gameState == null) {
      return "Game state not initialized";
    }
    if (stock == null) {
      return "Invalid stock";
    }
    if (quantity <= 0) {
      return "Quantity must be positive";
    }
    int owned = gameState.getHoldingQuantity(stock.getStockLabel());
    if (owned == 0) {
      return "You don't own any shares of " + stock.getStockLabel();
    }
    if (quantity > owned) {
      return "You only own " + owned + " shares of " + stock.getStockLabel();
    }
    return null;
  }

  /**
   * Executes a buy order through GameState.
   */
  public TradeResult executeBuy(Stock stock, int quantity) {
    String error = validateBuyOrder(stock, quantity);
    if (error != null) {
      return new TradeResult(false, error, 0, 0, 0);
    }
    TradeCalculation calc = calculateBuyCost(stock, quantity);
    boolean success = gameState.buyStock(stock, quantity);
    if (success) {
      return new TradeResult(true,
              "Successfully bought " + quantity + " shares of " + stock.getStockLabel(),
              calc.getTotalAmount(), calc.getCommission(), 0);
    }
    return new TradeResult(false, "Advance a week before buying", 0, 0, 0);
  }

  /**
   * Executes a sell order through GameState.
   */
  public TradeResult executeSell(Stock stock, int quantity) {
    String error = validateSellOrder(stock, quantity);
    if (error != null) {
      return new TradeResult(false, error, 0, 0, 0);
    }
    TradeCalculation calc = calculateSellRevenue(stock, quantity);
    boolean success = gameState.sellStock(stock, quantity);
    if (success) {
      return new TradeResult(true,
              "Successfully sold " + quantity + " shares of " + stock.getStockLabel(),
              calc.getTotalAmount(), calc.getCommission(), calc.getTax());
    }
    return new TradeResult(false, "Sell order failed", 0, 0, 0);
  }

  /**
   * Finds a share holding by stock symbol in the player's portfolio.
   *
   * @param symbol the stock symbol to search for
   * @return the holding (Share), or null if not found or GameState is not initialized
   */
  public Share findHolding(String symbol) {
    return gameState != null ? gameState.findHolding(symbol) : null;
  }

  /**
   * Finds a stock by its symbol in the exchange.
   *
   * @param symbol the stock symbol to search for
   * @return the Stock object, or null if not found or GameState is not initialized
   */
  public Stock findStock(String symbol) {
    return gameState != null ? gameState.findStock(symbol) : null;
  }

  /**
   * Gets the total quantity of shares held for the given stock symbol.
   *
   * @param symbol the stock symbol
   * @return the total quantity held, or 0 if not held or GameState is not initialized
   */
  public int getHoldingQuantity(String symbol) {
    return gameState != null ? gameState.getHoldingQuantity(symbol) : 0;
  }
}
