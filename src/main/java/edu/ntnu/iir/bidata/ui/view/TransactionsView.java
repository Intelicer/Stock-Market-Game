package edu.ntnu.iir.bidata.ui.view;

import edu.ntnu.iir.bidata.model.transaction.Purchase;
import edu.ntnu.iir.bidata.model.transaction.Transaction;
import edu.ntnu.iir.bidata.controller.GameState;
import edu.ntnu.iir.bidata.controller.NavigationController;
import edu.ntnu.iir.bidata.ui.AppTheme;
import edu.ntnu.iir.bidata.ui.BadgeFactory;
import edu.ntnu.iir.bidata.ui.CardFactory;
import edu.ntnu.iir.bidata.ui.TableFactory;
import edu.ntnu.iir.bidata.util.FormatUtils;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Renders the transactions view.
 * <p>
 * Left panel: searchable transaction archive in reverse-chronological order.
 * Right panel: fees and activity summary (commission, tax, trade counts).
 * </p>
 */
public class TransactionsView {

  private static final String FONT_MONO = "Consolas";
  private static final String FONT_SYS = "Consolas";

  private final GameState state;
  private final NavigationController navigationController;
  private final VBox leftCard;
  private final VBox rightCard;

  /**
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

  /** Renders both panels of the transactions view. */
  public void render() {
    renderLeft();
    renderRight();
  }

  private void renderLeft() {
    String searchQuery = navigationController.getSearchQuery().toLowerCase().trim();

    List<Transaction> reversed = new ArrayList<>(state.getTransactions());
    reversed.reversed();

    List<Transaction> filtered = new ArrayList<>();
    for (Transaction tx : reversed) {
      String txType = tx instanceof Purchase ? "buy" : "sell";
      String symbol = tx.getShare().getStock().getStockLabel().toLowerCase();
      String name = tx.getShare().getStock().getName().toLowerCase();
      if (searchQuery.isEmpty()
          || symbol.contains(searchQuery)
          || name.contains(searchQuery)
          || txType.contains(searchQuery)) {
        filtered.add(tx);
      }
    }

    VBox header = CardFactory.createCardHeader("Transaction archive",
        "Search by symbol, company name, or type (buy/sell).",
        BadgeFactory.createPill("Matches " + filtered.size(), false, false));

    if (state.getTransactions().isEmpty()) {
      Label emptyLabel = new Label("No transactions yet. Buy or sell from the Market tab.");
      emptyLabel.setFont(Font.font(FONT_SYS, 12));
      emptyLabel.setTextFill(AppTheme.MUTED2);
      leftCard.getChildren().addAll(header, emptyLabel);
      return;
    }

    if (filtered.isEmpty()) {
      Label noResultsLabel = new Label("No transactions match \"" + navigationController.getSearchQuery() + "\"");
      noResultsLabel.setFont(Font.font(FONT_SYS, 12));
      noResultsLabel.setTextFill(AppTheme.MUTED2);
      leftCard.getChildren().addAll(header, noResultsLabel);
      return;
    }

    VBox tableBox = new VBox(8);

    HBox headerRow = new HBox();
    headerRow.setPadding(new Insets(0, 10, 6, 10));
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

    for (Transaction tx : filtered) {
      String txType = tx instanceof Purchase ? "BUY" : "SELL";
      HBox row = TableFactory.createTableRow();

      Label typeLabel = BadgeFactory.createPill(txType, txType.equals("BUY"), txType.equals("SELL"));
      HBox typeBox = new HBox(typeLabel);
      typeBox.setPrefWidth(80);

      Label symbolLabel = new Label(tx.getShare().getStock().getStockLabel());
      symbolLabel.setFont(Font.font(FONT_MONO, 13));
      symbolLabel.setTextFill(AppTheme.TEXT);
      symbolLabel.setPrefWidth(100);
      symbolLabel.setMaxWidth(Double.MAX_VALUE);
      HBox.setHgrow(symbolLabel, Priority.ALWAYS);

      Label qtyLabel = new Label(String.valueOf(tx.getShare().getQuantity().intValue()));
      qtyLabel.setFont(Font.font(FONT_MONO, 13));
      qtyLabel.setTextFill(AppTheme.TEXT);
      qtyLabel.setPrefWidth(80);
      qtyLabel.setAlignment(Pos.CENTER_RIGHT);

      Label totalLabel = new Label(
          FormatUtils.formatCurrency(tx.getCalculator().calculateTotal().doubleValue()));
      totalLabel.setFont(Font.font(FONT_MONO, 13));
      totalLabel.setTextFill(AppTheme.TEXT);
      totalLabel.setPrefWidth(120);
      totalLabel.setAlignment(Pos.CENTER_RIGHT);

      Label weekLabel = new Label(String.valueOf(tx.getWeek()));
      weekLabel.setFont(Font.font(FONT_MONO, 13));
      weekLabel.setTextFill(AppTheme.TEXT);
      weekLabel.setPrefWidth(60);
      weekLabel.setAlignment(Pos.CENTER_RIGHT);

      row.getChildren().addAll(typeBox, symbolLabel, qtyLabel, totalLabel, weekLabel);
      tableBox.getChildren().add(row);
    }

    ScrollPane scrollPane = new ScrollPane(tableBox);
    scrollPane.setFitToWidth(true);
    scrollPane.getStyleClass().add("modern-scroll");
    VBox.setVgrow(scrollPane, Priority.ALWAYS);

    leftCard.getChildren().addAll(header, scrollPane);
  }

  private void renderRight() {
    long buys = 0;
    long sells = 0;
    double totalCommission = 0;
    double totalTax = 0;
    Set<Integer> weeks = new HashSet<>();

    for (Transaction t : state.getTransactions()) {
      if (t instanceof Purchase) {
        buys++;
      } else {
        sells++;
      }
      totalCommission += t.getCalculator().calculateCommission().doubleValue();
      totalTax += t.getCalculator().calculateTax().doubleValue();
      weeks.add(t.getWeek());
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
    hint.setFont(Font.font(FONT_SYS, 12));
    hint.setTextFill(AppTheme.MUTED2);
    VBox.setMargin(hint, new Insets(10, 0, 0, 0));

    rightCard.getChildren().addAll(header, metrics1, metrics2, hint);
  }
}
