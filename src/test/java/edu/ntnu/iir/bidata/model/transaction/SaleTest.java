package edu.ntnu.iir.bidata.model.transaction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import edu.ntnu.iir.bidata.model.Player;
import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.model.calculator.SaleCalculator;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


/**
 * Tests the class Sale.
 *
 * <p>The following is tested:</p>
 *
 * <b>Positive tests:</b>
 * <ul>
 *   <li>Creating a valid sale with proper parameters</li>
 *   <li>Sale is not committed initially</li>
 *   <li>Committing a sale increases the player's money</li>
 *   <li>Committing a sale removes the share from the player's portfolio</li>
 *   <li>Committing a sale adds the transaction to the player's archive</li>
 *   <li>Sale calculator is properly initialized</li>
 *   <li>Accessor methods (getShare, getWeek, getCalculator) work correctly</li>
 *   <li>Committed status is properly set after commit</li>
 *   <li>Multiple sequential sales work correctly</li>
 * </ul>
 *
 * <b>Negative tests:</b>
 * <ul>
 *   <li>Creating a sale with null share throws NullPointerException</li>
 *   <li>Creating a sale with zero week throws IllegalArgumentException</li>
 *   <li>Creating a sale with negative week throws IllegalArgumentException</li>
 *   <li>Committing with null player throws NullPointerException</li>
 *   <li>Committing an already committed sale throws IllegalStateException</li>
 *   <li>Committing a sale when share not in portfolio throws IllegalStateException</li>
 * </ul>
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class SaleTest {

    private Player player;
    private Stock stock;
    private Share share;
    private final BigDecimal PRICE = new BigDecimal("100.00");
    private final BigDecimal QUANTITY = new BigDecimal("10");

    /**
     * Sets up a new player, stock, and share before each test.
     */
    @BeforeEach
    void setUp() {
        player = new Player("TestUser", new BigDecimal("0.00"));
        List<BigDecimal> price = List.of(PRICE);
        stock = new Stock("AAPL", "Apple", price);
        share = new Share(stock, QUANTITY, PRICE);
    }

    // ==================== POSITIVE TESTS ====================

    /**
     * Tests that a valid sale transaction is created successfully.
     */
    @Test
    void createsValidSaleSuccessfullyTest() {
        Sale sale = new Sale(share, 1);

        assertNotNull(sale);
        assertEquals(share, sale.getShare());
        assertEquals(1, sale.getWeek());
    }

    /**
     * Tests that a sale is not committed immediately after construction.
     */
    @Test
    void saleIsNotCommittedInitiallyTest() {
        Sale sale = new Sale(share, 1);

        assertFalse(sale.isCommitted());
    }

    /**
     * Tests that committing a sale increases the player's money and marks the sale as committed.
     */
    @Test
    void commitSaleIncreasesPlayerMoneyTest() {
        player.getPortfolio().addShare(share);
        BigDecimal initialMoney = player.getMoney();

        Sale sale = new Sale(share, 1);
        sale.commit(player);

        assertTrue(player.getMoney().compareTo(initialMoney) > 0);
        assertTrue(sale.isCommitted());
    }

    /**
     * Tests that committing a sale removes the share from the player's portfolio.
     */
    @Test
    void commitSaleRemovesShareFromPortfolioTest() {
        player.getPortfolio().addShare(share);

        Sale sale = new Sale(share, 2);
        sale.commit(player);

        assertTrue(player.getPortfolio().isEmpty());
    }

    /**
     * Tests that committing a sale adds the transaction to the player's transaction archive.
     */
    @Test
    void commitSaleAddsToTransactionArchiveTest() {
        player.getPortfolio().addShare(share);

        Sale sale = new Sale(share, 1);
        sale.commit(player);

        assertTrue(player.getTransactionArchive().getTransactions(1).contains(sale));
    }

    /**
     * Tests that committing an already committed sale throws an exception.
     */
    @Test
    void commitAlreadyCommittedSaleTest() {
        player.getPortfolio().addShare(share);

        Sale sale = new Sale(share, 4);
        sale.commit(player);

        assertThrows(IllegalStateException.class, () -> sale.commit(player));
    }

    /**
     * Tests that committing a sale when the share is not in the portfolio throws an exception.
     */
    @Test
    void commitSaleWithoutShareInPortfolioTest() {
        Sale sale = new Sale(share, 2);

        assertThrows(IllegalStateException.class, () -> sale.commit(player));
    }

    /**
     * Tests that the sale calculator is properly initialized for a sale.
     */
    @Test
    void saleCalculatorIsInitializedTest() {
        Sale sale = new Sale(share, 3);
        assertNotNull(sale.getCalculator());
        assertInstanceOf(SaleCalculator.class, sale.getCalculator());
    }

    /**
     * Tests that accessor methods return correct values.
     */
    @Test
    void accessorMethodsReturnCorrectValuesTest() {
        Sale sale = new Sale(share, 5);

        assertEquals(share, sale.getShare());
        assertEquals(5, sale.getWeek());
        assertNotNull(sale.getCalculator());
    }

    /**
     * Tests that committed status is properly set to true after commit.
     */
    @Test
    void committedStatusSetToTrueAfterCommitTest() {
        player.getPortfolio().addShare(share);
        Sale sale = new Sale(share, 1);

        assertFalse(sale.isCommitted());
        sale.commit(player);
        assertTrue(sale.isCommitted());
    }

    /**
     * Tests that multiple sequential sales can be committed successfully.
     */
    @Test
    void multipleSequentialSalesCommitSuccessfullyTest() {
        Share share1 = new Share(stock, new BigDecimal("5"), PRICE);
        Share share2 = new Share(stock, new BigDecimal("3"), PRICE);

        player.getPortfolio().addShare(share1);
        player.getPortfolio().addShare(share2);

        BigDecimal initialMoney = player.getMoney();

        Sale sale1 = new Sale(share1, 1);
        sale1.commit(player);

        Sale sale2 = new Sale(share2, 2);
        sale2.commit(player);

        assertTrue(player.getMoney().compareTo(initialMoney) > 0);
        assertTrue(player.getPortfolio().isEmpty());
        assertEquals(2, player.getTransactionArchive().countDistinctWeeks());
    }

    // ==================== NEGATIVE TESTS ====================

    /**
     * Tests that creating a sale with null share throws NullPointerException.
     */
    @Test
    void constructorRejectsNullShareTest() {
        assertThrows(NullPointerException.class, () -> new Sale(null, 1));
    }

    /**
     * Tests that creating a sale with zero week throws IllegalArgumentException.
     */
    @Test
    void constructorRejectsZeroWeekTest() {
        assertThrows(IllegalArgumentException.class, () -> new Sale(share, 0));
    }

    /**
     * Tests that creating a sale with negative week throws IllegalArgumentException.
     */
    @Test
    void constructorRejectsNegativeWeekTest() {
        assertThrows(IllegalArgumentException.class, () -> new Sale(share, -1));
        assertThrows(IllegalArgumentException.class, () -> new Sale(share, -100));
    }

    /**
     * Tests that committing a sale with null player throws NullPointerException.
     */
    @Test
    void commitRejectsNullPlayerTest() {
        Sale sale = new Sale(share, 1);

        assertThrows(NullPointerException.class, () -> sale.commit(null));
    }



    /**
     * Tests that committing a sale after removing the share from portfolio throws exception.
     */
    @Test
    void commitSaleAfterShareRemovedFromPortfolioThrowsExceptionTest() {
        player.getPortfolio().addShare(share);
        player.getPortfolio().removeShare(share);

        Sale sale = new Sale(share, 1);

        assertThrows(IllegalStateException.class, () -> sale.commit(player));
    }

}
