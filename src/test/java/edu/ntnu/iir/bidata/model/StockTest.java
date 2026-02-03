package edu.ntnu.iir.bidata.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the class Stock.
 *
 * <p>The following is tested:</p>
 *
 * <b>Positive tests:</b>
 * <ul>
 *   <li>creation of Stock object with valid name and price</li>
 *   <li>getting name and price values</li>
 *   <li>updating the stock's name using setName and verifying the change</li>
 *   <li>updating the stock's price using setPrice and verifying the change</li>
 * </ul>
 *
 * <b>Negative tests:</b>
 * <ul>
 *   <li>creation of stock with null, blank or whitespace only name</li>
 * </ul>
 *
 */
public class StockTest {

    /**
     * Tests that Stock constructor correctly sets name and price with valid input.
     * Verifies that the getter methods return the expected values.
     */
    @Test
    public void creationOfValidStockTest() {
        Stock stock = new Stock("NHY", 170);
        assertEquals("NHY", stock.getName());
        assertEquals(170, stock.getPrice());
    }

    /**
     * Tests that the constructor throws IllegalArgumentException when stock name is invalid.
     * Verifies that null only strings are rejected.
     */
    @Test
    public void shouldThrowExceptionWhenStockNameIsInvalidTest() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Player(null, 200);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Player("", 3500);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Player("   ", 1000);
        });
    }

    /**
     * Tests that the stock's name is correctly updated when setName() is called.
     */
    @Test
    public void setName_UpdatesStockNameTest() {
        Stock stock = new Stock("GOOGL", 1000);
        stock.setName("GOOGL");
        assertEquals("GOOGL", stock.getName());
    }

    /**
     * Tests that the stock's price is correctly updated when setPrice() is called.
     */
    @Test
    public void SetPrice_UpdatesStockPriceTest() {
        Stock stock = new Stock("TSLA", 198);
        stock.setPrice(199);
        assertEquals(199, stock.getPrice());
    }
}