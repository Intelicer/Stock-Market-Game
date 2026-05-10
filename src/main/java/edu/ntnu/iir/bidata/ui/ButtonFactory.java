package edu.ntnu.iir.bidata.ui;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.text.Font;
import javafx.util.Duration;

/**
 * Factory for creating styled Button components.
 */
public class ButtonFactory {

  private ButtonFactory() {}

  /**
   * Creates a standard button with primary/danger/default styling.
   * <p>
   * Primary buttons are emphasized (typically blue), danger buttons are red.
   * </p>
   * @param text the button label text
   * @param primary true to apply primary (emphasized) styling
   * @param danger true to apply danger (red) styling; ignored if primary is true
   * @return a styled Button
   */
  public static Button createButton(String text, boolean primary, boolean danger) {
    Button btn = new Button(text);
    btn.setPadding(new Insets(10, 12, 10, 12));
    btn.setFont(Font.font("System", 13));
    btn.getStyleClass().add("app-btn");
    if (primary) {
      btn.getStyleClass().add("primary");
    } else if (danger) {
      btn.getStyleClass().add("danger");
    }
    return btn;
  }

  /**
   * Creates a button with an icon and text, with primary/danger/default styling.
   * <p>
   * Displays an icon image (18x18) and text in a horizontal layout.
   * </p>
   * @param imagePath resource path to the icon image (e.g., "/images/icon.png")
   * @param text the button label text
   * @param primary true to apply primary (emphasized) styling
   * @param danger true to apply danger (red) styling; ignored if primary is true
   * @return a styled Button with icon and text
   */
  public static Button createButtonWithIcon(String imagePath, String text, boolean primary, boolean danger) {
    Button btn = new Button();
    btn.setPadding(new Insets(10, 12, 10, 12));
    btn.getStyleClass().add("app-btn");
    if (primary) {
      btn.getStyleClass().add("primary");
    } else if (danger) {
      btn.getStyleClass().add("danger");
    }

    HBox content = new HBox(8);
    content.setAlignment(Pos.CENTER);

    ImageView iconView = new ImageView(
        new Image(ButtonFactory.class.getResourceAsStream(imagePath)));
    iconView.setFitWidth(18);
    iconView.setFitHeight(18);
    iconView.setPreserveRatio(true);

    Label textLabel = new Label(text);
    textLabel.setFont(Font.font("System", 13));
    textLabel.setTextFill(AppTheme.TEXT);

    content.getChildren().addAll(iconView, textLabel);
    btn.setGraphic(content);

    return btn;
  }

  /**
   * Creates a small button with primary/secondary styling.
   * <p>
   * A compact button typically used in tables or inline with other elements.
   * </p>
   * @param text the button label text
   * @param primary true to apply primary (emphasized) styling
   * @return a compact styled Button
   */
  public static Button createTinyButton(String text, boolean primary) {
    Button btn = new Button(text);
    btn.setPadding(new Insets(8, 12, 8, 12));
    btn.setFont(Font.font("System", 12));
    btn.getStyleClass().add("app-btn-tiny");
    if (primary) {
      btn.getStyleClass().add("primary");
    }
    return btn;
  }

  /**
   * Creates a tab button with selected/unselected styling.
   * <p>
   * A button used in tab bars to switch between views or sections.
   * </p>
   * @param text the tab label text
   * @param selected true if this tab is currently active/selected
   * @return a styled tab Button
   */
  public static Button createTabButton(String text, boolean selected) {
    Button btn = new Button(text);
    btn.setPadding(new Insets(8, 14, 8, 14));
    btn.setFont(Font.font("System", 12));
    btn.getStyleClass().add("tab-btn");
    if (selected) {
      btn.getStyleClass().add("selected");
    }
    return btn;
  }

  /**
   * Creates a navigation button with chip. CSS handles hover and active states.
   * <p>
   * A full-width navigation button for sidebar menus with icon, text, and a chip badge.
   * Layout: [icon] [text] [spacer] [chip]
   * </p>
   * @param imagePath resource path to the icon image (e.g., "/images/icon.png")
   * @param text the navigation label text
   * @param chip a Label chip badge (e.g., for notifications or status)
   * @return a styled full-width navigation Button
   */
  public static Button createNavButton(String imagePath, String text, Label chip) {
    Button btn = new Button();
    btn.setMaxWidth(Double.MAX_VALUE);
    btn.setPadding(new Insets(12));
    btn.getStyleClass().add("nav-btn");

    HBox content = new HBox(10);
    content.setAlignment(Pos.CENTER_LEFT);

    ImageView iconView = new ImageView(
        new Image(ButtonFactory.class.getResourceAsStream(imagePath)));
    iconView.setFitWidth(24);
    iconView.setFitHeight(24);
    iconView.setPreserveRatio(true);

    btn.setOnMouseEntered(e -> new Timeline(
        new KeyFrame(Duration.millis(160),
            new KeyValue(iconView.scaleXProperty(), 1.22),
            new KeyValue(iconView.scaleYProperty(), 1.22),
            new KeyValue(iconView.translateYProperty(), -2.5))
    ).play());
    btn.setOnMouseExited(e -> new Timeline(
        new KeyFrame(Duration.millis(160),
            new KeyValue(iconView.scaleXProperty(), 1.0),
            new KeyValue(iconView.scaleYProperty(), 1.0),
            new KeyValue(iconView.translateYProperty(), 0.0))
    ).play());

    Label textLabel = new Label(text);
    textLabel.setFont(Font.font("System", 13));
    textLabel.setTextFill(AppTheme.TEXT);

    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    content.getChildren().addAll(iconView, textLabel, spacer, chip);
    btn.setGraphic(content);

    return btn;
  }
}
