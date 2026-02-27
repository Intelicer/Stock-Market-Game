package edu.ntnu.iir.bidata.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;


/**
 * Tests the class Sale.
 *
 * <p>The following is tested:</p>
 *
 * <b>Positive tests:</b>
 * <ul>
 *   <li>Committing a sale increases the player's money</li>
 *   <li>Committing a sale removes the share from the player's portfolio</li>
 *   <li>Committing a sale adds the transaction to the player's archive</li>
 *   <li>Sale calculator is properly initialized</li>
 * </ul>
 *
 * <b>Negative tests:</b>
 * <ul>
 *   <li>Committing an already committed sale does not change the player's money</li>
 *   <li>Committing a sale when the share is not in the portfolio does not change the player's money
 *       and does not commit the sale</li>
 * </ul>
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

    /**
     * Tests that committing a sale increases the player's money and marks the sale as committed.
     */
    @Test
    void commitSaleIncreasesPlayerMoneyTest() {
        player.getPortfolio().addShare(share);
        BigDecimal initialMoney = player.getTotalMoneySoFar();

        Sale sale = new Sale(share, 1);
        sale.commit(player);

        assertTrue(player.getTotalMoneySoFar().compareTo(initialMoney) > 0);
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

        assertFalse(player.getPortfolio().contains(share));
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
     * Tests that committing an already committed sale does not change the player's money.
     */
    @Test
    void commitAlreadyCommittedSaleTest() {
        player.getPortfolio().addShare(share);

        Sale sale = new Sale(share, 4);
        sale.commit(player);
        BigDecimal moneyAfterFirstCommit = player.getTotalMoneySoFar();

        sale.commit(player);

        assertEquals(0, moneyAfterFirstCommit.compareTo(player.getTotalMoneySoFar()));
    }

    /**
     * Tests that committing a sale when the share is not in the portfolio does not change the player's money
     * and does not commit the sale.
     */
    @Test
    void commitSaleWithoutShareInPortfolioTest() {
        BigDecimal initialMoney = player.getTotalMoneySoFar();

        Sale sale = new Sale(share, 2);
        sale.commit(player);

        assertEquals(0, initialMoney.compareTo(player.getTotalMoneySoFar()));
        assertFalse(sale.isCommitted());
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

}
