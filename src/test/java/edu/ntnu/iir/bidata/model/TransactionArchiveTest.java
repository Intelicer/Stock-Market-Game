package edu.ntnu.iir.bidata.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the class TransactionArchive.
 *
 * <p>The following is tested:</p>
 *
 * <b>Positive tests:</b>
 * <ul>
 *   <li>Archive is empty initially</li>
 *   <li>Adding a transaction updates the archive</li>
 *   <li>Retrieval of all transactions, purchases, and sales</li>
 *   <li>Counting distinct weeks with transactions</li>
 * </ul>
 *
 * <b>Negative/defensive tests:</b>
 * <ul>
 *   <li>Adding a null transaction throws an exception</li>
 * </ul>
 */
public class TransactionArchiveTest {

    private TransactionArchive archive;
    private Share share;
    private Purchase purchase;
    private Sale sale;

    /**
     * Sets up a new TransactionArchive and sample transactions before each test.
     */
    @BeforeEach
    void setUp() {
        archive = new TransactionArchive();
        share = new Share(new Stock("A", "A", List.of(new BigDecimal("1"))),
                new BigDecimal("1"), new BigDecimal("1"));
        purchase = new Purchase(share, 1);
        sale = new Sale(share, 1);
    }

    /**
     * Tests that the archive is empty when initialized.
     */
    @Test
    void archiveIsEmptyInitiallyTest() {
        assertTrue(archive.isEmpty());
    }

    /**
     * Tests that adding a transaction makes the archive non-empty and contains the transaction.
     */
    @Test
    void addTransactionAndIsEmptyTest() {
        archive.addTransaction(purchase);

        assertFalse(archive.isEmpty());
        assertTrue(archive.getTransactions(1).contains(purchase));
    }

    /**
     * Tests that getTransactions returns all transactions added to the archive.
     */
    @Test
    void getTransactionsReturnsAllTransactionsTest() {
        archive.addTransaction(purchase);
        archive.addTransaction(sale);
        List<Transaction> transactions = archive.getTransactions(1);
        assertEquals(2, transactions.size());
        assertTrue(transactions.contains(purchase));
        assertTrue(transactions.contains(sale));
    }

    /**
     * Tests that getPurchases returns only purchase transactions.
     */
    @Test
    void getPurchasesReturnsOnlyPurchasesTest() {
        archive.addTransaction(purchase);
        archive.addTransaction(sale);
        List<Purchase> purchases = archive.getPurchases();
        assertEquals(1, purchases.size());
        assertEquals(purchase, purchases.get(0));
    }

    /**
     * Tests that getSales returns only sale transactions.
     */
    @Test
    void getSalesReturnsOnlySalesTest() {
        archive.addTransaction(purchase);
        archive.addTransaction(sale);
        List<Sale> sales = archive.getSales();
        assertEquals(1, sales.size());
        assertEquals(sale, sales.get(0));
    }

    /**
     * Tests that countDistinctWeeks returns the correct number of unique weeks with transactions.
     */
    @Test
    void countDistinctWeeks_returnsCorrectCountTest() {

        archive.addTransaction(new Purchase(share, 1));
        archive.addTransaction(new Sale(share, 2));
        archive.addTransaction(new Purchase(share, 2));

        assertEquals(2, archive.countDistinctWeeks());
    }

    /**
     * Tests that adding a null transaction throws a NullPointerException.
     */
    @Test
    void addNullTransactionThrowsExceptionTest() {
        assertThrows(NullPointerException.class, () -> archive.addTransaction(null));
    }

}

