package edu.ntnu.iir.bidata.model;

/**
 * Represents the progression status of a player in the game.
 * <p>
 * Players progress through three stages as they grow their portfolio:
 * </p>
 */
public enum PlayerStatus {
  /**
   * Beginning player with minimal portfolio experience.
   * Typically associated with players early in the game.
   */
  NOVICE,
  
  /**
   * Experienced player with a growing portfolio.
   * Demonstrates consistent trading activity and portfolio management.
   */
  INVESTOR,
  
  /**
   * Advanced player engaged in aggressive trading strategies.
   * Characterized by frequent trades and higher-risk portfolio positions.
   */
  SPECULATOR
}
