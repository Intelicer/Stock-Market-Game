package edu.ntnu.iir.bidata.model.transaction;

import edu.ntnu.iir.bidata.model.Player;
import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.calculator.SaleCalculator;

/**
 * Represents a sale transaction in the game.
 * A sale removes a share from the player's portfolio and adds money to the player.
 */
public class Sale extends Transaction {

    /**
     * Constructs a Sale transaction for a given share and week.
     *
     * @param share the share being sold
     * @param week the week of the transaction
     */
    public Sale(Share share, int week) {
        if(share == null){
            throw new NullPointerException("Share cant be null.");
        }
        if(week <= 0){
            throw new IllegalArgumentException("Week cant be 0 or negative.");
        }
        super(share, week, new SaleCalculator(share));
    }

    /**
     * Commits the sale transaction for the given player.
     * Adds money to the player, removes the share from the portfolio, and archives the transaction.
     *
     * @param player the player making the sale
     */
    public void commit(Player player) {
        if (player == null) {
            throw new NullPointerException("Player cant be null");
        }
        if (isCommitted()) {
            throw new IllegalStateException("Transaction has already been committed.");
        }
        if (!player.getPortfolio().contains(getShare())) {
            throw new IllegalStateException("Player does not own this share.");
        }
        player.addMoney(getCalculator().calculateTotal());
        player.getPortfolio().removeShare(getShare());
        player.getTransactionArchive().addTransaction(this);
        setCommitted(true);
    }
}
