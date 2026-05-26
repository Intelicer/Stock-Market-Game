package edu.ntnu.iir.bidata.model.exception;

/**
 * Thrown when a transaction calculator encounters invalid or inconsistent data.
 * <p>
 * This is a runtime exception used to signal validation failures in purchase and sale
 * calculations, such as invalid share information or pricing data.
 * </p>
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class InvalidTransactionCalculatorException extends RuntimeException{
    
    
  /**
   * Constructs an InvalidTransactionCalculatorException with the specified error message.
   *
   * @param message a description of the validation error
   */
  public InvalidTransactionCalculatorException(String message) {
    super(message);
  }

  /**
   * Constructs an InvalidTransactionCalculatorException with the specified error message and cause.
   *
   * @param message a description of the validation error
   * @param cause   the underlying exception that triggered this error
   */
  public InvalidTransactionCalculatorException(String message, Throwable cause) {
    super(message, cause);
  }

}
