package edu.ntnu.iir.bidata.ui;

import edu.ntnu.iir.bidata.controller.AuthController;
import edu.ntnu.iir.bidata.ui.view.LoadPlayerCard;
import edu.ntnu.iir.bidata.ui.view.NewPlayerCard;
import java.io.File;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * The entry-point scene shown when the application launches.
 *
 * <p>Builds and lays out the full login screen: a branded header (logo + title)
 * above a row of two option cards — {@link NewPlayerCard} for creating a new
 * player profile, and {@link LoadPlayerCard} for resuming a saved game.
 * All validation, file I/O, and authentication logic is handled inside the
 * respective card classes; this class is responsible only for composition and layout.
 * </p>
 *
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class LoginScene {

  private final AuthController authController;
  private final Consumer<File> onStart;

  /**
   * Creates a LoginScene wired to the given controller and start callback.
   *
   * @param authController handles player name validation and save-file lookup
   * @param onStart        invoked when the player is ready to start; receives the external
   *                       stocks CSV file selected by the user, or {@code null} to use the
   *                       built-in stock data
   */
  public LoginScene(AuthController authController, Consumer<File> onStart) {
    this.authController = authController;
    this.onStart = onStart;
  }

  /**
   * Builds and returns the fully composed login {@link Scene}, including background,
   * brand header, and player-option cards, with the application stylesheet applied.
   *
   * @return the ready-to-display login scene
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
   * Assembles the brand header shown at the top of the login screen,
   * consisting of the application logo alongside the title and subtitle labels.
   *
   * @return an {@link HBox} containing the logo and text stack
   */
  private HBox buildBrand() {
    HBox brand = new HBox(14);
    brand.setAlignment(Pos.CENTER);

    StackPane logo = BackgroundFactory.createLogo();

    VBox text = new VBox(3);
    text.setAlignment(Pos.CENTER_LEFT);
    Label title = new Label("Millions");
    title.getStyleClass().add("label-login-title");
    Label sub = new Label("Stock Trading Game");
    sub.getStyleClass().add("label-login-sub");
    text.getChildren().addAll(title, sub);

    brand.getChildren().addAll(logo, text);
    return brand;
  }

  /**
   * Assembles the horizontal card row that gives the player two options:
   * create a new profile ({@link NewPlayerCard}) or load a saved game ({@link LoadPlayerCard}).
   *
   * @return an {@link HBox} containing both option cards side by side
   */
  private HBox buildCards() {
    HBox row = new HBox(14);
    row.setAlignment(Pos.CENTER);
    row.getChildren().addAll(
            new NewPlayerCard(authController, onStart).build(),
            new LoadPlayerCard(authController, onStart).build()
    );
    return row;
  }
}
