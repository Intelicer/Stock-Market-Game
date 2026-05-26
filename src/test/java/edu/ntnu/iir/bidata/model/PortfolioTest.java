package edu.ntnu.iir.bidata.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

/**
 * Tests the class Portfolio.
 *
 * <p>The following is tested:</p>
 * <b>Positive tests:</b>
 * <ul>
 *   <li>Adding a share to the portfolio</li>
 *   <li>Adding multiple shares to the portfolio</li>
 *   <li>Adding multiple shares from the same stock</li>
 *   <li>Removing a share from the portfolio</li>
 *   <li>Checking if a share exists in the portfolio</li>
 *   <li>Getting all shares in the portfolio</li>
 *   <li>Getting shares by stock symbol</li>
 *   <li>Checking if the portfolio is empty</li>
 *   <li>Clearing all shares from the portfolio</li>
 *   <li>Portfolio size after various operations</li>
 *   <li>Removing and re-adding shares</li>
 *   <li>Multiple queries for same symbol</li>
 * </ul>
 * <b>Negative tests:</b>
 * <ul>
 *   <li>Adding a null share</li>
 *   <li>Removing a null share</li>
 *   <li>Removing a share not present</li>
 *   <li>Checking for a share never added</li>
 *   <li>Getting shares by null symbol</li>
 *   <li>Case sensitivity in symbol lookups</li>
 *   <li>Getting shares by non-existent symbol</li>
 *   <li>Getting shares from empty portfolio</li>
 * </ul>
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
class PortfolioTest {

    private Portfolio portfolio;
    private Stock stockA;
    private Stock stockB;
    private Stock stockC;
    private Share shareA;
    private Share shareB;
    private Share shareC;
    private Share shareA2;

    /**
     * Sets up a fresh Portfolio and sample stocks and shares before each test.
     * Ensures each test runs with a clean and consistent state.
     */
    @BeforeEach
    void setUp() {
        portfolio = new Portfolio();
        stockA = new Stock("Apple Inc", "AAPL", List.of(new BigDecimal("100.00")));
        stockB = new Stock("Google Inc", "GOOG", List.of(new BigDecimal("200.00")));
        stockC = new Stock("Microsoft Corp", "MSFT", List.of(new BigDecimal("300.00")));
        shareA = new Share(stockA, new BigDecimal("5"), new BigDecimal("100.00"));
        shareB = new Share(stockB, new BigDecimal("10"), new BigDecimal("200.00"));
        shareC = new Share(stockC, new BigDecimal("3"), new BigDecimal("300.00"));
        shareA2 = new Share(stockA, new BigDecimal("7"), new BigDecimal("100.00"));
    }

    // ==================== POSITIVE TESTS ====================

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
     * Tests that adding multiple shares works correctly.
     */
    @Test
    void addMultipleSharesSuccessfullyTest() {
        assertTrue(portfolio.addShare(shareA));
        assertTrue(portfolio.addShare(shareB));
        assertTrue(portfolio.addShare(shareC));
        
        assertEquals(3, portfolio.getShares().size());
        assertTrue(portfolio.contains(shareA));
        assertTrue(portfolio.contains(shareB));
        assertTrue(portfolio.contains(shareC));
    }

    /**
     * Tests that adding multiple shares from the same stock works.
     */
    @Test
    void addMultipleSharesFromSameStockTest() {
        assertTrue(portfolio.addShare(shareA));
        assertTrue(portfolio.addShare(shareA2));
        
        assertEquals(2, portfolio.getShares().size());
        List<Share> appleShares = portfolio.getShares("AAPL");
        assertEquals(2, appleShares.size());
        assertTrue(appleShares.contains(shareA));
        assertTrue(appleShares.contains(shareA2));
    }

    /**
     * Tests that removing a share returns true and the share is removed.
     */
    @Test
    void removeShareSuccessfullyTest() {
        portfolio.addShare(shareA);
        assertTrue(portfolio.removeShare(shareA));
        assertFalse(portfolio.contains(shareA));
        assertEquals(0, portfolio.getShares().size());
    }

    /**
     * Tests that removing one share from multiple shares works correctly.
     */
    @Test
    void removeOneShareFromMultipleTest() {
        portfolio.addShare(shareA);
        portfolio.addShare(shareB);
        portfolio.addShare(shareC);
        
        assertTrue(portfolio.removeShare(shareB));
        assertEquals(2, portfolio.getShares().size());
        assertTrue(portfolio.contains(shareA));
        assertFalse(portfolio.contains(shareB));
        assertTrue(portfolio.contains(shareC));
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
     * Tests that getShares returns unmodifiable list.
     */
    @Test
    void getShares_ReturnsUnmodifiableListTest() {
        portfolio.addShare(shareA);
        List<Share> shares = portfolio.getShares();
        
        assertThrows(UnsupportedOperationException.class, () -> {
            shares.add(shareB);
        });
    }

    /**
     * Tests that getShares(symbol) returns shares matching the symbol.
     */
    @Test
    void getSharesBySymbolReturnsCorrectSharesTest() {
        portfolio.addShare(shareA);
        portfolio.addShare(shareB);
        List<Share> appleShares = portfolio.getShares("AAPL");
        assertEquals(1, appleShares.size());
        assertEquals(shareA, appleShares.get(0));
        
        List<Share> googleShares = portfolio.getShares("GOOG");
        assertEquals(1, googleShares.size());
        assertEquals(shareB, googleShares.get(0));
    }

    /**
     * Tests that getShares(symbol) returns unmodifiable list.
     */
    @Test
    void getSharesBySymbol_ReturnsUnmodifiableListTest() {
        portfolio.addShare(shareA);
        List<Share> shares = portfolio.getShares("AAPL");
        
        assertThrows(UnsupportedOperationException.class, () -> {
            shares.add(shareB);
        });
    }

    /**
     * Tests that getShares(symbol) returns empty list if none found.
     */
    @Test
    void getSharesBySymbolReturnsEmptyListIfNoneFoundTest() {
        portfolio.addShare(shareA);
        List<Share> googleShares = portfolio.getShares("GOOG");
        assertTrue(googleShares.isEmpty());
        assertEquals(0, googleShares.size());
    }

    /**
     * Tests that isEmpty returns true when portfolio is empty.
     */
    @Test
    void returnsTrueWhenEmptyTest() {
        assertTrue(portfolio.isEmpty());
    }

    /**
     * Tests that isEmpty returns false when portfolio has shares.
     */
    @Test
    void returnsFalseWhenNotEmptyTest() {
        portfolio.addShare(shareA);
        assertFalse(portfolio.isEmpty());
    }

    /**
     * Tests that clearing shares removes all shares from portfolio.
     */
    @Test
    void clearSharesRemovesAllSharesTest() {
        portfolio.addShare(shareA);
        portfolio.addShare(shareB);
        portfolio.addShare(shareC);
        
        assertEquals(3, portfolio.getShares().size());
        portfolio.clearShares();
        assertEquals(0, portfolio.getShares().size());
        assertTrue(portfolio.isEmpty());
    }

    /**
     * Tests that removing and re-adding same share works correctly.
     */
    @Test
    void removeAndReAddShareTest() {
        portfolio.addShare(shareA);
        assertTrue(portfolio.contains(shareA));
        
        portfolio.removeShare(shareA);
        assertFalse(portfolio.contains(shareA));
        
        assertTrue(portfolio.addShare(shareA));
        assertTrue(portfolio.contains(shareA));
    }

    /**
     * Tests multiple queries for the same symbol work consistently.
     */
    @Test
    void multipleQueriesForSameSymbolTest() {
        portfolio.addShare(shareA);
        portfolio.addShare(shareA2);
        
        List<Share> query1 = portfolio.getShares("AAPL");
        List<Share> query2 = portfolio.getShares("AAPL");
        
        assertEquals(2, query1.size());
        assertEquals(2, query2.size());
        assertEquals(query1.size(), query2.size());
    }

    /**
     * Tests portfolio operations with single share.
     */
    @Test
    void portfolioOperationsWithSingleShareTest() {
        assertTrue(portfolio.isEmpty());
        portfolio.addShare(shareA);
        assertFalse(portfolio.isEmpty());
        assertEquals(1, portfolio.getShares().size());
        assertEquals(shareA, portfolio.getShares().get(0));
    }

    /**
     * Tests that adding same share twice adds it twice to portfolio.
     */
    @Test
    void addSameShareTwiceTest() {
        assertTrue(portfolio.addShare(shareA));
        assertTrue(portfolio.addShare(shareA));
        
        assertEquals(2, portfolio.getShares().size());
    }

    // ==================== NEGATIVE TESTS ====================

    /**
     * Tests that adding a null share returns false.
     */
    @Test
    void addNullShareReturnsFalseTest() {
        assertFalse(portfolio.addShare(null));
        assertTrue(portfolio.isEmpty());
    }

    /**
     * Tests that removing a null share returns false.
     */
    @Test
    void removeNullShareReturnsFalseTest() {
        portfolio.addShare(shareA);
        assertFalse(portfolio.removeShare(null));
        assertEquals(1, portfolio.getShares().size());
    }

    /**
     * Tests that removing a share not present returns false.
     */
    @Test
    void removeShareNotPresentReturnsFalseTest() {
        portfolio.addShare(shareA);
        assertFalse(portfolio.removeShare(shareB));
        assertEquals(1, portfolio.getShares().size());
    }

    /**
     * Tests that removing from empty portfolio returns false.
     */
    @Test
    void removeFromEmptyPortfolioReturnsFalseTest() {
        assertFalse(portfolio.removeShare(shareA));
        assertTrue(portfolio.isEmpty());
    }

    /**
     * Tests that getShares(symbol) throws IllegalArgumentException if symbol is null.
     */
    @Test
    void getSharesBySymbolThrowsExceptionIfNullTest() {
        portfolio.addShare(shareA);
        assertThrows(IllegalArgumentException.class, () -> portfolio.getShares(null));
    }

    /**
     * Tests that getShares(symbol) is case-sensitive.
     */
    @Test
    void getSharesBySymbol_CaseSensitiveTest() {
        portfolio.addShare(shareA);
        
        List<Share> correctCase = portfolio.getShares("AAPL");
        assertEquals(1, correctCase.size());
        
        List<Share> wrongCase = portfolio.getShares("aapl");
        assertTrue(wrongCase.isEmpty());
        
        List<Share> mixedCase = portfolio.getShares("AaPl");
        assertTrue(mixedCase.isEmpty());
    }

    /**
     * Tests that getShares(symbol) returns empty for non-existent symbol.
     */
    @Test
    void getSharesBySymbol_NonExistentSymbolReturnsEmptyTest() {
        portfolio.addShare(shareA);
        portfolio.addShare(shareB);
        
        List<Share> shares = portfolio.getShares("TSLA");
        assertTrue(shares.isEmpty());
    }

    /**
     * Tests that getShares(symbol) from empty portfolio returns empty list.
     */
    @Test
    void getSharesFromEmptyPortfolioReturnsEmptyTest() {
        List<Share> shares = portfolio.getShares("AAPL");
        assertTrue(shares.isEmpty());
        assertEquals(0, shares.size());
    }

    /**
     * Tests that clearing empty portfolio doesn't cause errors.
     */
    @Test
    void clearEmptyPortfolioTest() {
        assertTrue(portfolio.isEmpty());
        portfolio.clearShares();
        assertTrue(portfolio.isEmpty());
    }

    /**
     * Tests that removing the same share twice doesn't cause errors.
     */
    @Test
    void removeShareTwiceTest() {
        portfolio.addShare(shareA);
        assertTrue(portfolio.removeShare(shareA));
        assertFalse(portfolio.removeShare(shareA));
        assertTrue(portfolio.isEmpty());
    }

    /**
     * Tests sequential add and remove operations.
     */
    @Test
    void sequentialAddRemoveOperationsTest() {
        assertTrue(portfolio.addShare(shareA));
        assertEquals(1, portfolio.getShares().size());
        
        assertTrue(portfolio.addShare(shareB));
        assertEquals(2, portfolio.getShares().size());
        
        assertTrue(portfolio.removeShare(shareA));
        assertEquals(1, portfolio.getShares().size());
        
        assertTrue(portfolio.addShare(shareC));
        assertEquals(2, portfolio.getShares().size());
    }

    /**
     * Tests that empty symbol string returns empty list.
     */
    @Test
    void getSharesByEmptyStringSymbolReturnsEmptyTest() {
        portfolio.addShare(shareA);
        List<Share> shares = portfolio.getShares("");
        assertTrue(shares.isEmpty());
    }
}
