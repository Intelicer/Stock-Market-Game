package edu.ntnu.iir.bidata.controller;

import edu.ntnu.iir.bidata.model.Exchange;
import edu.ntnu.iir.bidata.model.Player;
import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.model.transaction.Transaction;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Application-level facade that exposes model data and game operations to the UI.
 *
 * <p>Wraps a {@link Player} and {@link Exchange} to provide convenient access for:
 * - Player info (name, cash, portfolio, starting money)
 * - Exchange data (stocks, current week, market movers)
 * - Game actions (buy, sell, liquidate, advance week)
 * </p>
 *
 * <p>UI state (current view, search query, dashboard tab) lives in
 * {@link NavigationController}. Formatting utilities live in
 * {@link edu.ntnu.iir.bidata.util.FormatUtils}.
 * </p>
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class GameState {

  private boolean hasUnsavedChanges = false;
  private final Player player;
  private final Exchange exchange;
  private final List<double[]> netWorthHistory = new ArrayList<>();

  /**
   * Constructs a new GameState with the given player and exchange models.
   *
   * @param player   the Player model
   * @param exchange the Exchange model
   */
  public GameState(Player player, Exchange exchange) {
    this(player, exchange, null);
  }

  /**
   * Constructs a new GameState with the given player, exchange, and net worth history.
   *
   * @param player         the Player model
   * @param exchange       the Exchange model
   * @param initialHistory pre-seeded net worth history (e.g. restored from a save file)
   */
  public GameState(Player player, Exchange exchange, List<double[]> initialHistory) {
    this.player = player;
    this.exchange = exchange;
    if (initialHistory != null && !initialHistory.isEmpty()) {
      netWorthHistory.addAll(initialHistory);
    } else {
      netWorthHistory.add(new double[]{exchange.getWeek(), player.getStartingMoney().doubleValue()});
    }
  }

  /**
   * Returns whether there are unsaved changes in the current game state.
   *
   * @return true if there are unsaved changes, false otherwise
   */
  public boolean hasUnsavedChanges() { return hasUnsavedChanges; }

  /**
   * Sets the unsaved changes flag for the game state.
   *
   * @param val true if there are unsaved changes, false otherwise
   */
  public void setUnsavedChanges(boolean val) { this.hasUnsavedChanges = val; }

  /**
   * Returns the current week of the game.
   *
   * @return the current week number
   */
  public int getWeek() { 
    return exchange.getWeek(); 
  }

  /**
   * Returns the name of the stock exchange.
   *
   * @return the exchange name
   */
  public String getExchangeName() { 
    return exchange.getName(); 
  }

  /**
   * Returns the current player's name.
   *
   * @return the player name
   */
  public String getPlayerName() { 
    return player.getName(); 
  }

  /**
   * Returns the player's initial cash amount.
   *
   * @return the starting money
   */
  public BigDecimal getStartingMoney() { 
    return player.getStartingMoney(); 
  }

  /**
   * Returns the player's current available cash.
   *
   * @return the current cash amount
   */
  public BigDecimal getCash() { 
    return player.getMoney(); 
  }

  /**
   * Returns all available stocks in the exchange.
   *
   * @return list of all stocks
   */
  public List<Stock> getStocks() { 
    return exchange.getAllStocks(); 
  }

  /**
   * Returns all shares currently held by the player.
   *
   * @return list of shares in the player's portfolio
   */
  public List<Share> getPortfolio() { 
    return player.getPortfolio().getShares(); 
  }

  /**
   * Returns all transaction history for the player.
   *
   * @return list of all transactions
   */
  public List<Transaction> getTransactions() {
    return player.getTransactionArchive().getAllTransactions();
  }

  /**
   * Returns the underlying player model.
   *
   * @return the Player object
   */
  public Player getPlayer() { 
    return player; 

  }

  /**
   * Returns the underlying exchange model.
   *
   * @return the Exchange object
   */
  public Exchange getExchange() { 
    return exchange; 
  }

  /**
   * Sets the player's name.
   *
   * @param name the new player name
   */
  public void setPlayerName(String name) { 
    player.setName(name); 
  }

  /**
   * Returns the history of net worth snapshots over time.
   * Each entry is a double array containing [week, netWorth].
   *
   * @return list of net worth history snapshots
   */
  public List<double[]> getNetWorthHistory() { 
    return netWorthHistory; 
  }

  /**
   * Calculates the player's current net worth (cash + portfolio value).
   *
   * @return the calculated net worth
   */
  public BigDecimal calculateNetWorth() { 
    return player.getNetWorth(); 
  }

  /**
   * Returns stocks matching the given query, or all stocks when the query is blank.
   *
   * @param query the search string (symbol or company name substring)
   */
  public List<Stock> getFilteredStocks(String query) {
    if (query == null || query.isEmpty()) {
      return exchange.getAllStocks();
    }
    try {
      return exchange.findStocks(query);
    } catch (Exception _) {
      return exchange.getAllStocks();
    }
  }

  /**
   * Returns the top 10 gaining and losing stocks.
   *
   * @return a map with "winners" and "losers" keys containing top 10 stocks in each category
   */
  public Map<String, List<Stock>> getMovers() {
    Map<String, List<Stock>> result = new HashMap<>();
    result.put("winners", exchange.getGainers(10));
    result.put("losers", exchange.getLosers(10));
    return result;
  }

  /**
   * Finds a stock by its symbol.
   *
   * @param symbol the stock symbol to search for
   * @return the Stock object, or null if not found
   */
  public Stock findStock(String symbol) {
    return exchange.getStock(symbol);
  }

  /**
   * Finds a holding (share lot) for the given stock symbol in the player's portfolio.
   *
   * @param symbol the stock symbol
   * @return the first Share holding for this symbol, or null if not held
   */
  public Share findHolding(String symbol) {
    List<Share> holdings = player.getPortfolio().getShares(symbol);
    return holdings.isEmpty() ? null : holdings.get(0);
  }

  /**
   * Calculates the total quantity of shares held for the given stock symbol.
   *
   * @param symbol the stock symbol
   * @return the total quantity held
   */
  public int getHoldingQuantity(String symbol) {
    int total = 0;
    for (Share s : player.getPortfolio().getShares(symbol)) {
      total += s.getQuantity().intValue();
    }
    return total;
  }

  /**
   * Advances the game by one week and records a net worth snapshot.
   *
   * <p>Updates the exchange, appends the new net worth to history,
   * and marks the game state as having unsaved changes.</p>
   */
  public void advanceWeek() {
    exchange.advance();
    netWorthHistory.add(new double[]{exchange.getWeek(), player.getNetWorth().doubleValue()});
    this.hasUnsavedChanges = true;
  }

  /**
   * Sells all shares in the player's portfolio at current market prices.
   *
   * <p>Marks the game state as having unsaved changes if any shares were sold.</p>
   *
   * @return true if any shares were sold, false otherwise
   */
  public boolean liquidateAll() {
    List<Share> shares = new ArrayList<>(player.getPortfolio().getShares());
    if (shares.isEmpty()) {
      return false;
    }
    for (Share share : shares) {
      exchange.sell(share, player);
    }
    this.hasUnsavedChanges = true;
    return true;
  }

  /**
   * Buys the specified quantity of shares for the given stock.
   *
   * <p>Delegates to {@link Exchange#buy(String, BigDecimal, Player)}.
   * Marks the game state as having unsaved changes if successful.
   * </p>
   *
   * @param stock    the stock to buy
   * @param quantity the number of shares to purchase
   * @return true if the purchase succeeded, false otherwise
   */
  public boolean buyStock(Stock stock, int quantity) {
    try {
      exchange.buy(stock.getStockLabel(), BigDecimal.valueOf(quantity), player);
      this.hasUnsavedChanges = true;
      return true;
    } catch (Exception _) {
      return false;
    }
  }

  /**
   * Sells the specified quantity of shares for the given stock.
   *
   * <p>Delegates lot-splitting logic to {@link Exchange#sellPartial}.
   * Marks the game state as having unsaved changes if the sale succeeds.
   * </p>
   *
   * @param stock    the stock to sell
   * @param quantity the number of shares to sell
   * @return true if the sale succeeded, false otherwise
   */
  public boolean sellStock(Stock stock, int quantity) {
    boolean result = exchange.sellPartial(stock.getStockLabel(), BigDecimal.valueOf(quantity), player);
    if (result) {
      this.hasUnsavedChanges = true;
    }
    return result;
  }
}
