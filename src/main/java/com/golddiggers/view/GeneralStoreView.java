package com.golddiggers.view;

import com.golddiggers.controller.GameController;
import com.golddiggers.model.*;
import com.golddiggers.util.Config;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * General Store view - buy and equip digging and recovery tools.
 * Accessed from the town hub by clicking the General Store building.
 */
public class GeneralStoreView {
    private BorderPane root;
    private Player player;
    private GameController gameController;
    private Label goldLabel;

    public GeneralStoreView(Player player, GameController gameController) {
        this.player = player;
        this.gameController = gameController;
        initializeUI();
    }

    private void initializeUI() {
        root = new BorderPane();
        root.setBackground(new Background(new BackgroundFill(
            WesternTheme.MEDIUM_WOOD, null, null
        )));

        root.setTop(createTitleArea());
        root.setCenter(createStoreArea());
        root.setBottom(createButtonArea());
    }

    private VBox createTitleArea() {
        VBox titleBox = new VBox(8);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(24));
        titleBox.setBackground(new Background(new BackgroundFill(
            WesternTheme.DARK_WOOD, null, null
        )));

        Label titleLabel = WesternTheme.createTitleLabel("General Store");
        Label subtitleLabel = WesternTheme.createSubtitleLabel("Buy and equip your tools");

