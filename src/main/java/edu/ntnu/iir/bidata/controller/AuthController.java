package edu.ntnu.iir.bidata.controller;

/**
 * Tracks the currently active player session.
 * No passwords — the player picks a name on the welcome screen.
 */
public class AuthController {

    private String displayName;
    private double startingMoney;
    private boolean loggedIn;

    /**
     * Sets the active player and marks the session as started.
     *
     * @param displayName  the player's chosen name
     * @param startingMoney the starting budget chosen on the welcome screen
     */
    public void setCurrentPlayer(String displayName, double startingMoney) {
        this.displayName = displayName;
        this.startingMoney = startingMoney;
        this.loggedIn = true;
    }

    public void logout() {
        this.displayName = null;
        this.startingMoney = 0;
        this.loggedIn = false;
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }

    public String getDisplayName() {
        return loggedIn ? displayName : "Guest";
    }

    public double getStartingMoney() {
        return loggedIn ? startingMoney : 100_000;
    }
}
