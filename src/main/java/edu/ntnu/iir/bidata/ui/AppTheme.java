package edu.ntnu.iir.bidata.ui;

import javafx.scene.paint.Color;

/**
 * Color constants for the application theme.
 * <p>
 * This class defines the core color palette used throughout the Millions trading application.
 * All visual styling is in styles/app.css — only use these constants for programmatic color values
 * (setTextFill, setFill, etc.) that depend on runtime data or need to be set dynamically in code.
 * </p>
 * <p>
 * The theme features:
 * - Dark background gradients (BG0-BG2) for a modern, professional appearance
 * - High-contrast text colors for readability
 * - Semantic colors (GOOD for gains, BAD for losses)
 * - Accent colors for UI elements and visual hierarchy
 * </p>
 */
public final class AppTheme {

    /** Base background color (darkest, typically used in upper regions) - #050810 */
    public static final Color BG0 = Color.web("#050810");
    /** Secondary background color (mid-dark) - #0A0E28 */
    public static final Color BG1 = Color.web("#0A0E28");
    /** Tertiary background color (slightly lighter) - #0F1538, used in lower regions */
    public static final Color BG2 = Color.web("#0F1538");

    /** Primary text color (near-white for high contrast on dark backgrounds) - #F0F4FF */
    public static final Color TEXT  = Color.web("#F0F4FF");
    /** Muted text color for secondary information (78% opacity) - #C8D4F0 */
    public static final Color MUTED = Color.web("#C8D4F0", 0.78);
    /** More muted text color for tertiary information (62% opacity) - #A8B8DC */
    public static final Color MUTED2 = Color.web("#A8B8DC", 0.62);

    /** Semantic color for positive values (gains, success) - bright green #00FFB2 */
    public static final Color GOOD = Color.web("#00FFB2");
    /** Semantic color for negative values (losses, errors) - bright red #FF4D6A */
    public static final Color BAD  = Color.web("#FF4D6A");

    /** Primary accent color (blue-cyan for primary UI elements) - #5E9CFF */
    public static final Color ACCENT  = Color.web("#5E9CFF");
    /** Secondary accent color (purple for secondary UI elements) - #C77DFF */
    public static final Color ACCENT2 = Color.web("#C77DFF");
    /** Gold/yellow accent (for highlights and special emphasis) - #FFD700 */
    public static final Color GOLD    = Color.web("#FFD700");
    /** Cyan accent (for info, metrics, and data highlights) - #00E5FF */
    public static final Color CYAN    = Color.web("#00E5FF");
    /** Orange accent (for warnings and alternative actions) - #FF9F43 */
    public static final Color ORANGE  = Color.web("#FF9F43");
    /** Pink/magenta accent (for secondary highlights) - #FF6B9D */
    public static final Color PINK    = Color.web("#FF6B9D");
    /** Lime green accent (for data visualization and highlights) - #B8FF57 */
    public static final Color LIME    = Color.web("#B8FF57");

    /** Private constructor to prevent instantiation of utility class. */
    private AppTheme() {}
}
