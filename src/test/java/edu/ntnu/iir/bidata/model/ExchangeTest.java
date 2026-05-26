package edu.ntnu.iir.bidata.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import edu.ntnu.iir.bidata.model.exception.InvalidPlayerInfoException;
import edu.ntnu.iir.bidata.model.exception.InvalidShareInfoException;
import edu.ntnu.iir.bidata.model.exception.InvalidStockInfoException;
import edu.ntnu.iir.bidata.model.transaction.Purchase;
import edu.ntnu.iir.bidata.model.transaction.Sale;
import edu.ntnu.iir.bidata.model.transaction.Transaction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;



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
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class ExchangeTest {

    private Exchange exchange;
    private Stock stock;
    private Player player;
    
    /**
     * SETUP: Initializes a fresh Exchange, Stock, and Player before each test.
     * Ensures each test runs with a clean and consistent state.
     * Creates a test Exchange with one AAPL stock and a player with initial balance.
    */
   @BeforeEach
   void setUp() {
       stock = new Stock("AAPL", "Apple", List.of(new BigDecimal("100.00")));
       exchange = new Exchange("TestExchange", List.of(stock));
       player = new Player("Mesout", new BigDecimal("2000.00"));
    }
    
    
    // ==================== POSITIVE TESTS ====================
    /**
     * Verifies that an Exchange object can be created with valid parameters
     * and that the name and initial week value are returned correctly.
     * Tests basic constructor functionality and getter methods.
     */
    @Test
    void creationOfValidExchangeTest() {
        assertEquals("TestExchange", exchange.getName());
        assertEquals(0, exchange.getWeek());
    }

    /**
     * Verifies that hasStock() correctly identifies whether a stock exists in the exchange.
     * Returns true for existing stocks and false for non-existing stocks.
     * Tests both positive and negative lookup scenarios in a single test.
     */
    @Test
    void hasStockReturnsCorrectlyTest() {
        assertTrue(exchange.hasStock("Apple"));
        assertFalse(exchange.hasStock("GOOG"));
    }

    /**
     * Verifies that getStock() returns the correct stock object when it exists.
     * Tests that null is returned when attempting to retrieve a non-existent stock.
     * Validates both successful retrieval and null handling.
     */
    @Test
    void getStockReturnsCorrectStockOrNullTest() {
        assertEquals(stock, exchange.getStock("Apple"));
        assertNull(exchange.getStock("GOOG"));
    }


    /**
     * Verifies that buying a stock through the exchange successfully:
     * - Creates a Purchase transaction object
     * - Adds the purchased share to the player's portfolio
     * - Commits the transaction
     * Validates the complete purchase workflow.
     */
    @Test
    void buyStockAddsShareAndCommitsTransactionTest() {
        exchange.advance();
        Transaction transaction = exchange.buy("Apple", new BigDecimal("5"), player);
        assertTrue(transaction instanceof Purchase);
        assertTrue(player.getPortfolio().contains(((Purchase) transaction).getShare()));
        assertTrue(transaction.isCommitted());
    }

    /**
     * Verifies that selling a stock through the exchange successfully:
     * - Creates a Sale transaction object
     * - Commits the transaction
     * - Removes the share from the player's portfolio
     * Validates the complete sale workflow after a prior purchase.
     */
    @Test
    void sellStockRemovesShareAndCommitsTransactionTest() {
        exchange.advance(); // skip week 0
        Transaction purchase = exchange.buy("Apple", new BigDecimal("2"), player);
        Share share = ((Purchase) purchase).getShare();

        Transaction sale = exchange.sell(share, player);
        assertTrue(sale instanceof Sale);
        assertTrue(sale.isCommitted());
        assertFalse(player.getPortfolio().contains(share));
    }

    
    // ==================== NEGATIVE TESTS ====================
    
    /**
     * Verifies that attempting to buy a stock that does not exist in the exchange
     * throws an InvalidStockInfoException. Validates error handling for invalid stock symbols.
     */
    @Test
    void buyStockThrowsExceptionIfStockNotFoundTest() {
        assertThrows(InvalidStockInfoException.class, () ->
                exchange.buy("GOOG", new BigDecimal("5"), player));
    }

    /**
     * Verifies that attempting to buy with a null player throws InvalidPlayerInfoException.
     * Validates error handling for null player parameter.
     */
    @Test
    void buyStockThrowsExceptionIfPlayerIsNullTest() {
        assertThrows(InvalidPlayerInfoException.class, () ->
                exchange.buy("Apple", new BigDecimal("5"), null));
    }

    /**
     * Verifies that attempting to buy with negative quantity throws IllegalArgumentException.
     * Validates error handling for invalid quantity values.
     */
    @Test
    void buyStockThrowsExceptionIfQuantityIsNegativeTest() {
        assertThrows(IllegalArgumentException.class, () ->
                exchange.buy("Apple", new BigDecimal("-5"), player));
    }

    /**
     * Verifies that attempting to buy with null quantity throws IllegalArgumentException.
     * Validates error handling for null quantity parameter.
     */
    @Test
    void buyStockThrowsExceptionIfQuantityIsNullTest() {
        assertThrows(IllegalArgumentException.class, () ->
                exchange.buy("Apple", null, player));
    }

    /**
     * Verifies that attempting to sell a null share throws InvalidShareInfoException.
     * Validates error handling for null share parameter.
     */
    @Test
    void sellStockThrowsExceptionIfShareIsNullTest() {
        assertThrows(InvalidShareInfoException.class, () ->
                exchange.sell(null, player));
    }

    /**
     * Verifies that attempting to sell with a null player throws InvalidPlayerInfoException.
     * Validates error handling for null player parameter during sale.
     */
    @Test
    void sellStockThrowsExceptionIfPlayerIsNullTest() {
        assertThrows(InvalidPlayerInfoException.class, () ->
                exchange.sell(new Share(stock, new BigDecimal("1"), stock.getSalesPrice()), null));
    }

    /**
     * Verifies that getGainers() throws IllegalArgumentException when limit is zero or negative.
     * Validates error handling for invalid limit parameter.
     */
    @Test
    void getGainersThrowsExceptionIfLimitIsInvalidTest() {
        assertThrows(IllegalArgumentException.class, () ->
                exchange.getGainers(0));
        assertThrows(IllegalArgumentException.class, () ->
                exchange.getGainers(-1));
    }

    /**
     * Verifies that getLosers() throws IllegalArgumentException when limit is zero or negative.
     * Validates error handling for invalid limit parameter.
     */
    @Test
    void getLosersThrowsExceptionIfLimitIsInvalidTest() {
        assertThrows(IllegalArgumentException.class, () ->
                exchange.getLosers(0));
        assertThrows(IllegalArgumentException.class, () ->
                exchange.getLosers(-1));
    }

}
