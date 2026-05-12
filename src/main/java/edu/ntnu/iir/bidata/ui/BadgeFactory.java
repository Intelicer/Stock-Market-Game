package edu.ntnu.iir.bidata.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

/**
 * Factory for creating badge and notification Label components.
 */
public class BadgeFactory {

  private static final String FONT = "Consolas";

  private BadgeFactory() {}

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
    chip.setFont(Font.font(FONT, 11));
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
    pill.setFont(Font.font(FONT, 11));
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
   * Creates a toast notification label.
   * <p>
   * A toast message for temporary notifications. Features:
   * - Rounded background with padding
   * - Cyan drop shadow effect
   * </p>
   * @return a styled Label for toast notifications
   */
  public static Label createToastLabel() {
    Label toast = new Label();
    toast.setPadding(new Insets(12, 18, 12, 18));
    toast.setFont(Font.font(FONT, 13));
    toast.getStyleClass().add("toast");

    DropShadow shadow = new DropShadow();
    shadow.setColor(Color.web("#58A6FF", 0.18));
    shadow.setRadius(35);
    shadow.setOffsetY(8);
    toast.setEffect(shadow);

    return toast;
  }
}
