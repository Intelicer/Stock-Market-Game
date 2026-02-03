package edu.ntnu.iir.bidata.model;

/**
 * Represents a stock in the trade game.
 * Each stock has a name and a price.
 */
public class Stock {
    private String name;
    private int price;

    /**
     * Constructs a Stock with the specified name and price.
     *
     * @param name the name of the stock
     * @param price the price of the stock
     */
    public Stock(String name, int price) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Stock name cannot be null or blank");
        }

        this.name = name;
        this.price = price;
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
        this.name = name;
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
     * Sets the price of the stock.
     *
     * @param price the new price of the stock
     */
    public void setPrice(int price) {
        this.price = price;
    }

}
