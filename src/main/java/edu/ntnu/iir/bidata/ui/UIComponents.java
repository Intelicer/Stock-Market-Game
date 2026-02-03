package edu.ntnu.iir.bidata.ui;

import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.*;
import javafx.util.Duration;

/**
 * Factory class for creating reusable UI components.
 */
public class UIComponents {
    
    private UIComponents() {
        // Prevent instantiation
    }
    
    /**
     * Creates the animated background with gradient orbs.
     */
    public static StackPane createBackground() {
        StackPane bg = new StackPane();
        
        // Base gradient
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
        
        // Blue orb
        RadialGradient blueOrb = new RadialGradient(0, 0, 0.12, 0.08, 0.45, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#5E9CFF", 0.32)),
            new Stop(0.5, Color.web("#00E5FF", 0.12)),
            new Stop(1, Color.TRANSPARENT));
        Rectangle blueRect = new Rectangle();
        blueRect.widthProperty().bind(bg.widthProperty());
        blueRect.heightProperty().bind(bg.heightProperty());
        blueRect.setFill(blueOrb);
        
        // Purple orb
        RadialGradient purpleOrb = new RadialGradient(0, 0, 0.92, 0.15, 0.40, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#C77DFF", 0.28)),
            new Stop(0.4, Color.web("#FF6B9D", 0.14)),
            new Stop(1, Color.TRANSPARENT));
        Rectangle purpleRect = new Rectangle();
        purpleRect.widthProperty().bind(bg.widthProperty());
        purpleRect.heightProperty().bind(bg.heightProperty());
        purpleRect.setFill(purpleOrb);
        
        // Green orb
        RadialGradient greenOrb = new RadialGradient(0, 0, 0.65, 0.95, 0.38, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#00FFB2", 0.22)),
            new Stop(0.5, Color.web("#B8FF57", 0.08)),
            new Stop(1, Color.TRANSPARENT));
        Rectangle greenRect = new Rectangle();
        greenRect.widthProperty().bind(bg.widthProperty());
        greenRect.heightProperty().bind(bg.heightProperty());
        greenRect.setFill(greenOrb);
        
        // Gold orb
        RadialGradient goldOrb = new RadialGradient(0, 0, 0.35, 0.55, 0.32, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#FFD700", 0.15)),
            new Stop(0.5, Color.web("#FF9F43", 0.08)),
            new Stop(1, Color.TRANSPARENT));
        Rectangle goldRect = new Rectangle();
        goldRect.widthProperty().bind(bg.widthProperty());
        goldRect.heightProperty().bind(bg.heightProperty());
        goldRect.setFill(goldOrb);
        
        bg.getChildren().addAll(baseRect, blueRect, purpleRect, greenRect, goldRect);
        
        // Animate orbs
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
     * Creates the logo with sheen animation.
     */
    public static StackPane createLogo() {
        StackPane logo = new StackPane();
        logo.setPrefSize(42, 42);
        logo.setMinSize(42, 42);
        logo.setMaxSize(42, 42);
        
        Rectangle bg = new Rectangle(42, 42);
        bg.setArcWidth(14);
        bg.setArcHeight(14);
        
        LinearGradient gradient = new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#00E5FF", 0.95)),
            new Stop(0.5, Color.web("#5E9CFF", 0.90)),
            new Stop(1, Color.web("#C77DFF", 0.85)));
        bg.setFill(gradient);
        
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.web("#00E5FF", 0.35));
        shadow.setRadius(24);
        shadow.setOffsetY(10);
        bg.setEffect(shadow);
        
        logo.getChildren().add(bg);
        
