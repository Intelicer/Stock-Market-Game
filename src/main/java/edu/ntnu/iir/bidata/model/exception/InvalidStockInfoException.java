package edu.ntnu.iir.bidata.model.exception;

public class InvalidStockInfoException extends RuntimeException {

  public InvalidStockInfoException(String message) {
    super(message);
  }

  public InvalidStockInfoException(String message, Throwable cause) {
    super(message, cause);
  }


}
