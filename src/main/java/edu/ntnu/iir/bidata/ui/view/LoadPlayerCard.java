package edu.ntnu.iir.bidata.ui.view;

import edu.ntnu.iir.bidata.controller.AuthController;
import edu.ntnu.iir.bidata.ui.AppTheme;
import edu.ntnu.iir.bidata.ui.ButtonFactory;
import edu.ntnu.iir.bidata.util.ArchiveFileHandler;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;

/**
 * Login-screen card that lets a player resume a previously saved game.
 *
 * <p>Reads the {@code savedplayers/} directory via {@link ArchiveFileHandler} and renders
 * each save as a selectable row with an adjacent delete button. Selecting a row highlights
 * it and enables the load action; confirming registers the player with {@link AuthController}
 * and fires the {@code onStart} callback. Deletion triggers an inline confirmation modal
 * before the save files are removed and the list is refreshed.
 * </p>
 *
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class LoadPlayerCard {

  private static final String ACTIVE_STYLE_CLASS = "active";

  private final AuthController authController;
  private final Consumer<File> onStart;

  private VBox mainCard;
  private VBox listBox;
  private Button loadBtn;
  private String selectedPlayer = null;
  private final List<Button> playerButtons = new ArrayList<>();

  /**
   * Creates a LoadPlayerCard wired to the given controller and start callback.
   *
   * @param authController handles player registration before the game session begins
   * @param onStart        invoked when a save is loaded; always receives {@code null} since
   *                       loaded games reuse the stock data stored in their save files
   */
  public LoadPlayerCard(AuthController authController, Consumer<File> onStart) {
    this.authController = authController;
    this.onStart = onStart;
  }

  /**
   * Assembles and returns the full load-player card ready to be placed in the login scene.
   * The card contains a scrollable save list, a validation error label, and the load button.
   *
   * @return a {@link VBox} containing all load-player UI components
   */
  public VBox build() {
    mainCard = new VBox(14);
    mainCard.setPrefWidth(390);
    mainCard.setPadding(new Insets(26));
    mainCard.getStyleClass().add("panel");

    Label title = new Label("Load Player");
    title.getStyleClass().add("label-panel-title");

    Label subtitle = new Label("Continue where you left off.");
    subtitle.getStyleClass().add("label-dialog-muted");

    listBox = new VBox(8);
    refreshList();

    ScrollPane scroll = new ScrollPane(listBox);
    scroll.setFitToWidth(true);
    scroll.setPrefHeight(220);

    Label error = new Label();
    error.getStyleClass().addAll("label-dialog-key", "text-bad");
    error.setVisible(false);

    Region spacer = new Region();
    VBox.setVgrow(spacer, Priority.ALWAYS);

    loadBtn = ButtonFactory.createButton("▶  Load Game", true, false);
    loadBtn.setMaxWidth(Double.MAX_VALUE);
    loadBtn.setDisable(selectedPlayer == null);
    loadBtn.setOnAction(e -> handleLoad(error));

    mainCard.getChildren().addAll(title, subtitle, scroll, spacer, error, loadBtn);
    return mainCard;
  }

  /**
   * Clears and repopulates the save list by reading saved player names from disk.
   * Shows an empty-state message if no saves exist, or an error message if the
   * directory cannot be read. Resets the load button state after each refresh.
   */
  private void refreshList() {
    listBox.getChildren().clear();
    playerButtons.clear();

    List<String> saves;
    try {
      saves = ArchiveFileHandler.listSavedPlayers();
    } catch (IOException e) {
      Label err = new Label("Failed to read saves: " + e.getMessage());
      err.getStyleClass().add("label-dialog-muted");
      listBox.getChildren().add(err);
      return;
    }

    if (saves.isEmpty()) {
      Label empty = new Label("No saved players found.\nSave your game first with the 💾 button.");
      empty.getStyleClass().add("label-dialog-muted");
      empty.setWrapText(true);
      listBox.getChildren().add(empty);
      if (loadBtn != null) {
        loadBtn.setDisable(true);
      }
      return;
    }

    for (String name : saves) {
      HBox row = new HBox(8);
      row.setAlignment(Pos.CENTER);

      Button selectBtn = new Button("👤  " + name);
      selectBtn.setMaxWidth(Double.MAX_VALUE);
      selectBtn.getStyleClass().add("player-row");
      HBox.setHgrow(selectBtn, Priority.ALWAYS);

      Button deleteBtn = new Button("🗑");
      deleteBtn.getStyleClass().addAll("app-btn-tiny", "danger");
      deleteBtn.setStyle("-fx-padding: 8 12; -fx-cursor: hand;");

      playerButtons.add(selectBtn);

      selectBtn.setOnAction(e -> {
        selectedPlayer = name;
        updateSelectionVisuals();
      });

      deleteBtn.setOnAction(e -> showDeleteWarning(name));

      row.getChildren().addAll(selectBtn, deleteBtn);
      listBox.getChildren().add(row);
    }

    updateSelectionVisuals();
  }

  /**
   * Applies the {@code active} CSS class to the button matching the currently selected player
   * and removes it from all others. Also enables or disables the load button accordingly.
   */
  private void updateSelectionVisuals() {
    for (Button btn : playerButtons) {
      if (btn.getText().equals("👤  " + selectedPlayer)) {
        btn.getStyleClass().add(ACTIVE_STYLE_CLASS);
      } else {
        btn.getStyleClass().remove(ACTIVE_STYLE_CLASS);
      }
    }
    if (loadBtn != null) {
      loadBtn.setDisable(selectedPlayer == null);
    }
  }

  /**
   * Validates that a player is selected, registers them with {@link AuthController},
   * and fires the {@code onStart} callback to begin the game session.
   * Shows the error label if no player has been selected.
   *
   * @param error the error {@link Label} to reveal when validation fails
   */
  private void handleLoad(Label error) {
    if (selectedPlayer == null) {
      error.setText("Please select a player.");
      error.setVisible(true);
      return;
    }
    authController.setCurrentPlayer(selectedPlayer, BigDecimal.valueOf(100_000));
    onStart.accept(null);
  }

  /**
   * Overlays an inline confirmation modal asking the player to confirm permanent deletion
   * of the given save. Cancelling removes the modal; confirming deletes all four save files
   * via {@link ArchiveFileHandler#deletePlayerSave}, clears the selection if the deleted
   * player was selected, and refreshes the save list.
   *
   * @param playerName the display name of the player whose save should be deleted
   */
  private void showDeleteWarning(String playerName) {
    StackPane root = (StackPane) mainCard.getScene().getRoot();

    StackPane backdrop = new StackPane();
    backdrop.setStyle("-fx-background-color: rgba(0,0,0,0.65);");
    backdrop.setAlignment(Pos.CENTER);

    VBox modal = new VBox(15);
    modal.setMaxWidth(420);
    modal.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
    modal.setPadding(new Insets(24));
    modal.getStyleClass().add("warning-modal");

    javafx.scene.effect.DropShadow shadow = new javafx.scene.effect.DropShadow();
    shadow.setColor(javafx.scene.paint.Color.web("#FF9F43", 0.4));
    shadow.setRadius(30);
    modal.setEffect(shadow);

    Label title = new Label("Delete Player?");
    title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
    title.setTextFill(AppTheme.ORANGE);

    Label desc = new Label("Are you sure you want to permanently delete '"
        + playerName + "'? All holdings, cash, and transaction history will be lost.");
    desc.setWrapText(true);
    desc.setTextFill(AppTheme.MUTED);

    HBox buttons = new HBox(10);
    buttons.setAlignment(Pos.CENTER_RIGHT);

    Button cancelBtn = ButtonFactory.createButton("Cancel", false, false);
    cancelBtn.setOnAction(e -> root.getChildren().remove(backdrop));

    Button confirmBtn = ButtonFactory.createButton("Delete", false, true);
    confirmBtn.setOnAction(e -> {
      ArchiveFileHandler.deletePlayerSave(playerName);

      if (playerName.equals(selectedPlayer)) {
        selectedPlayer = null;
      }
      refreshList();

      root.getChildren().remove(backdrop);
    });

    buttons.getChildren().addAll(cancelBtn, confirmBtn);
    modal.getChildren().addAll(title, desc, buttons);
    backdrop.getChildren().add(modal);

    root.getChildren().add(backdrop);
  }
}