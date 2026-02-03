package edu.ntnu.iir.bidata.model;


import edu.ntnu.iir.bidata.model.customexceptions.InvalidPlayerInfoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the class Player.
 *
 * <p>The following is tested:</p>
 *
 * <b>Positive tests:</b>
 * <ul>
 *   <li>creation of Player object with valid name and money</li>
 *   <li>getting name and money values</li>
 *   <li>updating the player's name using setName and verifying the change</li>
 *   <li>updating the player's money using setMoney and verifying the change</li>
 * </ul>
 *
 * <b>Negative tests:</b>
 * <ul>
 *   <li>creation of Player with null, blank or whitespace only name</li>
 * </ul>
 *
 */
class PlayerTest {

  /**
   * Tests that Player constructor correctly sets name and email with valid input.
   * Verifies that the getter methods return the expected values. (Positive test)
   */
  @Test
  void creationOfValidPlayerTest() {
    Player player = new Player("Bob", BigDecimal.valueOf(1500));
    assertEquals("Bob", player.getName());
    assertEquals(BigDecimal.valueOf(1500), player.getTotalMoneySoFar());
  }

  /**
   * Tests that the constructor throws IllegalArgumentException when player name is invalid.
   * Verifies that null only strings are rejected. (Negative test)
   */
  @Test
  void shouldThrowExceptionWhenNameIsInvalidTest() {
    assertThrows(InvalidPlayerInfoException.class, () -> {
      new Player(null, BigDecimal.valueOf(200));
    });
    assertThrows(InvalidPlayerInfoException.class, () -> {
      new Player("", BigDecimal.valueOf(1500));
    });
    assertThrows(InvalidPlayerInfoException.class, () -> {
      new Player("Dutch", BigDecimal.valueOf(-1500));
    });
  }

  /**
   * Tests that the player's name is correctly updated when setName() is called. (Positive test)
   */
  @Test
  void setName_UpdatesPlayerNameTest() {
    Player player = new Player("Alice", BigDecimal.valueOf(1000));
    player.setName("Lisa");
    assertEquals("Lisa", player.getName());
  }

  /**
   * Tests that the player's money is correctly updated when setMoney() is called. (Positive test)
   */
  @Test
  void AddMoney_UpdatesPlayerMoneyTest() {
    Player player = new Player("Alice", BigDecimal.valueOf(1500));
    player.addMoney(BigDecimal.valueOf(3000));
    assertEquals(BigDecimal.valueOf(4500), player.getTotalMoneySoFar());
  }
}