package edu.ntnu.iir.bidata.model;

import edu.ntnu.iir.bidata.model.customexceptions.InvalidPortfolioException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * Represents a portfolio containing a collection of share holdings.
 * A portfolio manages multiple shares and provides operations to add and manage them.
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
    if(share == null) {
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
    if(share == null) {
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
   * Checks if the portfolio contains a specific share.
   *
   * @param share the share to check for
   * @return true if the portfolio contains the share, false if the share is null or not found
   */
  public boolean contains(Share share) {
    if(share == null) {
      return false;
    }
    return this.shares.contains(share);
  }
}
