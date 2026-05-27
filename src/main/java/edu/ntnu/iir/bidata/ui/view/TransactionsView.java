package edu.ntnu.iir.bidata.ui.view;

import edu.ntnu.iir.bidata.model.transaction.Purchase;
import edu.ntnu.iir.bidata.model.transaction.Transaction;
import edu.ntnu.iir.bidata.controller.GameState;
import edu.ntnu.iir.bidata.controller.NavigationController;
import edu.ntnu.iir.bidata.ui.BadgeFactory;
import edu.ntnu.iir.bidata.ui.CardFactory;
import edu.ntnu.iir.bidata.ui.TableFactory;
import edu.ntnu.iir.bidata.util.FormatUtils;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Renders the transactions view.
 *
 * <p>Left panel: searchable transaction archive in reverse-chronological order.
 * Right panel: fees and activity summary (commission, tax, trade counts).
 * </p>
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class TransactionsView {

  private final GameState state;
  private final NavigationController navigationController;
  private final VBox leftCard;
  private final VBox rightCard;

  /**
   * Constructs a TransactionsView that renders the transactions panels.
   *
   * @param state                the current game state
   * @param navigationController source of UI state (search query)
   * @param leftCard             container for left panel content
   * @param rightCard            container for right panel content
   */
  public TransactionsView(GameState state, NavigationController navigationController,
                          VBox leftCard, VBox rightCard) {
    this.state = state;
    this.navigationController = navigationController;
    this.leftCard = leftCard;
    this.rightCard = rightCard;
  }

  /**
   * Renders both panels of the transactions view.
   */
  public void render() {
    renderLeft();
    renderRight();
  }

  /**
   * Populates the left card with the scrollable transaction archive.
   *
   * <p>Filters all transactions via {@link NavigationController#getSearchQuery()} (matches symbol,
   * company name, or type {@code "buy"}/{@code "sell"}). Rows are displayed in reverse-chronological
   * order and show type badge, stock symbol, quantity, calculator total, and the week of the trade.
   * Renders an empty-state label when no transactions exist, and a no-results label when the search
   * query matches nothing.</p>
   */
  private void renderLeft() {
    String searchQuery = navigationController.getSearchQuery().toLowerCase().trim();

    List<Transaction> reversed = new ArrayList<>(state.getTransactions());
    reversed.reversed();

    List<Transaction> filtered = new ArrayList<>();
    for (Transaction transaction : reversed) {
      String txType = transaction instanceof Purchase ? "buy" : "sell";
      String symbol = transaction.getShare().getStock().getStockLabel().toLowerCase();
      String name = transaction.getShare().getStock().getName().toLowerCase();
      if (searchQuery.isEmpty()
          || symbol.contains(searchQuery)
          || name.contains(searchQuery)
          || txType.contains(searchQuery)) {
        filtered.add(transaction);
      }
    }

    VBox header = CardFactory.createCardHeader("Transaction archive",
        "Search by symbol, company name, or type (buy/sell).",
        BadgeFactory.createPill("Matches " + filtered.size(), false, false));

    if (state.getTransactions().isEmpty()) {
      Label emptyLabel = new Label("No transactions yet. Buy or sell from the Market tab.");
      emptyLabel.getStyleClass().add("label-muted");
      leftCard.getChildren().addAll(header, emptyLabel);
      return;
    }

    if (filtered.isEmpty()) {
      Label noResultsLabel = new Label("No transactions match \"" + navigationController.getSearchQuery() + "\"");
      noResultsLabel.getStyleClass().add("label-muted");
      leftCard.getChildren().addAll(header, noResultsLabel);
      return;
    }

    VBox tableBox = new VBox(8);

    HBox headerRow = new HBox();
    headerRow.getStyleClass().add("table-header-row");
    Label txStockHeader = TableFactory.createTableHeader("Stock", 100);
    HBox.setHgrow(txStockHeader, Priority.ALWAYS);
    txStockHeader.setMaxWidth(Double.MAX_VALUE);
    headerRow.getChildren().addAll(
        TableFactory.createTableHeader("Type", 80),
        txStockHeader,
        TableFactory.createTableHeader("Qty", 80, true),
        TableFactory.createTableHeader("Total", 120, true),
        TableFactory.createTableHeader("Week", 60, true)
    );
    tableBox.getChildren().add(headerRow);

    for (Transaction transaction : filtered) {
      String txType = transaction instanceof Purchase ? "BUY" : "SELL";
      HBox row = TableFactory.createTableRow();

      Label typeLabel = BadgeFactory.createPill(txType, txType.equals("BUY"), txType.equals("SELL"));
      HBox typeBox = new HBox(typeLabel);
      typeBox.setPrefWidth(80);

      Label symbolLabel = new Label(transaction.getShare().getStock().getStockLabel());
      symbolLabel.getStyleClass().add("label-mono");
      symbolLabel.setPrefWidth(100);
      symbolLabel.setMaxWidth(Double.MAX_VALUE);
      HBox.setHgrow(symbolLabel, Priority.ALWAYS);

      Label qtyLabel = new Label(String.valueOf(transaction.getShare().getQuantity().intValue()));
      qtyLabel.getStyleClass().addAll("label-mono", "label-right");
      qtyLabel.setPrefWidth(80);

      Label totalLabel = new Label(
          FormatUtils.formatCurrency(transaction.getCalculator().calculateTotal().doubleValue()));
      totalLabel.getStyleClass().addAll("label-mono", "label-right");
      totalLabel.setPrefWidth(120);

      Label weekLabel = new Label(String.valueOf(transaction.getWeek()));
      weekLabel.getStyleClass().addAll("label-mono", "label-right");
      weekLabel.setPrefWidth(60);

      row.getChildren().addAll(typeBox, symbolLabel, qtyLabel, totalLabel, weekLabel);
      tableBox.getChildren().add(row);
    }

    ScrollPane scrollPane = new ScrollPane(tableBox);
    scrollPane.setFitToWidth(true);
    scrollPane.getStyleClass().add("modern-scroll");
    VBox.setVgrow(scrollPane, Priority.ALWAYS);

    leftCard.getChildren().addAll(header, scrollPane);
  }

  /**
   * Populates the right card with the fees and activity summary panel.
   *
   * <p>Iterates over all transactions (unfiltered) to aggregate purchase count, sale count,
   * total commission, total tax, and the set of distinct weeks with trades. Displays these
   * as two metric rows plus a hint label sourcing the data from {@code TransactionArchive}.</p>
   */
  private void renderRight() {
    long buys = 0;
    long sells = 0;
    double totalCommission = 0;
    double totalTax = 0;
    Set<Integer> weeks = new HashSet<>();

    for (Transaction transaction : state.getTransactions()) {
      if (transaction instanceof Purchase) {
        buys++;
      } else {
        sells++;
      }
      totalCommission += transaction.getCalculator().calculateCommission().doubleValue();
      totalTax += transaction.getCalculator().calculateTax().doubleValue();
      weeks.add(transaction.getWeek());
    }

    VBox header = CardFactory.createCardHeader("Fees & activity",
        "Commission and tax totals from TransactionCalculator.",
        BadgeFactory.createPill("Weeks " + weeks.size(), false, false));

    HBox metrics1 = new HBox(10);
    metrics1.getChildren().addAll(
        CardFactory.createMetricBox("Purchases", String.valueOf(buys)),
        CardFactory.createMetricBox("Sales", String.valueOf(sells)),
        CardFactory.createMetricBox("Total records", String.valueOf(state.getTransactions().size()))
    );

    HBox metrics2 = new HBox(10);
    VBox.setMargin(metrics2, new Insets(10, 0, 0, 0));
    metrics2.getChildren().addAll(
        CardFactory.createMetricBox("Commission paid", FormatUtils.formatCurrency(totalCommission)),
        CardFactory.createMetricBox("Tax paid", FormatUtils.formatCurrency(totalTax)),
        CardFactory.createMetricBox("Net worth", FormatUtils.formatCurrency(state.calculateNetWorth()))
    );

    Label hint = new Label(
        "Distinct weeks with trades: " + weeks.size() + ". Data sourced from TransactionArchive.");
    hint.setWrapText(true);
    hint.getStyleClass().add("label-muted");
    VBox.setMargin(hint, new Insets(10, 0, 0, 0));

    rightCard.getChildren().addAll(header, metrics1, metrics2, hint);
  }
}
