package edu.ntnu.iir.bidata.model.transaction;

import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.exception.InvalidShareInfoException;

/**
 * Factory for creating transaction objects.
 * Centralises construction of {@link Purchase} and {@link Sale} instances.
 */
public class TransactionFactory {

    /** Transaction type used by {@link #createTransaction}. */
    public enum TransactionType {
        PURCHASE,
        SALE
    }

    private TransactionFactory() {
    }

    /**
     * Creates a new {@link Purchase} transaction.
     *
     * @param share the share to purchase
     * @param week  the current trading week
     * @return a new Purchase
     * @throws InvalidShareInfoException if share is null
     * @throws IllegalArgumentException  if week is not positive
     */
    public static Purchase createPurchase(Share share, int week) {
        validateInputs(share, week);
        return new Purchase(share, week);
    }

    /**
     * Creates a new {@link Sale} transaction.
     *
     * @param share the share to sell
     * @param week  the current trading week
     * @return a new Sale
     * @throws InvalidShareInfoException if share is null
     * @throws IllegalArgumentException  if week is not positive
     */
    public static Sale createSale(Share share, int week) {
        validateInputs(share, week);
        return new Sale(share, week);
    }

    /**
     * Creates a transaction based on a {@link TransactionType}.
     *
     * @param type  the type of transaction to create
     * @param share the share involved
     * @param week  the current trading week
     * @return a new Purchase or Sale
     */
    public static Transaction createTransaction(TransactionType type, Share share, int week) {
        if (type == null) {
            throw new IllegalArgumentException("Transaction type cannot be null.");
        }
        return switch (type) {
            case PURCHASE -> createPurchase(share, week);
            case SALE -> createSale(share, week);
        };
    }

    private static void validateInputs(Share share, int week) {
        if (share == null) {
            throw new InvalidShareInfoException("Share cannot be null.");
        }
        if (week <= 0) {
            throw new IllegalArgumentException("Week must be greater than zero.");
        }
    }
}
