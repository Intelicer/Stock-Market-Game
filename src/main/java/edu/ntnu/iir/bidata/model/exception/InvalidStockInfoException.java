package edu.ntnu.iir.bidata.model.exception;

/**
 * Thrown when a stock has invalid or inconsistent information.
 * <p>
 * This is a runtime exception used to signal validation failures in stock operations,
 * such as invalid symbols, prices, or market data.
 * </p>
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class InvalidStockInfoException extends RuntimeException {

  /**
   * Constructs an InvalidStockInfoException with the specified error message.
   *
   * @param message a description of the validation error
   */
  public InvalidStockInfoException(String message) {
    super(message);
  }

  /**
   * Constructs an InvalidStockInfoException with the specified error message and cause.
   *
   * @param message a description of the validation error
   * @param cause   the underlying exception that triggered this error
   */
  public InvalidStockInfoException(String message, Throwable cause) {
    super(message, cause);
  }


}
