package edu.ntnu.iir.bidata.model.transaction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Represents an archive of transactions for a player.
 * Stores and manages all transactions (purchases and sales) made by a player.
 */
public class TransactionArchive {
    private List<Transaction> transactions;

    /**
     * Constructs an empty TransactionArchive.
     */
    public TransactionArchive() {
        this.transactions = new ArrayList<>();
    }

    /**
     * Adds a transaction to the archive.
     *
     * @param transaction the transaction to add
     * @return true if the transaction was added successfully
     */
    public boolean addTransaction(Transaction transaction) {
        if (transaction == null) {
            throw new NullPointerException("Transaction cannot be null");
        }
        return transactions.add(transaction);
    }

    /**
     * Checks if the archive is empty.
     *
     * @return true if there are no transactions, false otherwise
     */
    public boolean isEmpty() {
        return this.transactions.isEmpty();
    }

    /**
     * Returns the list of transactions for a given week.
     *
     * @param week the week to filter transactions (currently unused)
     * @return the list of all transactions
     */
    public List<Transaction> getTransactions(int week) {
        if (week <= 0) {
            throw new IllegalArgumentException("Week cant be 0 or negative.");
        }
        List<Transaction> result = new ArrayList<>();
        for (Transaction t : transactions) {
            if (t.getWeek() == week) {
                result.add(t);
            }
        }
        return result;
    }

    /**
     * Returns all purchase transactions in the archive.
     * @return a list of Purchase transactions
     */
    public List<Purchase> getPurchases(int week) {
        if (week <= 0) {
            throw new IllegalArgumentException("Week cant be 0 or negative.");
        }
        List<Purchase> result = new ArrayList<>();
        for (Transaction t : transactions) {
            if (t instanceof Purchase && t.getWeek() == week) {
                result.add((Purchase) t);
            }
        }
        return result;
    }

    /**
     * Returns all sale transactions in the archive.
     * @return a list of Sale transactions
     */
    public List<Sale> getSales(int week) {
        if (week <= 0) {
            throw new IllegalArgumentException("Week cant be 0 or negative.");
        }
        List<Sale> result = new ArrayList<>();
        for (Transaction t : transactions) {
            if (t instanceof Sale && t.getWeek() == week) {
                result.add((Sale) t);
            }
        }
        return result;
    }

    /**
     * Counts the number of distinct weeks with at least one transaction.
     * @return the number of unique weeks with transactions
     */
    public int countDistinctWeeks() {
        Set<Integer> weeks = new HashSet<>();
        for (Transaction t : transactions) {
            weeks.add(t.getWeek());
        }
        return weeks.size();
    }

    /**
     * Returns an unmodifiable view of all transactions in the archive.
     *
     * @return all transactions
     */
    public List<Transaction> getAllTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    public void validateWeek(int week){
        if (week <= 0) {
            throw new IllegalArgumentException("Week cant be 0 or negative.");
        }
    }

}
