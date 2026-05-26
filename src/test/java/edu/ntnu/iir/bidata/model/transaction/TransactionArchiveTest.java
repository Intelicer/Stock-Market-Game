package edu.ntnu.iir.bidata.model.transaction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.Stock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;


/**
 * Tests the class TransactionArchive.
 *
 * <p>The following is tested:</p>
 *
 * <b>Positive tests:</b>
 * <ul>
 *   <li>Archive is empty initially</li>
 *   <li>Adding a transaction updates the archive</li>
 *   <li>Adding single purchase and sale transactions</li>
 *   <li>Adding multiple mixed transactions</li>
 *   <li>Retrieval of all transactions, purchases, and sales</li>
 *   <li>Filtering transactions by type (purchase/sale)</li>
 *   <li>Counting distinct weeks with transactions</li>
 *   <li>Transactions across different weeks stored correctly</li>
 * </ul>
 *
 * <b>Negative/defensive tests:</b>
 * <ul>
 *   <li>Adding a null transaction throws an exception</li>
 *   <li>Invalid week values (zero and negative) rejected by all methods</li>
 *   <li>Empty results for non-matching weeks</li>
 *   <li>Empty archive state queries</li>
 * </ul>
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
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

    // ==================== POSITIVE TESTS ====================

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
     * Tests adding a single purchase transaction and verifying it is stored.
     */
    @Test
    void addSinglePurchaseTransactionSuccessfullyTest() {
        archive.addTransaction(purchase);

        assertFalse(archive.isEmpty());
        assertEquals(1, archive.getTransactions(1).size());
    }

    /**
     * Tests adding a single sale transaction and verifying it is stored.
     */
    @Test
    void addSingleSaleTransactionSuccessfullyTest() {
        archive.addTransaction(sale);

        assertFalse(archive.isEmpty());
        assertEquals(1, archive.getTransactions(1).size());
    }

    /**
     * Tests adding multiple mixed transactions (purchases and sales) successfully.
     */
    @Test
    void addMultipleMixedTransactionsSuccessfullyTest() {
        archive.addTransaction(purchase);
        archive.addTransaction(sale);
        archive.addTransaction(new Purchase(share, 1));

        assertFalse(archive.isEmpty());
        assertEquals(3, archive.getTransactions(1).size());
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
        List<Purchase> purchases = archive.getPurchases(1);
        assertEquals(1, purchases.size());
        assertEquals(purchase, purchases.get(0));
    }

    /**
     * Tests that getPurchases correctly filters only purchases from mixed transactions.
     */
    @Test
    void getPurchasesFiltersCorrectlyFromMixedTransactionsTest() {
        archive.addTransaction(purchase);
        archive.addTransaction(sale);
        archive.addTransaction(new Purchase(share, 1));
        archive.addTransaction(new Sale(share, 1));

        List<Purchase> purchases = archive.getPurchases(1);

        assertEquals(2, purchases.size());
        assertTrue(purchases.contains(purchase));
    }

    /**
     * Tests that getSales returns only sale transactions.
     */
    @Test
    void getSalesReturnsOnlySalesTest() {
        archive.addTransaction(purchase);
        archive.addTransaction(sale);
        List<Sale> sales = archive.getSales(1);
        assertEquals(1, sales.size());
        assertEquals(sale, sales.get(0));
    }

    /**
     * Tests that getSales correctly filters only sales from mixed transactions.
     */
    @Test
    void getSalesFiltersCorrectlyFromMixedTransactionsTest() {
        archive.addTransaction(purchase);
        archive.addTransaction(sale);
        archive.addTransaction(new Purchase(share, 1));
        archive.addTransaction(new Sale(share, 1));

        List<Sale> sales = archive.getSales(1);

        assertEquals(2, sales.size());
        assertTrue(sales.contains(sale));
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
     * Tests that countDistinctWeeks returns 1 for single-week transactions.
     */
    @Test
    void countDistinctWeeksReturnsSingleWeekWhenAllTransactionsInOneWeekTest() {
        archive.addTransaction(purchase);
        archive.addTransaction(sale);
        archive.addTransaction(new Purchase(share, 1));

        assertEquals(1, archive.countDistinctWeeks());
    }

    /**
     * Tests that countDistinctWeeks returns correct count for many weeks.
     */
    @Test
    void countDistinctWeeksReturnsCorrectCountForManyWeeksTest() {
        archive.addTransaction(new Purchase(share, 1));
        archive.addTransaction(new Sale(share, 3));
        archive.addTransaction(new Purchase(share, 5));
        archive.addTransaction(new Sale(share, 7));

        assertEquals(4, archive.countDistinctWeeks());
    }

    /**
     * Tests that validateWeek accepts valid positive week values.
     */
    @Test
    void validateWeekAcceptsValidPositiveValuesTest() {
        archive.validateWeek(1);
        archive.validateWeek(10);
        archive.validateWeek(100);
    }

    /**
     * Tests that transactions from different weeks are stored and retrieved correctly.
     */
    @Test
    void transactionsFromDifferentWeeksStoredCorrectlyTest() {
        Purchase week1Purchase = new Purchase(share, 1);
        Purchase week2Purchase = new Purchase(share, 2);
        Sale week2Sale = new Sale(share, 2);

        archive.addTransaction(week1Purchase);
        archive.addTransaction(week2Purchase);
        archive.addTransaction(week2Sale);

        List<Transaction> week1Transactions = archive.getTransactions(1);
        List<Transaction> week2Transactions = archive.getTransactions(2);

        assertEquals(1, week1Transactions.size());
        assertEquals(2, week2Transactions.size());
    }

    // ==================== NEGATIVE TESTS ====================

    /**
     * Tests that adding a null transaction throws a NullPointerException.
     */
    @Test
    void addNullTransactionThrowsExceptionTest() {
        assertThrows(NullPointerException.class, () -> archive.addTransaction(null));
    }

    /**
     * Tests that getTransactions rejects zero week value.
     */
    @Test
    void getTransactionsRejectsZeroWeekTest() {
        archive.addTransaction(purchase);

        assertThrows(IllegalArgumentException.class, () -> archive.getTransactions(0));
    }

    /**
     * Tests that getTransactions rejects negative week values.
     */
    @Test
    void getTransactionsRejectsNegativeWeekTest() {
        archive.addTransaction(purchase);

        assertThrows(IllegalArgumentException.class, () -> archive.getTransactions(-1));
        assertThrows(IllegalArgumentException.class, () -> archive.getTransactions(-100));
    }

    /**
     * Tests that getPurchases rejects zero week value.
     */
    @Test
    void getPurchasesRejectsZeroWeekTest() {
        archive.addTransaction(purchase);

        assertThrows(IllegalArgumentException.class, () -> archive.getPurchases(0));
    }

    /**
     * Tests that getPurchases rejects negative week values.
     */
    @Test
    void getPurchasesRejectsNegativeWeekTest() {
        archive.addTransaction(purchase);

        assertThrows(IllegalArgumentException.class, () -> archive.getPurchases(-1));
        assertThrows(IllegalArgumentException.class, () -> archive.getPurchases(-50));
    }

    /**
     * Tests that getSales rejects zero week value.
     */
    @Test
    void getSalesRejectsZeroWeekTest() {
        archive.addTransaction(sale);

        assertThrows(IllegalArgumentException.class, () -> archive.getSales(0));
    }

    /**
     * Tests that getSales rejects negative week values.
     */
    @Test
    void getSalesRejectsNegativeWeekTest() {
        archive.addTransaction(sale);

        assertThrows(IllegalArgumentException.class, () -> archive.getSales(-1));
        assertThrows(IllegalArgumentException.class, () -> archive.getSales(-25));
    }

    /**
     * Tests that getTransactions returns empty list for non-matching week.
     */
    @Test
    void getTransactionsReturnsEmptyListForNonMatchingWeekTest() {
        archive.addTransaction(new Purchase(share, 1));

        List<Transaction> week2Transactions = archive.getTransactions(2);

        assertTrue(week2Transactions.isEmpty());
    }

    /**
     * Tests that getPurchases returns empty list for non-matching week.
     */
    @Test
    void getPurchasesReturnsEmptyListForNonMatchingWeekTest() {
        archive.addTransaction(new Purchase(share, 1));

        List<Purchase> week2Purchases = archive.getPurchases(2);

        assertTrue(week2Purchases.isEmpty());
    }

    /**
     * Tests that getSales returns empty list for non-matching week.
     */
    @Test
    void getSalesReturnsEmptyListForNonMatchingWeekTest() {
        archive.addTransaction(new Sale(share, 1));

        List<Sale> week2Sales = archive.getSales(2);

        assertTrue(week2Sales.isEmpty());
    }

    /**
     * Tests that countDistinctWeeks returns zero for empty archive.
     */
    @Test
    void countDistinctWeeksReturnsZeroWhenEmptyTest() {
        assertEquals(0, archive.countDistinctWeeks());
    }

    /**
     * Tests that getTransactions returns empty list from empty archive.
     */
    @Test
    void getTransactionsReturnsEmptyListFromEmptyArchiveTest() {
        List<Transaction> transactions = archive.getTransactions(1);

        assertTrue(transactions.isEmpty());
    }

    /**
     * Tests that getPurchases returns empty list from empty archive.
     */
    @Test
    void getPurchasesReturnsEmptyListFromEmptyArchiveTest() {
        List<Purchase> purchases = archive.getPurchases(1);

        assertTrue(purchases.isEmpty());
    }

    /**
     * Tests that getSales returns empty list from empty archive.
     */
    @Test
    void getSalesReturnsEmptyListFromEmptyArchiveTest() {
        List<Sale> sales = archive.getSales(1);

        assertTrue(sales.isEmpty());
    }

    /**
     * Tests that validateWeek rejects zero value.
     */
    @Test
    void validateWeekRejectsZeroTest() {
        assertThrows(IllegalArgumentException.class, () -> archive.validateWeek(0));
    }

    /**
     * Tests that validateWeek rejects negative values.
     */
    @Test
    void validateWeekRejectsNegativeValuesTest() {
        assertThrows(IllegalArgumentException.class, () -> archive.validateWeek(-1));
        assertThrows(IllegalArgumentException.class, () -> archive.validateWeek(-10));
    }

}

