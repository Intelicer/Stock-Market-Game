package edu.ntnu.iir.bidata.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PurchaseTest {

    private Player player;
    private Stock stock;
    private Share share;

    private final BigDecimal PRICE = new BigDecimal("100.00");
    private final BigDecimal QUANTITY = new BigDecimal("10");
    private final BigDecimal TOTAL_COST = new BigDecimal("1005.00");

    @BeforeEach
    void setUp() {
        player = new Player("TestUser", new BigDecimal("2000.00"));
        List<BigDecimal> price = List.of(PRICE);
        stock = new Stock("AAPL", "Apple", price);
        share = new Share(stock, QUANTITY, PRICE);
    }


    /**
     * Tests that committing a purchase withdraws money from the player and marks the purchase as committed.
     */
    @Test
    void commitPurchaseWithdrawsPlayerMoneyTest() {
        BigDecimal initialMoney = player.getTotalMoneySoFar();
        Purchase purchase = new Purchase(share, 1);
        purchase.commit(player);
        assertTrue(player.getTotalMoneySoFar().compareTo(initialMoney) < 0);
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
        assertTrue(player.getTransactionArchive().getTransactions(1).contains(purchase));
    }


    /**
     * Tests that committing an already committed purchase does not change the player's money.
     */
    @Test
    void commitAlreadyCommittedPurchaseTest() {
        Purchase purchase = new Purchase(share, 4);
        purchase.commit(player);
        BigDecimal moneyAfterFirstCommit = player.getTotalMoneySoFar();
        purchase.commit(player);
        assertEquals(0, moneyAfterFirstCommit.compareTo(player.getTotalMoneySoFar()));
    }

    /**
     * Tests that committing a purchase with insufficient funds does not change the player's money and does not commit the purchase.
     */
    @Test
    void commitPurchaseWithInsufficientFundsTest() {
        player = new Player("TestUser", new BigDecimal("100.00")); // Not enough for 10 * 100 + commission
        Purchase purchase = new Purchase(share, 3);
        BigDecimal initialMoney = player.getTotalMoneySoFar();
        purchase.commit(player);
        assertEquals(0, initialMoney.compareTo(player.getTotalMoneySoFar()));
        assertFalse(purchase.isCommitted());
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

}
