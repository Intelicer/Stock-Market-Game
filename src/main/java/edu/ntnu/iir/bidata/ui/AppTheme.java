package edu.ntnu.iir.bidata.ui;

import javafx.scene.paint.Color;

/**
 * Color constants for the application theme.
 *
 * <p>All visual styling is in styles/app.css — only use these constants for
 * programmatic color values (setTextFill, setFill, etc.) that depend on runtime
 * data or need to be set dynamically in code.
 * </p>
 */
public final class AppTheme {

  /** Base background color (darkest) - #0D1117 */
  public static final Color BG0 = Color.web("#0D1117");
  /** Secondary background color - #161B22 */
  public static final Color BG1 = Color.web("#161B22");
  /** Tertiary background color - #1C2128 */
  public static final Color BG2 = Color.web("#1C2128");

  /** Primary text color - #E6EDF3 */
  public static final Color TEXT  = Color.web("#E6EDF3");
  /** Muted text color for secondary information - #8B949E */
  public static final Color MUTED = Color.web("#8B949E", 0.85);
  /** More muted text for tertiary information - #8B949E */
  public static final Color MUTED2 = Color.web("#8B949E");

  /** Semantic color for positive values (gains, success) - #3FB950 */
  public static final Color GOOD = Color.web("#3FB950");
  /** Semantic color for negative values (losses, errors) - #F85149 */
  public static final Color BAD  = Color.web("#F85149");

  /** Primary accent color (muted blue) - #58A6FF */
  public static final Color ACCENT  = Color.web("#58A6FF");
  /** Secondary accent color (muted purple) - #BC8CFF */
  public static final Color ACCENT2 = Color.web("#BC8CFF");
  /** Gold/yellow accent (muted amber) - #D29922 */
  public static final Color GOLD    = Color.web("#D29922");
  /** Teal accent (muted cyan) - #39C5CF */
  public static final Color CYAN    = Color.web("#39C5CF");
  /** Orange accent (muted orange) - #F0883E */
  public static final Color ORANGE  = Color.web("#F0883E");
  /** Pink accent (muted rose) - #E07AB5 */
  public static final Color PINK    = Color.web("#E07AB5");
  /** Muted green accent - #7CB865 */
  public static final Color LIME    = Color.web("#7CB865");

  /** Private constructor to prevent instantiation of utility class. */
  private AppTheme() {}
}