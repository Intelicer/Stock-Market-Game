package edu.ntnu.iir.bidata.model;

import edu.ntnu.iir.bidata.model.exception.InvalidShareInfoException;

import java.math.BigDecimal;

/**
 * Represents a share holding of a specific stock.
 * A share consists of a stock, the quantity owned, and the purchase price per share.
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class Share {

  private Stock stock = null;
  private BigDecimal quantity = BigDecimal.ZERO;
  private BigDecimal purchasePrice = BigDecimal.ZERO;

  /**
   * Constructs a new Share with the specified stock, quantity, and purchase price.
   *
   * @param stock the stock associated with this share
   * @param quantity the number of shares owned
   * @param purchasePrice the price per share at which it was purchased
   * @throws InvalidShareInfoException if stock is null, quantity is null or negative,
   *                                   or purchase price is null or negative
   */
  public Share(Stock stock, BigDecimal quantity, BigDecimal purchasePrice) {
    setStock(stock);
    setQuantity(quantity);
    setPurchasePrice(purchasePrice);
  }

  /**
   * Returns the stock associated with this share.
   *
   * @return the stock
   */
  public Stock getStock() {
    return stock;
  }

  /**
   * Returns the quantity of shares owned.
   *
   * @return the quantity
   */
  public BigDecimal getQuantity() {
    return quantity;
  }

  /**
   * Returns the purchase price per share.
   *
   * @return the purchase price
   */
  public BigDecimal getPurchasePrice() {
    return purchasePrice;
  }

  /**
   * Sets the quantity of shares owned.
   * Validates that the quantity is not null and not negative.
   *
   * @param quantity the quantity to set
   * @throws InvalidShareInfoException if quantity is null or negative
   */
  private void setQuantity(BigDecimal quantity) {
    if (quantity == null || quantity.compareTo(BigDecimal.ZERO) < 0) {
      throw new InvalidShareInfoException("Share quantity cannot be negative or null");
    }
    this.quantity = quantity;
  }

  /**
   * Sets the purchase price per share.
   * Validates that the purchase price is not null and not negative.
   *
   * @param purchasePrice the purchase price to set
   * @throws InvalidShareInfoException if purchase price is null or negative
   */
  private void setPurchasePrice(BigDecimal purchasePrice) {
    if (purchasePrice == null || purchasePrice.compareTo(BigDecimal.ZERO) < 0) {
      throw new InvalidShareInfoException("Share purchase price cannot be negative or null");
    }
    this.purchasePrice = purchasePrice;
  }

  /**
   * Sets the stock associated with this share.
   * Validates that the stock is not null.
   *
   * @param stock the stock to set
   * @throws InvalidShareInfoException if stock is null
   */
  private void setStock(Stock stock) {
    if (stock == null) {
      throw new InvalidShareInfoException("Stock cannot be null");
    }
    this.stock = stock;
  }

}
