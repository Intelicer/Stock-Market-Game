package edu.ntnu.iir.bidata.model;

import edu.ntnu.iir.bidata.model.customexceptions.InvalidStockInfoException;

/**
 * Represents a stock in the trade game.
 * Each stock has a name and a price.
 */
public class Stock {
    private String name;
    private String stockLabel;
    private int price;

    /**
     * Constructs a Stock with the specified name and price.
     *
     * @param name the name of the stock
     * @param price the price of the stock
     */
    public Stock(String name, String stockLabel, int price) {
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
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidStockInfoException("Stock name cannot be null or blank");
        }
        this.name = name;
    }


    /**
     * Sets the Label of the stock.
     *
     * @param stockLabel the new name of the stock
     */
    public void setStockLabel(String stockLabel) {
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
    public int getPrice() {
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
     * Sets the price of the stock.
     *
     * @param price the new price of the stock
     */
    public void setPrice(int price) {
        if (price <= 0) {
            throw new InvalidStockInfoException("Stock price cannot be negative");
        }
        this.price = price;
    }

}
