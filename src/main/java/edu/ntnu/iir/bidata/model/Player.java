package edu.ntnu.iir.bidata.model;

import edu.ntnu.iir.bidata.model.customexceptions.InvalidPlayerInfoException;

import java.math.BigDecimal;

/**
 * Represents a player in the board game.
 * Each player has a name and an amount of money in their portfolio.
 */
public class Player {
    private String name;
    private BigDecimal money;

    /**
     * Constructs a Player with the specified name and initial amount of money.
     *
     * @param name the name of the player
     * @param money the initial amount of money the player has
     */
    public Player(String name, BigDecimal money) {
        this.setName(name);
        this.setMoney(money);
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
    public BigDecimal getMoney() {
        return money;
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
     * @param money the new amount of money
     */
    public void setMoney(BigDecimal money) {
        if (money.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidPlayerInfoException("Player money cannot be negative");
        }
        this.money = money;
    }
}
