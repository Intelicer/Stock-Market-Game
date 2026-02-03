package edu.ntnu.iir.bidata.model.customexceptions;

public class InvalidPurchaceInfoException extends RuntimeException {
  public InvalidPurchaceInfoException(String message) {
    super(message);
  }

  public InvalidPurchaceInfoException(String message, Throwable cause) {
    super(message, cause);
  }
}
