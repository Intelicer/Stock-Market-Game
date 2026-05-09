package edu.ntnu.iir.bidata.util;

import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.model.exception.InvalidStockInfoException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles reading and writing stock data in CSV format.
 *
 * <p>File format (one stock per line):</p>
 * <pre>symbol,name,price</pre>
 * <p>Lines starting with {@code #} and blank lines are ignored.</p>
 */
public class StockFileHandler {

    private StockFileHandler() {
    }

    /**
     * Reads stocks from a CSV file.
     *
     * @param filePath path to the CSV file
     * @return list of stocks parsed from the file
     * @throws IOException if the file cannot be read
     * @throws InvalidStockInfoException if a data line is malformed
     */
    public static List<Stock> readStocks(String filePath) throws IOException {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path cannot be null or blank.");
        }

        List<Stock> stocks = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split(",");
                if (parts.length != 3) {
                    throw new InvalidStockInfoException(
                        "Invalid format at line " + lineNumber + ": expected symbol,name,price"
                    );
                }

                String symbol = parts[0].trim();
                String name = parts[1].trim();
                String priceRaw = parts[2].trim();

                if (symbol.isEmpty() || name.isEmpty() || priceRaw.isEmpty()) {
                    throw new InvalidStockInfoException(
                        "Missing value at line " + lineNumber + ": " + line
                    );
                }

                BigDecimal price;
                try {
                    price = new BigDecimal(priceRaw);
                } catch (NumberFormatException e) {
                    throw new InvalidStockInfoException(
                        "Invalid price at line " + lineNumber + ": " + priceRaw
                    );
                }

                List<BigDecimal> prices = new ArrayList<>();
                prices.add(price);
                stocks.add(new Stock(name, symbol, prices));
            }
        }

        return stocks;
    }

    /**
     * Reads stocks from a resource file (e.g., from classpath/resources).
     *
     * @param resourcePath path to the resource file (e.g., "/data/sp500.csv")
     * @return list of stocks parsed from the resource
     * @throws IOException if the resource cannot be read
     * @throws InvalidStockInfoException if a data line is malformed
     * @throws IllegalArgumentException if the resource is not found
     */
    public static List<Stock> readStocksFromResource(String resourcePath) throws IOException {
        if (resourcePath == null || resourcePath.isBlank()) {
            throw new IllegalArgumentException("Resource path cannot be null or blank.");
        }

        InputStream inputStream = StockFileHandler.class.getClassLoader().getResourceAsStream(resourcePath);
        if (inputStream == null) {
            throw new IllegalArgumentException("Resource not found: " + resourcePath);
        }

        return parseStocksFromInputStream(inputStream);
    }

    /**
     * Parses stocks from an InputStream.
     *
     * @param inputStream the input stream to read from
     * @return list of stocks parsed from the stream
     * @throws IOException if the stream cannot be read
     * @throws InvalidStockInfoException if a data line is malformed
     */
    private static List<Stock> parseStocksFromInputStream(InputStream inputStream) throws IOException {
        List<Stock> stocks = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split(",");
                if (parts.length != 3) {
                    throw new InvalidStockInfoException(
                        "Invalid format at line " + lineNumber + ": expected symbol,name,price"
                    );
                }

                String symbol = parts[0].trim();
                String name = parts[1].trim();
                String priceRaw = parts[2].trim();

                if (symbol.isEmpty() || name.isEmpty() || priceRaw.isEmpty()) {
                    throw new InvalidStockInfoException(
                        "Missing value at line " + lineNumber + ": " + line
                    );
                }

                BigDecimal price;
                try {
                    price = new BigDecimal(priceRaw);
                } catch (NumberFormatException e) {
                    throw new InvalidStockInfoException(
                        "Invalid price at line " + lineNumber + ": " + priceRaw
                    );
                }

                List<BigDecimal> prices = new ArrayList<>();
                prices.add(price);
                stocks.add(new Stock(name, symbol, prices));
            }
        }

        return stocks;
    }

    /**
     * Writes stocks to a CSV file.
     *
     * @param stocks   the list of stocks to write
     * @param filePath path of the file to write to
     * @throws IOException if the file cannot be written
     */
    public static void writeStocks(List<Stock> stocks, String filePath) throws IOException {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path cannot be null or blank.");
        }
        if (stocks == null || stocks.isEmpty()) {
            throw new IllegalArgumentException("Stock list cannot be null or empty.");
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("# symbol,name,price");
            writer.newLine();

            for (Stock stock : stocks) {
                writer.write(stock.getStockLabel()
                    + "," + stock.getName()
                    + "," + stock.getSalesPrice().toPlainString());
                writer.newLine();
            }
        }
    }
}
