package edu.ntnu.iir.bidata.controller;

import edu.ntnu.iir.bidata.ui.GameState;
import edu.ntnu.iir.bidata.ui.MockData;

import java.util.List;
import java.util.Map;

/**
 * Controller for main game loop operations.
 * Handles week advancement, market updates, and game state management.
 * 
 * TODO: Replace with actual backend service calls for:
 * - Fetching real stock prices
 * - Persisting game state
 * - Managing game sessions
 */
public class GameController {
    
    private GameState gameState;
    
    /**
     * Creates a new GameController with the specified game state.
     * 
     * @param gameState the game state to control
     */
    public GameController(GameState gameState) {
        this.gameState = gameState;
    }
    
    /**
     * Sets the game state for this controller.
     * 
     * @param gameState the new game state
     */
    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }
    
    /**
     * Gets the current game state.
     * 
     * @return the game state
     */
    public GameState getGameState() {
        return gameState;
    }
    
    /**
     * Advances the game to the next week and updates stock prices.
     * 
     * @return the new week number
     */
    public int advanceWeek() {
        if (gameState == null) {
            throw new IllegalStateException("Game state not initialized");
        }
        
        // TODO: Replace with backend call to:
        // 1. Advance game week on server
        // 2. Fetch updated stock prices
        // 3. Apply any pending dividends or stock splits
        // Example: gameService.advanceWeek(sessionId);
        
        gameState.advanceWeek();
        return gameState.getWeek();
    }
    
    /**
     * Liquidates all holdings in the portfolio.
     * 
     * @return true if liquidation was successful, false if portfolio was empty
     */
    public boolean liquidateAll() {
        if (gameState == null) {
            throw new IllegalStateException("Game state not initialized");
        }
        
        // TODO: Replace with backend call to:
        // 1. Sell all holdings at current market prices
        // 2. Record all transactions
        // 3. Update player cash balance
        // Example: return tradingService.liquidateAll(sessionId);
        
        return gameState.liquidateAll();
    }
    
    /**
     * Gets the current week number.
     * 
     * @return the current week
     */
    public int getCurrentWeek() {
        return gameState != null ? gameState.getWeek() : 0;
    }
    
    /**
     * Gets the player's current cash balance.
     * 
     * @return the cash balance
     */
    public double getCash() {
        return gameState != null ? gameState.getCash() : 0.0;
    }
    
    /**
     * Gets the player's current net worth (cash + holdings value).
     * 
     * @return the net worth
     */
    public double getNetWorth() {
        return gameState != null ? gameState.calculateNetWorth() : 0.0;
    }
    
    /**
     * Gets all stocks in the market.
     * 
     * @return list of all stocks
     */
    public List<MockData.StockData> getAllStocks() {
        return gameState != null ? gameState.getStocks() : List.of();
    }
    
    /**
     * Gets stocks filtered by the current search query.
     * 
     * @return filtered list of stocks
     */
    public List<MockData.StockData> getFilteredStocks() {
        return gameState != null ? gameState.getFilteredStocks() : List.of();
    }
    
    /**
     * Gets the top winners and losers in the market.
     * 
     * @return map with "winners" and "losers" lists
     */
    public Map<String, List<MockData.StockData>> getMarketMovers() {
        return gameState != null ? gameState.getMovers() : Map.of("winners", List.of(), "losers", List.of());
    }
    
    /**
     * Gets the player's portfolio (current holdings).
     * 
     * @return list of shares in portfolio
     */
    public List<MockData.ShareData> getPortfolio() {
        return gameState != null ? gameState.getPortfolio() : List.of();
    }
    
    /**
     * Gets all transactions history.
     * 
     * @return list of all transactions
     */
    public List<MockData.TransactionData> getTransactions() {
        return gameState != null ? gameState.getTransactions() : List.of();
    }
    
    /**
     * Gets the player name.
     * 
     * @return the player name
     */
    public String getPlayerName() {
        return gameState != null ? gameState.getPlayerName() : "Unknown";
    }
    
    /**
     * Gets the exchange name.
     * 
     * @return the exchange name
     */
    public String getExchangeName() {
        return gameState != null ? gameState.getExchangeName() : "Unknown";
    }
    
    /**
     * Sets the search query for filtering stocks.
     * 
     * @param query the search query
     */
    public void setSearchQuery(String query) {
        if (gameState != null) {
            gameState.setSearchQuery(query);
        }
    }
    
    /**
     * Gets the current search query.
     * 
     * @return the search query
     */
    public String getSearchQuery() {
        return gameState != null ? gameState.getSearchQuery() : "";
    }
}
