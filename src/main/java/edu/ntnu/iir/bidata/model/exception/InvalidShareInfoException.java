package edu.ntnu.iir.bidata.model.exception;

public class InvalidShareInfoException extends RuntimeException {

  public InvalidShareInfoException(String message) {
    super(message);
  }

  public InvalidShareInfoException(String message, Throwable cause) {
    super(message, cause);
  }
}
