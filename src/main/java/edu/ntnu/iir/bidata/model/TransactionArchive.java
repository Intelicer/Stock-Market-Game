package edu.ntnu.iir.bidata.model;

import java.util.ArrayList;
import java.util.List;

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
        return transactions;
    }

    //TODO: Methods like getPurchase and getSale that help to return all purchases and sales

}
