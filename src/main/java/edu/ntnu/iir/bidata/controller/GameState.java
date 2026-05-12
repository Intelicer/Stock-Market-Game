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
 * <p>
 * Wraps a {@link Player} and {@link Exchange} to provide convenient access for:
 * - Player info (name, cash, portfolio, starting money)
 * - Exchange data (stocks, current week, market movers)
 * - Game actions (buy, sell, liquidate, advance week)
 * </p>
 * <p>
 * UI state (current view, search query, dashboard tab) lives in
 * {@link NavigationController}. Formatting utilities live in
 * {@link edu.ntnu.iir.bidata.util.FormatUtils}.
 * </p>
 */
public class GameState {

  private final Player player;
  private final Exchange exchange;
  private final List<double[]> netWorthHistory = new ArrayList<>();

  /**
   * @param player   the Player model
   * @param exchange the Exchange model
   */
  public GameState(Player player, Exchange exchange) {
    this(player, exchange, null);
  }

  /**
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

  // ── Read-only data accessors ────────────────────────────────────────────────

  public int getWeek() { return exchange.getWeek(); }

  public String getExchangeName() { return exchange.getName(); }

  public String getPlayerName() { return player.getName(); }

  public BigDecimal getStartingMoney() { return player.getStartingMoney(); }

  public BigDecimal getCash() { return player.getMoney(); }

  public List<Stock> getStocks() { return exchange.getAllStocks(); }

  public List<Share> getPortfolio() { return player.getPortfolio().getShares(); }

  public List<Transaction> getTransactions() {
    return player.getTransactionArchive().getAllTransactions();
  }

  public Player getPlayer() { return player; }

  public Exchange getExchange() { return exchange; }

  public void setPlayerName(String name) { player.setName(name); }

  // ── Net-worth history ───────────────────────────────────────────────────────

  public List<double[]> getNetWorthHistory() { return netWorthHistory; }

  // ── Computed values ─────────────────────────────────────────────────────────

  public BigDecimal calculateNetWorth() { return player.getNetWorth(); }

  /**
   * Returns stocks matching the given query, or all stocks when the query is blank.
   *
   * @param query the search string (symbol or company name substring)
   */
  public List<Stock> getFilteredStocks(String query) {
    if (query == null || query.isEmpty()) return exchange.getAllStocks();
    try {
      return exchange.findStocks(query);
    } catch (Exception _) {
      return exchange.getAllStocks();
    }
  }

  public Map<String, List<Stock>> getMovers() {
    Map<String, List<Stock>> result = new HashMap<>();
    result.put("winners", exchange.getGainers(10));
    result.put("losers", exchange.getLosers(10));
    return result;
  }

  public Stock findStock(String symbol) { return exchange.getStock(symbol); }

  public Share findHolding(String symbol) {
    List<Share> holdings = player.getPortfolio().getShares(symbol);
    return holdings.isEmpty() ? null : holdings.get(0);
  }

  public int getHoldingQuantity(String symbol) {
    int total = 0;
    for (Share s : player.getPortfolio().getShares(symbol)) {
      total += s.getQuantity().intValue();
    }
    return total;
  }

  // ── Game actions ─────────────────────────────────────────────────────────────

  /**
   * Advances the exchange one week and records a net-worth snapshot.
   */
  public void advanceWeek() {
    exchange.advance();
    netWorthHistory.add(new double[]{exchange.getWeek(), player.getNetWorth().doubleValue()});
  }

  /**
   * Sells every share in the portfolio at current market prices.
   *
   * @return true if any shares were sold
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
   * Buys {@code quantity} shares of the given stock.
   *
   * @return true if the purchase succeeded
   */
  public boolean buyStock(Stock stock, int quantity) {
    try {
      exchange.buy(stock.getStockLabel(), BigDecimal.valueOf(quantity), player);
      return true;
    } catch (Exception _) {
      return false;
    }
  }

  /**
   * Sells {@code quantity} shares of the given stock.
   * Delegates lot-splitting logic to {@link Exchange#sellPartial}.
   *
   * @return true if the sale succeeded
   */
  public boolean sellStock(Stock stock, int quantity) {
    return exchange.sellPartial(stock.getStockLabel(), BigDecimal.valueOf(quantity), player);
  }
}
