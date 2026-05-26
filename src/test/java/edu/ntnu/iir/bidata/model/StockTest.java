package edu.ntnu.iir.bidata.model;

import org.junit.jupiter.api.Test;

import edu.ntnu.iir.bidata.model.exception.InvalidStockInfoException;

import java.math.BigDecimal;
import java.util.ArrayList;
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
 *   <li>getting the latest sales price</li>
 *   <li>updating the stock's name using setName and verifying the change</li>
 *   <li>updating the stock's price using setPrice and verifying the change</li>
 *   <li>adding new sales prices to the price history</li>
 *   <li>stocks with various price formats (decimals, large values, small values)</li>
 *   <li>stocks with multiple prices in history</li>
 * </ul>
 *
 * <b>Negative tests:</b>
 * <ul>
 *   <li>creation of stock with null, blank or whitespace only name</li>
 *   <li>creation of stock with null, blank or whitespace only label</li>
 *   <li>creation of stock with null, empty, or invalid price list</li>
 *   <li>setting null, empty, or invalid names</li>
 *   <li>setting null, empty, or invalid price lists</li>
 *   <li>adding null or negative sales prices</li>
 * </ul>
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
class StockTest {

  // ==================== POSITIVE TESTS ====================

  /**
   * Tests that Stock constructor correctly sets name, label and price with valid input.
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
   * Tests that the stock's name is correctly updated when setName() is called.
   */
  @Test
  void setName_UpdatesStockNameTest() {
    Stock stock = new Stock("Apple Inc","APPINC", List.of(new BigDecimal("170")));
    stock.setName("Alphabet Inc");
    assertEquals("Alphabet Inc", stock.getName());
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

  /**
   * Tests that getSalesPrice returns the latest price in the list.
   */
  @Test
  void getSalesPrice_ReturnsLatestPriceTest() {
    List<BigDecimal> prices = List.of(
        new BigDecimal("100"),
        new BigDecimal("105"),
        new BigDecimal("110")
    );
    Stock stock = new Stock("Test Stock", "TEST", prices);
    assertEquals(0, new BigDecimal("110").compareTo(stock.getSalesPrice()),
        "Sales price should be the last price in the list");
  }

  /**
   * Tests that getSalesPrice returns the only price when list has one element.
   */
  @Test
  void getSalesPrice_SinglePriceTest() {
    BigDecimal price = new BigDecimal("250.50");
    Stock stock = new Stock("Single Price Stock", "SNGL", List.of(price));
    assertEquals(0, price.compareTo(stock.getSalesPrice()),
        "Sales price should equal the single price");
  }

  /**
   * Tests that adding a valid sales price works correctly.
   */
  @Test
  void addNewsSalesPrices_ValidPriceTest() {
    Stock stock = new Stock("Dynamic Stock", "DYN", new ArrayList<>(List.of(new BigDecimal("100"))));
    stock.addNewSalesPrices(new BigDecimal("105"));
    
    assertEquals(0, new BigDecimal("105").compareTo(stock.getSalesPrice()),
        "Latest sales price should be 105 after addition");
  }

  /**
   * Tests stock creation with multiple prices in history.
   */
  @Test
  void createStockWithMultiplePricesTest() {
    List<BigDecimal> prices = List.of(
        new BigDecimal("50"),
        new BigDecimal("52"),
        new BigDecimal("51"),
        new BigDecimal("53")
    );
    Stock stock = new Stock("Multi Price Stock", "MULTI", prices);
    
    assertEquals(4, stock.getPrice().size(), "Should have 4 prices");
    assertEquals(0, new BigDecimal("53").compareTo(stock.getSalesPrice()),
        "Latest price should be 53");
  }

  /**
   * Tests stock creation with decimal prices.
   */
  @Test
  void createStockWithDecimalPricesTest() {
    BigDecimal price = new BigDecimal("123.45");
    Stock stock = new Stock("Decimal Stock", "DEC", List.of(price));
    
    assertEquals(0, price.compareTo(stock.getSalesPrice()),
        "Should correctly handle decimal prices");
  }

  /**
   * Tests stock creation with very small prices.
   */
  @Test
  void createStockWithSmallPricesTest() {
    BigDecimal price = new BigDecimal("0.01");
    Stock stock = new Stock("Penny Stock", "PENNY", List.of(price));
    
    assertEquals(0, price.compareTo(stock.getSalesPrice()),
        "Should correctly handle very small prices");
  }

  /**
   * Tests stock creation with very large prices.
   */
  @Test
  void createStockWithLargePricesTest() {
    BigDecimal price = new BigDecimal("999999.99");
    Stock stock = new Stock("Large Cap Stock", "LARGE", List.of(price));
    
    assertEquals(0, price.compareTo(stock.getSalesPrice()),
        "Should correctly handle very large prices");
  }

  /**
   * Tests updating stock name to a different valid value.
   */
  @Test
  void setName_WithValidAlternativeNamesTest() {
    Stock stock = new Stock("Original Name", "ORIG", List.of(new BigDecimal("100")));
    
    stock.setName("New Name");
    assertEquals("New Name", stock.getName());
    
    stock.setName("Another Valid Name");
    assertEquals("Another Valid Name", stock.getName());
  }

  /**
   * Tests updating stock price with multiple new prices.
   */
  @Test
  void setPrice_WithMultiplePricesTest() {
    Stock stock = new Stock("Test Stock", "TEST", List.of(new BigDecimal("100")));
    
    List<BigDecimal> newPrices = List.of(
        new BigDecimal("110"),
        new BigDecimal("115"),
        new BigDecimal("120")
    );
    stock.setPrice(newPrices);
    
    assertEquals(3, stock.getPrice().size(), "Should have 3 new prices");
    assertEquals(0, new BigDecimal("120").compareTo(stock.getSalesPrice()),
        "Latest price should be 120");
  }

  /**
   * Tests updating stock price with decimal values.
   */
  @Test
  void setPrice_WithDecimalValuesTest() {
    Stock stock = new Stock("Decimal Test", "DEC", List.of(new BigDecimal("100")));
    
    stock.setPrice(List.of(new BigDecimal("99.99")));
    assertEquals(0, new BigDecimal("99.99").compareTo(stock.getSalesPrice()),
        "Should correctly handle decimal prices");
  }

  /**
   * Tests that label getter returns correct stock label.
   */
  @Test
  void getStockLabel_ReturnsCorrectLabelTest() {
    Stock stock = new Stock("Test Corp", "TCORP", List.of(new BigDecimal("100")));
    assertEquals("TCORP", stock.getStockLabel(),
        "Should return correct stock label");
  }



  // ==================== NEGATIVE TESTS ====================

  /**
   * Tests that the constructor throws InvalidStockInfoException when stock name is invalid.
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
   * Tests that the constructor throws InvalidStockInfoException when stock label is invalid.
   * Verifies that null, empty, or whitespace-only labels are rejected. (Negative test)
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
   * Tests that the constructor throws InvalidStockInfoException when stock price is invalid.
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
   * Tests that setName throws InvalidStockInfoException for null name.
   */
  @Test
  void setName_WithNullNameThrowsExceptionTest() {
    Stock stock = new Stock("Original Name", "ORIG", List.of(new BigDecimal("100")));
    assertThrows(InvalidStockInfoException.class, () -> {
      stock.setName(null);
    });
  }

  /**
   * Tests that setName throws InvalidStockInfoException for empty name.
   */
  @Test
  void setName_WithEmptyNameThrowsExceptionTest() {
    Stock stock = new Stock("Original Name", "ORIG", List.of(new BigDecimal("100")));
    assertThrows(InvalidStockInfoException.class, () -> {
      stock.setName("");
    });
  }

  /**
   * Tests that setName throws InvalidStockInfoException for whitespace-only name.
   */
  @Test
  void setName_WithWhitespaceOnlyNameThrowsExceptionTest() {
    Stock stock = new Stock("Original Name", "ORIG", List.of(new BigDecimal("100")));
    assertThrows(InvalidStockInfoException.class, () -> {
      stock.setName("   ");
    });
  }

  /**
   * Tests that setPrice throws InvalidStockInfoException for null price list.
   */
  @Test
  void setPrice_WithNullPriceListThrowsExceptionTest() {
    Stock stock = new Stock("Test Stock", "TEST", List.of(new BigDecimal("100")));
    assertThrows(InvalidStockInfoException.class, () -> {
      stock.setPrice(null);
    });
  }

  /**
   * Tests that setPrice throws InvalidStockInfoException for empty price list.
   */
  @Test
  void setPrice_WithEmptyPriceListThrowsExceptionTest() {
    Stock stock = new Stock("Test Stock", "TEST", List.of(new BigDecimal("100")));
    assertThrows(InvalidStockInfoException.class, () -> {
      stock.setPrice(List.of());
    });
  }

  /**
   * Tests that setPrice throws InvalidStockInfoException for zero price.
   */
  @Test
  void setPrice_WithZeroPriceThrowsExceptionTest() {
    Stock stock = new Stock("Test Stock", "TEST", List.of(new BigDecimal("100")));
    assertThrows(InvalidStockInfoException.class, () -> {
      stock.setPrice(List.of(new BigDecimal("0")));
    });
  }

  /**
   * Tests that setPrice throws InvalidStockInfoException for negative price.
   */
  @Test
  void setPrice_WithNegativePriceThrowsExceptionTest() {
    Stock stock = new Stock("Test Stock", "TEST", List.of(new BigDecimal("100")));
    assertThrows(InvalidStockInfoException.class, () -> {
      stock.setPrice(List.of(new BigDecimal("-50")));
    });
  }

  /**
   * Tests that setPrice throws InvalidStockInfoException when price list contains a zero value.
   */
  @Test
  void setPrice_WithZeroPriceInListThrowsExceptionTest() {
    Stock stock = new Stock("Test Stock", "TEST", List.of(new BigDecimal("100")));
    assertThrows(InvalidStockInfoException.class, () -> {
      stock.setPrice(List.of(
          new BigDecimal("100"),
          new BigDecimal("0"),
          new BigDecimal("110")
      ));
    });
  }

  /**
   * Tests that setPrice throws InvalidStockInfoException when price list contains a negative value.
   */
  @Test
  void setPrice_WithNegativePriceInListThrowsExceptionTest() {
    Stock stock = new Stock("Test Stock", "TEST", List.of(new BigDecimal("100")));
    assertThrows(InvalidStockInfoException.class, () -> {
      stock.setPrice(List.of(
          new BigDecimal("100"),
          new BigDecimal("-50"),
          new BigDecimal("110")
      ));
    });
  }

  /**
   * Tests that addNewsSalesPrices throws InvalidStockInfoException for null price.
   */
  @Test
  void addNewsSalesPrices_WithNullPriceThrowsExceptionTest() {
    Stock stock = new Stock("Test Stock", "TEST", List.of(new BigDecimal("100")));
    assertThrows(InvalidStockInfoException.class, () -> {
      stock.addNewSalesPrices(null);
    });
  }

  /**
   * Tests that addNewsSalesPrices throws InvalidStockInfoException for zero price.
   */
  @Test
  void addNewsSalesPrices_WithZeroPriceThrowsExceptionTest() {
    Stock stock = new Stock("Test Stock", "TEST", List.of(new BigDecimal("100")));
    assertThrows(InvalidStockInfoException.class, () -> {
      stock.addNewSalesPrices(new BigDecimal("0"));
    });
  }

  /**
   * Tests that addNewsSalesPrices throws InvalidStockInfoException for negative price.
   */
  @Test
  void addNewsSalesPrices_WithNegativePriceThrowsExceptionTest() {
    Stock stock = new Stock("Test Stock", "TEST", List.of(new BigDecimal("100")));
    assertThrows(InvalidStockInfoException.class, () -> {
      stock.addNewSalesPrices(new BigDecimal("-25"));
    });
  }

  /**
   * Tests that price validation is strict even for very small negative values.
   */
  @Test
  void setPrice_WithVerySmallNegativePriceThrowsExceptionTest() {
    Stock stock = new Stock("Test Stock", "TEST", List.of(new BigDecimal("100")));
    assertThrows(InvalidStockInfoException.class, () -> {
      stock.setPrice(List.of(new BigDecimal("-0.0001")));
    });
  }


}