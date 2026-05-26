package edu.ntnu.iir.bidata.model.exception;

/**
 * Thrown when a share (stock holding) has invalid or inconsistent information.
 * <p>
 * This is a runtime exception used to signal validation failures in share operations,
 * such as invalid quantities, prices, or purchase information.
 * </p>
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class InvalidShareInfoException extends RuntimeException {

  /**
   * Constructs an InvalidShareInfoException with the specified error message.
   *
   * @param message a description of the validation error
   */
  public InvalidShareInfoException(String message) {
    super(message);
  }

  /**
   * Constructs an InvalidShareInfoException with the specified error message and cause.
   *
   * @param message a description of the validation error
   * @param cause   the underlying exception that triggered this error
   */
  public InvalidShareInfoException(String message, Throwable cause) {
    super(message, cause);
  }
}
