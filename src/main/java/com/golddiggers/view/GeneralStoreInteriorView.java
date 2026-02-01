package com.golddiggers.view;

import com.golddiggers.controller.GameController;
import com.golddiggers.util.Config;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.net.URL;

/**
 * General Store interior - shows the store scene with a Buy button on the cash register.
 * Clicking Buy leads to the tool purchase screen.
 */
public class GeneralStoreInteriorView {
    private AnchorPane root;
    private GameController gameController;

    public GeneralStoreInteriorView(GameController gameController) {
        this.gameController = gameController;
        initializeUI();
    }

    private void initializeUI() {
        root = new AnchorPane();

        // Background image
        URL imageUrl = getClass().getResource("/images/general store/general_store.png");
        if (imageUrl != null) {
            Image image = new Image(imageUrl.toString());
            ImageView bgImage = new ImageView(image);
            bgImage.setPreserveRatio(false);
            bgImage.setFitWidth(Config.WINDOW_WIDTH);
            bgImage.setFitHeight(Config.WINDOW_HEIGHT);
            AnchorPane.setTopAnchor(bgImage, 0.0);
            AnchorPane.setLeftAnchor(bgImage, 0.0);
            root.getChildren().add(bgImage);
        } else {
            root.setBackground(new Background(new BackgroundFill(
                WesternTheme.MEDIUM_WOOD, null, null
            )));
        }

        // Buy button centered on the cash register (~65% x, ~55% y)
        Button buyButton = createInteriorButton("Buy");
        buyButton.setPrefWidth(Config.WINDOW_WIDTH * 0.08);
        buyButton.setPrefHeight(Config.WINDOW_HEIGHT * 0.05);
        buyButton.setOnAction(e -> gameController.showToolShop());
        AnchorPane.setLeftAnchor(buyButton, Config.WINDOW_WIDTH * 0.634);
        AnchorPane.setTopAnchor(buyButton, Config.WINDOW_HEIGHT * 0.625);
        root.getChildren().add(buyButton);

        // Back button - bottom left
        Button backButton = createInteriorButton("← Back");
        backButton.setPrefWidth(Config.WINDOW_WIDTH * 0.08);
        backButton.setPrefHeight(Config.WINDOW_HEIGHT * 0.04);
        backButton.setOnAction(e -> gameController.showTownHub());
        AnchorPane.setLeftAnchor(backButton, Config.WINDOW_WIDTH * 0.02);
        AnchorPane.setBottomAnchor(backButton, Config.WINDOW_HEIGHT * 0.02);
        root.getChildren().add(backButton);
    }

    private Button createInteriorButton(String text) {
        Button button = new Button(text);
        button.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 13));
        button.setAlignment(Pos.CENTER);

        String normalStyle =
            "-fx-background-color: rgba(26, 20, 16, 0.15);" +
            "-fx-border-color: rgba(255, 215, 0, 0.35);" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 6;" +
            "-fx-background-radius: 6;" +
            "-fx-text-fill: rgba(255, 215, 0, 0.9);" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 3, 0, 1, 2);";

        String hoverStyle =
            "-fx-background-color: rgba(26, 20, 16, 0.55);" +
            "-fx-border-color: rgba(255, 215, 0, 0.95);" +
            "-fx-border-width: 3;" +
            "-fx-border-radius: 6;" +
            "-fx-background-radius: 6;" +
            "-fx-text-fill: white;" +
            "-fx-effect: dropshadow(gaussian, rgba(255,215,0,0.5), 14, 0, 0, 0);" +
            "-fx-cursor: hand;";

        button.setStyle(normalStyle);
        button.setOnMouseEntered(e -> button.setStyle(hoverStyle));
        button.setOnMouseExited(e -> button.setStyle(normalStyle));
        return button;
    }

    public Scene getScene() {
        return new Scene(root, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT);
    }
}
