package edu.ntnu.iir.bidata.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.io.IOException;
import java.util.List;

import edu.ntnu.iir.bidata.controller.AuthController;
import edu.ntnu.iir.bidata.util.ArchiveFileHandler;

/**
 * Welcome screen for the Millions application.
 * <p>
 * This scene provides two main options for players:
 * 1. Create a new player with a name and starting budget (presets: 100k, 250k, 500k, 1M)
 * 2. Load an existing saved player from the savedplayers/ directory
 * </p>
 * <p>
 * Uses AuthController to authenticate and set the current player.
 * Integrates with ArchiveFileHandler for save file management.
 * </p>
 */
public class LoginScene {

    private static final String ACTIVE_STYLE_CLASS = "active";
    private static final String FONT_FAMILY = "System";

    private final AuthController authController;
    private final Runnable onStart;

    /**
     * Constructs a LoginScene with all necessary dependencies.
     * <p>
     * Does not create the UI until createScene() is called.
     * </p>
     * @param authController the authentication controller for setting current player
     * @param onStart callback to invoke when player is selected and game should start
     */
    public LoginScene(AuthController authController, Runnable onStart) {
        this.authController = authController;
        this.onStart = onStart;
    }

    /**
     * Creates and returns the login/welcome scene.
     * <p>
     * Constructs a centered layout with:
     * - Animated background with gradient orbs
     * - Application brand (logo and title)
     * - Two side-by-side cards: "New Player" and "Load Player"
     * Loads CSS stylesheet from /styles/app.css.
     * </p>
     * @return the configured login Scene
     */
    public Scene createScene() {
        StackPane bg = BackgroundFactory.createBackground();

        VBox center = new VBox(28);
        center.setAlignment(Pos.CENTER);
        center.setMaxWidth(820);
        center.setPadding(new Insets(40));

        center.getChildren().addAll(buildBrand(), buildCards());

        StackPane root = new StackPane(bg, center);
        root.setAlignment(Pos.CENTER);

        Scene scene = new Scene(root, 1400, 900);
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(LoginScene.class.getResource("/styles/app.css").toExternalForm());
        return scene;
    }


