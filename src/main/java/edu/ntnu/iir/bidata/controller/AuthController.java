package edu.ntnu.iir.bidata.controller;

import java.math.BigDecimal;

/**
 * Tracks the currently active player session.
 * Players authenticate by choosing a name on the welcome screen — no passwords.
 */
public class AuthController {

    private String displayName;
    private BigDecimal startingMoney;
    private boolean loggedIn;

    /**
     * Sets the active player and marks the session as started.
     *
     * @param displayName   the player's chosen name (must not be blank)
     * @param startingMoney the starting budget chosen on the welcome screen
     * @throws IllegalArgumentException if name is blank or startingMoney is negative
     */
    public void setCurrentPlayer(String displayName, BigDecimal startingMoney) {
        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("Display name must not be blank.");
        }
        if (startingMoney == null || startingMoney.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Starting money must be non-negative.");
        }
        this.displayName = displayName.strip();
        this.startingMoney = startingMoney;
        this.loggedIn = true;
    }

    /**
     * Clears the current player session and logs out.
     */
    public void logout() {
        this.displayName = null;
        this.startingMoney = BigDecimal.ZERO;
        this.loggedIn = false;
    }

    /**
     * Checks if a player is currently logged in.
     *
     * @return true if a player session is active
     */
    public boolean isLoggedIn() {
        return loggedIn;
    }

    /**
     * Returns the display name of the currently active player.
     *
     * @return the player's display name, or null if not logged in
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the starting money for the currently active player.
     *
     * @return the starting budget amount, or zero if not logged in
     */
    public BigDecimal getStartingMoney() {
        return startingMoney;
    }
}
