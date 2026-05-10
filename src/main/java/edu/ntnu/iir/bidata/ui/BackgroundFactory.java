package edu.ntnu.iir.bidata.ui;

import javafx.animation.Animation;
import javafx.animation.TranslateTransition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Factory for the animated background and application logo.
 */
public class BackgroundFactory {

  private BackgroundFactory() {}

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
        new Image(BackgroundFactory.class.getResourceAsStream("/images/stock-market.png")));
    logoImage.setFitWidth(40);
    logoImage.setFitHeight(40);
    logoImage.setPreserveRatio(true);

    logo.getChildren().add(logoImage);
    return logo;
  }
}
