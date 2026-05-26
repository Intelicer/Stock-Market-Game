package edu.ntnu.iir.bidata.ui.view;

import edu.ntnu.iir.bidata.controller.AuthController;
import edu.ntnu.iir.bidata.ui.ButtonFactory;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;

/**
 * Card component for creating a new player.
 * Handles name input, budget preset selection, validation, and auth.
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class NewPlayerCard {

  private static final String ACTIVE_STYLE_CLASS = "active";
  private static final double[] PRESET_AMOUNTS = {100_000, 250_000, 500_000, 1_000_000};
  private static final String[] PRESET_LABELS = {"kr 100k", "kr 250k", "kr 500k", "kr 1M"};

  private final AuthController authController;
  private final Runnable onStart;

  /**
   * Constructs a NewPlayerCard for creating a new player.
   *
   * @param authController controller for authentication and player management
   * @param onStart        callback to start the game after player creation
   */
  public NewPlayerCard(AuthController authController, Runnable onStart) {
    this.authController = authController;
    this.onStart = onStart;
  }

  /**
   * Builds and returns the UI card for creating a new player.
   * Handles name input, budget selection, and error display.
   *
   * @return a VBox containing the new player UI components
   */
  public VBox build() {
    VBox card = new VBox(14);
    card.setPrefWidth(390);
    card.setPadding(new Insets(26));
    card.getStyleClass().add("panel");

    Label title = new Label("New Player");
    title.getStyleClass().add("label-panel-title");

    Label subtitle = new Label("Choose a name and starting budget to begin.");
    subtitle.getStyleClass().add("label-dialog-muted");
    subtitle.setWrapText(true);

    TextField nameField = buildNameField();
    VBox nameBox = new VBox(6, keyLabel("Your Name"), nameField);

    double[] selected = {PRESET_AMOUNTS[0]};
    Button[] btns = new Button[PRESET_AMOUNTS.length];
    HBox budgetRow = buildBudgetRow(selected, btns);
    VBox budgetBox = new VBox(8, keyLabel("Starting Budget"), budgetRow);

    Label error = buildErrorLabel();
    error.setWrapText(true);

    Region spacer = new Region();
    VBox.setVgrow(spacer, Priority.ALWAYS);

    Button startBtn = ButtonFactory.createButton("▶  Start Game", true, false);
    startBtn.setMaxWidth(Double.MAX_VALUE);
    startBtn.setOnAction(e -> handleStart(nameField, selected, error));
    nameField.setOnAction(e -> startBtn.fire());

    card.getChildren().addAll(title, subtitle, nameBox, budgetBox, spacer, error, startBtn);
    return card;
  }

  private TextField buildNameField() {
    TextField field = new TextField();
    field.setPromptText("e.g. Ada Lovelace");
    field.setPrefHeight(40);
    field.getStyleClass().add("input-field");
    return field;
  }

  private HBox buildBudgetRow(double[] selected, Button[] btns) {
    HBox row = new HBox(8);
    for (int i = 0; i < PRESET_AMOUNTS.length; i++) {
      Button b = new Button(PRESET_LABELS[i]);
      b.getStyleClass().add("budget-btn");
      btns[i] = b;
      row.getChildren().add(b);
    }
    Runnable refresh = () -> refreshBudgetButtons(btns, selected);
    for (int i = 0; i < PRESET_AMOUNTS.length; i++) {
      final double amount = PRESET_AMOUNTS[i];
      btns[i].setOnAction(e -> {
        selected[0] = amount;
        refresh.run();
      });
    }
    refresh.run();
    return row;
  }

  private void refreshBudgetButtons(Button[] btns, double[] selected) {
    for (int i = 0; i < PRESET_AMOUNTS.length; i++) {
      if (PRESET_AMOUNTS[i] == selected[0]) {
        btns[i].getStyleClass().add(ACTIVE_STYLE_CLASS);
      } else {
        btns[i].getStyleClass().remove(ACTIVE_STYLE_CLASS);
      }
    }
  }

  private void handleStart(TextField nameField, double[] selected, Label error) {
    String name = nameField.getText().trim();
    if (name.isEmpty()) {
      showError(error, "Please enter your name.");
      return;
    }
    authController.setCurrentPlayer(name, BigDecimal.valueOf(selected[0]));
    onStart.run();
  }

  private Label keyLabel(String text) {
    Label lbl = new Label(text);
    lbl.getStyleClass().add("label-dialog-key");
    return lbl;
  }

  private Label buildErrorLabel() {
    Label error = new Label();
    error.getStyleClass().addAll("label-dialog-key", "text-bad");
    error.setVisible(false);
    return error;
  }

  private void showError(Label error, String message) {
    error.setText(message);
    error.setVisible(true);
  }
}
