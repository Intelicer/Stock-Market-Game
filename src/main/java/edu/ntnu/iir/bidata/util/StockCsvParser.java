package edu.ntnu.iir.bidata.util;

import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.model.exception.InvalidStockInfoException;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses CSV lines into {@link Stock} objects.
 * <p>Format: {@code symbol,name,price} — lines starting with {@code #} and blank lines are skipped.</p>
 */
class StockCsvParser {

    private StockCsvParser() {}

    /**
     * Parses all valid stock lines from the given reader into a list of Stock objects.
     * Skips lines that are blank or start with '#'.
     *
     * @param reader the BufferedReader to read CSV lines from
     * @return a list of parsed Stock objects
     * @throws IOException if an I/O error occurs
     * @throws InvalidStockInfoException if a line is invalid
     */
    static List<Stock> parse(BufferedReader reader) throws IOException {
        List<Stock> stocks = new ArrayList<>();
        String line;
        int lineNumber = 0;
        while ((line = reader.readLine()) != null) {
            lineNumber++;
            if (line.isBlank() || line.startsWith("#")) continue;
            stocks.add(parseLine(line, lineNumber));
        }
        return stocks;
    }

    private static Stock parseLine(String line, int lineNumber) {
        String[] parts = line.split(",");
        if (parts.length != 3) {
            throw new InvalidStockInfoException(
                "Invalid format at line " + lineNumber + ": expected symbol,name,price"
            );
        }

        String symbol   = parts[0].trim();
        String name     = parts[1].trim();
        String priceRaw = parts[2].trim();

        if (symbol.isEmpty() || name.isEmpty() || priceRaw.isEmpty()) {
            throw new InvalidStockInfoException(
                "Missing value at line " + lineNumber + ": " + line
            );
        }

        try {
            return new Stock(name, symbol, List.of(new BigDecimal(priceRaw)));
        } catch (NumberFormatException e) {
            throw new InvalidStockInfoException(
                "Invalid price at line " + lineNumber + ": " + priceRaw
            );
        }
    }
}
