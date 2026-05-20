package edu.ntnu.iir.bidata.ui.view;

import edu.ntnu.iir.bidata.controller.AuthController;
import edu.ntnu.iir.bidata.ui.ButtonFactory;
import edu.ntnu.iir.bidata.util.ArchiveFileHandler;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * Card component for loading an existing saved player.
 * Handles listing saves, selection state, and auth.
 */
public class LoadPlayerCard {

  private static final String ACTIVE_STYLE_CLASS = "active";

  private final AuthController authController;
  private final Runnable onStart;

  /**
   * Creates a LoadPlayerCard for selecting and loading a saved player.
   *
   * @param authController controller for authentication and player management
   * @param onStart        callback to start the game after loading a player
   */
  public LoadPlayerCard(AuthController authController, Runnable onStart) {
    this.authController = authController;
    this.onStart = onStart;
  }

  /**
   * Builds and returns the UI card for loading a saved player.
   * Handles listing available saves, selection, and error display.
   *
   * @return a VBox containing the load player UI components
   */
  public VBox build() {
    VBox card = new VBox(14);
    card.setPrefWidth(390);
    card.setPadding(new Insets(26));
    card.getStyleClass().add("panel");

    Label title = new Label("Load Player");
    title.getStyleClass().add("label-panel-title");

    Label subtitle = new Label("Continue where you left off.");
    subtitle.getStyleClass().add("label-dialog-muted");

    List<String> saves;
    try {
      saves = ArchiveFileHandler.listSavedPlayers();
    } catch (IOException e) {
      Label err = new Label("Failed to read saved players: " + e.getMessage());
      err.getStyleClass().add("label-dialog-muted");
      err.setWrapText(true);
      card.getChildren().addAll(title, subtitle, err);
      return card;
    }

    String[] selected = {null};
    Button[] loadBtn = {null};

    VBox listBox = buildPlayerList(saves, selected, loadBtn);

    ScrollPane scroll = new ScrollPane(listBox);
    scroll.setFitToWidth(true);
    scroll.setPrefHeight(220);

    Label error = buildErrorLabel();

    Region spacer = new Region();
    VBox.setVgrow(spacer, Priority.ALWAYS);

    loadBtn[0] = ButtonFactory.createButton("▶  Load Game", true, false);
    loadBtn[0].setMaxWidth(Double.MAX_VALUE);
    loadBtn[0].setDisable(saves.isEmpty() || selected[0] == null);
    loadBtn[0].setOnAction(e -> handleLoad(selected, error));

    card.getChildren().addAll(title, subtitle, scroll, spacer, error, loadBtn[0]);
    return card;
  }

  private VBox buildPlayerList(List<String> saves, String[] selected, Button[] loadBtn) {
    VBox listBox = new VBox(8);
    if (saves.isEmpty()) {
      Label empty = new Label("No saved players found.\nSave your game first with the 💾 button.");
      empty.getStyleClass().add("label-dialog-muted");
      empty.setWrapText(true);
      listBox.getChildren().add(empty);
      return listBox;
    }

    Button[] rows = new Button[saves.size()];
    for (int i = 0; i < saves.size(); i++) {
      final String name = saves.get(i);
      Button row = new Button("👤  " + name);
      row.setMaxWidth(Double.MAX_VALUE);
      row.getStyleClass().add("player-row");
      rows[i] = row;
      listBox.getChildren().add(row);
      row.setOnAction(e -> {
        selected[0] = name;
        refreshPlayerRows(rows, saves, selected, loadBtn[0]);
      });
    }
    refreshPlayerRows(rows, saves, selected, loadBtn[0]);
    return listBox;
  }

  private void refreshPlayerRows(Button[] rows, List<String> saves, String[] selected, Button loadBtn) {
    for (int i = 0; i < saves.size(); i++) {
      if (saves.get(i).equals(selected[0])) {
        rows[i].getStyleClass().add(ACTIVE_STYLE_CLASS);
      } else {
        rows[i].getStyleClass().remove(ACTIVE_STYLE_CLASS);
      }
    }
    if (loadBtn != null) {
      loadBtn.setDisable(selected[0] == null);
    }
  }

  private void handleLoad(String[] selected, Label error) {
    if (selected[0] == null) {
      error.setText("Please select a player.");
      error.setVisible(true);
      return;
    }
    authController.setCurrentPlayer(selected[0], BigDecimal.valueOf(100_000));
    onStart.run();
  }

  private Label buildErrorLabel() {
    Label error = new Label();
    error.getStyleClass().addAll("label-dialog-key", "text-bad");
    error.setVisible(false);
    return error;
  }
}
