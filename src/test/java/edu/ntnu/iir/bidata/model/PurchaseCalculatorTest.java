package edu.ntnu.iir.bidata.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests the class PurchaseCalculator.
 *
 * <p>The following is tested:</p>
 *
 * <b>Positive tests:</b>
 * <ul>
 *   <li>Correct calculation of gross amount, commission, tax, and total cost for a purchase</li>
 *   <li>Handling of valid price and quantity values</li>
 * </ul>
 *
 */
public class PurchaseCalculatorTest {

    /**
     * Tests that PurchaseCalculator correctly calculates gross, commission, tax, and total
     * for a standard purchase scenario with valid price and quantity.
     */
    @Test
    public void saleWithProfitTest() {
        BigDecimal price = new BigDecimal("100.0");
        BigDecimal quantity = new BigDecimal("10");

        List<BigDecimal> prices = List.of(price);
        Stock stock = new Stock("Meta Platforms", "META", prices);
        Share share = new Share(stock, quantity, price);

        PurchaseCalculator calculator = new PurchaseCalculator(share);

        BigDecimal expectedGross = new BigDecimal("1000.0");
        BigDecimal expectedCommission = new BigDecimal("5.0000");
        BigDecimal expectedTotal = new BigDecimal("1005.0");

        assertEquals(0,expectedGross.compareTo(calculator.calculateGross()),"Gross value Wrong");
        assertEquals(0,BigDecimal.ZERO.compareTo(calculator.calculateTax()),"Tax should be 0");
        assertEquals(0, expectedTotal.compareTo(calculator.calculateTotal()),"Total cost wrong");
        assertEquals(0,expectedCommission.compareTo(calculator.calculateCommission()),
                "Commission Wrong");
    }
}
