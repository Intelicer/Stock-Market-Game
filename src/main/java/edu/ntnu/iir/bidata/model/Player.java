package edu.ntnu.iir.bidata.model;

import java.math.BigDecimal;

import edu.ntnu.iir.bidata.model.exception.InvalidPlayerInfoException;
import edu.ntnu.iir.bidata.model.transaction.TransactionArchive;

/**
 * Represents a player in the board game.
 * Each player has a name and an amount of money in their portfolio.
 */
public class Player {
    private String name;
    private BigDecimal startingMoney;
    private BigDecimal totalMoney;
    private final Portfolio portfolio = new Portfolio();
    private final TransactionArchive transactionArchive = new TransactionArchive();

    /**
     * Constructs a Player with the specified name and initial amount of money.
     *
     * @param name the name of the player
     * @param startingMoney the initial amount of money the player has
     *
     */
    public Player(String name, BigDecimal startingMoney) {
        this.setName(name);
        this.setStartingMoney(startingMoney);
    }

    /**
     * Returns the name of the player.
     *
     * @return the name of the player
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the amount of money the player has.
     *
     * @return the amount of money
     */
    public BigDecimal getStartingMoney() {
        return startingMoney;
    }

    /**
     * Returns the amount of money the player has.
     *
     * @return the amount of money
     */
    public BigDecimal getMoney() {
        return totalMoney;
    }

    /**
     * Sets the name of the player.
     *
     * @param name the new name of the player
     */
    public void setName(String name) {
        if( name == null || name.isBlank()) {
            throw new InvalidPlayerInfoException("Player name cannot be null or blank");
        }
        this.name = name;
    }

    /**
     * Sets the amount of money the player has.
     *
     * @param startingMoney the new amount of startMoney
     */
    private void setStartingMoney(BigDecimal startingMoney) {
        if (startingMoney.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidPlayerInfoException("Player money cannot be negative");
        }
        this.totalMoney = startingMoney;
        this.startingMoney = startingMoney;
    }

    /**
     * Adds money to the player's total money.
     *
     * @param amount the amount of money to add
     * @throws InvalidPlayerInfoException if the amount is negative
     */
    public void addMoney(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidPlayerInfoException("Amount to add cannot be negative");
        }
        this.totalMoney = this.totalMoney.add(amount);
    }

    /**
     * Withdraws money from the player's total money.
     *
     * @param amount the amount of money to withdraw
     * @throws InvalidPlayerInfoException if the amount is negative or exceeds the total money
     */
    public void withdrawMoney(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidPlayerInfoException("Amount to withdraw cannot be negative");
        }
        if (this.totalMoney.compareTo(amount) < 0) {
            throw new InvalidPlayerInfoException("Insufficient funds to withdraw the specified amount");
        }
        this.totalMoney = this.totalMoney.subtract(amount);
    }

    /**
     * Returns the player's portfolio.
     *
     * @return the portfolio
     */
    public Portfolio getPortfolio() {
        return portfolio;
    }

    /**
     * Returns the player's transaction archive.
     *
     * @return the transaction archive
     */
    public TransactionArchive getTransactionArchive() {
        return transactionArchive;
    }
}
