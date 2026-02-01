package com.golddiggers.view;

import com.golddiggers.controller.GameController;
import com.golddiggers.model.Player;
import com.golddiggers.util.Config;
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
 * Town hub view - the main town scene with clickable buildings.
 * Players click on the General Store or Town Hall to navigate.
 */
public class TownView {
    private AnchorPane root;
    private GameController gameController;

    public TownView(Player player, GameController gameController) {
        this.gameController = gameController;
        initializeUI();
    }

    private void initializeUI() {
        root = new AnchorPane();

        // Background image
        URL imageUrl = getClass().getResource("/images/title screen/town_scene.png");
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

        // General Store button - over the door
        Button storeButton = createBuildingButton("");
        storeButton.setPrefWidth(Config.WINDOW_WIDTH * 0.06);
        storeButton.setPrefHeight(Config.WINDOW_HEIGHT * 0.088);
        storeButton.setOnAction(e -> gameController.showGeneralStoreInterior());
        AnchorPane.setLeftAnchor(storeButton, Config.WINDOW_WIDTH * 0.145);
        AnchorPane.setTopAnchor(storeButton, Config.WINDOW_HEIGHT * 0.624);
        root.getChildren().add(storeButton);

        // Town Hall button - near the sign and door
        Button townHallButton = createBuildingButton("");
        townHallButton.setPrefWidth(Config.WINDOW_WIDTH * 0.064);
        townHallButton.setPrefHeight(Config.WINDOW_HEIGHT * 0.096);
        townHallButton.setOnAction(e -> gameController.showTownHall());
        AnchorPane.setLeftAnchor(townHallButton, Config.WINDOW_WIDTH * 0.808);
        AnchorPane.setTopAnchor(townHallButton, Config.WINDOW_HEIGHT * 0.578);
        root.getChildren().add(townHallButton);

        // Saloon button - over the saloon door
        Button saloonButton = createBuildingButton("");
        saloonButton.setPrefWidth(Config.WINDOW_WIDTH * 0.06);
        saloonButton.setPrefHeight(Config.WINDOW_HEIGHT * 0.088);
        saloonButton.setOnAction(e -> gameController.showSaloonInterior());
        AnchorPane.setLeftAnchor(saloonButton, Config.WINDOW_WIDTH * 0.40);
        AnchorPane.setTopAnchor(saloonButton, Config.WINDOW_HEIGHT * 0.600);
        root.getChildren().add(saloonButton);

        // Assay Office button - over the assay office door
        Button assayButton = createBuildingButton("");
        assayButton.setPrefWidth(Config.WINDOW_WIDTH * 0.06);
        assayButton.setPrefHeight(Config.WINDOW_HEIGHT * 0.088);
        assayButton.setOnAction(e -> gameController.showAssayOffice());
        AnchorPane.setLeftAnchor(assayButton, Config.WINDOW_WIDTH * 0.75);
        AnchorPane.setTopAnchor(assayButton, Config.WINDOW_HEIGHT * 0.812);
        root.getChildren().add(assayButton);

        // Bank button - over the door
        Button bankButton = createBuildingButton("");
        bankButton.setPrefWidth(Config.WINDOW_WIDTH * 0.06);
        bankButton.setPrefHeight(Config.WINDOW_HEIGHT * 0.088);
        bankButton.setOnAction(e -> gameController.showBank());
        AnchorPane.setLeftAnchor(bankButton, Config.WINDOW_WIDTH * 0.655);
        AnchorPane.setTopAnchor(bankButton, Config.WINDOW_HEIGHT * 0.609);
        root.getChildren().add(bankButton);

        // Go To Claim button - centered between saloon and bank, above buildings
        Button goToClaimButton = createBuildingButton("Go To Claim");
        goToClaimButton.setPrefWidth(Config.WINDOW_WIDTH * 0.1);
        goToClaimButton.setPrefHeight(Config.WINDOW_HEIGHT * 0.05);
        goToClaimButton.setOnAction(e -> gameController.showClaimScene());
        AnchorPane.setLeftAnchor(goToClaimButton, Config.WINDOW_WIDTH * 0.48);
        AnchorPane.setTopAnchor(goToClaimButton, Config.WINDOW_HEIGHT * 0.48);
        root.getChildren().add(goToClaimButton);

        // Hint text - centered at the bottom
        HBox hintContainer = new HBox();
        hintContainer.setAlignment(Pos.CENTER);
        Label hintLabel = new Label("Click a building to enter");
        hintLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.NORMAL, 15));
        hintLabel.setTextFill(Color.web("#c9b58c", 0.85));
        hintLabel.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 3, 0, 1, 2);");
        hintContainer.getChildren().add(hintLabel);
        AnchorPane.setBottomAnchor(hintContainer, 35.0);
        AnchorPane.setLeftAnchor(hintContainer, 0.0);
        AnchorPane.setRightAnchor(hintContainer, 0.0);
        root.getChildren().add(hintContainer);
    }

    private Button createBuildingButton(String text) {
        Button button = new Button(text);
        button.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 13));
        button.setAlignment(Pos.CENTER);
        button.setWrapText(true);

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