        // Sheen animation
        Rectangle sheen = new Rectangle(50, 50);
        sheen.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.TRANSPARENT),
            new Stop(0.5, Color.web("#FFFFFF", 0.24)),
            new Stop(1, Color.TRANSPARENT)));
        sheen.setRotate(25);
        sheen.setTranslateX(-30);
        
        logo.setClip(new Rectangle(42, 42) {{ setArcWidth(14); setArcHeight(14); }});
        logo.getChildren().add(sheen);
        
        TranslateTransition tt = new TranslateTransition(Duration.seconds(3.8), sheen);
        tt.setFromX(-50);
        tt.setToX(50);
        tt.setCycleCount(Animation.INDEFINITE);
        tt.play();
        
        return logo;
    }
    
    /**
     * Creates a chip label with gold styling.
     */
    public static Label createChip(String text) {
        Label chip = new Label(text);
        chip.setFont(Font.font("Monospace", 11));
        chip.setTextFill(AppTheme.GOLD);
        chip.setPadding(new Insets(3, 10, 3, 10));
        chip.setStyle(AppTheme.getChipStyle());
        return chip;
    }
    
    /**
     * Creates a pill label with good/bad/neutral styling.
     */
    public static Label createPill(String text, boolean isGood, boolean isBad) {
        Label pill = new Label(text);
        pill.setFont(Font.font("Monospace", 11));
        pill.setPadding(new Insets(4, 10, 4, 10));
        
        if (isGood) {
            pill.setTextFill(AppTheme.GOOD);
            pill.setStyle(AppTheme.getGoodPillStyle());
        } else if (isBad) {
            pill.setTextFill(AppTheme.BAD);
            pill.setStyle(AppTheme.getBadPillStyle());
        } else {
            pill.setTextFill(AppTheme.CYAN);
            pill.setStyle(AppTheme.getNeutralPillStyle());
        }
        
        return pill;
    }
    
    /**
     * Creates a standard button with primary/danger styling.
     */
    public static Button createButton(String text, boolean primary, boolean danger) {
        Button btn = new Button(text);
        btn.setPadding(new Insets(10, 12, 10, 12));
        btn.setFont(Font.font("System", 13));
        btn.setTextFill(AppTheme.TEXT);
        
        String style;
        String hoverStyle;
        if (primary) {
            btn.setTextFill(AppTheme.CYAN);
            style = "-fx-background-color: transparent; -fx-background-radius: 14; " +
                   "-fx-border-color: rgba(0,229,255,0.60); -fx-border-radius: 14; -fx-border-width: 1.5; -fx-cursor: hand;";
            hoverStyle = "-fx-background-color: transparent; -fx-background-radius: 14; " +
                   "-fx-border-color: #00E5FF; -fx-border-radius: 14; -fx-border-width: 1.5; -fx-cursor: hand;";
        } else if (danger) {
            btn.setTextFill(AppTheme.BAD);
            style = "-fx-background-color: transparent; -fx-background-radius: 14; " +
                   "-fx-border-color: rgba(255,77,106,0.60); -fx-border-radius: 14; -fx-border-width: 1.5; -fx-cursor: hand;";
            hoverStyle = "-fx-background-color: transparent; -fx-background-radius: 14; " +
                   "-fx-border-color: #FF4D6A; -fx-border-radius: 14; -fx-border-width: 1.5; -fx-cursor: hand;";
        } else {
            style = "-fx-background-color: transparent; -fx-background-radius: 14; " +
                   "-fx-border-color: rgba(255,255,255,0.35); -fx-border-radius: 14; -fx-border-width: 1.5; -fx-cursor: hand;";
            hoverStyle = "-fx-background-color: transparent; -fx-background-radius: 14; " +
                   "-fx-border-color: rgba(255,255,255,0.60); -fx-border-radius: 14; -fx-border-width: 1.5; -fx-cursor: hand;";
        }
        btn.setStyle(style);
        final String finalStyle = style;
        final String finalHoverStyle = hoverStyle;
        btn.setOnMouseEntered(e -> btn.setStyle(finalHoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(finalStyle));
        
        return btn;
    }
    
    /**
     * Creates a small button with primary/secondary styling.
     */
    public static Button createTinyButton(String text, boolean primary) {
        Button btn = new Button(text);
        btn.setPadding(new Insets(8, 12, 8, 12));
        btn.setFont(Font.font("System", 12));
        btn.setTextFill(primary ? AppTheme.CYAN : AppTheme.ORANGE);
        
        String style;
        String hoverStyle;
        if (primary) {
            style = "-fx-background-color: transparent; -fx-background-radius: 12; " +
                   "-fx-border-color: rgba(0,229,255,0.55); -fx-border-radius: 12; -fx-border-width: 1.5; -fx-cursor: hand;";
            hoverStyle = "-fx-background-color: transparent; -fx-background-radius: 12; " +
                   "-fx-border-color: #00E5FF; -fx-border-radius: 12; -fx-border-width: 1.5; -fx-cursor: hand;";
        } else {
            style = "-fx-background-color: transparent; -fx-background-radius: 12; " +
                   "-fx-border-color: rgba(255,159,67,0.55); -fx-border-radius: 12; -fx-border-width: 1.5; -fx-cursor: hand;";
            hoverStyle = "-fx-background-color: transparent; -fx-background-radius: 12; " +
                   "-fx-border-color: #FF9F43; -fx-border-radius: 12; -fx-border-width: 1.5; -fx-cursor: hand;";
        }
        btn.setStyle(style);
        final String finalStyle = style;
        final String finalHoverStyle = hoverStyle;
        btn.setOnMouseEntered(e -> btn.setStyle(finalHoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(finalStyle));
        
        return btn;
    }
    
    /**
     * Creates a tab button with selected/unselected styling.
     */
    public static Button createTabButton(String text, boolean selected) {
        Button btn = new Button(text);
        btn.setPadding(new Insets(8, 14, 8, 14));
        btn.setFont(Font.font("System", 12));
        btn.setTextFill(selected ? AppTheme.CYAN : AppTheme.MUTED);
        
        if (selected) {
            btn.setStyle("-fx-background-color: transparent; -fx-background-radius: 12; " +
                        "-fx-border-color: #00E5FF; -fx-border-radius: 12; -fx-border-width: 1.5;");
        } else {
            btn.setStyle("-fx-background-color: transparent; -fx-background-radius: 12; " +
                        "-fx-border-color: rgba(255,255,255,0.20); -fx-border-radius: 12; -fx-border-width: 1; -fx-cursor: hand;");
        }
        
        return btn;
    }
    
    /**
     * Creates a navigation button with chip.
     */
    public static Button createNavButton(String icon, String text, Label chip) {
        Button btn = new Button();
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPadding(new Insets(12));
        
        HBox content = new HBox(10);
        content.setAlignment(Pos.CENTER_LEFT);
        
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(14));
        
        Label textLabel = new Label(text);
        textLabel.setFont(Font.font("System", 13));
        textLabel.setTextFill(AppTheme.TEXT);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        content.getChildren().addAll(iconLabel, textLabel, spacer, chip);
        btn.setGraphic(content);
        
        btn.setStyle(AppTheme.getNavButtonStyle());
        btn.setOnMouseEntered(e -> {
            if (!btn.getStyleClass().contains("active")) {
                btn.setStyle(AppTheme.getNavButtonHoverStyle());
            }
        });
        btn.setOnMouseExited(e -> {
            if (!btn.getStyleClass().contains("active")) {
                btn.setStyle(AppTheme.getNavButtonStyle());
            }
        });
        
        return btn;
    }
    
    /**
     * Creates a table header label.
     */
    public static Label createTableHeader(String text, double width) {
        return createTableHeader(text, width, false);
    }
    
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
     */
    public static HBox createTableRow() {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(12, 10, 12, 10));
        row.setStyle(AppTheme.getTableRowStyle());
        return row;
    }
    
    /**
     * Creates a metric box with key-value display.
     */
    public static VBox createMetricBox(String key, String value) {
        VBox box = new VBox(6);
        box.setPadding(new Insets(14));
        box.setStyle(AppTheme.getMetricBoxStyle());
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
     */
    public static Label createToastLabel() {
        Label toast = new Label();
        toast.setPadding(new Insets(12, 18, 12, 18));
        toast.setFont(Font.font("System", 13));
        toast.setTextFill(AppTheme.CYAN);
        toast.setStyle(AppTheme.getToastStyle());
        
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.web("#00E5FF", 0.25));
        shadow.setRadius(35);
        shadow.setOffsetY(8);
        toast.setEffect(shadow);
        
        return toast;
    }
    
    /**
     * Creates a meta row for sidebar info panel.
     */
    public static HBox createMetaRow(String key, String value) {
        return createMetaRow(key, new Label(value));
    }
    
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
     */
    public static VBox createDialogMetric(String key, Label valueLabel) {
        VBox box = new VBox(6);
        box.setPadding(new Insets(12));
        box.setStyle(AppTheme.getDialogMetricBoxStyle());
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
