package edu.ntnu.iir.bidata.controller;

import edu.ntnu.iir.bidata.model.Share;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.model.transaction.Transaction;
import edu.ntnu.iir.bidata.ui.GameState;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Controller for main game loop operations.
 * Delegates to GameState which wraps the Exchange and Player models.
 */
public class GameController {

    private GameState gameState;

    public GameController(GameState gameState) {
        this.gameState = gameState;
    }

    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }

    public GameState getGameState() {
        return gameState;
    }

    /**
     * Advances the exchange to the next week, updating all stock prices.
     *
     * @return the new week number
     */
    public int advanceWeek() {
        if (gameState == null) throw new IllegalStateException("Game state not initialized");
        gameState.advanceWeek();
        return gameState.getWeek();
    }

    /**
     * Sells all shares in the player's portfolio at current market prices.
     *
     * @return true if there was anything to liquidate
     */
    public boolean liquidateAll() {
        if (gameState == null) throw new IllegalStateException("Game state not initialized");
        return gameState.liquidateAll();
    }

    public int getCurrentWeek() {
        return gameState != null ? gameState.getWeek() : 0;
    }

    public BigDecimal getCash() {
        return gameState != null ? gameState.getCash() : BigDecimal.ZERO;
    }

    public BigDecimal getNetWorth() {
        return gameState != null ? gameState.calculateNetWorth() : BigDecimal.ZERO;
    }

    public List<Stock> getAllStocks() {
        return gameState != null ? gameState.getStocks() : List.of();
    }

    public List<Stock> getFilteredStocks() {
        return gameState != null ? gameState.getFilteredStocks() : List.of();
    }

    public Map<String, List<Stock>> getMarketMovers() {
        return gameState != null
            ? gameState.getMovers()
            : Map.of("winners", List.of(), "losers", List.of());
    }

    public List<Share> getPortfolio() {
        return gameState != null ? gameState.getPortfolio() : List.of();
    }

    public List<Transaction> getTransactions() {
        return gameState != null ? gameState.getTransactions() : List.of();
    }

    public String getPlayerName() {
        return gameState != null ? gameState.getPlayerName() : "Unknown";
    }

    public String getExchangeName() {
        return gameState != null ? gameState.getExchangeName() : "Unknown";
    }

    public void setSearchQuery(String query) {
        if (gameState != null) gameState.setSearchQuery(query);
    }

    public String getSearchQuery() {
        return gameState != null ? gameState.getSearchQuery() : "";
    }
}
