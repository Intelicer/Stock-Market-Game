package edu.ntnu.iir.bidata.model;

/**
 * Represents a player in the board game.
 * Each player has a name and an amount of money in their portfolio.
 */
public class Player {
    private String name;
    private int money;

    /**
     * Constructs a Player with the specified name and initial amount of money.
     *
     * @param name the name of the player
     * @param money the initial amount of money the player has
     */
    public Player(String name, int money) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Author name cannot be null or blank");
        }

        this.name = name;
        this.money = money;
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
    public int getMoney() {
        return money;
    }

    /**
     * Sets the name of the player.
     *
     * @param name the new name of the player
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Sets the amount of money the player has.
     *
     * @param money the new amount of money
     */
    public void setMoney(int money) {
        this.money = money;
    }
}
