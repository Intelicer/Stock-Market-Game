package edu.ntnu.iir.bidata.model.transaction;

import edu.ntnu.iir.bidata.model.Player;
import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.calculator.PurchaseCalculator;

/**
 * Represents a purchase transaction in the game.
 * A purchase adds a share to the player's portfolio and withdraws money from the player.
 */
public class Purchase extends Transaction {

    /**
     * Constructs a Purchase transaction for a given share and week.
     *
     * @param share the share being purchased
     * @param week the week of the transaction
     */
    public Purchase(Share share, int week) {
        if(share == null){
            throw new NullPointerException("Share cant be null.");
        }
        if(week <= 0){
            throw new IllegalArgumentException("Week cant be 0 or negative.");
        }
        super(share, week, new PurchaseCalculator(share));
    }

    /**
     * Commits the purchase transaction for the given player.
     * Withdraws money from the player, adds the share to the portfolio, and archives the transaction.
     *
     * @param player the player making the purchase
     * @throws IllegalStateException if the transaction is already committed or the player has insufficient funds
     */
    public void commit(Player player) {
        if (player == null){
            throw new NullPointerException("Player cant be null");
        }
        if (isCommitted()) {
            throw new IllegalStateException("Transaction has already been committed.");
        }
        if (player.getMoney().compareTo(getCalculator().calculateTotal()) < 0) {
            throw new IllegalStateException("Player has insufficient funds.");
        }
        player.withdrawMoney(getCalculator().calculateTotal());
        player.getPortfolio().addShare(getShare());
        player.getTransactionArchive().addTransaction(this);
        setCommitted(true);
    }
}
