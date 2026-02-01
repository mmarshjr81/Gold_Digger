package com.golddiggers.view;

import com.golddiggers.controller.GameController;
import com.golddiggers.util.Config;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.net.URL;

/**
 * Bank interior - shows the bank scene with a Sell button on the counter.
 * Clicking Sell leads to the gold bar sell screen.
 */
public class BankInteriorView {
    private AnchorPane root;
    private GameController gameController;

    public BankInteriorView(GameController gameController) {
        this.gameController = gameController;
        initializeUI();
    }

    private void initializeUI() {
        root = new AnchorPane();

        // Background image
        URL imageUrl = getClass().getResource("/images/bank/bank_scene.png");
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
                WesternTheme.DARK_WOOD, null, null
            )));
        }

        // Sell button on the counter under the teller
        Button sellButton = createInteriorButton("Sell");
        sellButton.setPrefWidth(Config.WINDOW_WIDTH * 0.08);
        sellButton.setPrefHeight(Config.WINDOW_HEIGHT * 0.05);
        sellButton.setOnAction(e -> gameController.showBankSellBars());
        AnchorPane.setLeftAnchor(sellButton, Config.WINDOW_WIDTH * 0.58);
        AnchorPane.setTopAnchor(sellButton, Config.WINDOW_HEIGHT * 0.485);
        root.getChildren().add(sellButton);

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