        goldLabel = new Label("Your Gold: $" + player.getGold());
        goldLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 16));
        goldLabel.setTextFill(Color.LIGHTGREEN);
        goldLabel.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 2, 0, 1, 1);");

        Label equippedDiggingLabel = new Label("Digging Tool: " + player.getEquippedDiggingTool().getName());
        equippedDiggingLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.NORMAL, 13));
        equippedDiggingLabel.setTextFill(WesternTheme.DUST);

        Label equippedRecoveryLabel = new Label("Recovery Tool: " + player.getEquippedRecoveryTool().getName());
        equippedRecoveryLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.NORMAL, 13));
        equippedRecoveryLabel.setTextFill(WesternTheme.DUST);

        titleBox.getChildren().addAll(titleLabel, subtitleLabel,
            WesternTheme.createDivider(), goldLabel, equippedDiggingLabel, equippedRecoveryLabel);
        return titleBox;
    }

    private VBox createStoreArea() {
        VBox storeBox = new VBox(20);
        storeBox.setAlignment(Pos.CENTER);
        storeBox.setPadding(new Insets(24));

        Label diggingLabel = WesternTheme.createHeadingLabel("Digging Tools");
        HBox diggingBox = new HBox(16);
        diggingBox.setAlignment(Pos.CENTER);
        diggingBox.getChildren().addAll(
            createDiggingToolCard(new Shovel()),
            createDiggingToolCard(new Pickaxe()),
            createDiggingToolCard(new HandDrill())
        );

        Label recoveryLabel = WesternTheme.createHeadingLabel("Recovery Tools");
        HBox recoveryBox = new HBox(16);
        recoveryBox.setAlignment(Pos.CENTER);
        recoveryBox.getChildren().addAll(
            createRecoveryToolCard(new GoldPan()),
            createRecoveryToolCard(new SmallSluice()),
            createRecoveryToolCard(new LargeSluice())
        );

        storeBox.getChildren().addAll(diggingLabel, diggingBox,
            WesternTheme.createDivider(), recoveryLabel, recoveryBox);
        return storeBox;
    }

    private VBox createDiggingToolCard(DiggingTool tool) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(16));
        WesternTheme.styleAsWoodenPanel(card);
        card.setPrefWidth(200);

        Label nameLabel = new Label(tool.getName());
        nameLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 16));
        nameLabel.setTextFill(WesternTheme.GOLD);
        nameLabel.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 2, 0, 1, 1);");

        Label descLabel = new Label(tool.getDescription());
        descLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.NORMAL, 10));
        descLabel.setTextFill(WesternTheme.AGED_PAPER);
        descLabel.setWrapText(true);
        descLabel.setPrefWidth(176);
        descLabel.setStyle("-fx-text-alignment: center;");

        Label statsLabel = new Label(String.format("Efficiency: %.1fx", tool.getEfficiency()));
        statsLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.NORMAL, 11));
        statsLabel.setTextFill(WesternTheme.DUST);

        Label costLabel = new Label("$" + tool.getCost());
        costLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 14));
        costLabel.setTextFill(Color.LIGHTGREEN);
        costLabel.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 2, 0, 1, 1);");

        Button buyButton = new Button("Buy & Equip");
        buyButton.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 10));
        buyButton.setPrefWidth(128);
        WesternTheme.styleWoodenButton(buyButton);

        boolean alreadyOwned = player.getEquippedDiggingTool().getClass().equals(tool.getClass());
        if (alreadyOwned) {
            buyButton.setText("Equipped");
            buyButton.setDisable(true);
            buyButton.setStyle("-fx-background-color: #555555; -fx-text-fill: white; -fx-opacity: 0.6;");
        }

        buyButton.setOnAction(event -> {
            if (player.purchaseDiggingTool(tool)) {
                buyButton.setText("Equipped");
                buyButton.setDisable(true);
                buyButton.setStyle("-fx-background-color: #555555; -fx-text-fill: white; -fx-opacity: 0.6;");
                updateGoldLabel();
            }
        });

        card.getChildren().addAll(nameLabel, WesternTheme.createDivider(),
            descLabel, statsLabel, costLabel, buyButton);
        return card;
    }

    private VBox createRecoveryToolCard(RecoveryTool tool) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(16));
        WesternTheme.styleAsWoodenPanel(card);
        card.setPrefWidth(200);

        Label nameLabel = new Label(tool.getName());
        nameLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 16));
        nameLabel.setTextFill(WesternTheme.GOLD);
        nameLabel.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 2, 0, 1, 1);");

        Label descLabel = new Label(tool.getDescription());
        descLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.NORMAL, 10));
        descLabel.setTextFill(WesternTheme.AGED_PAPER);
        descLabel.setWrapText(true);
        descLabel.setPrefWidth(176);
        descLabel.setStyle("-fx-text-alignment: center;");

        Label statsLabel = new Label(String.format("Recovery: %.0f%%", tool.getRecoveryRate() * 100));
        statsLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.NORMAL, 11));
        statsLabel.setTextFill(WesternTheme.DUST);

        Label costLabel = new Label("$" + tool.getCost());
        costLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 14));
        costLabel.setTextFill(Color.LIGHTGREEN);
        costLabel.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 2, 0, 1, 1);");

        Button buyButton = new Button("Buy & Equip");
        buyButton.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 10));
        buyButton.setPrefWidth(128);
        WesternTheme.styleWoodenButton(buyButton);

        boolean alreadyOwned = player.getEquippedRecoveryTool().getClass().equals(tool.getClass());
        if (alreadyOwned) {
            buyButton.setText("Equipped");
            buyButton.setDisable(true);
            buyButton.setStyle("-fx-background-color: #555555; -fx-text-fill: white; -fx-opacity: 0.6;");
        }

        buyButton.setOnAction(event -> {
            if (player.purchaseRecoveryTool(tool)) {
                buyButton.setText("Equipped");
                buyButton.setDisable(true);
                buyButton.setStyle("-fx-background-color: #555555; -fx-text-fill: white; -fx-opacity: 0.6;");
                updateGoldLabel();
            }
        });

        card.getChildren().addAll(nameLabel, WesternTheme.createDivider(),
            descLabel, statsLabel, costLabel, buyButton);
        return card;
    }

    private HBox createButtonArea() {
        HBox buttonBox = new HBox(16);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(24));
        buttonBox.setBackground(new Background(new BackgroundFill(
            WesternTheme.DARK_WOOD, null, null
        )));

        Button backButton = new Button("Back");
        backButton.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 14));
        backButton.setPrefWidth(240);
        backButton.setPrefHeight(44);
        WesternTheme.styleGoldButton(backButton);
        backButton.setOnAction(event -> gameController.showGeneralStoreInterior());

        buttonBox.getChildren().add(backButton);
        return buttonBox;
    }

    private void updateGoldLabel() {
        goldLabel.setText("Your Gold: $" + player.getGold());
    }

    public Scene getScene() {
        return new Scene(root, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT);
    }
}
