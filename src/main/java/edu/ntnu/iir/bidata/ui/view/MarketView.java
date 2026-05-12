package edu.ntnu.iir.bidata.ui.view;

import edu.ntnu.iir.bidata.controller.GameState;
import edu.ntnu.iir.bidata.controller.NavigationController;
import edu.ntnu.iir.bidata.model.Stock;
import edu.ntnu.iir.bidata.ui.AppTheme;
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
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Renders the market view.
 * <p>
 * Left panel: scrollable stock table with buy/sell actions.
 * Right panel: market signals showing top winners and losers.
 * </p>
 */
public class MarketView {

  private static final String FONT_MONO = "Consolas";
  private static final String FONT_SYS = "Consolas";
  private static final String KEY_WINNERS = "winners";
  private static final String KEY_LOSERS = "losers";

  private final GameState state;
  private final NavigationController navigationController;
  private final VBox leftCard;
  private final VBox rightCard;
  private final BiConsumer<String, Stock> onOpenTradeDialog;

  /**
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

  private void renderLeft() {
    List<Stock> filtered = state.getFilteredStocks(navigationController.getSearchQuery());

    VBox header = CardFactory.createCardHeader("Listed stocks",
        "Search checks both symbol and company name.",
        BadgeFactory.createPill("Matches " + filtered.size(), false, false));

    VBox tableBox = new VBox(8);

    HBox headerRow = new HBox();
    headerRow.setPadding(new Insets(0, 10, 6, 10));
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
      symbolLabel.setFont(Font.font(FONT_MONO, 13));
      symbolLabel.setTextFill(AppTheme.TEXT);
      symbolLabel.setPrefWidth(80);

      Label companyLabel = new Label(stock.getName());
      companyLabel.setFont(Font.font(FONT_SYS, 13));
      companyLabel.setTextFill(AppTheme.TEXT);
      companyLabel.setPrefWidth(150);
      companyLabel.setMaxWidth(Double.MAX_VALUE);
      HBox.setHgrow(companyLabel, Priority.ALWAYS);

      Label priceLabel = new Label(FormatUtils.formatCurrency(price));
      priceLabel.setFont(Font.font(FONT_MONO, 13));
      priceLabel.setTextFill(AppTheme.TEXT);
      priceLabel.setPrefWidth(100);
      priceLabel.setAlignment(Pos.CENTER_RIGHT);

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
    hint.setFont(Font.font(FONT_SYS, 12));
    hint.setTextFill(AppTheme.MUTED2);
    VBox.setMargin(hint, new Insets(10, 0, 0, 0));

    rightCard.getChildren().addAll(header, winnersSection, losersSection, hint);
  }

  private VBox createMoversSection(String title, String subtitle,
      List<Stock> stocks, boolean isWinner) {
    VBox section = new VBox(10);
    VBox.setMargin(section, new Insets(10, 0, 0, 0));

    VBox headerBox = new VBox(2);
    Label titleLabel = new Label(title);
    titleLabel.setFont(Font.font(FONT_SYS, FontWeight.BOLD, 14));
    titleLabel.setTextFill(AppTheme.TEXT);
    Label subLabel = new Label(subtitle);
    subLabel.setFont(Font.font(FONT_SYS, 12));
    subLabel.setTextFill(AppTheme.MUTED2);
    headerBox.getChildren().addAll(titleLabel, subLabel);
    section.getChildren().add(headerBox);

    if (stocks.isEmpty()) {
      Label emptyLabel = new Label("Advance the week to create movers.");
      emptyLabel.setFont(Font.font(FONT_SYS, 12));
      emptyLabel.setTextFill(AppTheme.MUTED2);
      section.getChildren().add(emptyLabel);
    } else {
      for (Stock stock : stocks) {
        HBox item = new HBox();
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(12));
        item.getStyleClass().add("movers-item");

        VBox info = new VBox(2);
        Label symbolLabel = new Label(stock.getStockLabel() + " - " + stock.getName());
        symbolLabel.setFont(Font.font(FONT_MONO, 13));
        symbolLabel.setTextFill(AppTheme.TEXT);
        Label priceLabel = new Label(FormatUtils.formatCurrency(stock.getSalesPrice().doubleValue()) + " now");
        priceLabel.setFont(Font.font(FONT_SYS, 11));
        priceLabel.setTextFill(AppTheme.MUTED2);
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
