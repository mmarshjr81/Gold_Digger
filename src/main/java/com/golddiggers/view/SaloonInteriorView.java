package com.golddiggers.view;

import com.golddiggers.controller.GameController;
import com.golddiggers.util.Config;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.net.URL;

/**
 * Saloon interior - shows the bar scene.
 * Currently not implemented - displays a banner indicating this.
 */
public class SaloonInteriorView {
    private AnchorPane root;
    private GameController gameController;

    public SaloonInteriorView(GameController gameController) {
        this.gameController = gameController;
        initializeUI();
    }

    private void initializeUI() {
        root = new AnchorPane();

        // Background image
        URL imageUrl = getClass().getResource("/images/bar/bar_scene.png");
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

        // "Not Implemented Yet" banner across the top
        HBox banner = new HBox();
        banner.setAlignment(Pos.CENTER);
        banner.setBackground(new Background(new BackgroundFill(
            Color.web("#1a1410", 0.75), null, null
        )));
        banner.setPadding(new Insets(16));
        Label bannerLabel = new Label("Not Implemented Yet");
        bannerLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 24));
        bannerLabel.setTextFill(WesternTheme.GOLD);
        bannerLabel.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 3, 0, 1, 2);");
        banner.getChildren().add(bannerLabel);
        AnchorPane.setTopAnchor(banner, 0.0);
        AnchorPane.setLeftAnchor(banner, 0.0);
        AnchorPane.setRightAnchor(banner, 0.0);
        root.getChildren().add(banner);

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