    /**
     * Builds the brand header with logo and application title.
     * <p>
     * Displays:
     * - Application logo (42x42 icon)
     * - Application name "Millions" (bold, 30pt)
     * - Subtitle "Stock Trading Game" (13pt, muted)
     * </p>
     * @return an HBox containing the brand header
     */
    private HBox buildBrand() {
        HBox brand = new HBox(14);
        brand.setAlignment(Pos.CENTER);

        StackPane logo = BackgroundFactory.createLogo();

        VBox text = new VBox(3);
        text.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Millions");
        title.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 30));
        title.setTextFill(AppTheme.TEXT);
        Label sub = new Label("Stock Trading Game");
        sub.setFont(Font.font(FONT_FAMILY, 13));
        sub.setTextFill(AppTheme.MUTED2);
        text.getChildren().addAll(title, sub);

        brand.getChildren().addAll(logo, text);
        return brand;
    }


    /**
     * Builds the main content row with new and load player cards.
     * <p>
     * Creates a horizontal layout with two side-by-side cards:
     * - Left card: New Player creation
     * - Right card: Load existing Player
     * </p>
     * @return an HBox containing both player cards
     */
    private HBox buildCards() {
        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER);
        row.getChildren().addAll(buildNewPlayerCard(), buildLoadPlayerCard());
        return row;
    }


    /**
     * Builds the "New Player" card.
     * <p>
     * Allows player to:
     * - Enter a player name (1-40 characters)
     * - Select starting budget from presets: 100k, 250k, 500k, 1M (default: 100k)
     * - Confirm with "Start Game" button
     * Validates input and displays error messages if needed.
     * Enter key on name field triggers start action.
     * </p>
     * @return a VBox containing the new player card layout
     */
    private VBox buildNewPlayerCard() {
        VBox card = new VBox(14);
        card.setPrefWidth(390);
        card.setPadding(new Insets(26));
        card.getStyleClass().add("panel");

        Label title = new Label("New Player");
        title.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 16));
        title.setTextFill(AppTheme.TEXT);

        Label subtitle = new Label("Choose a name and starting budget to begin.");
        subtitle.setFont(Font.font(FONT_FAMILY, 12));
        subtitle.setTextFill(AppTheme.MUTED2);
        subtitle.setWrapText(true);

        // Name input
        Label nameLabel = new Label("Your Name");
        nameLabel.setFont(Font.font(FONT_FAMILY, 11));
        nameLabel.setTextFill(AppTheme.MUTED);
        TextField nameField = new TextField();
        nameField.setPromptText("e.g. Ada Lovelace");
        nameField.setPrefHeight(40);
        nameField.getStyleClass().add("input-field");
        VBox nameBox = new VBox(6, nameLabel, nameField);

        // Budget presets
        Label budgetLabel = new Label("Starting Budget");
        budgetLabel.setFont(Font.font(FONT_FAMILY, 11));
        budgetLabel.setTextFill(AppTheme.MUTED);

        double[] selected = {100_000};
        double[] presets = {100_000, 250_000, 500_000, 1_000_000};
        String[] labels = {"kr 100k", "kr 250k", "kr 500k", "kr 1M"};
        Button[] btns = new Button[4];

        HBox budgetRow = new HBox(8);
        for (int i = 0; i < 4; i++) {
            Button b = new Button(labels[i]);
            b.setFont(Font.font(FONT_FAMILY, 11));
            b.setPrefHeight(34);
            b.setPrefWidth(80);
            b.getStyleClass().add("budget-btn");
            btns[i] = b;
            budgetRow.getChildren().add(b);
        }

        Runnable refreshBudget = () -> {
            for (int i = 0; i < 4; i++) {
                boolean active = presets[i] == selected[0];
                if (active) {
                    btns[i].getStyleClass().add(ACTIVE_STYLE_CLASS);
                } else {
                    btns[i].getStyleClass().remove(ACTIVE_STYLE_CLASS);
                }
            }
        };

        for (int i = 0; i < 4; i++) {
            final double amount = presets[i];
            btns[i].setOnAction(e -> { selected[0] = amount; refreshBudget.run(); });
        }
        refreshBudget.run();

        VBox budgetBox = new VBox(8, budgetLabel, budgetRow);

        // Error label
        Label error = new Label();
        error.setFont(Font.font(FONT_FAMILY, 11));
        error.setTextFill(AppTheme.BAD);
        error.setVisible(false);
        error.setWrapText(true);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Start button
        Button startBtn = ButtonFactory.createButton("▶  Start Game", true, false);
        startBtn.setMaxWidth(Double.MAX_VALUE);
        startBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                error.setText("Please enter your name.");
                error.setVisible(true);
                return;
            }
            if (name.length() > 40) {
                error.setText("Name must be 40 characters or fewer.");
                error.setVisible(true);
                return;
            }
            authController.setCurrentPlayer(name, selected[0]);
            onStart.run();
        });
        nameField.setOnAction(e -> startBtn.fire());

        card.getChildren().addAll(title, subtitle, nameBox, budgetBox, spacer, error, startBtn);
        return card;
    }


    /**
     * Builds the "Load Player" card.
     * <p>
     * Shows a scrollable list of saved players from the savedplayers/ directory.
     * Allows player to:
     * - Select a saved player from the list
     * - Load the selected player with "Load Game" button
     * Shows empty state message if no saved players exist.
    * Selected player is highlighted with ACTIVE_STYLE_CLASS styling.
     * Load button is disabled if no player is selected.
     * </p>
     * @return a VBox containing the load player card layout
     */
    private VBox buildLoadPlayerCard() {
        VBox card = new VBox(14);
        card.setPrefWidth(390);
        card.setPadding(new Insets(26));
        card.getStyleClass().add("panel");

        Label title = new Label("Load Player");
        title.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 16));
        title.setTextFill(AppTheme.TEXT);

        Label subtitle = new Label("Continue where you left off.");
        subtitle.setFont(Font.font(FONT_FAMILY, 12));
        subtitle.setTextFill(AppTheme.MUTED2);

        List<String> saves;
        try {
            saves = ArchiveFileHandler.listSavedPlayers();
        } catch (IOException e) {
            Label err = new Label("Failed to read saved players: " + e.getMessage());
            err.setTextFill(AppTheme.MUTED2);
            err.setWrapText(true);
            card.getChildren().add(err);
            return card;
        }
        String[] selected = {null};
        Button[] loadBtn = {null};

        VBox listBox = new VBox(8);

        if (saves.isEmpty()) {
            Label empty = new Label("No saved players found.\nSave your game first with the 💾 button.");
            empty.setFont(Font.font(FONT_FAMILY, 12));
            empty.setTextFill(AppTheme.MUTED2);
            empty.setWrapText(true);
            listBox.getChildren().add(empty);
        } else {
            Button[] rows = new Button[saves.size()];
            createPlayerRows(listBox, saves, rows, selected, loadBtn);
        }

        ScrollPane scroll = new ScrollPane(listBox);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(220);

        // Error label
        Label error = new Label();
        error.setFont(Font.font(FONT_FAMILY, 11));
        error.setTextFill(AppTheme.BAD);
        error.setVisible(false);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Load button
        loadBtn[0] = ButtonFactory.createButton("▶  Load Game", true, false);
        loadBtn[0].setMaxWidth(Double.MAX_VALUE);
        loadBtn[0].setDisable(saves.isEmpty() || selected[0] == null);
        loadBtn[0].setOnAction(e -> {
            if (selected[0] == null) {
                error.setText("Please select a player.");
                error.setVisible(true);
                return;
            }
            authController.setCurrentPlayer(selected[0], 100_000);
            onStart.run();
        });

        card.getChildren().addAll(title, subtitle, scroll, spacer, error, loadBtn[0]);
        return card;
    }

    private void createPlayerRows(VBox listBox, List<String> saves, Button[] rows, String[] selected, Button[] loadBtn) {
        for (int i = 0; i < saves.size(); i++) {
            final String name = saves.get(i);
            Button row = new Button("👤  " + name);
            row.setMaxWidth(Double.MAX_VALUE);
            row.setPrefHeight(42);
            row.setFont(Font.font(FONT_FAMILY, 13));
            row.setPadding(new Insets(0, 12, 0, 12));
            row.getStyleClass().add("player-row");
            rows[i] = row;
            listBox.getChildren().add(row);
            row.setOnAction(e -> {
                selected[0] = name;
                refreshSavedRows(rows, saves, selected, loadBtn[0]);
            });
        }
        refreshSavedRows(rows, saves, selected, loadBtn[0]);
    }

    private void refreshSavedRows(Button[] rows, List<String> saves, String[] selected, Button loadBtn) {
        for (int i = 0; i < saves.size(); i++) {
            boolean active = saves.get(i).equals(selected[0]);
            if (active) {
                rows[i].getStyleClass().add(ACTIVE_STYLE_CLASS);
            } else {
                rows[i].getStyleClass().remove(ACTIVE_STYLE_CLASS);
            }
        }
        if (loadBtn != null) loadBtn.setDisable(selected[0] == null);
    }

}

