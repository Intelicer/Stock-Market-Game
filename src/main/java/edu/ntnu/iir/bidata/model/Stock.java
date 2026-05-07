package edu.ntnu.iir.bidata.model;

import java.math.BigDecimal;
import java.util.List;

import edu.ntnu.iir.bidata.model.exception.InvalidStockInfoException;

/**
 * Represents a stock in the trade game.
 * Each stock has a name, a label, and a price history.
 * <p>
 * The price is represented as a list of BigDecimal values, allowing the stock to track
 * its price changes over time.
 * </p>
 */
public class Stock {
    private String name;
    private String stockLabel;
    private List<BigDecimal> price;

    /**
     * Constructs a Stock with the specified name and price.
     *
     * @param name the name of the stock
     * @param price the price of the stock
     */
    public Stock(String name, String stockLabel, List<BigDecimal> price) {
        this.setName(name);
        this.setStockLabel(stockLabel);
        this.setPrice(price);
    }

    /**
     * Returns the name of the stock.
     *
     * @return the name of the stock
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the stock.
     *
     * @param name the new name of the stock
     */
    public void setName(String stockName) {
        if (stockName == null || stockName.isBlank()) {
            throw new InvalidStockInfoException("Stock name cannot be null or blank");
        }
        this.name = stockName;
    }


    /**
     * Sets the Label of the stock.
     *
     * @param stockLabel the new name of the stock
     */
    private void setStockLabel(String stockLabel) {
        if (stockLabel == null || stockLabel.isBlank()) {
            throw new InvalidStockInfoException("Stock name cannot be null or blank");
        }
        this.stockLabel = stockLabel;
    }

    /**
     * Returns the price of the stock.
     *
     * @return the price of the stock
     */
    public List<BigDecimal> getPrice() {
        return price;
    }



    /**
     * Returns the Label of the stock.
     *
     * @return the Label of the stock
     */
    public String getStockLabel() {
        return stockLabel;
    }

    /**
     * Returns the current sales price, which is the last price added to the list.
     *
     * @return the latest sales price
     * @throws IllegalStateException if the price list is empty
     */
    public BigDecimal getSalesPrice() {
        if (price == null || price.isEmpty()) {
            throw new IllegalStateException("No prices available for this stock");
        }
        return price.get(price.size() - 1);
    }

    /**
     * Sets the price of the stock.
     *
     * @param price the new price of the stock
     */
    public void setPrice(List<BigDecimal> price) {
        if (price == null || price.isEmpty()) {
            throw new InvalidStockInfoException("Stock price list cannot be null or empty");
        }
        for (BigDecimal p : price) {
            if (p == null || p.compareTo(BigDecimal.ZERO) <= 0) {
                throw new InvalidStockInfoException("Stock price cannot be null or negative");
            }
        }
        this.price = price;
    }

    /**
     * Adds a new sales price to the stock's price history.
     *
     * @param salesPrice the new sales price to add
     */
    public void addNewsSalesPrices(BigDecimal salesPrice) {
        if (salesPrice == null || salesPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidStockInfoException("Stock price cannot be null or negative");
        }
        price.add(salesPrice);
    }


}