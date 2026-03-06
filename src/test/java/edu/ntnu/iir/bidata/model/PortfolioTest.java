package edu.ntnu.iir.bidata.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the class Portfolio.
 *
 * <p>The following is tested:</p>
 * <b>Positive tests:</b>
 * <ul>
 *   <li>Adding a share to the portfolio</li>
 *   <li>Removing a share from the portfolio</li>
 *   <li>Checking if a share exists in the portfolio</li>
 *   <li>Getting all shares in the portfolio</li>
 *   <li>Getting shares by stock symbol</li>
 *   <li>Checking if the portfolio is empty</li>
 * </ul>
 * <b>Negative tests:</b>
 * <ul>
 *   <li>Adding a null share</li>
 *   <li>Removing a null share</li>
 *   <li>Removing a share not present</li>
 *   <li>Checking for a share never added</li>
 *   <li>Getting shares by null symbol</li>
 * </ul>
 */

class PortfolioTest {

    private Portfolio portfolio;
    private Stock stockA;
    private Stock stockB;
    private Share shareA;
    private Share shareB;

    /**
     * Sets up a fresh Portfolio and sample stocks and shares before each test.
     * Ensures each test runs with a clean and consistent state.
     */
    @BeforeEach
    void setUp() {
        portfolio = new Portfolio();
        stockA = new Stock("AAPL", "Apple", List.of(new BigDecimal("100.00")));
        stockB = new Stock("GOOG", "Google", List.of(new BigDecimal("200.00")));
        shareA = new Share(stockA, new BigDecimal("5"), new BigDecimal("100.00"));
        shareB = new Share(stockB, new BigDecimal("10"), new BigDecimal("200.00"));
    }

    /**
     * Tests that adding a share returns true and the share is present.
     */
    @Test
    void addsShareSuccessfullyTest() {
        assertTrue(portfolio.addShare(shareA));
        assertTrue(portfolio.contains(shareA));
        assertEquals(1, portfolio.getShares().size());
    }

    /**
     * Tests that adding a null share returns false.
     */
    @Test
    void addNullShareReturnsFalseTest() {
        assertFalse(portfolio.addShare(null));
    }

    /**
     * Tests that removing a share returns true and the share is removed.
     */
    @Test
    void removeShareSuccessfullyTest() {
        portfolio.addShare(shareA);
        assertTrue(portfolio.removeShare(shareA));
        assertFalse(portfolio.contains(shareA));
    }

    /**
     * Tests that removing a null share returns false.
     */
    @Test
    void removeNullShareReturnsFalseTest() {
        assertFalse(portfolio.removeShare(null));
    }

    /**
     * Tests that removing a share not present returns false.
     */
    @Test
    void removeShareNotPresentReturnsFalseTest() {
        assertFalse(portfolio.removeShare(shareA));
    }

    /**
     * Tests that contains returns false for a share never added.
     */
    @Test
    void containsShareNeverAddedReturnsFalseTest() {
        assertFalse(portfolio.contains(shareA));
    }

    /**
     * Tests that contains returns false for null share.
     */
    @Test
    void containsNullShareReturnsFalseTest() {
        assertFalse(portfolio.contains(null));
    }

    /**
     * Tests that getShares returns all shares added.
     */
    @Test
    void getSharesReturnsAllSharesTest() {
        portfolio.addShare(shareA);
        portfolio.addShare(shareB);
        List<Share> shares = portfolio.getShares();
        assertEquals(2, shares.size());
        assertTrue(shares.contains(shareA));
        assertTrue(shares.contains(shareB));
    }

    /**
     * Tests that getShares(symbol) returns shares matching the symbol.
     */
    @Test
    void getSharesBySymbolReturnsCorrectSharesTest() {
        portfolio.addShare(shareA);
        portfolio.addShare(shareB);
        List<Share> appleShares = portfolio.getShares("Apple");
        assertEquals(1, appleShares.size());
        assertEquals(shareA, appleShares.get(0));
        List<Share> googleShares = portfolio.getShares("Google");
        assertEquals(1, googleShares.size());
        assertEquals(shareB, googleShares.get(0));
    }

    /**
     * Tests that getShares(symbol) returns empty list if none found.
     */
    @Test
    void getSharesBySymbolReturnsEmptyListIfNoneFoundTest() {
        portfolio.addShare(shareA);
        List<Share> googleShares = portfolio.getShares("Google");
        assertTrue(googleShares.isEmpty());
    }

    /**
     * Tests that getShares(symbol) throws IllegalArgumentException if symbol is null.
     */
    @Test
    void getSharesBySymbolThrowsExceptionIfNullTest() {
        assertThrows(IllegalArgumentException.class, () -> portfolio.getShares(null));
    }

    /**
     * Tests that isEmpty returns true when portfolio is empty.
     */
    @Test
    void ReturnsTrueWhenEmptyTest() {
        assertTrue(portfolio.isEmpty());
    }

}
