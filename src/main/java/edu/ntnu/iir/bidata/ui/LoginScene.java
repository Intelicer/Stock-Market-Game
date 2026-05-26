package edu.ntnu.iir.bidata.ui;

import edu.ntnu.iir.bidata.controller.AuthController;
import edu.ntnu.iir.bidata.ui.view.LoadPlayerCard;
import edu.ntnu.iir.bidata.ui.view.NewPlayerCard;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * Welcome screen for the Millions application.
 *
 * <p>Assembles the login scene from a brand header and two side-by-side cards:
 * {@link NewPlayerCard} and {@link LoadPlayerCard}.
 * Card-level logic (validation, file I/O, auth) is delegated to each card class.
 * </p>
 * 
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class LoginScene {

  private final AuthController authController;
  private final Runnable onStart;

  /**
   * Constructs a LoginScene with the given authentication controller and start callback.
   *
   * @param authController the authentication controller
   * @param onStart        callback to run when the game should start
   */
  public LoginScene(AuthController authController, Runnable onStart) {
    this.authController = authController;
    this.onStart = onStart;
  }

  /**
   * Creates and returns the login scene for the application.
   *
   * @return the assembled login {@link Scene}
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
