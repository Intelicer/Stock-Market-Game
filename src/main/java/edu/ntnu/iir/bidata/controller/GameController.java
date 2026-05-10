package edu.ntnu.iir.bidata.controller;

/**
 * Controller for main game-loop commands.
 * <p>
 * Intentionally thin: it owns only the two mutating operations that drive the
 * game loop (advance week, liquidate all). All read-only data queries go
 * directly through {@link GameState}; UI state lives in
 * {@link NavigationController}.
 * </p>
 */
public class GameController {

  private GameState gameState;

  public GameController(GameState gameState) {
    this.gameState = gameState;
  }

  public void setGameState(GameState gameState) {
    this.gameState = gameState;
  }

  /**
   * Advances the exchange to the next week, updating all stock prices.
   *
   * @return the new week number
   * @throws IllegalStateException if no game state has been set
   */
  public int advanceWeek() {
    if (gameState == null) throw new IllegalStateException("Game state not initialized");
    gameState.advanceWeek();
    return gameState.getWeek();
  }

  /**
   * Sells all shares in the player's portfolio at current market prices.
   *
   * @return true if there were holdings to liquidate
   * @throws IllegalStateException if no game state has been set
   */
  public boolean liquidateAll() {
    if (gameState == null) throw new IllegalStateException("Game state not initialized");
    return gameState.liquidateAll();
  }
}
