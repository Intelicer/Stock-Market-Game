package edu.ntnu.iir.bidata.ui;
import edu.ntnu.iir.bidata.model.Exchange;
import edu.ntnu.iir.bidata.model.Player;
import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.model.transaction.Transaction;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Manages the UI state for the application.
 * <p>
 * This class wraps a Player and Exchange to expose the data and operations that the UI needs.
 * It acts as a facade, providing convenient methods for:
 * - Accessing player info (name, cash, portfolio, starting money)
 * - Accessing exchange data (stocks, current week, market movers)
 * - Performing game actions (buy, sell, liquidate, advance week)
 * - Managing UI state (current view, search query)
 * - Formatting and calculating display values (currency, percentages, price changes)
 * </p>
 */
public class GameState {

  private String currentView = "dashboard";
  private String searchQuery = "";
  private String dashboardTab = "overview";
  private final List<double[]> netWorthHistory = new ArrayList<>();

  private final Player player;
  private final Exchange exchange;

  /**
   * Constructs a GameState with player and exchange models.
   * <p>
   * Initializes currentView to "dashboard" and searchQuery to empty string.
   * </p>
   * @param player the Player model containing player data (portfolio, transactions, etc.)
   * @param exchange the Exchange model containing stocks and market data
   */
  public GameState(Player player, Exchange exchange) {
    this.player = player;
    this.exchange = exchange;
    netWorthHistory.add(new double[]{exchange.getWeek(), player.getStartingMoney().doubleValue()});
  }

  

  /**
   * Gets the current week number from the exchange.
   * <p>
   * Week advances each time Exchange.advance() is called.
   * Used to label UI elements and determine price history.
   * </p>
   * @return the current week (typically starts at 1)
   */
  public int getWeek() { return exchange.getWeek(); }
  
  /**
   * Gets the name of the exchange.
   * <p>
   * Typically "S&P 500" or similar.
   * </p>
   * @return the exchange name
   */
  public String getExchangeName() { return exchange.getName(); }

  /**
   * Gets the player's name.
   * @return the player name
   */
  public String getPlayerName() { return player.getName(); }

  /**
   * Gets the player's starting money amount.
   * <p>
   * Set when the player is created and used to calculate performance metrics.
   * </p>
   * @return the starting money amount as BigDecimal
   */
  public BigDecimal getStartingMoney() { return player.getStartingMoney(); }

  /**
   * Gets the player's current cash balance.
   * <p>
   * Updated after each buy/sell transaction.
   * </p>
   * @return the current cash amount as BigDecimal
   */
  public BigDecimal getCash() { return player.getMoney(); }

  /**
   * Gets all stocks listed on the exchange.
   * @return list of all available stocks
   */
  public List<Stock> getStocks() { return exchange.getAllStocks(); }

  /**
   * Gets all shares currently held in the player's portfolio.
   * @return list of shares in the portfolio
   */
  public List<Share> getPortfolio() { return player.getPortfolio().getShares(); }

  /**
   * Gets all transactions recorded in the player's archive.
   * <p>
   * Includes both buy and sell transactions with associated fees and totals.
   * </p>
   * @return list of all transactions
   */
  public List<Transaction> getTransactions() { return player.getTransactionArchive().getAllTransactions(); }

  
  /**
   * Gets the currently active view name.
   * <p>
   * Valid values: "dashboard", "market", "portfolio", "transactions".
   * Determines which view content is rendered by ViewRenderer.
   * </p>
   * @return the current view
   */
  public String getCurrentView() { return currentView; }

  /**
   * Gets the current search query.
   * <p>
   * Used to filter stocks in Market and Portfolio views.
   * Searches both stock symbols and company names.
   * </p>
   * @return the search query string (empty if no search active)
   */
  public String getSearchQuery() { return searchQuery; }

  /**
   * Gets the underlying player object.
   * <p>
   * Provides direct access to the Player model for more detailed queries.
   * </p>
   * @return the player
   */
  public Player getPlayer() { return player; }

  /**
   * Gets the underlying exchange object.
   * <p>
   * Provides direct access to the Exchange model for advanced queries.
   * </p>
   * @return the exchange
   */
  public Exchange getExchange() { return exchange; }



  /**
   * Sets the currently active view.
   * <p>
   * Valid values: "dashboard", "market", "portfolio", "transactions".
   * Triggers ViewRenderer to re-render content for the new view.
   * </p>
   * @param view the view name to switch to
   */
  public void setCurrentView(String view) { this.currentView = view; }

  /**
   * Sets the search query for filtering stocks.
   * <p>
   * Used in Market and Portfolio views to filter displayed stocks.
   * Searches both stock symbols and company names.
   * Set to empty string to clear the search.
   * </p>
   * @param query the search query string
   */
  public void setSearchQuery(String query) { this.searchQuery = query; }

