package edu.ntnu.iir.bidata.model.calculator;

import edu.ntnu.iir.bidata.model.Share;

import java.math.BigDecimal;

/**
 * Calculator for purchase transactions.
 * Computes gross amount, commission, tax, and total for a purchase.
 *
 * <p>This class uses the purchase price and quantity from the provided Share object.
 * Unlike SaleCalculator, it does not use price history from the Stock class,
 * as purchases are based on a single agreed price at the time of transaction.
 * </p>
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class PurchaseCalculator implements TransactionCalculator {

  private BigDecimal purchasePrice;
  private BigDecimal quantity;

  private static final BigDecimal COMISSION_RATE = new BigDecimal("0.005");

  /**
   * Constructs a PurchaseCalculator using the provided Share.
   * Initializes purchase price and quantity from the share.
   *
   * @param share the Share object containing purchase details
   */
  public PurchaseCalculator(Share share) {
    if (share == null) {
      throw new NullPointerException("Share cant be null");
    }
    this.purchasePrice = share.getPurchasePrice();
    this.quantity = share.getQuantity();
  }

  /**
   * Calculates the gross amount for the purchase (price × quantity).
   *
   * @return the gross amount as a BigDecimal
   */
  @Override
  public BigDecimal calculateGross() {
    return purchasePrice.multiply(quantity);
  }

  /**
   * Calculates the commission fee for the purchase.
   *
   * @return the commission amount as a BigDecimal
   */
  @Override
  public BigDecimal calculateCommission() {
    return calculateGross().multiply(COMISSION_RATE);
  }

  /**
   * Calculates the tax for the purchase (always zero).
   *
   * @return the tax amount as a BigDecimal
   */
  @Override
  public BigDecimal calculateTax() {
    return BigDecimal.ZERO;
  }

  /**
   * Calculates the total cost of the purchase (gross + commission + tax).
   *
   * @return the total amount as a BigDecimal
   */
  @Override
  public BigDecimal calculateTotal() {
    return calculateGross().add(calculateCommission()).add(calculateTax());
  }

}
