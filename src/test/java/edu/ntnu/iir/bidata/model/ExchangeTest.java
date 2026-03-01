package edu.ntnu.iir.bidata.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


/**
 * Tests the class Exchange.
 *
 * <p>The following is tested:</p>
 * <b>Positive tests:</b>
 * <ul>
 *   <li>Creation of Exchange object with valid name and stocks</li>
 *   <li>Getting name and week values</li>
 *   <li>Checking if a stock exists in the exchange</li>
 *   <li>Getting a stock by symbol</li>
 *   <li>Buying a stock successfully</li>
 *   <li>Selling a stock successfully</li>
 * </ul>
 * <b>Negative tests:</b>
 * <ul>
 *   <li>Attempting to buy a stock that does not exist</li>
 * </ul>
 */
public class ExchangeTest {

    private Exchange exchange;
    private Stock stock;
    private Player player;

    /**
     * Sets up a fresh Exchange, Stock, and Player before each test.
     * Ensures each test runs with a clean and consistent state.
     */
    @BeforeEach
    void setUp() {
        stock = new Stock("AAPL", "Apple", List.of(new BigDecimal("100.00")));
        exchange = new Exchange("TestExchange", List.of(stock));
        player = new Player("Mesout", new BigDecimal("2000.00"));
    }

    /**
     * Tests that Exchange constructor correctly sets name and week.
     */
    @Test
    void creationOfValidExchangeTest() {
        assertEquals("TestExchange", exchange.getName());
        assertEquals(1, exchange.getWeek());
    }

    /**
     * Tests that hasStock returns true for existing stock and false for non-existing stock.
     */
    @Test
    void hasStockReturnsCorrectlyTest() {
        assertTrue(exchange.hasStock("Apple"));
        assertFalse(exchange.hasStock("GOOG"));
    }

    /**
     * Tests that getStock returns the correct stock or null if not found.
     */
    @Test
    void getStockReturnsCorrectStockOrNullTest() {
        assertEquals(stock, exchange.getStock("Apple"));
        assertNull(exchange.getStock("GOOG"));
    }


    /**
     * Tests that buying a stock adds the share to the player's portfolio and commits the transaction.
     */
    @Test
    void buyStockAddsShareAndCommitsTransactionTest() {
        Transaction transaction = exchange.buy("Apple", new BigDecimal("5"), player);
        assertTrue(transaction instanceof Purchase);
        assertTrue(player.getPortfolio().contains(((Purchase) transaction).getShare()));
        assertTrue(transaction.isCommitted());
    }

    /**
     * Tests that buying a non-existent stock throws IllegalArgumentException.
     */
    @Test
    void buyStockThrowsExceptionIfStockNotFoundTest() {
        assertThrows(IllegalArgumentException.class, () ->
                exchange.buy("GOOG", new BigDecimal("5"), player));
    }

    /**
     * Tests that selling a share removes it from the player's portfolio and commits the transaction.
     */
    @Test
    void sellStockRemovesShareAndCommitsTransactionTest() {
        Transaction purchase = exchange.buy("Apple", new BigDecimal("2"), player);
        Share share = ((Purchase) purchase).getShare();

        Transaction sale = exchange.sell(share, player);
        assertTrue(sale instanceof Sale);
        assertTrue(sale.isCommitted());
        assertFalse(player.getPortfolio().contains(share));
    }
}
