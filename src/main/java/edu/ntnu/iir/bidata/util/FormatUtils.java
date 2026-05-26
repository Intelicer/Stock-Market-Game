package edu.ntnu.iir.bidata.util;

import edu.ntnu.iir.bidata.model.Stock;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Utility methods for formatting and calculating display values.
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public final class FormatUtils {

  private FormatUtils() {}

  /**
   * Formats a BigDecimal value as a currency string (e.g. "kr 123.45").
   *
   * @param value the value to format
   * @return the formatted currency string
   */
  public static String formatCurrency(BigDecimal value) {
    return String.format("kr %.2f", value);
  }

  /**
   * Formats a double value as a currency string (e.g. "kr 123.45").
   *
   * @param value the value to format
   * @return the formatted currency string
   */
  public static String formatCurrency(double value) {
    return String.format("kr %.2f", value);
  }

  /**
   * Formats a double value as a percentage string with sign (e.g. "+2.50%").
   *
   * @param value the value to format (as a fraction, e.g. 0.025 for 2.5%)
   * @return the formatted percentage string
   */
  public static String formatPercent(double value) {
    return String.format("%+.2f%%", value * 100);
  }

  /**
   * Computes the price change as a fraction relative to the previous week.
   *
   * @param stock the stock to compute the price delta for
   * @return the price change as a fraction (e.g. 0.025 for +2.5%)
   */
  public static double getPriceDeltaPercent(Stock stock) {
    BigDecimal change = stock.getLatestPriceChange();
    if (change.compareTo(BigDecimal.ZERO) == 0) {
      return 0;
    }
    BigDecimal current = stock.getSalesPrice();
    BigDecimal previous = current.subtract(change);
    if (previous.compareTo(BigDecimal.ZERO) <= 0) {
      return 0;
    }
    return change.divide(previous, 6, RoundingMode.HALF_UP).doubleValue();
  }
}
