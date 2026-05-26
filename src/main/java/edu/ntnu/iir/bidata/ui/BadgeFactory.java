package edu.ntnu.iir.bidata.ui;

import javafx.scene.control.Label;

/**
 * Factory for creating badge and notification Label components.
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class BadgeFactory {

  private BadgeFactory() {}

  /**
   * Creates a chip label with gold styling.
   *
   * <p>A small, compact label typically used to display badges or tags.
   * Font, padding, and colour are defined by the {@code .chip} CSS rule.
   * </p>
   *
   * @param text the text to display in the chip
   * @return a styled Label representing a chip
   */
  public static Label createChip(String text) {
    Label chip = new Label(text);
    chip.getStyleClass().add("chip");
    return chip;
  }

  /**
   * Creates a pill label with good/bad/neutral styling.
   *
   * <p>A rounded label typically used to display status indicators or badges.
   * Styling varies based on status: green (good), red (bad), or gray (neutral).
   * Font and padding are defined by the shared {@code .pill-*} CSS rules.
   * </p>
   *
   * @param text the text to display in the pill
   * @param isGood true to apply green (success) styling
   * @param isBad true to apply red (danger) styling; ignored if isGood is true
   * @return a styled Label representing a pill with appropriate color
   */
  public static Label createPill(String text, boolean isGood, boolean isBad) {
    Label pill = new Label(text);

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
   *
   * <p>A toast message for temporary notifications.
   * Appearance (background, padding, font, drop shadow) is fully defined by the
   * {@code .toast} CSS rule.
   * </p>
   *
   * @return a styled Label for toast notifications
   */
  public static Label createToastLabel() {
    Label toast = new Label();
    toast.getStyleClass().add("toast");
    return toast;
  }
}
