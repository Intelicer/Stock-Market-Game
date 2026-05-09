package edu.ntnu.iir.bidata.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import edu.ntnu.iir.bidata.model.exception.InvalidPlayerInfoException;
import edu.ntnu.iir.bidata.model.exception.InvalidShareInfoException;
import edu.ntnu.iir.bidata.model.exception.InvalidStockInfoException;
import edu.ntnu.iir.bidata.model.observer.ExchangeEvent;
import edu.ntnu.iir.bidata.model.observer.GameObserver;
import edu.ntnu.iir.bidata.model.transaction.Transaction;
import edu.ntnu.iir.bidata.model.transaction.TransactionFactory;

/**
 * Represents a stock exchange in the game.
 * Manages stocks, tracks the current week, and handles transactions such as buying and selling shares.
 */
public class Exchange {

    private String exhangeName;
    private int week;
    private Map<String, Stock> stockMap;
    private Random random;
    private final List<GameObserver> observers = new ArrayList<>();

    /**
     * Constructs an Exchange with a given name and list of stocks.
     *
     * @param name   the name of the exchange
     * @param stocks the list of stocks available on the exchange
     */
    public Exchange(String exhangeName, List<Stock> stocks) {
        this.week = 1;
        this.random = new Random();
        this.stockMap = new HashMap<>();
        this.setStockName(exhangeName);
        this.setStocks(stocks);
    }

    
    private void setStockName(String exhangeName) {
        if(exhangeName == null || exhangeName.isBlank()){
            throw new InvalidStockInfoException("Stock name cant be empty or blank.");
        }
        this.exhangeName = exhangeName;
    }
    
    private void setStocks(List<Stock> stocks){

        validateStocks(stocks);
        if(stocks.size() == 0){
            throw new InvalidStockInfoException("Stock list cant be empty.");
        }
        for (Stock stock : stocks) {
            this.stockMap.put(stock.getStockLabel(), stock);
        }
    }

    private void validateStocks(List<Stock> stocks) {
        if(stocks == null){
            throw new InvalidStockInfoException("Stock list cant be null.");
        } 
        if(stocks.size() == 0){
            throw new InvalidStockInfoException("Stock list cant be empty.");
        }
    }


    /**
     * Returns the name of the exchange.
     *
     * @return the name of the exchange
     */
    public String getName() {
        return exhangeName;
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
     * Sets the current week directly without advancing prices.
     * Used when restoring a saved game.
     *
     * @param week the week number to restore
     */
    public void setWeek(int week) {
        if (week <= 0) throw new IllegalArgumentException("Week must be positive.");
        this.week = week;
    }

    /**
     * Checks if the exchange has a stock with the given symbol.
     *
     * @param symbol the stock symbol
     * @return true if the stock exists, false otherwise
     */
    public boolean hasStock(String symbol) {
        validateStockSymbol(symbol);
        return stockMap.containsKey(symbol);
    }

    /**
     * Returns the stock with the given symbol.
     *
     * @param symbol the stock symbol
     * @return the Stock object, or null if not found
     */
    public Stock getStock(String symbol) {
        validateStockSymbol(symbol);
        return stockMap.get(symbol);
    }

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
    public Transaction buy(String stockSymbol, BigDecimal quantity, Player player) {
        Stock stock = getStock(stockSymbol);
        validateTransaction(stockSymbol ,stock, quantity, player);
        Share share = new Share(stock, quantity, stock.getSalesPrice());
        Transaction purchase = TransactionFactory.createPurchase(share, this.week);
        purchase.commit(player);
        notifyObservers(new ExchangeEvent(ExchangeEvent.Type.STOCK_BOUGHT, this, purchase));
        return purchase;
    }


    private void validateTransaction(String stockSymbol,Stock stock, BigDecimal quantity, Player player) {
        if (stock == null) {
            throw new InvalidStockInfoException("Stock not found: " + stockSymbol);
        }
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Quantity must be non-negative.");
        }
        if (player == null){
            throw new InvalidPlayerInfoException("Player cant be null.");
        }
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
        if (share == null){
            throw new InvalidShareInfoException("Share cant be null.");
        }
        if (player == null){
            throw new InvalidPlayerInfoException("Player cant be null.");
        }

        Transaction sale = TransactionFactory.createSale(share, this.week);
        sale.commit(player);
        notifyObservers(new ExchangeEvent(ExchangeEvent.Type.STOCK_SOLD, this, sale));
        return sale;
    }

