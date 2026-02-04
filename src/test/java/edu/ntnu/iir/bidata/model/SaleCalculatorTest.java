package edu.ntnu.iir.bidata.model;

import org.junit.jupiter.api.Test;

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
 *   <li>Handling of valid price and quantity values</li>
 * </ul>
 *
 */
public class SaleCalculatorTest {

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
     * Tests that SaleCalculator correctly calculates tax and total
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

        BigDecimal tax = calculator.calculateTax();
        BigDecimal total = calculator.calculateTotal();

        assertEquals(0, BigDecimal.ZERO.compareTo(calculator.calculateTax()),
                "Tax should be 0 on a loss");
    }
}
