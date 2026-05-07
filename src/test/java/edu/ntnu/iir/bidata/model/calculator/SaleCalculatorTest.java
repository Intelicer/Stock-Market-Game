package edu.ntnu.iir.bidata.model.calculator;

import org.junit.jupiter.api.Test;

import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.Stock;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests the class SaleCalculator.
 *
 * <p>The following is tested:</p>
 *
 * <b>Positive tests:</b>
 * <ul>
 *   <li>Correct calculation of gross amount, commission, tax, and total proceeds for a sale with profit</li>
 *   <li>Correct calculation of tax and total proceeds for a sale with loss</li>
 *   <li>Break-even sale (no profit or loss)</li>
 *   <li>Sales with small quantities and prices</li>
 *   <li>Sales with large quantities and prices</li>
 *   <li>Handling of valid price and quantity values</li>
 * </ul>
 *
 * <b>Negative tests:</b>
 * <ul>
 *   <li>Null share provided to constructor</li>
 *   <li>Zero quantity</li>
 *   <li>Negative prices or quantities</li>
 * </ul>
 *
 */
public class SaleCalculatorTest {

    // ==================== POSITIVE TESTS ====================

    /**
     * Tests that SaleCalculator correctly calculates gross, commission, tax, and total
     * for a sale transaction that results in a profit.
     */
    @Test
    public void saleWithProfitTest() {
        BigDecimal buyPrice = new BigDecimal("100.0");
        BigDecimal sellPrice = new BigDecimal(200.0);
        BigDecimal quantity = new BigDecimal("10");

        List<BigDecimal> prices = List.of(sellPrice);
        Stock stock = new Stock("Tesla Inc","TSLA", prices);
        Share share = new Share(stock, quantity, buyPrice);

        SaleCalculator calculator = new SaleCalculator(share);

        BigDecimal gross = calculator.calculateGross();
        BigDecimal commission = calculator.calculateCommission();
        BigDecimal tax = calculator.calculateTax();
        BigDecimal total = calculator.calculateTotal();

        assertEquals(0, new BigDecimal("2000.00").compareTo(gross), "Gross wrong");
        assertEquals(0, new BigDecimal("20.00").compareTo(commission), "Commission wrong");
        assertEquals(0, new BigDecimal("294.00").compareTo(tax), "Tax on profit wrong");
        assertEquals(0, new BigDecimal("1686.00").compareTo(total), "Total return wrong");

    }

    /**
     * Tests that SaleCalculator correctly calculates tax
     * for a sale transaction that results in a loss (tax should be zero).
     */
    @Test
    public void saleWithLossTest() {
        BigDecimal buyPrice = new BigDecimal("100.0");
        BigDecimal sellPrice = new BigDecimal("50.0");
        BigDecimal quantity = new BigDecimal("10");

        List<BigDecimal> prices = List.of(sellPrice);
        Stock stock = new Stock("Amazon.com In","AMZN", prices);
        Share share = new Share(stock, quantity, buyPrice);

        SaleCalculator calculator = new SaleCalculator(share);

        assertEquals(0, BigDecimal.ZERO.compareTo(calculator.calculateTax()),
                "Tax should be 0 on a loss");
    }

    /**
     * Tests that SaleCalculator correctly calculates total
     * for a sale transaction that results in a loss.
     */
    @Test
    public void saleWithLossTotalTest() {
        BigDecimal buyPrice = new BigDecimal("100.0");
        BigDecimal sellPrice = new BigDecimal("50.0");
        BigDecimal quantity = new BigDecimal("10");

        List<BigDecimal> prices = List.of(sellPrice);
        Stock stock = new Stock("Amazon.com In","AMZN", prices);
        Share share = new Share(stock, quantity, buyPrice);

        SaleCalculator calculator = new SaleCalculator(share);

        // On loss: gross = 500, commission = 5, tax = 0, total = 495
        assertEquals(0, new BigDecimal("495.00").compareTo(calculator.calculateTotal()),
                "Total should be gross minus commission on a loss");
    }

