package edu.ntnu.iir.bidata.model.observer;

/**
 * Observer interface for the stock exchange model.
 * Implement this in any view or component that needs to react to
 * state changes in {@link edu.ntnu.iir.bidata.model.Exchange}.
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public interface GameObserver {

  /**
   * Called by the observable ({@link edu.ntnu.iir.bidata.model.Exchange})
   * whenever its state changes.
   *
   * @param event describes what changed and carries a reference to the source
   */
  void update(ExchangeEvent event);
}
