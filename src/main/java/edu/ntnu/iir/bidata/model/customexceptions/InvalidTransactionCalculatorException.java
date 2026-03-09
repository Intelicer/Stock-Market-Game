package edu.ntnu.iir.bidata.model.customexceptions;

public class InvalidTransactionCalculatorException extends RuntimeException{
    
    
  public InvalidTransactionCalculatorException(String message) {
    super(message);
  }

  public InvalidTransactionCalculatorException(String message, Throwable cause) {
    super(message, cause);
  }

}
