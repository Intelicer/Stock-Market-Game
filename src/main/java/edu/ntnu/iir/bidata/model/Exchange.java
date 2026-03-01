package edu.ntnu.iir.bidata.model;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Represents a stock exchange in the game.
 * Manages stocks, tracks the current week, and handles transactions such as buying and selling shares.
 */
public class Exchange {

    private String name;
    private int week;
    private Map<String, Stock> stockMap;
    private Random random;

    /**
     * Constructs an Exchange with a given name and list of stocks.
     *
     * @param name   the name of the exchange
     * @param stocks the list of stocks available on the exchange
     */
    public Exchange(String name, List<Stock> stocks) {
        this.name = name;
        this.week = 1;
        this.random = new Random();
        this.stockMap = new HashMap<>();

        for (Stock stock : stocks) {
            this.stockMap.put(stock.getStockLabel(), stock);
        }
    }

    /**
     * Returns the name of the exchange.
     *
     * @return the name of the exchange
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the current week in the exchange.
     *
     * @return the current week
     */
    public int getWeek() {
        return week;
    }

    /**
     * Checks if the exchange has a stock with the given symbol.
     *
     * @param symbol the stock symbol
     * @return true if the stock exists, false otherwise
     */
    public boolean hasStock(String symbol) {
        return stockMap.containsKey(symbol);
    }

    /**
     * Returns the stock with the given symbol.
     *
     * @param symbol the stock symbol
     * @return the Stock object, or null if not found
     */
    public Stock getStock(String symbol) {
        return stockMap.get(symbol);
    }

    //TODO: Missing findStock method function


    /**
     * Buys a stock for a player.
     * Creates a Share, creates a Purchase transaction, commits it, and returns it.
     *
     * @param symbol  the stock symbol
     * @param quantity the quantity to buy
     * @param player  the player buying the stock
     * @return the Purchase transaction
     * @throws IllegalArgumentException if the stock symbol is not found
     */
    public Transaction buy(String symbol, BigDecimal quantity, Player player) {
        Stock stock = getStock(symbol);
        if (stock == null) {
            throw new IllegalArgumentException("Stock not found: " + symbol);
        }
        Share share = new Share(stock, quantity, stock.getSalesPrice());
        Purchase purchase = new Purchase(share, this.week);
        purchase.commit(player);
        return purchase;
    }


    /**
     * Sells a share for a player.
     * Creates a Sale transaction, commits it, and returns it.
     *
     * @param share  the share to sell
     * @param player the player selling the share
     * @return the Sale transaction
     */
    public Transaction sell(Share share, Player player) {
        Sale sale = new Sale(share, this.week);
        sale.commit(player);
        return sale;
    }

    //TODO: Missing advanse method function that make the game advance to next part and updates the stock

}
