package edu.ntnu.iir.bidata.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Factory for creating table header and row components.
 */
public class TableFactory {

  private TableFactory() {}

  /**
   * Creates a table header label (left-aligned).
   * <p>
   * A table column header with muted styling. Bold font at 13pt.
   * </p>
   * @param text the header text
   * @param width the column width
   * @return a styled table header Label
   */
  public static Label createTableHeader(String text, double width) {
    return createTableHeader(text, width, false);
  }

  /**
   * Creates a table header label with optional right alignment.
   * <p>
   * A table column header with muted styling and optional right alignment.
   * Bold font at 13pt.
   * </p>
   * @param text the header text
   * @param width the column width
   * @param alignRight true to right-align the text (useful for numeric columns)
   * @return a styled table header Label
   */
  public static Label createTableHeader(String text, double width, boolean alignRight) {
    Label header = new Label(text);
    header.setFont(Font.font("Consolas", FontWeight.BOLD, 13));
    header.setTextFill(AppTheme.TEXT);
    header.setPrefWidth(width);
    if (alignRight) {
      header.setAlignment(Pos.CENTER_RIGHT);
    }
    return header;
  }

  /**
   * Creates a styled table row container.
   * <p>
   * A horizontally-aligned HBox for displaying a single row of table data.
   * Applies standard table-row styling and padding.
   * </p>
   * @return a styled HBox for table row content
   */
  public static HBox createTableRow() {
    HBox row = new HBox();
    row.setAlignment(Pos.CENTER_LEFT);
    row.setPadding(new Insets(12, 10, 12, 10));
    row.getStyleClass().add("table-row");
    return row;
  }
}
