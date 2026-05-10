package edu.ntnu.iir.bidata.controller;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Controller for view navigation and UI state management.
 * <p>
 * Owns all transient UI state that does not belong in the domain model:
 * the active view, the search query, and the active dashboard tab.
 * </p>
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

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getSubtitle() { return subtitle; }

    /**
     * Looks up a View by its string ID; falls back to DASHBOARD for unknown values.
     */
    public static View fromId(String id) {
      for (View v : values()) {
        if (v.id.equals(id)) return v;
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

  // ── Navigation ──────────────────────────────────────────────────────────────

  /** Navigates to the given view and notifies listeners if the view changed. */
  public void navigateTo(View view) {
    if (view == null) view = View.DASHBOARD;
    View previous = this.currentView;
    this.currentView = view;
    if (previous != view) notifyViewChangeListeners(view);
  }

  /** Navigates to the view identified by its string ID. */
  public void navigateTo(String viewId) {
    navigateTo(View.fromId(viewId));
  }

  public View getCurrentView() { return currentView; }

  public String getCurrentViewId() { return currentView.getId(); }

  public String getCurrentViewTitle() { return currentView.getTitle(); }

  public String getCurrentViewSubtitle() { return currentView.getSubtitle(); }

  public boolean isViewActive(View view) { return currentView == view; }

  public boolean isViewActive(String viewId) { return currentView.getId().equals(viewId); }

  // ── Convenience shortcuts ───────────────────────────────────────────────────

  public void goToDashboard() { navigateTo(View.DASHBOARD); }

  public void goToMarket() { navigateTo(View.MARKET); }

  public void goToPortfolio() { navigateTo(View.PORTFOLIO); }

  public void goToTransactions() { navigateTo(View.TRANSACTIONS); }

  // ── UI state ─────────────────────────────────────────────────────────────────

  public String getSearchQuery() { return searchQuery; }

  public void setSearchQuery(String query) { this.searchQuery = query == null ? "" : query; }

  public String getDashboardTab() { return dashboardTab; }

  public void setDashboardTab(String tab) { this.dashboardTab = tab == null ? "overview" : tab; }

  // ── Listeners ───────────────────────────────────────────────────────────────

  public void addViewChangeListener(Consumer<View> listener) {
    viewChangeListeners.add(listener);
  }

  public void removeViewChangeListener(Consumer<View> listener) {
    viewChangeListeners.remove(listener);
  }

  private void notifyViewChangeListeners(View newView) {
    for (Consumer<View> listener : viewChangeListeners) {
      listener.accept(newView);
    }
  }
}