    /**
     * Advances the exchange to the next week and updates stock prices.
     */
    public void advance() {
        this.week++;
        for (Stock stock : stockMap.values()) {
            BigDecimal currentPrice = stock.getSalesPrice();
            // Random factor between 0.90 and 1.10 (±10%)
            double changeFactor = 0.90 + random.nextDouble() * 0.20;
            BigDecimal newPrice = currentPrice
                .multiply(BigDecimal.valueOf(changeFactor))
                .setScale(2, RoundingMode.HALF_UP);
            stock.addNewSalesPrices(newPrice);
        }
        notifyObservers(new ExchangeEvent(ExchangeEvent.Type.WEEK_ADVANCED, this, null));
    }


    /**
     * Returns a list of stocks whose symbol or company name contains the search term.
     *
     * @param searchTerm the term to search for
     * @return list of matching stocks
     */
    public List<Stock> findStocks(String searchTerm) {
        if (searchTerm == null || searchTerm.isBlank()) {
            throw new InvalidStockInfoException("Search term cannot be empty or blank.");
        }
        String lowerCaseTerm = searchTerm.toLowerCase();
        List<Stock> result = new ArrayList<>();
        for (Stock stock : stockMap.values()) {
            if (stock.getStockLabel().toLowerCase().contains(lowerCaseTerm)
                    || stock.getName().toLowerCase().contains(lowerCaseTerm)) {
                result.add(stock);
            }
        }
        return result;
    }

    /**
     * Returns the top stocks with the highest positive price change since last week.
     *
     * @param limit the maximum number of stocks to return
     * @return list of top gaining stocks, sorted by price change descending
     */
    public List<Stock> getGainers(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be greater than zero.");
        }
        return stockMap.values().stream()
            .filter(stock -> stock.getLatestPriceChange().compareTo(BigDecimal.ZERO) > 0)
            .sorted(Comparator.comparing(Stock::getLatestPriceChange).reversed())
            .limit(limit)
            .toList();
    }

    /**
     * Returns the top stocks with the largest negative price change since last week.
     *
     * @param limit the maximum number of stocks to return
     * @return list of top losing stocks, sorted by price change ascending
     */
    public List<Stock> getLosers(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be greater than zero.");
        }
        return stockMap.values().stream()
            .filter(stock -> stock.getLatestPriceChange().compareTo(BigDecimal.ZERO) < 0)
            .sorted(Comparator.comparing(Stock::getLatestPriceChange))
            .limit(limit)
            .toList();
    }

    // -------------------------------------------------------------------------
    // Observer support
    // -------------------------------------------------------------------------

    /**
     * Registers an observer to be notified of exchange state changes.
     *
     * @param observer the observer to add; ignored if null or already registered
     */
    public void addObserver(GameObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * Removes a previously registered observer.
     *
     * @param observer the observer to remove
     */
    public void removeObserver(GameObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers(ExchangeEvent event) {
        for (GameObserver observer : observers) {
            observer.update(event);
        }
    }

    // -------------------------------------------------------------------------

    /**
     * Returns all stocks listed on this exchange.
     *
     * @return list of all stocks
     */
    public List<Stock> getAllStocks() {
        return new ArrayList<>(stockMap.values());
    }

    public void validateStockSymbol(String symbol){
        if(symbol == null || symbol.isBlank()){
            throw new InvalidStockInfoException("Stock symbol cant be empty or blank.");
        }
    }
}
