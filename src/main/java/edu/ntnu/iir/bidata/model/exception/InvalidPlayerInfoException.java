package edu.ntnu.iir.bidata.model.exception;

public class InvalidPlayerInfoException extends RuntimeException {

  public InvalidPlayerInfoException(String message) {
    super(message);
  }

  public InvalidPlayerInfoException(String message, Throwable cause) {
    super(message, cause);
  }


}
