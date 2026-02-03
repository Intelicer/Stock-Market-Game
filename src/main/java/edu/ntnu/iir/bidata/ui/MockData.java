package edu.ntnu.iir.bidata.ui;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Mock data provider for UI demonstration.
 * Replace this with your actual entity classes when implementing real logic.
 */
public class MockData {

  // ==================== MOCK STOCK DATA ====================
  public static class StockData {
    public String symbol;
    public String company;
    public double price;
    public double delta; // percentage change

    public StockData(String symbol, String company, double price, double delta) {
      this.symbol = symbol;
      this.company = company;
      this.price = price;
      this.delta = delta;
    }
  }

  // ==================== MOCK SHARE/HOLDING DATA ====================
  public static class ShareData {
    public String symbol;
    public int quantity;
    public double purchasePrice;

    public ShareData(String symbol, int quantity, double purchasePrice) {
      this.symbol = symbol;
      this.quantity = quantity;
      this.purchasePrice = purchasePrice;
    }
  }

  // ==================== MOCK TRANSACTION DATA ====================
  public static class TransactionData {
    public String type; // "BUY" or "SELL"
    public String symbol;
    public int quantity;
    public int week;
    public double total;
    public double commission;
    public double tax;

    public TransactionData(String type, String symbol, int quantity, int week,
                           double total, double commission, double tax) {
      this.type = type;
      this.symbol = symbol;
      this.quantity = quantity;
      this.week = week;
      this.total = total;
      this.commission = commission;
      this.tax = tax;
    }
  }

  // ==================== STATIC MOCK DATA ====================

  public static List<StockData> getStocks() {
    return Arrays.asList(
        new StockData("AAPL", "Apple Inc.", 196.10, 0.025),
        new StockData("GOOGL", "Alphabet Inc.", 151.92, -0.012),
        new StockData("WFC", "Wells Fargo", 59.70, 0.048),
        new StockData("TSLA", "Tesla, Inc.", 199.33, -0.035),
        new StockData("DNB", "DNB Bank ASA", 219.40, 0.015),
        new StockData("NHY", "Norsk Hydro", 67.90, -0.008),
        new StockData("EQNR", "Equinor ASA", 317.25, 0.032),
        new StockData("MSFT", "Microsoft", 415.07, 0.019)
    );
  }

  public static List<ShareData> getPortfolio() {
    return Arrays.asList(
        new ShareData("AAPL", 50, 190.50),
        new ShareData("MSFT", 25, 400.00)
    );
  }

  public static List<TransactionData> getTransactions() {
    return Arrays.asList(
        new TransactionData("BUY", "AAPL", 50, 1, 9572.88, 47.88, 0),
        new TransactionData("BUY", "MSFT", 25, 2, 10050.00, 50.00, 0),
        new TransactionData("SELL", "GOOGL", 30, 2, 4480.20, 45.58, 120.50)
    );
  }

  // ==================== MOCK USER CREDENTIALS ====================
  public static class UserCredentials {
    public String username;
    public String password;
    public String displayName;
    public double startingMoney;

    public UserCredentials(String username, String password, String displayName, double startingMoney) {
      this.username = username;
      this.password = password;
      this.displayName = displayName;
      this.startingMoney = startingMoney;
    }
  }

  // Mutable list of users for registration support
  private static List<UserCredentials> users = new ArrayList<>(Arrays.asList(
      new UserCredentials("ada", "password123", "Ada Lovelace", 250_000.0),
      new UserCredentials("bob", "trader2024", "Bob Smith", 150_000.0),
      new UserCredentials("charlie", "stocks99", "Charlie Brown", 500_000.0),
      new UserCredentials("demo", "demo", "Demo User", 100_000.0)
  ));

  public static List<UserCredentials> getUsers() {
    return new ArrayList<>(users); // Return a copy to prevent external modification
  }

  public static UserCredentials validateLogin(String username, String password) {
    return users.stream()
        .filter(u -> u.username.equalsIgnoreCase(username) && u.password.equals(password))
        .findFirst()
        .orElse(null);
  }

  /**
   * Registers a new user if the username doesn't already exist.
   *
   * @param username the username
   * @param password the password
   * @param displayName the display name
   * @param startingMoney the starting money
   * @return true if registration was successful, false if username already exists
   */
  public static boolean registerUser(String username, String password, String displayName, double startingMoney) {
    // Check if username already exists
    boolean exists = users.stream()
        .anyMatch(u -> u.username.equalsIgnoreCase(username));

    if (exists) {
      return false;
    }

    // Add new user
    users.add(new UserCredentials(username, password, displayName, startingMoney));
    return true;
  }

  // Player mock data
  public static String getPlayerName() { return "ِAda"; }
  public static double getStartingMoney() { return 250_000.0; }
  public static double getCash() { return 230_377.12; }
  public static String getExchangeName() { return "NordicX"; }

  // Formatting utilities
  public static String formatCurrency(double value) {
    return String.format("kr %.2f", value);
  }

  public static String formatPercent(double value) {
    return String.format("%+.2f%%", value * 100);
  }
}