    /**
     * Tests break-even sale where sell price equals buy price.
     * Commission should be deducted, but no tax should be applied.
     */
    @Test
    public void saleBreakEvenTest() {
        BigDecimal buyPrice = new BigDecimal("100.0");
        BigDecimal sellPrice = new BigDecimal("100.0");
        BigDecimal quantity = new BigDecimal("10");

        List<BigDecimal> prices = List.of(sellPrice);
        Stock stock = new Stock("Microsoft Corp","MSFT", prices);
        Share share = new Share(stock, quantity, buyPrice);

        SaleCalculator calculator = new SaleCalculator(share);

        BigDecimal tax = calculator.calculateTax();
        BigDecimal total = calculator.calculateTotal();

        assertEquals(0, BigDecimal.ZERO.compareTo(tax), "Tax should be 0 on break-even");
        assertEquals(0, new BigDecimal("990.00").compareTo(total), 
                "Total should equal gross minus commission on break-even");
    }

    /**
     * Tests sale with very small quantities and prices.
     */
    @Test
    public void saleWithSmallValuesTest() {
        BigDecimal buyPrice = new BigDecimal("0.01");
        BigDecimal sellPrice = new BigDecimal("0.02");
        BigDecimal quantity = new BigDecimal("1");

        List<BigDecimal> prices = List.of(sellPrice);
        Stock stock = new Stock("Penny Stock","PENNY", prices);
        Share share = new Share(stock, quantity, buyPrice);

        SaleCalculator calculator = new SaleCalculator(share);

        BigDecimal gross = calculator.calculateGross();
        assertEquals(0, new BigDecimal("0.02").compareTo(gross), "Gross calculation wrong for small values");
    }

    /**
     * Tests sale with large quantities and prices.
     */
    @Test
    public void saleWithLargeValuesTest() {
        BigDecimal buyPrice = new BigDecimal("1000.00");
        BigDecimal sellPrice = new BigDecimal("5000.00");
        BigDecimal quantity = new BigDecimal("1000");

        List<BigDecimal> prices = List.of(sellPrice);
        Stock stock = new Stock("Large Cap","LARGE", prices);
        Share share = new Share(stock, quantity, buyPrice);

        SaleCalculator calculator = new SaleCalculator(share);

        BigDecimal gross = calculator.calculateGross();
        BigDecimal commission = calculator.calculateCommission();
        
        assertEquals(0, new BigDecimal("5000000.00").compareTo(gross), "Gross wrong for large values");
        assertEquals(0, new BigDecimal("50000.00").compareTo(commission), "Commission wrong for large values");
    }

    /**
     * Tests sale with decimal prices and quantities.
     */
    @Test
    public void saleWithDecimalValuesTest() {
        BigDecimal buyPrice = new BigDecimal("12.50");
        BigDecimal sellPrice = new BigDecimal("25.75");
        BigDecimal quantity = new BigDecimal("5.5");

        List<BigDecimal> prices = List.of(sellPrice);
        Stock stock = new Stock("Fractional Share Co","FRAC", prices);
        Share share = new Share(stock, quantity, buyPrice);

        SaleCalculator calculator = new SaleCalculator(share);

        BigDecimal gross = calculator.calculateGross();
        assertEquals(0, new BigDecimal("141.625").compareTo(gross), "Gross wrong for decimal values");
    }

    /**
     * Tests multiple sales scenarios to verify consistency of calculations.
     */
    @Test
    public void saleConsistencyTest() {
        BigDecimal buyPrice = new BigDecimal("50.0");
        BigDecimal sellPrice = new BigDecimal("100.0");
        BigDecimal quantity = new BigDecimal("5");

        List<BigDecimal> prices = List.of(sellPrice);
        Stock stock = new Stock("Test Stock","TEST", prices);
        Share share = new Share(stock, quantity, buyPrice);

        SaleCalculator calculator = new SaleCalculator(share);

        // Verify that total = gross - commission - tax
        BigDecimal gross = calculator.calculateGross();
        BigDecimal commission = calculator.calculateCommission();
        BigDecimal tax = calculator.calculateTax();
        BigDecimal total = calculator.calculateTotal();

        BigDecimal expectedTotal = gross.subtract(commission).subtract(tax);
        assertEquals(0, expectedTotal.compareTo(total), "Total calculation inconsistent");
    }

    // ==================== NEGATIVE TESTS ====================

    /**
     * Tests that constructor throws NullPointerException when share is null.
     */
    @Test
    public void testNullShareThrowsException() {
        try {
            SaleCalculator calculator = new SaleCalculator(null);
            assertEquals(true, false, "Should have thrown NullPointerException for null share");
        } catch (NullPointerException e) {
            assertEquals(true, true, "Correctly threw NullPointerException");
        }
    }

