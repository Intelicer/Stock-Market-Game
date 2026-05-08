package edu.ntnu.iir.bidata.controller;

import edu.ntnu.iir.bidata.ui.MockData;

/**
 * Controller for authentication operations.
 * Handles login validation and session management.
 * 
 * TODO: Replace MockData.validateLogin with actual backend authentication
 * when integrating with a real backend service.
 */
public class AuthController {
    
    private MockData.UserCredentials currentUser;
    
    /**
     * Attempts to login with the provided credentials.
     * 
     * @param username the username
     * @param password the password
     * @return true if login was successful, false otherwise
     */
    public boolean login(String username, String password) {
        if (username == null || username.trim().isEmpty() || 
            password == null || password.isEmpty()) {
            return false;
        }
        
        // TODO: Replace with actual backend authentication call
        // Example: this.currentUser = authService.authenticate(username, password);
        MockData.UserCredentials user = MockData.validateLogin(username.trim(), password);
        
        if (user != null) {
            this.currentUser = user;
            return true;
        }
        return false;
    }
    
    /**
     * Registers a new user account.
     *
     * @param username the username
     * @param password the password
     * @param displayName the display name
     * @param startingMoney the starting money amount
     * @return true if registration was successful, false if username already exists
     */
    public boolean register(String username, String password, String displayName, double startingMoney) {
        if (username == null || username.trim().isEmpty() ||
            password == null || password.isEmpty() ||
            displayName == null || displayName.trim().isEmpty()) {
            return false;
        }

        // TODO: Replace with actual backend registration call
        // Example: this.currentUser = authService.register(username, password, displayName, startingMoney);
        boolean success = MockData.registerUser(username.trim(), password, displayName.trim(), startingMoney);

        if (success) {
            // Auto-login after successful registration
            this.currentUser = new MockData.UserCredentials(
                username.trim(), password, displayName.trim(), startingMoney
            );
            return true;
        }
        return false;
    }

    /**
     * Logs out the current user.
     */
    public void logout() {
        this.currentUser = null;
    }
    
    /**
     * Checks if a user is currently logged in.
     * 
     * @return true if a user is logged in
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    /**
     * Gets the current logged in user.
     * 
     * @return the current user or null if not logged in
     */
    public MockData.UserCredentials getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Gets the display name of the current user.
     * 
     * @return display name or "Guest" if not logged in
     */
    public String getDisplayName() {
        return currentUser != null ? currentUser.displayName : "Guest";
    }
    
    /**
     * Gets the starting money for the current user.
     * 
     * @return starting money or default value if not logged in
     */
    public double getStartingMoney() {
        return currentUser != null ? currentUser.startingMoney : 100000.0;
    }
}
