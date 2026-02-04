package edu.ntnu.iir.bidata.model;

import edu.ntnu.iir.bidata.model.customexceptions.InvalidStockInfoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the class Stock.
 *
 * <p>The following is tested:</p>
 *
 * <b>Positive tests:</b>
 * <ul>
 *   <li>creation of Stock object with valid name, label and price list</li>
 *   <li>getting name, label and price values</li>
 *   <li>updating the stock's name using setName and verifying the change</li>
 *   <li>updating the stock's price using setPrice and verifying the change</li>
 * </ul>
 *
 * <b>Negative tests:</b>
 * <ul>
 *   <li>creation of stock with null, blank or whitespace only name</li>
 *   <li>creation of stock with null, blank or whitespace only label</li>
 *   <li>creation of stock with null, empty, or invalid price list</li>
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
    BigDecimal price = new BigDecimal("170");
    Stock stock = new Stock("Alphabet Inc", "GOOGL", List.of(price));
    assertEquals("Alphabet Inc", stock.getName());
    assertEquals("GOOGL", stock.getStockLabel());
    assertEquals(List.of(price), stock.getPrice());
  }

  /**
   * Tests that the constructor throws IllegalArgumentException when stock name is invalid.
   * Verifies that null, empty, or whitespace-only names are rejected. (Negative test)
   */
  @Test
  void shouldThrowExceptionWhenStockNameIsInvalidTest() {
    assertThrows(InvalidStockInfoException.class, () -> {
      new Stock(null, "APPINC", List.of(new BigDecimal("200")));
    });
    assertThrows(InvalidStockInfoException.class, () -> {
      new Stock("", "APPINC", List.of(new BigDecimal("3500")));
    });
    assertThrows(InvalidStockInfoException.class, () -> {
      new Stock("   ","APPINC", List.of(new BigDecimal("1000")));
    });
  }

  /**
   * Tests that the constructor throws IllegalArgumentException when stock label is invalid.
   * Verifies that null only strings are rejected. (Negative test)
   */
  @Test
  void shouldThrowExceptionWhenStockLabelIsInvalidTest() {
    assertThrows(InvalidStockInfoException.class, () -> {
      new Stock("Apple Inc", null, List.of(new BigDecimal("200")));
    });
    assertThrows(InvalidStockInfoException.class, () -> {
      new Stock("Apple Inc", "", List.of(new BigDecimal("3500")));
    });
    assertThrows(InvalidStockInfoException.class, () -> {
      new Stock("Apple Inc"," ", List.of(new BigDecimal("1000")));
    });
  }

  /**
   * Tests that the constructor throws IllegalArgumentException when stock price is invalid.
   * Verifies that null, empty, zero, or negative prices are rejected. (Negative test)
   */
  @Test
  void shouldThrowExceptionWhenMoneyIsInvalidTest() {
    assertThrows(InvalidStockInfoException.class, () -> {
      new Stock("Microsoft Corp", "MSFT", List.of(new BigDecimal("0")));
    });
    assertThrows(InvalidStockInfoException.class, () -> {
      new Stock("Microsoft Corp", "MSFT", List.of(new BigDecimal("-100")));
    });
    assertThrows(InvalidStockInfoException.class, () -> {
      new Stock("Microsoft Corp", "MSFT", List.of());
    });
    assertThrows(InvalidStockInfoException.class, () -> {
      new Stock("Microsoft Corp", "MSFT", null);
    });
  }


  /**
   * Tests that the stock's name is correctly updated when setName() is called.
   */
  @Test
  void setName_UpdatesStockNameTest() {
    Stock stock = new Stock("Apple Inc","APPINC", List.of(new BigDecimal("170")));
    stock.setName("GOOGL");
    assertEquals("GOOGL", stock.getName());
  }

  /**
   * Tests that the stock's price is correctly updated when setPrice() is called.
   */
  @Test
  void setPrice_UpdatesStockPriceTest() {
    Stock stock = new Stock("Apple Inc","APPINC", List.of(new BigDecimal("170")));
    stock.setPrice(List.of(new BigDecimal("199")));
    assertEquals(List.of(new BigDecimal("199")), stock.getPrice());
  }
}