  /**
   * Gets the active dashboard sub-tab ("overview" or "stats").
   * @return the active dashboard tab name
   */
  public String getDashboardTab() { return dashboardTab; }

  /**
   * Sets the active dashboard sub-tab.
   * @param tab "overview" or "stats"
   */
  public void setDashboardTab(String tab) { this.dashboardTab = tab; }

  /**
   * Returns the recorded net-worth history as an unmodifiable list.
   * <p>
   * Each entry is a two-element array: {@code [week, netWorth]}.
   * The first entry is recorded at game start; subsequent entries are
   * appended each time {@link #advanceWeek()} is called.
   * </p>
   * @return net-worth history snapshots
   */
  public List<double[]> getNetWorthHistory() { return netWorthHistory; }

  /**
   * Sets the player's name.
   * @param name the new player name
   */
  public void setPlayerName(String name) { player.setName(name); }



  /**
   * Advances the game to the next week, updating all stock prices.
   * <p>
   * Calls Exchange.advance() which randomly updates all stock prices based on
   * market volatility models. Used when the player clicks "Advance week" button.
   * </p>
   */
  public void advanceWeek() {
    exchange.advance();
    netWorthHistory.add(new double[]{exchange.getWeek(), player.getNetWorth().doubleValue()});
  }



  /**
   * Liquidates (sells) all holdings in the player's portfolio.
   * <p>
   * Iterates through all shares and calls Exchange.sell() for each to convert
   * holdings to cash at current market prices. Used for "Liquidate" action.
   * </p>
   * @return true if any shares were sold, false if portfolio was empty
   */
  public boolean liquidateAll() {
    List<Share> shares = new ArrayList<>(player.getPortfolio().getShares());
    if (shares.isEmpty()) return false;
    for (Share share : shares) {
      exchange.sell(share, player);
    }
    return true;
  }


