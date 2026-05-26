package edu.ntnu.iir.bidata.model.exception;

/**
 * Thrown when player information (name, starting money, etc.) is invalid or violates constraints.
 * <p>
 * This is a runtime exception used to signal validation failures in player setup or operations.
 * </p>
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0 
 */
public class InvalidPlayerInfoException extends RuntimeException {

  /**
   * Constructs an InvalidPlayerInfoException with the specified error message.
   *
   * @param message a description of the validation error
   */
  public InvalidPlayerInfoException(String message) {
    super(message);
  }

  /**
   * Constructs an InvalidPlayerInfoException with the specified error message and cause.
   *
   * @param message a description of the validation error
   * @param cause   the underlying exception that triggered this error
   */
  public InvalidPlayerInfoException(String message, Throwable cause) {
    super(message, cause);
  }


}
