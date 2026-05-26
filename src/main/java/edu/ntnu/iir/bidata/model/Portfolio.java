package edu.ntnu.iir.bidata.model;

import edu.ntnu.iir.bidata.model.calculator.SaleCalculator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a portfolio containing a collection of share holdings.
 * A portfolio manages multiple shares and provides operations to add,remove, query, and clear them.
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class Portfolio {
  private final List<Share> shares = new ArrayList<>();

  /**
   * Adds a share to the portfolio.
   *
   * @param share the share to add to the portfolio
   * @return true if the share was successfully added, false if the share is null
   */
  public boolean addShare(Share share) {
    if (share == null) {
      return false;
    }
    return this.shares.add(share);
  }

  /**
   * Returns an unmodifiable view of the shares in the portfolio.
   *
   * @return an unmodifiable list of shares
   */
  public List<Share> getShares() {
    return Collections.unmodifiableList(shares);
  }

  /**
   * Retrieves an unmodifiable list of shares in the portfolio that match the specified stock symbol.
   *
   * <p>The method filters shares by their associated stock's label. If no shares match the symbol,
   * an empty list is returned.
   * </p>
   *
   * @param symbol the stock symbol to filter shares by and must not be null
   * @return an unmodifiable list of shares with the given symbol or an empty list if none found
   * @throws IllegalArgumentException if the symbol is null
   */
  public List<Share> getShares(String symbol) {
    if (symbol == null) {
      throw new IllegalArgumentException("Stock symbol cannot be null");
    }
    List<Share> filteredShares = new ArrayList<>();
    for (Share share : shares) {
      if (share.getStock().getStockLabel().equals(symbol)) {
        filteredShares.add(share);
      }
    }
    return Collections.unmodifiableList(filteredShares);
  }

  /**
   * Checks if the portfolio is empty.
   *
   * @return true if the portfolio contains no shares, false otherwise
   */
  public boolean isEmpty() {
    return this.shares.isEmpty();
  }

  /**
   * Removes a share from the portfolio.
   *
   * @param share the share to remove
   * @return true if the share was successfully removed, false if the share is null or not found
   */
  public boolean removeShare(Share share) {
    if (share == null) {
      return false;
    }
    return this.shares.remove(share);
  }

  /**
   * Removes all shares from the portfolio.
   */
  public void clearShares() {
    this.shares.clear();
  }

  /**
   * Returns the total sale value of all shares in the portfolio.
   *
   * @return the net worth of the portfolio
   */
  public BigDecimal getNetWorth() {
    BigDecimal total = BigDecimal.ZERO;
    for (Share share : shares) {
      total = total.add(new SaleCalculator(share).calculateTotal());
    }
    return total;
  }

  /**
   * Checks if the portfolio contains a specific share.
   *
   * @param share the share to check for
   * @return true if the portfolio contains the share, false if the share is null or not found
   */
  public boolean contains(Share share) {
    if (share == null) {
      return false;
    }
    return this.shares.contains(share);
  }
}