  /**
   * Buys a specified quantity of a stock.
   * <p>
   * Calls Exchange.buy() via the stock symbol and quantity.
   * Handles commission calculation (0.5%) and cash deduction.
   * Called when player confirms a buy action in TradeDialog.
   * </p>
   * @param stock the stock to buy
   * @param quantity the number of shares to buy
   * @return true if the purchase succeeded, false if insufficient cash or error
   */
  public boolean buyStock(Stock stock, int quantity) {
    try {
      exchange.buy(stock.getStockLabel(), BigDecimal.valueOf(quantity), player);
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Sells a specified quantity of a stock from the player's portfolio.
   * <p>
   * Handles partial sales by splitting holdings as needed.
   * Validates that player owns enough shares before proceeding.
   * Calls Exchange.sell() for each share lot being sold.
   * Deducts commission (1%) and tax (30% of profit) from proceeds.
   * Called when player confirms a sell action in TradeDialog.
   * </p>
   * @param stock the stock to sell
   * @param quantity the number of shares to sell
   * @return true if the sale succeeded, false if insufficient holdings or error
   */
  public boolean sellStock(Stock stock, int quantity) {
    List<Share> holdings = player.getPortfolio().getShares(stock.getStockLabel());
    if (holdings.isEmpty()) return false;

    BigDecimal qty = BigDecimal.valueOf(quantity);
    BigDecimal totalOwned = BigDecimal.ZERO;
    for (Share s : holdings) {
      totalOwned = totalOwned.add(s.getQuantity());
    }
    if (totalOwned.compareTo(qty) < 0) return false;

    BigDecimal remaining = qty;
    Iterator<Share> it = holdings.iterator();
    while (it.hasNext() && remaining.compareTo(BigDecimal.ZERO) > 0) {
      Share s = it.next();
      BigDecimal toSell = remaining.min(s.getQuantity());
      if (toSell.compareTo(s.getQuantity()) == 0) {
        exchange.sell(s, player);
      } else {
        player.getPortfolio().removeShare(s);
        Share keepShare = new Share(s.getStock(), s.getQuantity().subtract(toSell), s.getPurchasePrice());
        player.getPortfolio().addShare(keepShare);
        Share sellShare = new Share(s.getStock(), toSell, s.getPurchasePrice());
        player.getPortfolio().addShare(sellShare);
        exchange.sell(sellShare, player);
      }
      remaining = remaining.subtract(toSell);
    }
    return true;
  }


  /**
   * Calculates the player's total net worth (cash + portfolio value).
   * <p>
   * Delegates to Player.getNetWorth() which sums cash plus the current market
   * value of all holdings (quantity x current price for each share).
   * </p>
   * @return the net worth as BigDecimal
   */
  public BigDecimal calculateNetWorth() {
    return player.getNetWorth();
  }


  /**
   * Gets stocks filtered by the current search query.
   * <p>
   * If searchQuery is empty, returns all stocks.
   * Otherwise, calls Exchange.findStocks() to search both symbols and names.
   * Falls back to all stocks if search throws an exception.
   * Used by Market and Portfolio views for dynamic filtering.
   * </p>
   * @return list of filtered stocks
   */
  public List<Stock> getFilteredStocks() {
    if (searchQuery.isEmpty()) {
      return exchange.getAllStocks();
    }
    try {
      return exchange.findStocks(searchQuery);
    } catch (Exception e) {
      return exchange.getAllStocks();
    }
  }

  /**
   * Gets the top market movers (gainers and losers).
   * <p>
   * Calls Exchange.getGainers() and Exchange.getLosers() to retrieve top 10 stocks
   * with the largest percentage gains and losses respectively for the current week.
   * Used by Dashboard and Market views to display market signals.
   * </p>
   * @return a map with "winners" and "losers" keys, each containing top 10 stocks
   */
  public Map<String, List<Stock>> getMovers() {
    Map<String, List<Stock>> result = new HashMap<>();
    result.put("winners", exchange.getGainers(10));
    result.put("losers", exchange.getLosers(10));
    return result;
  }

  /**
   * Finds a stock by its symbol.
   * <p>
   * Delegates to Exchange.getStock() for lookup.
   * </p>
   * @param symbol the stock symbol (e.g., "AAPL", "MSFT")
   * @return the Stock, or null if not found
   */
  public Stock findStock(String symbol) {
    return exchange.getStock(symbol);
  }


  /**
   * Finds the first holding (Share) for a given stock symbol.
   * <p>
   * May be null if the stock is held across multiple Share objects.
   * Use getHoldingQuantity() to get total quantity across all lots.
   * </p>
   * @param symbol the stock symbol
   * @return the first Share, or null if no holdings exist
   */
  public Share findHolding(String symbol) {
    List<Share> holdings = player.getPortfolio().getShares(symbol);
    return holdings.isEmpty() ? null : holdings.get(0);
  }

  /**
   * Returns total quantity owned across all Share lots for a given symbol.
   * <p>
   * Sums quantities from all holdings of the specified symbol.
   * Used to validate sell quantity in TradeDialog.
   * </p>
   * @param symbol the stock symbol
   * @return total quantity held (0 if none)
   */
  public int getHoldingQuantity(String symbol) {
    int total = 0;
    for (Share s : player.getPortfolio().getShares(symbol)) {
      total += s.getQuantity().intValue();
    }
    return total;
  }

  /**
   * Computes the price change as a fraction (e.g. 0.025 = +2.5%) relative to the previous week's price.
   * <p>
   * Calculation: (current - previous) / previous
   * Returns 0 if there is no prior price or previous price is <= 0.
   * Used to display weekly price delta indicators with percentages in UI.
   * </p>
   * @param stock the stock to compute delta for
   * @return price change as a decimal fraction (0.025 = +2.5%)
   */
  public static double getPriceDeltaPercent(Stock stock) {
    BigDecimal change = stock.getLatestPriceChange();
    if (change.compareTo(BigDecimal.ZERO) == 0) return 0;
    BigDecimal current = stock.getSalesPrice();
    BigDecimal previous = current.subtract(change);
    if (previous.compareTo(BigDecimal.ZERO) <= 0) return 0;
    return change.divide(previous, 6, RoundingMode.HALF_UP).doubleValue();
  }


  /**
   * Formats a BigDecimal value as Norwegian currency.
   * <p>
   * Format: "kr X.XX" (e.g., "kr 1234.56")
   * </p>
   * @param value the amount to format
   * @return formatted currency string
   */
  public static String formatCurrency(BigDecimal value) {
    return String.format("kr %.2f", value);
  }

  /**
   * Formats a double value as Norwegian currency.
   * <p>
   * Format: "kr X.XX" (e.g., "kr 1234.56")
   * </p>
   * @param value the amount to format
   * @return formatted currency string
   */
  public static String formatCurrency(double value) {
    return String.format("kr %.2f", value);
  }

  /**
   * Formats a double as a percentage with sign and 2 decimal places.
   * <p>
   * Format: "+X.XX%" or "-X.XX%" (e.g., "+2.50%", "-1.25%")
   * Used for displaying price changes and P/L in UI.
   * </p>
   * @param value the decimal fraction to format (0.025 = +2.5%)
   * @return formatted percentage string
   */
  public static String formatPercent(double value) {
    return String.format("%+.2f%%", value * 100);
  }
}
  
