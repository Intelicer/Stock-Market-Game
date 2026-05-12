package edu.ntnu.iir.bidata.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Factory for creating card-based layout components: metric boxes, card headers,
 * meta rows, and dialog metrics.
 */
public class CardFactory {

  private static final String FONT = "Consolas";

  private CardFactory() {}

  /**
   * Creates a metric box with key-value display.
   * <p>
   * A card-style box displaying a single metric with a label and value.
   * Commonly used to show statistics like "Cash", "Net Worth", etc.
   * Grows horizontally to fill available space.
   * </p>
   * @param key the metric label (e.g., "Cash", "Holdings value")
   * @param value the metric value as a formatted string
   * @return a styled VBox containing the metric display
   */
  public static VBox createMetricBox(String key, String value) {
    VBox box = new VBox(6);
    box.setPadding(new Insets(14));
    box.getStyleClass().add("metric-box");
    HBox.setHgrow(box, Priority.ALWAYS);

    Label keyLabel = new Label(key);
    keyLabel.setFont(Font.font(FONT, 11));
    keyLabel.setTextFill(AppTheme.MUTED2);

    Label valueLabel = new Label(value);
    valueLabel.setFont(Font.font(FONT, 14));
    valueLabel.setTextFill(AppTheme.CYAN);

    box.getChildren().addAll(keyLabel, valueLabel);
    return box;
  }

  /**
   * Creates a card header with title, subtitle, and optional right content.
   * <p>
   * A composite header for card-based UI sections. Typically used at the top of dashboard cards.
   * Left side: Title (bold, large) and subtitle (muted, wrapped)
   * Right side: Optional content (e.g., pills, tabs, buttons)
   * </p>
   * @param title the main header title
   * @param subtitle descriptive subtitle text
   * @param rightContent optional Node to display on the right (e.g., pill badge, tab buttons)
   * @return a styled VBox containing the card header
   */
  public static VBox createCardHeader(String title, String subtitle, Node rightContent) {
    VBox header = new VBox();

    HBox row = new HBox();
    row.setAlignment(Pos.TOP_LEFT);

    VBox left = new VBox(2);
    Label titleLabel = new Label(title);
    titleLabel.setFont(Font.font(FONT, FontWeight.BOLD, 14));
    titleLabel.setTextFill(AppTheme.TEXT);
    Label subLabel = new Label(subtitle);
    subLabel.setFont(Font.font(FONT, 12));
    subLabel.setTextFill(AppTheme.MUTED2);
    subLabel.setWrapText(true);
    left.getChildren().addAll(titleLabel, subLabel);
    HBox.setHgrow(left, Priority.ALWAYS);

    row.getChildren().addAll(left, rightContent);
    header.getChildren().add(row);
    VBox.setMargin(header, new Insets(0, 0, 12, 0));

    return header;
  }

  /**
   * Creates a meta row for sidebar info panel.
   * <p>
   * A row displaying a key-value pair with spacer between them.
   * Commonly used in player info sidebar panels.
   * </p>
   * @param key the label key (e.g., "Cash", "Week")
   * @param value the display value string
   * @return a styled HBox containing the key-value row
   */
  public static HBox createMetaRow(String key, String value) {
    return createMetaRow(key, new Label(value));
  }

  /**
   * Creates a meta row for sidebar info panel with custom value label.
   * <p>
   * A row displaying a key-value pair with spacer between them.
   * Allows passing a pre-configured Label for the value (useful for conditional styling).
   * </p>
   * @param key the label key (e.g., "Cash", "Week")
   * @param valueLabel a Label containing the display value
   * @return a styled HBox containing the key-value row
   */
  public static HBox createMetaRow(String key, Label valueLabel) {
    HBox row = new HBox();
    row.setAlignment(Pos.CENTER_LEFT);

    Label keyLabel = new Label(key);
    keyLabel.setFont(Font.font(FONT, 12));
    keyLabel.setTextFill(AppTheme.MUTED2);

    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    valueLabel.setFont(Font.font(FONT, 12));
    valueLabel.setTextFill(AppTheme.TEXT);

    row.getChildren().addAll(keyLabel, spacer, valueLabel);
    return row;
  }

  /**
   * Creates a dialog metric box.
   * <p>
   * A metric box variant used in trade dialogs and other modal forms.
   * Displays a label and value with dialog-specific styling.
   * Similar to createMetricBox() but with different CSS class.
   * Grows horizontally to fill available space.
   * </p>
   * @param key the metric label (e.g., "Commission", "Tax")
   * @param valueLabel a Label containing the metric value
   * @return a styled VBox for dialog metric display
   */
  public static VBox createDialogMetric(String key, Label valueLabel) {
    VBox box = new VBox(6);
    box.setPadding(new Insets(12));
    box.getStyleClass().add("dialog-metric");
    HBox.setHgrow(box, Priority.ALWAYS);

    Label keyLabel = new Label(key);
    keyLabel.setFont(Font.font(FONT, 11));
    keyLabel.setTextFill(AppTheme.MUTED2);

    valueLabel.setFont(Font.font(FONT, 13));
    valueLabel.setTextFill(AppTheme.TEXT);

    box.getChildren().addAll(keyLabel, valueLabel);
    return box;
  }
}
