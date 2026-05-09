package edu.ntnu.iir.bidata.ui;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

/**
 * Factory class for creating reusable UI components.
 * <p>
 * This utility class provides static factory methods for creating commonly used UI elements
 * with consistent styling and configuration. All components are themed according to AppTheme.
 * Components include backgrounds, buttons, labels, tables, navigation elements, and dialogs.
 * </p>
 */
public class UIComponents {

  private UIComponents() {}

  /**
   * Creates the animated background with gradient orbs.
   * <p>
   * Constructs a background composed of:
   * - Linear gradient base (BG0 → BG1 → BG2)
   * - Four animated radial gradient orbs (blue, purple, green, gold) with transparency
   * Each orb continuously animates with smooth transitions for a dynamic visual effect.
   * </p>
   * @return a StackPane containing the animated background
   */
  public static StackPane createBackground() {
    StackPane bg = new StackPane();

    Stop[] stops = new Stop[] {
        new Stop(0, AppTheme.BG0),
        new Stop(0.35, AppTheme.BG1),
        new Stop(1, AppTheme.BG2)
    };
    LinearGradient baseGradient = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE, stops);

    Rectangle baseRect = new Rectangle();
    baseRect.widthProperty().bind(bg.widthProperty());
    baseRect.heightProperty().bind(bg.heightProperty());
    baseRect.setFill(baseGradient);

    RadialGradient blueOrb = new RadialGradient(0, 0, 0.12, 0.08, 0.45, true, CycleMethod.NO_CYCLE,
        new Stop(0, Color.web("#5E9CFF", 0.32)),
        new Stop(0.5, Color.web("#00E5FF", 0.12)),
        new Stop(1, Color.TRANSPARENT));
    Rectangle blueRect = new Rectangle();
    blueRect.widthProperty().bind(bg.widthProperty());
    blueRect.heightProperty().bind(bg.heightProperty());
    blueRect.setFill(blueOrb);

    RadialGradient purpleOrb = new RadialGradient(0, 0, 0.92, 0.15, 0.40, true, CycleMethod.NO_CYCLE,
        new Stop(0, Color.web("#C77DFF", 0.28)),
        new Stop(0.4, Color.web("#FF6B9D", 0.14)),
        new Stop(1, Color.TRANSPARENT));
    Rectangle purpleRect = new Rectangle();
    purpleRect.widthProperty().bind(bg.widthProperty());
    purpleRect.heightProperty().bind(bg.heightProperty());
    purpleRect.setFill(purpleOrb);

    RadialGradient greenOrb = new RadialGradient(0, 0, 0.65, 0.95, 0.38, true, CycleMethod.NO_CYCLE,
        new Stop(0, Color.web("#00FFB2", 0.22)),
        new Stop(0.5, Color.web("#B8FF57", 0.08)),
        new Stop(1, Color.TRANSPARENT));
    Rectangle greenRect = new Rectangle();
    greenRect.widthProperty().bind(bg.widthProperty());
    greenRect.heightProperty().bind(bg.heightProperty());
    greenRect.setFill(greenOrb);

    RadialGradient goldOrb = new RadialGradient(0, 0, 0.35, 0.55, 0.32, true, CycleMethod.NO_CYCLE,
        new Stop(0, Color.web("#FFD700", 0.15)),
        new Stop(0.5, Color.web("#FF9F43", 0.08)),
        new Stop(1, Color.TRANSPARENT));
    Rectangle goldRect = new Rectangle();
    goldRect.widthProperty().bind(bg.widthProperty());
    goldRect.heightProperty().bind(bg.heightProperty());
    goldRect.setFill(goldOrb);

