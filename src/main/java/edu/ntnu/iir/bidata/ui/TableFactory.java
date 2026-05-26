package edu.ntnu.iir.bidata.ui;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

/**
 * Factory for creating table header and row components.
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class TableFactory {

  private TableFactory() {}

  /**
   * Creates a table header label (left-aligned).
   *
   * <p>A table column header with muted styling. Bold font at 13pt.
   * </p>
   *
   * @param text the header text
   * @param width the column width
   * @return a styled table header Label
   */
  public static Label createTableHeader(String text, double width) {
    return createTableHeader(text, width, false);
  }

  /**
   * Creates a table header label with optional right alignment.
   *
   * <p>A table column header with muted styling and optional right alignment.
   * Bold font at 13pt.
   * </p>
   *
   * @param text the header text
   * @param width the column width
   * @param alignRight true to right-align the text (useful for numeric columns)
   * @return a styled table header Label
   */
  public static Label createTableHeader(String text, double width, boolean alignRight) {
    Label header = new Label(text);
    header.getStyleClass().add("label-table-header");
    header.setPrefWidth(width);
    if (alignRight) {
      header.getStyleClass().add("label-right");
    }
    return header;
  }

  /**
   * Creates a styled table row container.
   *
   * <p>A horizontally-aligned HBox for displaying a single row of table data.
   * Applies standard table-row styling; alignment and padding come from CSS.
   * </p>
   *
   * @return a styled HBox for table row content
   */
  public static HBox createTableRow() {
    HBox row = new HBox();
    row.getStyleClass().add("table-row");
    return row;
  }
}
