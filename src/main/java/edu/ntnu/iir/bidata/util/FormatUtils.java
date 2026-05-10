package edu.ntnu.iir.bidata.util;

import edu.ntnu.iir.bidata.model.Stock;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Utility methods for formatting and calculating display values.
 */
public final class FormatUtils {

  private FormatUtils() {}

  public static String formatCurrency(BigDecimal value) {
    return String.format("kr %.2f", value);
  }

  public static String formatCurrency(double value) {
    return String.format("kr %.2f", value);
  }

  public static String formatPercent(double value) {
    return String.format("%+.2f%%", value * 100);
  }

  /**
   * Computes price change as a fraction (e.g. 0.025 = +2.5%) relative to the previous week.
   */
  public static double getPriceDeltaPercent(Stock stock) {
    BigDecimal change = stock.getLatestPriceChange();
    if (change.compareTo(BigDecimal.ZERO) == 0) return 0;
    BigDecimal current = stock.getSalesPrice();
    BigDecimal previous = current.subtract(change);
    if (previous.compareTo(BigDecimal.ZERO) <= 0) return 0;
    return change.divide(previous, 6, RoundingMode.HALF_UP).doubleValue();
  }
}
