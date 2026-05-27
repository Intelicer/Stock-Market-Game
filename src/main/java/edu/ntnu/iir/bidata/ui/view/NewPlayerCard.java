package edu.ntnu.iir.bidata.ui.view;

import edu.ntnu.iir.bidata.controller.AuthController;
import edu.ntnu.iir.bidata.ui.AppTheme;
import edu.ntnu.iir.bidata.ui.ButtonFactory;
import java.io.File;
import java.math.BigDecimal;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/**
 * Login-screen card that lets a player create a new game profile.
 *
 * <p>Presents a name text field, four starting-budget preset buttons, and a start action.
 * On confirmation a stock-source dialog is shown inline so the player can choose between
 * the built-in S&amp;P 500 data or a custom CSV file before the game session begins.
 * Validation errors (blank name) are surfaced in a label inside the card rather than
 * as separate dialogs. All authentication state is delegated to {@link AuthController}.
 * </p>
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
  private final Consumer<File> onStart;

  /**
   * Constructs a NewPlayerCard for creating a new player.
   *
   * @param authController controller for authentication and player management
   * @param onStart        callback to start the game; receives the chosen external stocks CSV
   *                       file, or {@code null} if the built-in S&P 500 data should be used
   */
  public NewPlayerCard(AuthController authController, Consumer<File> onStart) {
    this.authController = authController;
    this.onStart = onStart;
  }

  /**
   * Assembles and returns the full new-player card ready to be placed in the login scene.
   * The card contains the name field, budget preset row, validation error label, and start button.
   *
   * @return a {@link VBox} containing all new-player UI components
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

  /**
   * Creates the styled name input field with a placeholder hint.
   *
   * @return a configured {@link TextField} for player name entry
   */
  private TextField buildNameField() {
    TextField field = new TextField();
    field.setPromptText("e.g. Ada Lovelace");
    field.setPrefHeight(40);
    field.getStyleClass().add("input-field");
    return field;
  }

  /**
   * Builds the row of preset budget buttons and wires their selection state.
   * The first preset is active by default.
   *
   * @param selected single-element array holding the currently selected budget amount
   * @param btns     array to populate with the created preset {@link Button}s
   * @return an {@link HBox} containing all preset buttons
   */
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

  /**
   * Applies or removes the {@code active} CSS style class on each preset button
   * to reflect the currently selected budget amount.
   *
   * @param btns     the preset budget buttons to update
   * @param selected single-element array holding the currently selected amount
   */
  private void refreshBudgetButtons(Button[] btns, double[] selected) {
    for (int i = 0; i < PRESET_AMOUNTS.length; i++) {
      if (PRESET_AMOUNTS[i] == selected[0]) {
        btns[i].getStyleClass().add(ACTIVE_STYLE_CLASS);
      } else {
        btns[i].getStyleClass().remove(ACTIVE_STYLE_CLASS);
      }
    }
  }

  /**
   * Validates the name field and, if valid, registers the player with {@link AuthController}
   * and opens the stock-source selection dialog.
   *
   * @param nameField the name input field to read and validate
   * @param selected  single-element array holding the chosen starting budget
   * @param error     the error label to populate if validation fails
   */
  private void handleStart(TextField nameField, double[] selected, Label error) {
    String name = nameField.getText().trim();
    if (name.isEmpty()) {
      showError(error, "Please enter your name.");
      return;
    }
    authController.setCurrentPlayer(name, BigDecimal.valueOf(selected[0]));
    StackPane root = (StackPane) nameField.getScene().getRoot();
    Stage window = (Stage) nameField.getScene().getWindow();
    showStockSourceDialog(root, window);
  }

  /**
   * Overlays an inline modal dialog on the login scene asking the player to choose
   * between the built-in S&amp;P 500 stock data or a custom CSV file.
   * Selecting built-in invokes {@code onStart} with {@code null};
   * selecting a CSV opens a file chooser and invokes {@code onStart} with the chosen file.
   *
   * @param root   the root {@link StackPane} of the current scene, used to inject the backdrop
   * @param window the owning {@link Stage}, passed to the file chooser dialog
   */
  private void showStockSourceDialog(StackPane root, Stage window) {
    StackPane backdrop = new StackPane();
    backdrop.setStyle("-fx-background-color: rgba(0,0,0,0.65);");
    backdrop.setAlignment(Pos.CENTER);

    VBox modal = new VBox(15);
    modal.setMaxWidth(440);
    modal.setMaxHeight(Region.USE_PREF_SIZE);
    modal.setPadding(new Insets(24));
    modal.getStyleClass().add("warning-modal");

    javafx.scene.effect.DropShadow shadow = new javafx.scene.effect.DropShadow();
    shadow.setColor(AppTheme.ORANGE.deriveColor(0, 1, 1, 0.4));
    shadow.setRadius(30);
    modal.setEffect(shadow);

    Label title = new Label("Stock Data Source");
    title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
    title.setTextFill(AppTheme.ORANGE);

    Label desc = new Label("Choose which stock data to use for this game session.");
    desc.setWrapText(true);
    desc.setTextFill(AppTheme.MUTED);

    HBox buttons = new HBox(10);
    buttons.setAlignment(Pos.CENTER_RIGHT);

    Button builtinBtn = ButtonFactory.createButton("Built-in S&P 500", true, false);
    Button csvBtn = ButtonFactory.createButton("Load from CSV...", false, false);

    builtinBtn.setOnAction(e -> {
      root.getChildren().remove(backdrop);
      onStart.accept(null);
    });

    csvBtn.setOnAction(e -> {
      root.getChildren().remove(backdrop);
      FileChooser fc = new FileChooser();
      fc.setTitle("Select Stocks CSV");
      fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
      File file = fc.showOpenDialog(window);
      if (file != null) {
        onStart.accept(file);
      }
    });

    buttons.getChildren().addAll(builtinBtn, csvBtn);
    modal.getChildren().addAll(title, desc, buttons);
    backdrop.getChildren().add(modal);
    root.getChildren().add(backdrop);
  }

  /**
   * Creates a small field-label styled with the {@code label-dialog-key} CSS class.
   *
   * @param text the label text to display
   * @return a styled {@link Label}
   */
  private Label keyLabel(String text) {
    Label lbl = new Label(text);
    lbl.getStyleClass().add("label-dialog-key");
    return lbl;
  }

  /**
   * Creates the validation error label, initially invisible, styled in the error colour.
   *
   * @return a hidden {@link Label} ready to display validation messages
   */
  private Label buildErrorLabel() {
    Label error = new Label();
    error.getStyleClass().addAll("label-dialog-key", "text-bad");
    error.setVisible(false);
    return error;
  }

  /**
   * Makes the error label visible and sets its text to {@code message}.
   *
   * @param error   the error {@link Label} to reveal
   * @param message the validation message to display
   */
  private void showError(Label error, String message) {
    error.setText(message);
    error.setVisible(true);
  }
}
