package edu.ntnu.iir.bidata.model.exception;

/**
 * Exception thrown when portfolio operations fail due to invalid data or state.
 * This includes invalid shares being added, null values, or other portfolio-specific validation errors.
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class InvalidPortfolioException extends RuntimeException {

  /**
   * Constructs a new InvalidPortfolioException with the specified detail message.
   *
   * @param message the detail message explaining the reason for the exception
   */
  public InvalidPortfolioException(String message) {
    super(message);
  }

  /**
   * Constructs a new InvalidPortfolioException with the specified detail message and cause.
   *
   * @param message the detail message explaining the reason for the exception
   * @param cause the cause of the exception
   */
  public InvalidPortfolioException(String message, Throwable cause) {
    super(message, cause);
  }
}
