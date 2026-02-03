package edu.ntnu.iir.bidata.model;

import edu.ntnu.iir.bidata.model.customexceptions.InvalidStockInfoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the class Stock.
 *
 * <p>The following is tested:</p>
 *
 * <b>Positive tests:</b>
 * <ul>
 *   <li>creation of Stock object with valid name and price</li>
 *   <li>getting name and price values</li>
 *   <li>updating the stock's name using setName and verifying the change</li>
 *   <li>updating the stock's price using setPrice and verifying the change</li>
 * </ul>
 *
 * <b>Negative tests:</b>
 * <ul>
 *   <li>creation of stock with null, blank or whitespace only name</li>
 * </ul>
 *
 */
class StockTest {

  /**
   * Tests that Stock constructor correctly sets name and price with valid input.
   * Verifies that the getter methods return the expected values.
   */
  @Test
  void creationOfValidStockTest() {
    Stock stock = new Stock("Apple Inc","APPINC", 170);
    assertEquals("Apple Inc", stock.getName());
    assertEquals("APPINC", stock.getStockLabel());
    assertEquals(170, stock.getPrice());
  }

  /**
   * Tests that the constructor throws IllegalArgumentException when stock name is invalid.
   * Verifies that null only strings are rejected. (Negative test)
   */
  @Test
  void shouldThrowExceptionWhenStockNameIsInvalidTest() {
    assertThrows(InvalidStockInfoException.class, () -> {
      new Stock(null, "APPINC",200);
    });
    assertThrows(InvalidStockInfoException.class, () -> {
      new Stock("", "APPINC",3500);
    });
    assertThrows(InvalidStockInfoException.class, () -> {
      new Stock("   ","APPINC", 1000);
    });
  }

  /**
   * Tests that the constructor throws IllegalArgumentException when stock label is invalid.
   * Verifies that null only strings are rejected. (Negative test)
   */
  @Test
  void shouldThrowExceptionWhenStockLabelIsInvalidTest() {
    assertThrows(InvalidStockInfoException.class, () -> {
      new Stock("Apple Inc", null,200);
    });
    assertThrows(InvalidStockInfoException.class, () -> {
      new Stock("Apple Inc", "",3500);
    });
    assertThrows(InvalidStockInfoException.class, () -> {
      new Stock("Apple Inc"," ", 1000);
    });
  }

  /**
   * Tests that the constructor throws IllegalArgumentException when stock price is invalid.
   * Verifies that null only strings are rejected. (Negative test)
   */
  @Test
  void shouldThrowExceptionWhenMoneyIsInvalidTest() {
    assertThrows(InvalidStockInfoException.class, () -> {
      new Stock("Apple Inc", "APPINC",0);
    });
    assertThrows(InvalidStockInfoException.class, () -> {
      new Stock("Apple Inc","APPINC", -100);
    });
  }


  /**
   * Tests that the stock's name is correctly updated when setName() is called.
   */
  @Test
  void setName_UpdatesStockNameTest() {
    Stock stock = new Stock("Apple Inc","APPINC", 170);
    stock.setName("GOOGL");
    assertEquals("GOOGL", stock.getName());
  }

  /**
   * Tests that the stock's price is correctly updated when setPrice() is called.
   */
  @Test
  void setPrice_UpdatesStockPriceTest() {
    Stock stock = new Stock("Apple Inc","APPINC", 170);
    stock.setPrice(199);
    assertEquals(199, stock.getPrice());
  }
}