    bg.getChildren().addAll(baseRect, blueRect, purpleRect, greenRect, goldRect);
    animateOrbs(blueRect, purpleRect, greenRect, goldRect);
    return bg;
  }

  private static void animateOrbs(Rectangle... rects) {
    for (Rectangle rect : rects) {
      TranslateTransition tt = new TranslateTransition(Duration.seconds(14), rect);
      tt.setByX(10);
      tt.setByY(-14);
      tt.setAutoReverse(true);
      tt.setCycleCount(Animation.INDEFINITE);
      tt.play();
    }
  }

  /**
   * Creates the logo from the stock-market.png image.
   * <p>
   * Loads the stock-market.png image file and displays it in a fixed-size (42x42) StackPane.
   * Image is preserved to maintain aspect ratio.
   * </p>
   * @return a StackPane containing the logo ImageView
   */
  public static StackPane createLogo() {
    StackPane logo = new StackPane();
    logo.setPrefSize(42, 42);
    logo.setMinSize(42, 42);
    logo.setMaxSize(42, 42);

    ImageView logoImage = new ImageView(
        new Image(UIComponents.class.getResourceAsStream("/images/stock-market.png")));
    logoImage.setFitWidth(40);
    logoImage.setFitHeight(40);
    logoImage.setPreserveRatio(true);

    logo.getChildren().add(logoImage);
    return logo;
  }

  /**
   * Creates a chip label with gold styling.
   * <p>
   * A small, compact label typically used to display badges or tags.
   * Uses Monospace font at 11pt with padding.
   * </p>
   * @param text the text to display in the chip
   * @return a styled Label representing a chip
   */
  public static Label createChip(String text) {
    Label chip = new Label(text);
    chip.setFont(Font.font("Monospace", 11));
    chip.setPadding(new Insets(3, 10, 3, 10));
    chip.getStyleClass().add("chip");
    return chip;
  }

  /**
   * Creates a pill label with good/bad/neutral styling.
   * <p>
   * A rounded label typically used to display status indicators or badges.
   * Styling varies based on status: green (good), red (bad), or gray (neutral).
   * </p>
   * @param text the text to display in the pill
   * @param isGood true to apply green (success) styling
   * @param isBad true to apply red (danger) styling; ignored if isGood is true
   * @return a styled Label representing a pill with appropriate color
   */
  public static Label createPill(String text, boolean isGood, boolean isBad) {
    Label pill = new Label(text);
    pill.setFont(Font.font("Monospace", 11));
    pill.setPadding(new Insets(4, 10, 4, 10));

    if (isGood) {
      pill.getStyleClass().add("pill-good");
    } else if (isBad) {
      pill.getStyleClass().add("pill-bad");
    } else {
      pill.getStyleClass().add("pill-neutral");
    }

    return pill;
  }

  /**
   * Creates a standard button with primary/danger/default styling.
   * <p>
   * A full-sized button with configurable appearance based on semantic role.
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
   * A full-sized button displaying both an icon image (18x18) and text in a horizontal layout.
   * Styling varies by role: primary (emphasized), danger (red), or default.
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

    ImageView iconView = new ImageView(new Image(UIComponents.class.getResourceAsStream(imagePath)));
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
   * Smaller font and padding than standard buttons.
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
   * Selected tabs are visually emphasized (typically underlined or filled).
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
   * CSS class 'nav-btn' handles hover and active states.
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

    // Create icon from image
    ImageView iconView = new ImageView(new Image(UIComponents.class.getResourceAsStream(imagePath)));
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

  /**
   * Creates a table header label.
   * <p>
   * A table column header with muted styling.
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
   * Bold font at 11pt.
   * </p>
   * @param text the header text
   * @param width the column width
   * @param alignRight true to right-align the text (useful for numeric columns)
   * @return a styled table header Label
   */
  public static Label createTableHeader(String text, double width, boolean alignRight) {
    Label header = new Label(text);
    header.setFont(Font.font("System", FontWeight.BOLD, 11));
    header.setTextFill(AppTheme.MUTED2);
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
    keyLabel.setFont(Font.font("System", 11));
    keyLabel.setTextFill(AppTheme.MUTED2);

    Label valueLabel = new Label(value);
    valueLabel.setFont(Font.font("Monospace", 14));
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
  public static VBox createCardHeader(String title, String subtitle, javafx.scene.Node rightContent) {
    VBox header = new VBox();

    HBox row = new HBox();
    row.setAlignment(Pos.TOP_LEFT);

    VBox left = new VBox(2);
    Label titleLabel = new Label(title);
    titleLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
    titleLabel.setTextFill(AppTheme.TEXT);
    Label subLabel = new Label(subtitle);
    subLabel.setFont(Font.font("System", 12));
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
   * Creates a toast notification label.
   * <p>
   * A toast message for temporary notifications. Features:
   * - Rounded background with padding
   * - Cyan drop shadow effect
   * - Typically positioned at bottom or top of screen
   * </p>
   * @return a styled Label for toast notifications
   */
  public static Label createToastLabel() {
    Label toast = new Label();
    toast.setPadding(new Insets(12, 18, 12, 18));
    toast.setFont(Font.font("System", 13));
    toast.getStyleClass().add("toast");

    DropShadow shadow = new DropShadow();
    shadow.setColor(Color.web("#00E5FF", 0.25));
    shadow.setRadius(35);
    shadow.setOffsetY(8);
    toast.setEffect(shadow);

    return toast;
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
    keyLabel.setFont(Font.font("System", 12));
    keyLabel.setTextFill(AppTheme.MUTED2);

    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    valueLabel.setFont(Font.font("Monospace", 12));
    valueLabel.setTextFill(AppTheme.TEXT);

    row.getChildren().addAll(keyLabel, spacer, valueLabel);
    return row;
  }

  /**
   * Creates a dialog metric box.
   * <p>
   * A metric box variant used in trade dialogs and other modal forms.
   * Displays a label and value with dialog-specific styling.
   * Similar to createMetricBox() but with different CSS class and layout.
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
    keyLabel.setFont(Font.font("System", 11));
    keyLabel.setTextFill(AppTheme.MUTED2);

    valueLabel.setFont(Font.font("Monospace", 13));
    valueLabel.setTextFill(AppTheme.TEXT);

    box.getChildren().addAll(keyLabel, valueLabel);
    return box;
  }
}
