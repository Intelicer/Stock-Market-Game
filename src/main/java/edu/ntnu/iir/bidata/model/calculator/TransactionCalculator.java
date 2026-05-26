package edu.ntnu.iir.bidata.model.calculator;

import java.math.BigDecimal;

/**
 * Interface for calculating various financial aspects of a transaction.
 * Implementations should provide logic for gross amount, commission, tax, and total calculation.
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public interface TransactionCalculator {
  /**
   * Calculates the gross amount of the transaction before any deductions.
   *
   * @return the gross amount as a BigDecimal
   */
  BigDecimal calculateGross();

  /**
   * Calculates the commission amount for the transaction.
   *
   * @return the commission amount as a BigDecimal
   */
  BigDecimal calculateCommission();

  /**
   * Calculates the tax amount applicable to the transaction.
   *
   * @return the tax amount as a BigDecimal
   */
  BigDecimal calculateTax();

  /**
   * Calculates the total amount after accounting for gross, commission, and tax.
   *
   * @return the total amount as a BigDecimal
   */
  BigDecimal calculateTotal();
}
