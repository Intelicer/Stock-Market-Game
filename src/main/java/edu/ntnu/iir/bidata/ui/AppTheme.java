package edu.ntnu.iir.bidata.ui;

import javafx.scene.paint.Color;

/**
 * Utility class providing color constants for the application's theme.
 *
 * <p>These constants are intended for use in code where color values must be set
 * programmatically (setTextFill, setFill, etc.) based on runtime data or dynamic conditions.
 * </p>
 *
 * <p>For general visual styling, refer to the CSS file at styles/app.css.
 * This class cannot be instantiated.
 * </p>
 */
public final class AppTheme {

  /**
   * Base background color (darkest) - #0D1117.
   */
  public static final Color BG0 = Color.web("#0D1117");
  /**
   * Secondary background color - #161B22.
   */
  public static final Color BG1 = Color.web("#161B22");
  /**
   * Tertiary background color - #1C2128.
   */
  public static final Color BG2 = Color.web("#1C2128");

  /**
   * Private constructor to prevent instantiation of utility class.
   */
  private AppTheme() {
  }
}