package edu.ntnu.iir.bidata.model.calculator;

import org.junit.jupiter.api.Test;

import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.model.exception.InvalidShareInfoException;
import edu.ntnu.iir.bidata.model.exception.InvalidStockInfoException;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the class PurchaseCalculator.
 *
 * <p>The following is tested:</p>
 *
 * <b>Positive tests:</b>
 * <ul>
 *   <li>Correct calculation of gross amount, commission, and total cost for a standard purchase</li>
 *   <li>Tax is always zero for purchases</li>
 *   <li>Purchases with small quantities and prices</li>
 *   <li>Purchases with large quantities and prices</li>
 *   <li>Purchases with decimal values</li>
 *   <li>Calculation consistency verification</li>
 *   <li>Handling of valid price and quantity values</li>
 * </ul>
 *
 * <b>Negative tests:</b>
 * <ul>
 *   <li>Null share provided to constructor</li>
 *   <li>Zero quantity</li>
 *   <li>Zero purchase price</li>
 *   <li>Negative quantities</li>
 *   <li>Negative purchase prices</li>
 * </ul>
 *
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class PurchaseCalculatorTest {

    // ==================== POSITIVE TESTS ====================

    /**
     * Tests that PurchaseCalculator correctly calculates gross, commission, tax, and total
     * for a standard purchase scenario with valid price and quantity.
     */
    @Test
    public void standardPurchaseTest() {
        BigDecimal price = new BigDecimal("100.0");
        BigDecimal quantity = new BigDecimal("10");

        List<BigDecimal> prices = List.of(price);
        Stock stock = new Stock("Meta Platforms", "META", prices);
        Share share = new Share(stock, quantity, price);

        PurchaseCalculator calculator = new PurchaseCalculator(share);

        BigDecimal expectedGross = new BigDecimal("1000.0");
        BigDecimal expectedCommission = new BigDecimal("5.0");
        BigDecimal expectedTotal = new BigDecimal("1005.0");

        assertEquals(0, expectedGross.compareTo(calculator.calculateGross()), "Gross value wrong");
        assertEquals(0, BigDecimal.ZERO.compareTo(calculator.calculateTax()), "Tax should be 0");
        assertEquals(0, expectedTotal.compareTo(calculator.calculateTotal()), "Total cost wrong");
        assertEquals(0, expectedCommission.compareTo(calculator.calculateCommission()),
                "Commission wrong");
    }

    /**
     * Tests that tax is always zero for purchase transactions.
     */
    @Test
    public void purchaseTaxIsAlwaysZeroTest() {
        BigDecimal price = new BigDecimal("50.0");
        BigDecimal quantity = new BigDecimal("20");

        List<BigDecimal> prices = List.of(price);
        Stock stock = new Stock("Apple Inc", "AAPL", prices);
        Share share = new Share(stock, quantity, price);

        PurchaseCalculator calculator = new PurchaseCalculator(share);

        assertEquals(0, BigDecimal.ZERO.compareTo(calculator.calculateTax()),
                "Tax should always be zero for purchases");
    }

    /**
     * Tests purchase with very small quantities and prices.
     */
    @Test
    public void purchaseWithSmallValuesTest() {
        BigDecimal price = new BigDecimal("0.01");
        BigDecimal quantity = new BigDecimal("1");

        List<BigDecimal> prices = List.of(price);
        Stock stock = new Stock("Penny Stock", "PENNY", prices);
        Share share = new Share(stock, quantity, price);

        PurchaseCalculator calculator = new PurchaseCalculator(share);

        BigDecimal gross = calculator.calculateGross();
        assertEquals(0, new BigDecimal("0.01").compareTo(gross),
                "Gross calculation wrong for small values");
    }

    /**
     * Tests purchase with large quantities and prices.
     */
    @Test
    public void purchaseWithLargeValuesTest() {
        BigDecimal price = new BigDecimal("1000.00");
        BigDecimal quantity = new BigDecimal("1000");

        List<BigDecimal> prices = List.of(price);
        Stock stock = new Stock("Large Cap", "LARGE", prices);
        Share share = new Share(stock, quantity, price);

        PurchaseCalculator calculator = new PurchaseCalculator(share);

        BigDecimal gross = calculator.calculateGross();
        BigDecimal commission = calculator.calculateCommission();

        assertEquals(0, new BigDecimal("1000000.00").compareTo(gross),
                "Gross wrong for large values");
        assertEquals(0, new BigDecimal("5000.00").compareTo(commission),
                "Commission wrong for large values (0.5% of 1,000,000)");
    }

    /**
     * Tests purchase with decimal prices and quantities.
     */
    @Test
    public void purchaseWithDecimalValuesTest() {
        BigDecimal price = new BigDecimal("12.50");
        BigDecimal quantity = new BigDecimal("5.5");

        List<BigDecimal> prices = List.of(price);
        Stock stock = new Stock("Fractional Share Co", "FRAC", prices);
        Share share = new Share(stock, quantity, price);

        PurchaseCalculator calculator = new PurchaseCalculator(share);

        BigDecimal gross = calculator.calculateGross();
        assertEquals(0, new BigDecimal("68.75").compareTo(gross),
                "Gross wrong for decimal values");
    }

    /**
     * Tests multiple purchase scenarios to verify consistency of calculations.
     */
    @Test
    public void purchaseConsistencyTest() {
        BigDecimal price = new BigDecimal("75.0");
        BigDecimal quantity = new BigDecimal("8");

        List<BigDecimal> prices = List.of(price);
        Stock stock = new Stock("Test Stock", "TEST", prices);
        Share share = new Share(stock, quantity, price);

        PurchaseCalculator calculator = new PurchaseCalculator(share);

        // Verify that total = gross + commission + tax
        BigDecimal gross = calculator.calculateGross();
        BigDecimal commission = calculator.calculateCommission();
        BigDecimal tax = calculator.calculateTax();
        BigDecimal total = calculator.calculateTotal();

        BigDecimal expectedTotal = gross.add(commission).add(tax);
        assertEquals(0, expectedTotal.compareTo(total), "Total calculation inconsistent");
    }

    /**
     * Tests that commission is exactly 0.5% of gross.
     */
    @Test
    public void commissionRateTest() {
        BigDecimal price = new BigDecimal("200.0");
        BigDecimal quantity = new BigDecimal("5");

        List<BigDecimal> prices = List.of(price);
        Stock stock = new Stock("Commission Test", "COMM", prices);
        Share share = new Share(stock, quantity, price);

        PurchaseCalculator calculator = new PurchaseCalculator(share);

        BigDecimal gross = calculator.calculateGross();
        BigDecimal commission = calculator.calculateCommission();
        BigDecimal expectedCommission = gross.multiply(new BigDecimal("0.005"));

        assertEquals(0, expectedCommission.compareTo(commission),
                "Commission should be exactly 0.5% of gross");
    }

    /**
     * Tests purchase with quantity of 1.
     */
    @Test
    public void purchaseSingleShareTest() {
        BigDecimal price = new BigDecimal("150.0");
        BigDecimal quantity = new BigDecimal("1");

        List<BigDecimal> prices = List.of(price);
        Stock stock = new Stock("Single Share", "SING", prices);
        Share share = new Share(stock, quantity, price);

        PurchaseCalculator calculator = new PurchaseCalculator(share);

        assertEquals(0, new BigDecimal("150.0").compareTo(calculator.calculateGross()),
                "Gross for single share wrong");
        assertEquals(0, new BigDecimal("0.75").compareTo(calculator.calculateCommission()),
                "Commission for single share wrong (0.5% of 150)");
    }

    // ==================== NEGATIVE TESTS ====================

    /**
     * Tests that constructor throws NullPointerException when share is null.
     */
    @Test
    public void testNullShareThrowsException() {
        assertThrows(NullPointerException.class, () -> new PurchaseCalculator(null));
    }

    /**
     * Tests purchase with zero quantity.
     * Should result in zero gross, commission, and total.
     */
    @Test
    public void purchaseWithZeroQuantityTest() {
        BigDecimal price = new BigDecimal("100.0");
        BigDecimal quantity = new BigDecimal("0");

        List<BigDecimal> prices = List.of(price);
        Stock stock = new Stock("Test Co", "TEST", prices);
        Share share = new Share(stock, quantity, price);

        PurchaseCalculator calculator = new PurchaseCalculator(share);

        assertEquals(0, BigDecimal.ZERO.compareTo(calculator.calculateGross()),
                "Gross should be 0 with zero quantity");
        assertEquals(0, BigDecimal.ZERO.compareTo(calculator.calculateCommission()),
                "Commission should be 0 with zero quantity");
        assertEquals(0, BigDecimal.ZERO.compareTo(calculator.calculateTax()),
                "Tax should be 0 with zero quantity");
        assertEquals(0, BigDecimal.ZERO.compareTo(calculator.calculateTotal()),
                "Total should be 0 with zero quantity");
    }

    /**
     * Tests purchase with zero stock price.
     * Should throw InvalidStockInfoException during Stock construction.
     */
    @Test
    public void purchaseWithZeroPriceTest() {
        BigDecimal price = new BigDecimal("0.0");
        List<BigDecimal> prices = List.of(price);

        assertThrows(InvalidStockInfoException.class, () -> new Stock("Zero Price Stock", "ZERO", prices));
    }

    /**
     * Tests purchase with negative quantity.
     * Should throw InvalidShareInfoException during Share construction.
     */
    @Test
    public void purchaseWithNegativeQuantityTest() {
        BigDecimal price = new BigDecimal("100.0");
        BigDecimal quantity = new BigDecimal("-10");

        List<BigDecimal> prices = List.of(price);
        Stock stock = new Stock("Test Co", "TEST", prices);

        assertThrows(InvalidShareInfoException.class, () -> new Share(stock, quantity, price));
    }

    /**
     * Tests purchase with negative purchase price.
     * Should throw InvalidShareInfoException during Share construction.
     */
    @Test
    public void purchaseWithNegativePriceTest() {
        BigDecimal stockPrice = new BigDecimal("100.0");
        BigDecimal purchasePrice = new BigDecimal("-100.0");
        BigDecimal quantity = new BigDecimal("10");

        List<BigDecimal> prices = List.of(stockPrice);
        Stock stock = new Stock("Test Co", "TEST", prices);

        assertThrows(InvalidShareInfoException.class, () -> new Share(stock, quantity, purchasePrice));
    }

    /**
     * Tests very high prices to verify no overflow issues.
     */
    @Test
    public void purchaseWithVeryHighPriceTest() {
        BigDecimal price = new BigDecimal("999999.99");
        BigDecimal quantity = new BigDecimal("100");

        List<BigDecimal> prices = List.of(price);
        Stock stock = new Stock("Very High Price", "HIGH", prices);
        Share share = new Share(stock, quantity, price);

        PurchaseCalculator calculator = new PurchaseCalculator(share);

        BigDecimal gross = calculator.calculateGross();
        BigDecimal expectedGross = new BigDecimal("99999999.00");

        assertEquals(0, expectedGross.compareTo(gross),
                "Gross calculation wrong for very high prices");
    }

    /**
     * Tests purchase with very small fractional price and quantity.
     */
    @Test
    public void purchaseWithVerySmallFractionalValuesTest() {
        BigDecimal price = new BigDecimal("0.001");
        BigDecimal quantity = new BigDecimal("0.1");

        List<BigDecimal> prices = List.of(price);
        Stock stock = new Stock("Micro Price", "MICRO", prices);
        Share share = new Share(stock, quantity, price);

        PurchaseCalculator calculator = new PurchaseCalculator(share);

        BigDecimal gross = calculator.calculateGross();
        assertEquals(0, new BigDecimal("0.0001").compareTo(gross),
                "Gross wrong for very small fractional values");
    }
}