    /**
     * Tests sale with zero quantity.
     * Should result in zero gross, commission, tax, and total.
     */
    @Test
    public void saleWithZeroQuantityTest() {
        BigDecimal buyPrice = new BigDecimal("100.0");
        BigDecimal sellPrice = new BigDecimal("200.0");
        BigDecimal quantity = new BigDecimal("0");

        List<BigDecimal> prices = List.of(sellPrice);
        Stock stock = new Stock("Test Co","TEST", prices);
        Share share = new Share(stock, quantity, buyPrice);

        SaleCalculator calculator = new SaleCalculator(share);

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
     * Tests sale with negative purchase price.
     * Should throw InvalidShareInfoException during Share construction.
     */
    @Test
    public void saleWithNegativePurchasePriceTest() {
        try {
            BigDecimal buyPrice = new BigDecimal("-100.0");
            BigDecimal sellPrice = new BigDecimal("200.0");
            BigDecimal quantity = new BigDecimal("10");

            List<BigDecimal> prices = List.of(sellPrice);
            Stock stock = new Stock("Test Co","TEST", prices);
            Share share = new Share(stock, quantity, buyPrice);

            assertEquals(true, false, 
                    "Should have thrown exception for negative purchase price");
        } catch (Exception e) {
            assertEquals(true, true, "Correctly threw exception for negative purchase price");
        }
    }

    /**
     * Tests sale with negative sales price.
     * Should throw InvalidStockInfoException during Stock construction.
     */
    @Test
    public void saleWithNegativeSalesPriceTest() {
        try {
            BigDecimal buyPrice = new BigDecimal("100.0");
            BigDecimal sellPrice = new BigDecimal("-50.0");
            BigDecimal quantity = new BigDecimal("10");

            List<BigDecimal> prices = List.of(sellPrice);
            Stock stock = new Stock("Test Co","TEST", prices);

            assertEquals(true, false, 
                    "Should have thrown exception for negative sales price");
        } catch (Exception e) {
            assertEquals(true, true, "Correctly threw exception for negative sales price");
        }
    }

    /**
     * Tests sale with negative quantity.
     * Should throw InvalidShareInfoException during Share construction.
     */
    @Test
    public void saleWithNegativeQuantityTest() {
        try {
            BigDecimal buyPrice = new BigDecimal("100.0");
            BigDecimal sellPrice = new BigDecimal("200.0");
            BigDecimal quantity = new BigDecimal("-10");

            List<BigDecimal> prices = List.of(sellPrice);
            Stock stock = new Stock("Test Co","TEST", prices);
            Share share = new Share(stock, quantity, buyPrice);

            assertEquals(true, false, 
                    "Should have thrown exception for negative quantity");
        } catch (Exception e) {
            assertEquals(true, true, "Correctly threw exception for negative quantity");
        }
    }

    /**
     * Tests sale with zero purchase price.
     * All shares were free, so any sale price results in profit.
     */
    @Test
    public void saleWithZeroPurchasePriceTest() {
        BigDecimal buyPrice = new BigDecimal("0.0");
        BigDecimal sellPrice = new BigDecimal("100.0");
        BigDecimal quantity = new BigDecimal("10");

        List<BigDecimal> prices = List.of(sellPrice);
        Stock stock = new Stock("Free Stock","FREE", prices);
        Share share = new Share(stock, quantity, buyPrice);

        SaleCalculator calculator = new SaleCalculator(share);

        BigDecimal tax = calculator.calculateTax();
        // Tax should be 30% of gain (entire net proceeds is gain)
        assertEquals(0, new BigDecimal("297.00").compareTo(tax), 
                "Tax calculation wrong when purchase price is zero");
    }

    /**
     * Tests sale with zero sales price.
     * Should throw InvalidStockInfoException during Stock construction.
     */
    @Test
    public void saleWithZeroSalesPriceTest() {
        try {
            BigDecimal buyPrice = new BigDecimal("100.0");
            BigDecimal sellPrice = new BigDecimal("0.0");
            BigDecimal quantity = new BigDecimal("10");

            List<BigDecimal> prices = List.of(sellPrice);
            Stock stock = new Stock("Worthless Stock","WORT", prices);

            assertEquals(true, false, 
                    "Should have thrown exception for zero sales price");
        } catch (Exception e) {
            assertEquals(true, true, "Correctly threw exception for zero sales price");
        }
    }
}
