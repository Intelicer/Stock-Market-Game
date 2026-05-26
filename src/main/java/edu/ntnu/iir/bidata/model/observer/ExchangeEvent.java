package edu.ntnu.iir.bidata.model.observer;

import edu.ntnu.iir.bidata.model.Exchange;
import edu.ntnu.iir.bidata.model.transaction.Transaction;

/**
 * Immutable event fired by {@link Exchange} to all registered {@link GameObserver}s.
 * Carries the type of state change, the source exchange, and — for buy/sell events —
 * the completed transaction.
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class ExchangeEvent {

  /** Describes what triggered the notification. */
  public enum Type {
    /** A purchase transaction was committed. */
    STOCK_BOUGHT,
    /** A sale transaction was committed. */
    STOCK_SOLD,
    /** The week was advanced and stock prices were updated. */
    WEEK_ADVANCED
  }

  private final Type type;
  private final Exchange source;
  private final Transaction transaction;

  /**
   * Constructs an ExchangeEvent.
   *
   * @param type        the kind of state change
   * @param source      the exchange that fired the event
   * @param transaction the completed transaction, or {@code null} for WEEK_ADVANCED
   */
  public ExchangeEvent(Type type, Exchange source, Transaction transaction) {
    this.type = type;
    this.source = source;
    this.transaction = transaction;
  }

  /**
   * Returns the event type.
   *
   * @return event type
   */
  public Type getType() {
    return type;
  }

  /**
   * Returns the exchange that fired this event.
   *
   * @return source exchange
   */
  public Exchange getSource() {
    return source;
  }

  /**
   * Returns the transaction associated with this event.
   * Will be {@code null} for {@link Type#WEEK_ADVANCED} events.
   *
   * @return the transaction, or {@code null}
   */
  public Transaction getTransaction() {
    return transaction;
  }
}
