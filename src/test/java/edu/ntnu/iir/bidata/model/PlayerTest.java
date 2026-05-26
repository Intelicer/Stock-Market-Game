package edu.ntnu.iir.bidata.model;

import edu.ntnu.iir.bidata.model.exception.InvalidPlayerInfoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for the `Player` model class.
 *
 * <p>Includes positive tests verifying correct behavior for construction,
 * name updates, money additions and withdrawals, and accessors for
 * `Portfolio` and `TransactionArchive` objects. Also includes negative
 * tests ensuring invalid input is rejected (constructor, `setName`,
 * `addMoney`, and `withdrawMoney`).
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
class PlayerTest {

      // ==================== POSITIVE TESTS ====================

    /**
     * Verifies that a Player can be created with valid parameters
     * and that all initial values are returned correctly.
     * Tests the basic constructor functionality and getter methods.
     */
    @Test
    void createsValidPlayerAndReturnsValuesTest() {
        Player player = new Player("Bob", BigDecimal.valueOf(1500));

        assertEquals("Bob", player.getName());
        assertEquals(BigDecimal.valueOf(1500), player.getStartingMoney());
        assertEquals(BigDecimal.valueOf(1500), player.getMoney());
    }

    /**
     * Verifies that a Player's name can be updated successfully
     * and that the getter returns the updated name.
     */
    @Test
    void updatesPlayerNameSuccessfullyTest() {
        Player player = new Player("Alice", BigDecimal.valueOf(1000));

        player.setName("Lisa");

        assertEquals("Lisa", player.getName());
    }

    /**
     * Verifies that money can be successfully added to a Player's account.
     * Ensures the balance is correctly updated after addition.
     */
    @Test
    void addsMoneySuccessfullyTest() {
        Player player = new Player("Alice", BigDecimal.valueOf(1500));

        player.addMoney(BigDecimal.valueOf(3000));

        assertEquals(BigDecimal.valueOf(4500), player.getMoney());
    }

    /**
     * Verifies that money can be successfully withdrawn from a Player's account.
     * Ensures the balance is correctly reduced after withdrawal.
     */
    @Test
    void withdrawsMoneySuccessfullyTest() {
        Player player = new Player("Alice", BigDecimal.valueOf(1500));

        player.withdrawMoney(BigDecimal.valueOf(500));

        assertEquals(BigDecimal.valueOf(1000), player.getMoney());
    }

    /**
     * Verifies that all money can be withdrawn from a Player's account.
     * Tests edge case where withdrawal amount equals total balance (should result in zero).
     */
    @Test
    void withdrawsAllMoneySuccessfullyTest() {
        Player player = new Player("Alice", BigDecimal.valueOf(1500));

        player.withdrawMoney(BigDecimal.valueOf(1500));

        assertEquals(BigDecimal.ZERO, player.getMoney());
    }

    /**
     * Verifies that Portfolio and TransactionArchive objects are properly
     * initialized and can be retrieved. Uses assertSame to ensure same object references.
     */
    @Test
    void returnsPortfolioAndTransactionArchiveTest() {
        Player player = new Player("Alice", BigDecimal.valueOf(1500));

        assertNotNull(player.getPortfolio());
        assertNotNull(player.getTransactionArchive());
        assertSame(player.getPortfolio(), player.getPortfolio());
        assertSame(player.getTransactionArchive(), player.getTransactionArchive());
    }

    
    // ==================== NEGATIVE TESTS ====================
    
    /**
     * Verifies that the Player constructor rejects invalid inputs.
     * Tests rejection of: null name, empty string, whitespace-only string, and negative money.
     * Ensures InvalidPlayerInfoException is thrown for all invalid cases.
     */
    @Test
    void constructorRejectsInvalidNameAndNegativeMoneyTest() {
        assertThrows(InvalidPlayerInfoException.class, () -> new Player(null, BigDecimal.valueOf(200)));
        assertThrows(InvalidPlayerInfoException.class, () -> new Player("", BigDecimal.valueOf(200)));
        assertThrows(InvalidPlayerInfoException.class, () -> new Player("   ", BigDecimal.valueOf(200)));
        assertThrows(InvalidPlayerInfoException.class, () -> new Player("Dutch", BigDecimal.valueOf(-1500)));
    }

    /**
     * Verifies that the setName() method rejects invalid values.
     * Tests rejection of: null name, empty string, and whitespace-only string.
     * Ensures InvalidPlayerInfoException is thrown and name remains unchanged.
     */
    @Test
    void setNameRejectsInvalidValuesTest() {
        Player player = new Player("Alice", BigDecimal.valueOf(1000));

        assertThrows(InvalidPlayerInfoException.class, () -> player.setName(null));
        assertThrows(InvalidPlayerInfoException.class, () -> player.setName(""));
        assertThrows(InvalidPlayerInfoException.class, () -> player.setName("   "));
        assertEquals("Alice", player.getName());
    }

    /**
     * Verifies that the addMoney() method rejects negative amounts.
     * Ensures InvalidPlayerInfoException is thrown and balance remains unchanged.
     */
    @Test
    void addMoneyRejectsNegativeValueTest() {
        Player player = new Player("Alice", BigDecimal.valueOf(1500));

        assertThrows(InvalidPlayerInfoException.class, () -> player.addMoney(BigDecimal.valueOf(-1)));
        assertEquals(BigDecimal.valueOf(1500), player.getMoney());
    }

    /**
     * Verifies that the withdrawMoney() method rejects invalid amounts.
     * Tests rejection of: negative amounts and amounts exceeding current balance.
     * Ensures InvalidPlayerInfoException is thrown and balance remains unchanged.
     */
    @Test
    void withdrawMoneyRejectsInvalidValuesTest() {
        Player player = new Player("Alice", BigDecimal.valueOf(1500));

        assertThrows(InvalidPlayerInfoException.class, () -> player.withdrawMoney(BigDecimal.valueOf(-1)));
        assertThrows(InvalidPlayerInfoException.class, () -> player.withdrawMoney(BigDecimal.valueOf(2000)));
        assertEquals(BigDecimal.valueOf(1500), player.getMoney());
    }

}