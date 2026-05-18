package edu.ntnu.iir.bidata.util;

import edu.ntnu.iir.bidata.model.Stock;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;

/**
 * Handles reading and writing stock data in CSV format.
 *
 * <p>File format (one stock per line):</p>
 * <pre>symbol,name,price</pre>
 * <p>Lines starting with {@code #} and blank lines are ignored.</p>
 * <p>CSV parsing is delegated to {@link StockCsvParser}.</p>
 */
public class StockFileHandler {

    private StockFileHandler() {}

    /**
     * Reads stocks from a CSV file.
     *
     * @param filePath path to the CSV file
     * @return list of stocks parsed from the file
     * @throws IOException if the file cannot be read
     * @throws edu.ntnu.iir.bidata.model.exception.InvalidStockInfoException if a data line is malformed
     */
    public static List<Stock> readStocks(String filePath) throws IOException {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path cannot be null or blank.");
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            return StockCsvParser.parse(reader);
        }
    }

    /**
     * Reads stocks from a resource file (e.g., from classpath/resources).
     *
     * @param resourcePath path to the resource file (e.g., "/data/sp500.csv")
     * @return list of stocks parsed from the resource
     * @throws IOException if the resource cannot be read
     * @throws edu.ntnu.iir.bidata.model.exception.InvalidStockInfoException if a data line is malformed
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
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            return StockCsvParser.parse(reader);
        }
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
