package edu.ntnu.iir.bidata.model;


import org.junit.jupiter.api.Test;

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
public class PlayerTest {

    /**
     * Tests that Player constructor correctly sets name and email with valid input.
     * Verifies that the getter methods return the expected values.
     */
    @Test
    public void creationOfValidPlayerTest() {
        Player player = new Player("Bob", 1500);
        assertEquals("Bob", player.getName());
        assertEquals(1500, player.getMoney());
    }

    /**
     * Tests that the constructor throws IllegalArgumentException when player name is invalid.
     * Verifies that null only strings are rejected.
     */
    @Test
    public void shouldThrowExceptionWhenNameIsInvalidTest() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Player(null, 200);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Player("", 3500);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Player("   ", 1000);
        });
    }

    /**
     * Tests that the player's name is correctly updated when setName() is called.
     */
    @Test
    public void setName_UpdatesPlayerNameTest() {
        Player player = new Player("Alice", 1000);
        player.setName("Lisa");
        assertEquals("Lisa", player.getName());
    }

    /**
     * Tests that the player's money is correctly updated when setMoney() is called.
     */
    @Test
    public void SetMoney_UpdatesPlayerMoneyTest() {
        Player player = new Player("Alice", 1500);
        player.setMoney(3000);
        assertEquals(3000, player.getMoney());
    }
}