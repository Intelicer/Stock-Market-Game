package edu.ntnu.iir.bidata.controller;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Controller for view navigation and UI state management.
 *
 * <p>Owns all transient UI state that does not belong in the domain model:
 * the active view, the search query, and the active dashboard tab.
 * </p>
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class NavigationController {

  /**
   * Available views in the application.
   */
  public enum View {
    DASHBOARD("dashboard", "Dashboard", "Quick overview of your money, holdings, and market movers."),
    MARKET("market", "Market", "Browse stocks, search, and open a trade ticket."),
    PORTFOLIO("portfolio", "Portfolio", "Your shares, purchase price, and current value."),
    TRANSACTIONS("transactions", "Transactions", "Every buy/sell recorded with fees and totals.");

    private final String id;
    private final String title;
    private final String subtitle;

    View(String id, String title, String subtitle) {
      this.id = id;
      this.title = title;
      this.subtitle = subtitle;
    }

    /**
     * Returns the unique identifier for this view.
     *
     * @return the view ID
     */
    public String getId() {
      return id;
    }

    /**
     * Returns the display title of this view.
     *
     * @return the view title
     */
    public String getTitle() {
      return title;
    }

    /**
     * Returns the display subtitle of this view.
     *
     * @return the view subtitle
     */
    public String getSubtitle() {
      return subtitle;
    }

    /**
     * Looks up a View by its string ID; falls back to DASHBOARD for unknown values.
     */
    public static View fromId(String id) {
      for (View v : values()) {
        if (v.id.equals(id)) {
          return v;
        }
      }
      return DASHBOARD;
    }
  }

  private View currentView = View.DASHBOARD;
  private String searchQuery = "";
  private String dashboardTab = "overview";

  private final Set<Consumer<View>> viewChangeListeners = new HashSet<>();

  public NavigationController() {
    // default state initialised via field declarations
  }

  /**
   * Navigates to the given view and notifies all registered listeners if the view changed.
   *
   * @param view the view to navigate to; defaults to DASHBOARD if null
   */
  public void navigateTo(View view) {
    if (view == null) {
      view = View.DASHBOARD;
    }
    View previous = this.currentView;
    this.currentView = view;
    if (previous != view) {
      notifyViewChangeListeners(view);
    }
  }

  /**
   * Navigates to the view identified by the given string ID.
   *
   * @param viewId the view ID string; falls back to DASHBOARD for unknown values
   */
  public void navigateTo(String viewId) {
    navigateTo(View.fromId(viewId));
  }

  /**
   * Returns the currently active view.
   *
   * @return the current View
   */
  public View getCurrentView() { 
    return currentView; 
  }

  /**
   * Returns the ID of the currently active view.
   *
   * @return the current view ID
   */
  public String getCurrentViewId() { 
    return currentView.getId(); 
  }

  /**
   * Returns the title of the currently active view.
   *
   * @return the current view title
   */
  public String getCurrentViewTitle() { 
    return currentView.getTitle(); 
  }

  /**
   * Returns the subtitle of the currently active view.
   *
   * @return the current view subtitle
   */
  public String getCurrentViewSubtitle() { 
    return currentView.getSubtitle(); 
  }

  /**
   * Checks if the given view is currently active.
   *
   * @param view the view to check
   * @return true if this view is currently active
   */
  public boolean isViewActive(View view) { 
    return currentView == view; 
  }

  /**
   * Checks if the view with the given ID is currently active.
   *
   * @param viewId the view ID to check
   * @return true if the view with this ID is currently active
   */
  public boolean isViewActive(String viewId) { 
    return currentView.getId().equals(viewId); 
  }

  /**
   * Navigates to the Dashboard view.
   */
  public void goToDashboard() { 
    navigateTo(View.DASHBOARD); 
  }

  /**
   * Navigates to the Market view.
   */
  public void goToMarket() { 
    navigateTo(View.MARKET); 
  }

  /**
   * Navigates to the Portfolio view.
   */
  public void goToPortfolio() {
    navigateTo(View.PORTFOLIO); 
  }

  /**
   * Navigates to the Transactions view.
   */
  public void goToTransactions() { 
    navigateTo(View.TRANSACTIONS); 
  }

  /**
   * Returns the current search query.
   *
   * @return the search query string (empty if none)
   */
  public String getSearchQuery() { 
    return searchQuery; 
  }

  /**
   * Sets the current search query.
   *
   * @param query the search query (null is treated as empty string)
   */
  public void setSearchQuery(String query) { 
    this.searchQuery = query == null ? "" : query; 
  }

  /**
   * Returns the currently active dashboard tab.
   *
   * @return the dashboard tab identifier
   */
  public String getDashboardTab() { 
    return dashboardTab; 
  }

  /**
   * Sets the active dashboard tab.
   *
   * @param tab the dashboard tab identifier (null defaults to "overview")
   */
  public void setDashboardTab(String tab) { 
    this.dashboardTab = tab == null ? "overview" : tab; 
  }

  /**
   * Registers a listener to be notified when the view changes.
   *
   * @param listener the listener to add
   */
  public void addViewChangeListener(Consumer<View> listener) {
    viewChangeListeners.add(listener);
  }

  /**
   * Unregisters a view change listener.
   *
   * @param listener the listener to remove
   */
  public void removeViewChangeListener(Consumer<View> listener) {
    viewChangeListeners.remove(listener);
  }

  /**
   * Notifies all registered listeners that the view has changed.
   *
   * @param newView the new active view
   */
  private void notifyViewChangeListeners(View newView) {
    for (Consumer<View> listener : viewChangeListeners) {
      listener.accept(newView);
    }
  }
}
