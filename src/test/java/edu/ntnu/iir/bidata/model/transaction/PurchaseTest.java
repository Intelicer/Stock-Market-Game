package edu.ntnu.iir.bidata.model.transaction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import edu.ntnu.iir.bidata.model.Player;
import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.model.calculator.PurchaseCalculator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;


/**
 * Tests the class Purchase.
 *
 * <p>The following is tested:</p>
 *
 * <b>Positive tests:</b>
 * <ul>
 *   <li>Creating a valid purchase with proper parameters</li>
 *   <li>Purchase is not committed initially</li>
 *   <li>Committing a purchase withdraws money from the player</li>
 *   <li>Committing a purchase adds the share to the player's portfolio</li>
 *   <li>Committing a purchase adds the transaction to the player's archive</li>
 *   <li>Purchase calculator is properly initialized</li>
 *   <li>Accessor methods (getShare, getWeek, getCalculator) work correctly</li>
 *   <li>Committed status is properly set after commit</li>
 *   <li>Multiple sequential purchases work correctly</li>
 * </ul>
 *
 * <b>Negative tests:</b>
 * <ul>
 *   <li>Creating a purchase with null share throws NullPointerException</li>
 *   <li>Creating a purchase with zero week throws IllegalArgumentException</li>
 *   <li>Creating a purchase with negative week throws IllegalArgumentException</li>
 *   <li>Committing with null player throws NullPointerException</li>
 *   <li>Committing an already committed purchase throws IllegalStateException</li>
 *   <li>Committing a purchase with insufficient funds throws IllegalStateException</li>
 * </ul>
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class PurchaseTest {

    private Player player;
    private Stock stock;
    private Share share;

    private final BigDecimal PRICE = new BigDecimal("100.00");
    private final BigDecimal QUANTITY = new BigDecimal("10");

    @BeforeEach
    void setUp() {
        player = new Player("TestUser", new BigDecimal("2000.00"));
        List<BigDecimal> price = List.of(PRICE);
        stock = new Stock("AAPL", "Apple", price);
        share = new Share(stock, QUANTITY, PRICE);
    }

    // ==================== POSITIVE TESTS ====================

    /**
     * Tests that a valid purchase transaction is created successfully.
     */
    @Test
    void createsValidPurchaseSuccessfullyTest() {
        Purchase purchase = new Purchase(share, 1);

        assertNotNull(purchase);
        assertEquals(share, purchase.getShare());
        assertEquals(1, purchase.getWeek());
    }

    /**
     * Tests that a purchase is not committed immediately after construction.
     */
    @Test
    void purchaseIsNotCommittedInitiallyTest() {
        Purchase purchase = new Purchase(share, 1);

        assertFalse(purchase.isCommitted());
    }

    /**
     * Tests that committing a purchase withdraws money from the player and marks the purchase as committed.
     */
    @Test
    void commitPurchaseWithdrawsPlayerMoneyTest() {
        BigDecimal initialMoney = player.getMoney();
        Purchase purchase = new Purchase(share, 1);
        purchase.commit(player);
        assertTrue(player.getMoney().compareTo(initialMoney) < 0);
        assertTrue(purchase.isCommitted());
    }

    /**
     * Tests that committing a purchase adds the share to the player's portfolio.
     */
    @Test
    void commitPurchaseAddsShareToPortfolioTest() {
        Purchase purchase = new Purchase(share, 3);
        purchase.commit(player);
        assertTrue(player.getPortfolio().contains(share));
    }

    /**
     * Tests that committing a purchase adds the transaction to the player's transaction archive.
     */
    @Test
    void commitPurchaseAddsToTransactionArchiveTest() {
        Purchase purchase = new Purchase(share, 2);
        purchase.commit(player);
        assertTrue(player.getTransactionArchive().getTransactions(2).contains(purchase));
    }

    /**
     * Tests that the purchase calculator is properly initialized for a purchase.
     */
    @Test
    void purchaseCalculatorIsInitializedTest() {
        Purchase purchase = new Purchase(share, 2);
        assertNotNull(purchase.getCalculator());
        assertInstanceOf(PurchaseCalculator.class, purchase.getCalculator());
    }

    /**
     * Tests that accessor methods return correct values.
     */
    @Test
    void accessorMethodsReturnCorrectValuesTest() {
        Purchase purchase = new Purchase(share, 5);

        assertEquals(share, purchase.getShare());
        assertEquals(5, purchase.getWeek());
        assertNotNull(purchase.getCalculator());
    }

    /**
     * Tests that committed status is properly set to true after commit.
     */
    @Test
    void committedStatusSetToTrueAfterCommitTest() {
        Purchase purchase = new Purchase(share, 1);

        assertFalse(purchase.isCommitted());
        purchase.commit(player);
        assertTrue(purchase.isCommitted());
    }

    /**
     * Tests that multiple sequential purchases can be committed successfully.
     */
    @Test
    void multipleSequentialPurchasesCommitSuccessfullyTest() {
        Share share1 = new Share(stock, new BigDecimal("5"), PRICE);
        Share share2 = new Share(stock, new BigDecimal("3"), PRICE);

        BigDecimal initialMoney = player.getMoney();

        Purchase purchase1 = new Purchase(share1, 1);
        purchase1.commit(player);

        Purchase purchase2 = new Purchase(share2, 2);
        purchase2.commit(player);

        assertTrue(player.getMoney().compareTo(initialMoney) < 0);
        assertEquals(2, player.getPortfolio().getShares().size());
        assertEquals(2, player.getTransactionArchive().countDistinctWeeks());
    }

    // ==================== NEGATIVE TESTS ====================

    /**
     * Tests that creating a purchase with null share throws NullPointerException.
     */
    @Test
    void constructorRejectsNullShareTest() {
        assertThrows(NullPointerException.class, () -> new Purchase(null, 1));
    }

    /**
     * Tests that creating a purchase with zero week throws IllegalArgumentException.
     */
    @Test
    void constructorRejectsZeroWeekTest() {
        assertThrows(IllegalArgumentException.class, () -> new Purchase(share, 0));
    }

    /**
     * Tests that creating a purchase with negative week throws IllegalArgumentException.
     */
    @Test
    void constructorRejectsNegativeWeekTest() {
        assertThrows(IllegalArgumentException.class, () -> new Purchase(share, -1));
        assertThrows(IllegalArgumentException.class, () -> new Purchase(share, -100));
    }

    /**
     * Tests that committing a purchase with null player throws NullPointerException.
     */
    @Test
    void commitRejectsNullPlayerTest() {
        Purchase purchase = new Purchase(share, 1);
        assertThrows(NullPointerException.class, () -> purchase.commit(null));
    }

    /**
     * Tests that committing an already committed purchase throws IllegalStateException.
     */
    @Test
    void commitAlreadyCommittedPurchaseTest() {
        Purchase purchase = new Purchase(share, 4);
        purchase.commit(player);
        assertThrows(IllegalStateException.class, () -> purchase.commit(player));
    }

    /**
     * Tests that committing a purchase with insufficient funds throws IllegalStateException.
     */
    @Test
    void commitPurchaseWithInsufficientFundsTest() {
        Player poorPlayer = new Player("TestUser", new BigDecimal("50.00"));
        Purchase purchase = new Purchase(share, 3);
        assertThrows(IllegalStateException.class, () -> purchase.commit(poorPlayer));
    }

    /**
     * Tests that money is not withdrawn if purchase fails due to insufficient funds.
     */
    @Test
    void moneyNotWithdrawnWhenInsufficientFundsTest() {
        Player poorPlayer = new Player("TestUser", new BigDecimal("50.00"));
        BigDecimal initialMoney = poorPlayer.getMoney();
        Purchase purchase = new Purchase(share, 1);

        assertThrows(IllegalStateException.class, () -> purchase.commit(poorPlayer));
        assertEquals(initialMoney, poorPlayer.getMoney());
    }

    /**
     * Tests that portfolio remains empty when purchase fails.
     */
    @Test
    void portfolioRemainEmptyWhenPurchaseFailsTest() {
        Player poorPlayer = new Player("TestUser", new BigDecimal("50.00"));
        Purchase purchase = new Purchase(share, 1);

        assertThrows(IllegalStateException.class, () -> purchase.commit(poorPlayer));
        assertTrue(poorPlayer.getPortfolio().isEmpty());
    }

}
