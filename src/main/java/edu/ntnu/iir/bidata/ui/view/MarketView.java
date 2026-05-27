package edu.ntnu.iir.bidata.ui.view;

import edu.ntnu.iir.bidata.controller.GameState;
import edu.ntnu.iir.bidata.controller.NavigationController;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.ui.BadgeFactory;
import edu.ntnu.iir.bidata.ui.ButtonFactory;
import edu.ntnu.iir.bidata.ui.CardFactory;
import edu.ntnu.iir.bidata.ui.TableFactory;
import edu.ntnu.iir.bidata.util.FormatUtils;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Renders the market view.
 *
 * <p>Left panel: scrollable stock table with buy/sell actions.
 * Right panel: market signals showing top winners and losers.
 * </p>
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class MarketView {

  private static final String KEY_WINNERS = "winners";
  private static final String KEY_LOSERS = "losers";

  private final GameState state;
  private final NavigationController navigationController;
  private final VBox leftCard;
  private final VBox rightCard;
  private final BiConsumer<String, Stock> onOpenTradeDialog;

  /**
   * Constructs a MarketView that renders the market panels and handles trade actions.
   *
   * @param state                the current game state
   * @param navigationController source of UI state (search query)
   * @param leftCard             container for left panel content
   * @param rightCard            container for right panel content
   * @param onOpenTradeDialog    callback to open the trade dialog
   */
  public MarketView(GameState state, NavigationController navigationController,
      VBox leftCard, VBox rightCard,
      BiConsumer<String, Stock> onOpenTradeDialog) {
    this.state = state;
    this.navigationController = navigationController;
    this.leftCard = leftCard;
    this.rightCard = rightCard;
    this.onOpenTradeDialog = onOpenTradeDialog;
  }

  /** Renders both panels of the market view. */
  public void render() {
    renderLeft();
    renderRight();
  }

  /**
   * Populates the left card with the full scrollable stock table.
   *
   * <p>Filters stocks via {@link NavigationController#getSearchQuery()} (matches symbol or company
   * name) and renders one row per result with symbol, company name, current price, one-week delta
   * badge, and Buy / Sell action buttons.</p>
   */
  private void renderLeft() {
    List<Stock> filtered = state.getFilteredStocks(navigationController.getSearchQuery());

    VBox header = CardFactory.createCardHeader("Listed stocks",
        "Search checks both symbol and company name.",
        BadgeFactory.createPill("Matches " + filtered.size(), false, false));

    VBox tableBox = new VBox(8);

    HBox headerRow = new HBox();
    headerRow.getStyleClass().add("table-header-row");
    Label companyHeader = TableFactory.createTableHeader("Company", 150);
    HBox.setHgrow(companyHeader, Priority.ALWAYS);
    companyHeader.setMaxWidth(Double.MAX_VALUE);
    headerRow.getChildren().addAll(
        TableFactory.createTableHeader("Symbol", 80),
        companyHeader,
        TableFactory.createTableHeader("Price", 100, true),
        TableFactory.createTableHeader("1W Change", 100, true),
        TableFactory.createTableHeader("Trade", 120, true)
    );
    tableBox.getChildren().add(headerRow);

    for (Stock stock : filtered) {
      double price = stock.getSalesPrice().doubleValue();
      double delta = FormatUtils.getPriceDeltaPercent(stock);

      HBox row = TableFactory.createTableRow();

      Label symbolLabel = new Label(stock.getStockLabel());
      symbolLabel.getStyleClass().add("label-mono");
      symbolLabel.setPrefWidth(80);

      Label companyLabel = new Label(stock.getName());
      companyLabel.getStyleClass().add("label-mono");
      companyLabel.setPrefWidth(150);
      companyLabel.setMaxWidth(Double.MAX_VALUE);
      HBox.setHgrow(companyLabel, Priority.ALWAYS);

      Label priceLabel = new Label(FormatUtils.formatCurrency(price));
      priceLabel.getStyleClass().addAll("label-mono", "label-right");
      priceLabel.setPrefWidth(100);

      Label deltaLabel = BadgeFactory.createPill(
          (delta >= 0 ? "▲ " : "▼ ") + FormatUtils.formatPercent(delta), delta >= 0, delta < 0);
      HBox deltaBox = new HBox(deltaLabel);
      deltaBox.setAlignment(Pos.CENTER_RIGHT);
      deltaBox.setPrefWidth(100);

      HBox actionsBox = new HBox(8);
      actionsBox.setAlignment(Pos.CENTER_RIGHT);
      actionsBox.setPrefWidth(120);
      Button buyBtn = ButtonFactory.createTinyButton("Buy", true);
      Button sellBtn = ButtonFactory.createTinyButton("Sell", false);
      final Stock finalStock = stock;
      buyBtn.setOnAction(e -> onOpenTradeDialog.accept("buy", finalStock));
      sellBtn.setOnAction(e -> onOpenTradeDialog.accept("sell", finalStock));
      actionsBox.getChildren().addAll(buyBtn, sellBtn);

      row.getChildren().addAll(symbolLabel, companyLabel, priceLabel, deltaBox, actionsBox);
      tableBox.getChildren().add(row);
    }

    ScrollPane scrollPane = new ScrollPane(tableBox);
    scrollPane.setFitToWidth(true);
    scrollPane.getStyleClass().add("modern-scroll");
    VBox.setVgrow(scrollPane, Priority.ALWAYS);

    leftCard.getChildren().addAll(header, scrollPane);
  }

  /**
   * Populates the right card with the market signals panel.
   *
   * <p>Renders up to three top winners and three top losers using
   * {@link #createMoversSection(String, String, List, boolean)}, sourced from
   * {@link GameState#getMovers()}.</p>
   */
  private void renderRight() {
    VBox header = CardFactory.createCardHeader("Market signals",
        "A compact view for \"winners and losers\".",
        BadgeFactory.createPill("Live feed", false, false));

    Map<String, List<Stock>> movers = state.getMovers();

    VBox winnersSection = createMoversSection("Top winners", "Weekly percentage change.",
        movers.get(KEY_WINNERS).subList(0, Math.min(3, movers.get(KEY_WINNERS).size())), true);

    VBox losersSection = createMoversSection("Top losers", "Weekly percentage change.",
        movers.get(KEY_LOSERS).subList(0, Math.min(3, movers.get(KEY_LOSERS).size())), false);

    Label hint = new Label("This panel draws gainers and losers.");
    hint.setWrapText(true);
    hint.getStyleClass().add("label-muted");
    VBox.setMargin(hint, new Insets(10, 0, 0, 0));

    rightCard.getChildren().addAll(header, winnersSection, losersSection, hint);
  }

  /**
   * Builds a labelled section listing stocks with their weekly delta badge.
   *
   * <p>If {@code stocks} is empty, a placeholder message is shown instead of rows.
   * The {@code isWinner} flag controls badge colour: green for winners, red for losers.</p>
   *
   * @param title    section heading displayed above the rows
   * @param subtitle muted line shown below the heading
   * @param stocks   stocks to render; typically a subList of up to three entries
   * @param isWinner {@code true} for the winners section, {@code false} for losers
   * @return a {@link VBox} containing the header and one item row per stock
   */
  private VBox createMoversSection(String title, String subtitle,
      List<Stock> stocks, boolean isWinner) {
    VBox section = new VBox(10);
    VBox.setMargin(section, new Insets(10, 0, 0, 0));

    VBox headerBox = new VBox(2);
    Label titleLabel = new Label(title);
    titleLabel.getStyleClass().add("label-card-title");
    Label subLabel = new Label(subtitle);
    subLabel.getStyleClass().add("label-muted");
    headerBox.getChildren().addAll(titleLabel, subLabel);
    section.getChildren().add(headerBox);

    if (stocks.isEmpty()) {
      Label emptyLabel = new Label("Advance the week to create movers.");
      emptyLabel.getStyleClass().add("label-muted");
      section.getChildren().add(emptyLabel);
    } else {
      for (Stock stock : stocks) {
        HBox item = new HBox();
        item.getStyleClass().add("movers-item");

        VBox info = new VBox(2);
        Label symbolLabel = new Label(stock.getStockLabel() + " - " + stock.getName());
        symbolLabel.getStyleClass().add("label-mono");
        Label priceLabel = new Label(FormatUtils.formatCurrency(stock.getSalesPrice().doubleValue()) + " now");
        priceLabel.getStyleClass().add("label-sub");
        info.getChildren().addAll(symbolLabel, priceLabel);
        HBox.setHgrow(info, Priority.ALWAYS);

        double delta = FormatUtils.getPriceDeltaPercent(stock);
        Label pill = BadgeFactory.createPill(
            (delta >= 0 ? "▲ " : "▼ ") + FormatUtils.formatPercent(delta), isWinner, !isWinner);

        item.getChildren().addAll(info, pill);
        section.getChildren().add(item);
      }
    }
    return section;
  }
}
