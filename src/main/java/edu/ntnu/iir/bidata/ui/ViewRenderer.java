package edu.ntnu.iir.bidata.ui;

import edu.ntnu.iir.bidata.controller.GameState;
import edu.ntnu.iir.bidata.controller.NavigationController;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.ui.view.DashboardView;
import edu.ntnu.iir.bidata.ui.view.MarketView;
import edu.ntnu.iir.bidata.ui.view.PortfolioView;
import edu.ntnu.iir.bidata.ui.view.TransactionsView;

import javafx.scene.layout.VBox;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Routes render calls to the appropriate view renderer.
 *
 * <p>Clears both content cards, then delegates to one of:
 * {@link DashboardView}, {@link MarketView}, {@link PortfolioView}, or
 * {@link TransactionsView}. The active view is read from
 * {@link NavigationController}; search / tab UI state is also sourced there.
 * </p>
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class ViewRenderer {

  private final NavigationController navigationController;
  private final VBox leftCard;
  private final VBox rightCard;
  private final DashboardView dashboardView;
  private final MarketView marketView;
  private final PortfolioView portfolioView;
  private final TransactionsView transactionsView;

  /**
   * Constructs a ViewRenderer that manages and routes rendering to the appropriate view.
   *
   * @param state                the current game state (domain data)
   * @param navigationController the UI-state controller (current view, search query, tab)
   * @param leftCard             container for left panel content
   * @param rightCard            container for right panel content
   * @param onRender             callback to re-render the scene (used by dashboard tabs)
   * @param onOpenTradeDialog    callback to open the trade dialog
   * @param onSetView            callback to switch the active view
   */
  public ViewRenderer(GameState state, NavigationController navigationController,
      VBox leftCard, VBox rightCard,
      Runnable onRender,
      BiConsumer<String, Stock> onOpenTradeDialog,
      Consumer<String> onSetView) {
    this.navigationController = navigationController;
    this.leftCard = leftCard;
    this.rightCard = rightCard;
    this.dashboardView = new DashboardView(state, navigationController, leftCard, rightCard,
        onRender, onOpenTradeDialog);
    this.marketView = new MarketView(state, navigationController, leftCard, rightCard,
        onOpenTradeDialog);
    this.portfolioView = new PortfolioView(state, navigationController, leftCard, rightCard,
        onOpenTradeDialog, onSetView);
    this.transactionsView = new TransactionsView(state, navigationController, leftCard, rightCard);
  }

  /**
   * Clears both cards and delegates rendering to the view matching the current navigation state.
   */
  public void render() {
    leftCard.getChildren().clear();
    rightCard.getChildren().clear();

    switch (navigationController.getCurrentViewId()) {
      case "dashboard":
        dashboardView.render();
        break;
      case "market":
        marketView.render();
        break;
      case "portfolio":
        portfolioView.render();
        break;
      case "transactions":
        transactionsView.render();
        break;
      default:
        break;
    }
  }
}
