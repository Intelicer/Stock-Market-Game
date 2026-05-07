package edu.ntnu.iir.bidata.model.transaction;

import edu.ntnu.iir.bidata.model.Player;
import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.calculator.TransactionCalculator;
import edu.ntnu.iir.bidata.model.exception.InvalidShareInfoException;
import edu.ntnu.iir.bidata.model.exception.InvalidTransactionCalculatorException;

/**
 * Abstract base class for all transactions (purchase or sale) in the game.
 * Encapsulates common properties and behavior for transactions.
 */
public abstract class Transaction {
    private  Share share;
    private  int week;
    private  TransactionCalculator calculator;
    protected boolean committed;

    /**
     * Constructs a Transaction.
     *
     * @param share the share involved in the transaction
     * @param week the week of the transaction
     * @param calculator the calculator for transaction computations
     */
    protected Transaction(Share share, int week, TransactionCalculator calculator) {
        if (share == null){
            throw new InvalidShareInfoException("Share cant be null.");    
        }
        if (week <= 0){
            throw new IllegalArgumentException("weeks cant be 0 or negative");    
        }
        if (calculator == null){
            throw new InvalidTransactionCalculatorException("Transaction calculator cant be null");    
        }
        this.share = share;
        this.week = week;
        this.calculator = calculator;
        this.committed = false;
    }

    /**
     * Returns the share involved in the transaction.
     * @return the share
     */
    public Share getShare() {
        return share;
    }

    /**
     * Returns the week of the transaction.
     * @return the week number
     */
    public int getWeek() {
        return week;
    }

    /**
     * Returns the calculator for this transaction.
     * @return the transaction calculator
     */
    public TransactionCalculator getCalculator() {
        return calculator;
    }

    /**
     * Returns whether the transaction has been committed.
     * @return true if committed, false otherwise
     */
    public boolean isCommitted() {
        return committed;
    }

    /**
     * Sets the committed status of the transaction.
     * @param committed true if committed, false otherwise
     */
    public void setCommitted(boolean committed) {
        this.committed = committed;
    }

    /**
     * Commits the transaction for the given player.
     * Subclasses must implement the specific commit logic.
     * @param player the player performing the transaction
     */
    public abstract void commit(Player player);
}
