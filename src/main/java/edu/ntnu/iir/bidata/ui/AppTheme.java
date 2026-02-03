package edu.ntnu.iir.bidata.ui;

import javafx.scene.paint.Color;

/**
 * Contains the color scheme and style constants for the application.
 */
public final class AppTheme {
    
    // Background colors
    public static final Color BG0 = Color.web("#050810");
    public static final Color BG1 = Color.web("#0A0E28");
    public static final Color BG2 = Color.web("#0F1538");
    
    // Text colors
    public static final Color TEXT = Color.web("#F0F4FF");
    public static final Color MUTED = Color.web("#C8D4F0", 0.78);
    public static final Color MUTED2 = Color.web("#A8B8DC", 0.62);
    
    // Semantic colors
    public static final Color GOOD = Color.web("#00FFB2");
    public static final Color BAD = Color.web("#FF4D6A");
    
    // Accent colors
    public static final Color ACCENT = Color.web("#5E9CFF");
    public static final Color ACCENT2 = Color.web("#C77DFF");
    public static final Color GOLD = Color.web("#FFD700");
    public static final Color CYAN = Color.web("#00E5FF");
    public static final Color ORANGE = Color.web("#FF9F43");
    public static final Color PINK = Color.web("#FF6B9D");
    public static final Color LIME = Color.web("#B8FF57");
    
    private AppTheme() {
        // Prevent instantiation
    }
    
    // Panel styles
    public static String getPanelStyle() {
        return "-fx-background-color: linear-gradient(145deg, rgba(94,156,255,0.08), rgba(199,125,255,0.04), rgba(255,255,255,0.06)); " +
               "-fx-background-radius: 22; -fx-border-color: linear-gradient(135deg, rgba(94,156,255,0.18), rgba(199,125,255,0.12)); -fx-border-radius: 22; -fx-border-width: 1;";
    }
    
    // Navigation button styles
    public static String getNavButtonStyle() {
        return "-fx-background-color: transparent; -fx-background-radius: 14; " +
               "-fx-border-color: rgba(255,255,255,0.20); -fx-border-radius: 14; -fx-border-width: 1; -fx-cursor: hand;";
    }
    
    public static String getNavButtonHoverStyle() {
        return "-fx-background-color: transparent; -fx-background-radius: 14; " +
               "-fx-border-color: rgba(94,156,255,0.50); -fx-border-radius: 14; -fx-border-width: 1; -fx-cursor: hand;";
    }
    
    public static String getNavButtonActiveStyle() {
        return "-fx-background-color: transparent; -fx-background-radius: 14; " +
               "-fx-border-color: #00E5FF; -fx-border-radius: 14; -fx-border-width: 1.5; -fx-cursor: hand;";
    }
    
    // Table row style
    public static String getTableRowStyle() {
        return "-fx-background-color: linear-gradient(90deg, rgba(94,156,255,0.06), rgba(199,125,255,0.03), rgba(255,255,255,0.05)); " +
               "-fx-background-radius: 14; -fx-border-color: rgba(94,156,255,0.12); -fx-border-radius: 14;";
    }
    
    // Metric box style
    public static String getMetricBoxStyle() {
        return "-fx-background-color: linear-gradient(160deg, rgba(0,229,255,0.06), rgba(0,0,0,0.12), rgba(199,125,255,0.04)); " +
               "-fx-background-radius: 16; -fx-border-color: rgba(0,229,255,0.15); -fx-border-radius: 16;";
    }
    
    // Meta panel style
    public static String getMetaPanelStyle() {
        return "-fx-background-color: linear-gradient(160deg, rgba(255,215,0,0.06), rgba(0,0,0,0.18), rgba(0,229,255,0.04)); " +
               "-fx-background-radius: 16; -fx-border-color: rgba(255,215,0,0.18); -fx-border-radius: 16;";
    }
    
    // Chip style
    public static String getChipStyle() {
        return "-fx-background-color: linear-gradient(135deg, rgba(255,215,0,0.12), rgba(255,159,67,0.08)); " +
               "-fx-background-radius: 999; -fx-border-color: rgba(255,215,0,0.28); -fx-border-radius: 999;";
    }
    
    // Search box style
    public static String getSearchBoxStyle() {
        return "-fx-background-color: rgba(255,255,255,0.06); -fx-background-radius: 14; " +
               "-fx-border-color: rgba(255,255,255,0.12); -fx-border-radius: 14;";
    }
    
    // Toast style
    public static String getToastStyle() {
        return "-fx-background-color: linear-gradient(135deg, rgba(0,229,255,0.12), rgba(0,0,0,0.45), rgba(199,125,255,0.08)); " +
               "-fx-background-radius: 999; -fx-border-color: rgba(0,229,255,0.35); -fx-border-radius: 999;";
    }
    
    // Modal style
    public static String getModalStyle() {
        return "-fx-background-color: linear-gradient(to bottom, rgba(255,255,255,0.12), rgba(255,255,255,0.08)); " +
               "-fx-background-radius: 22; -fx-border-color: rgba(255,255,255,0.16); -fx-border-radius: 22;";
    }
    
    // Dialog metric box style
    public static String getDialogMetricBoxStyle() {
        return "-fx-background-color: rgba(0,0,0,0.12); -fx-background-radius: 16; " +
               "-fx-border-color: rgba(255,255,255,0.12); -fx-border-radius: 16;";
    }
    
    // Tabs container style
    public static String getTabsContainerStyle() {
        return "-fx-background-color: rgba(0,0,0,0.18); -fx-background-radius: 16; " +
               "-fx-border-color: rgba(255,255,255,0.10); -fx-border-radius: 16;";
    }
    
    // Movers item style
    public static String getMoversItemStyle() {
        return "-fx-background-color: rgba(0,0,0,0.12); -fx-background-radius: 16; " +
               "-fx-border-color: rgba(255,255,255,0.12); -fx-border-radius: 16;";
    }
    
    // Global CSS styles
    public static String getGlobalStyles() {
        return ".scroll-pane { -fx-background: transparent; -fx-background-color: transparent; } " +
               ".scroll-pane > .viewport { -fx-background-color: transparent; } " +
               ".spinner { -fx-background-color: rgba(0,0,0,0.18); } " +
               ".spinner > .text-field { -fx-background-color: transparent; -fx-text-fill: %23EAF0FF; } " +
               ".spinner > .increment-arrow-button, .spinner > .decrement-arrow-button { -fx-background-color: rgba(255,255,255,0.1); }";
    }
    
    // Pill styles
    public static String getGoodPillStyle() {
        return "-fx-background-color: linear-gradient(135deg, rgba(0,255,178,0.18), rgba(184,255,87,0.10)); " +
               "-fx-background-radius: 999; -fx-border-color: rgba(0,255,178,0.45); -fx-border-radius: 999;";
    }
    
    public static String getBadPillStyle() {
        return "-fx-background-color: linear-gradient(135deg, rgba(255,77,106,0.18), rgba(255,107,157,0.10)); " +
               "-fx-background-radius: 999; -fx-border-color: rgba(255,77,106,0.45); -fx-border-radius: 999;";
    }
    
    public static String getNeutralPillStyle() {
        return "-fx-background-color: linear-gradient(135deg, rgba(0,229,255,0.12), rgba(94,156,255,0.08)); " +
               "-fx-background-radius: 999; -fx-border-color: rgba(0,229,255,0.30); -fx-border-radius: 999;";
    }
}
