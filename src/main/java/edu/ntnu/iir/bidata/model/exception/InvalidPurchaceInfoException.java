package edu.ntnu.iir.bidata.model.exception;

/**
 * Thrown when a purchase transaction has invalid or inconsistent information.
 * <p>
 * This is a runtime exception used to signal validation failures in buy operations,
 * such as invalid share quantities or prices.
 * </p>
 */
public class InvalidPurchaceInfoException extends RuntimeException {
  /**
   * Constructs an InvalidPurchaceInfoException with the specified error message.
   *
   * @param message a description of the validation error
   */
  public InvalidPurchaceInfoException(String message) {
    super(message);
  }

  /**
   * Constructs an InvalidPurchaceInfoException with the specified error message and cause.
   *
   * @param message a description of the validation error
   * @param cause   the underlying exception that triggered this error
   */
  public InvalidPurchaceInfoException(String message, Throwable cause) {
    super(message, cause);
  }
}
