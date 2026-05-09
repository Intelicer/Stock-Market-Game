package edu.ntnu.iir.bidata.controller;

import edu.ntnu.iir.bidata.ui.GameState;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Controller for view navigation and UI state management.
 * Handles switching between different views and notifying listeners.
 */
public class NavigationController {
    
    /**
     * Available views in the application.
     */
    public enum View {
        DASHBOARD("dashboard", "Dashboard", "Quick overview of your money, holdings, and market movers."),
        MARKET("market", "Market", "Browse stocks, search, and open a trade ticket."),
        PORTFOLIO("portfolio", "Portfolio", "Your shares, purchase price, and current value."),
        TRANSACTIONS("transactions", "Transactions", "Every buy/sell recorded with fees and totals.");
        
        private final String id;
        private final String title;
        private final String subtitle;
        
        View(String id, String title, String subtitle) {
            this.id = id;
            this.title = title;
            this.subtitle = subtitle;
        }
        
        public String getId() { return id; }
        public String getTitle() { return title; }
        public String getSubtitle() { return subtitle; }
        
        /**
         * Gets a View by its ID.
         * 
         * @param id the view ID
         * @return the View or DASHBOARD if not found
         */
        public static View fromId(String id) {
            for (View v : values()) {
                if (v.id.equals(id)) {
                    return v;
                }
            }
            return DASHBOARD;
        }
    }
    
    private GameState gameState;
    private View currentView = View.DASHBOARD;
    private final Set<Consumer<View>> viewChangeListeners = new HashSet<>();
    
    /**
     * Creates a new NavigationController.
     */
    public NavigationController() {
    }
    
    /**
     * Creates a new NavigationController with the specified game state.
     * 
     * @param gameState the game state to sync with
     */
    public NavigationController(GameState gameState) {
        this.gameState = gameState;
    }
    
    /**
     * Sets the game state for syncing view state.
     * 
     * @param gameState the game state
     */
    public void setGameState(GameState gameState) {
        this.gameState = gameState;
        if (gameState != null) {
            // Sync current view from game state
            this.currentView = View.fromId(gameState.getCurrentView());
        }
    }
    
    /**
     * Navigates to the specified view.
     * 
     * @param view the view to navigate to
     */
    public void navigateTo(View view) {
        if (view == null) {
            view = View.DASHBOARD;
        }
        
        View previousView = this.currentView;
        this.currentView = view;
        
        // Sync with game state
        if (gameState != null) {
            gameState.setCurrentView(view.getId());
        }
        
        // Notify listeners
        if (previousView != view) {
            notifyViewChangeListeners(view);
        }
    }
    
    /**
     * Navigates to the specified view by ID.
     * 
     * @param viewId the view ID (e.g., "dashboard", "market")
     */
    public void navigateTo(String viewId) {
        navigateTo(View.fromId(viewId));
    }
    
    /**
     * Gets the current view.
     * 
     * @return the current view
     */
    public View getCurrentView() {
        return currentView;
    }
    
    /**
     * Gets the current view ID.
     * 
     * @return the current view ID
     */
    public String getCurrentViewId() {
        return currentView.getId();
    }
    
    /**
     * Gets the title for the current view.
     * 
     * @return the view title
     */
    public String getCurrentViewTitle() {
        return currentView.getTitle();
    }
    
    /**
     * Gets the subtitle for the current view.
     * 
     * @return the view subtitle
     */
    public String getCurrentViewSubtitle() {
        return currentView.getSubtitle();
    }
    
    /**
     * Checks if the specified view is currently active.
     * 
     * @param view the view to check
     * @return true if the view is active
     */
    public boolean isViewActive(View view) {
        return currentView == view;
    }
    
    /**
     * Checks if the specified view ID is currently active.
     * 
     * @param viewId the view ID to check
     * @return true if the view is active
     */
    public boolean isViewActive(String viewId) {
        return currentView.getId().equals(viewId);
    }
    
    /**
     * Adds a listener that will be called when the view changes.
     * 
     * @param listener the listener to add
     */
    public void addViewChangeListener(Consumer<View> listener) {
        viewChangeListeners.add(listener);
    }
    
    /**
     * Removes a view change listener.
     * 
     * @param listener the listener to remove
     */
    public void removeViewChangeListener(Consumer<View> listener) {
        viewChangeListeners.remove(listener);
    }
    
    /**
     * Notifies all listeners of a view change.
     * 
     * @param newView the new view
     */
    private void notifyViewChangeListeners(View newView) {
        for (Consumer<View> listener : viewChangeListeners) {
            listener.accept(newView);
        }
    }
    
    /**
     * Navigates to the dashboard view.
     */
    public void goToDashboard() {
        navigateTo(View.DASHBOARD);
    }
    
    /**
     * Navigates to the market view.
     */
    public void goToMarket() {
        navigateTo(View.MARKET);
    }
    
    /**
     * Navigates to the portfolio view.
     */
    public void goToPortfolio() {
        navigateTo(View.PORTFOLIO);
    }
    
    /**
     * Navigates to the transactions view.
     */
    public void goToTransactions() {
        navigateTo(View.TRANSACTIONS);
    }
}
