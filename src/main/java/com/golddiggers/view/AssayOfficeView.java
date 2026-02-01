package com.golddiggers.view;

import com.golddiggers.controller.GameController;
import com.golddiggers.model.Player;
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
 * Assay Office interior - shows the assayer's shop.
 * In explore mode (from town with no raw gold): just the shop image with a back button.
 * In sell mode (player has raw gold): displays sell and smelt options.
 */
public class AssayOfficeView {
    private AnchorPane root;
    private GameController gameController;
    private Player player;
    private boolean sellMode;

    public AssayOfficeView(GameController gameController) {
        this(gameController, null, false);
    }

    public AssayOfficeView(GameController gameController, Player player, boolean sellMode) {
        this.gameController = gameController;
        this.player = player;
        this.sellMode = sellMode;
        initializeUI();
    }

    private void initializeUI() {
        root = new AnchorPane();

        // Background image
        URL imageUrl = getClass().getResource("/images/assay_office/assay_office.png");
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

        if (sellMode) {
            initializeSellPanel();
        } else {
            // Process Gold button on the counter
            Button processButton = createInteriorButton("Process Gold");
            processButton.setPrefWidth(Config.WINDOW_WIDTH * 0.12);
            processButton.setPrefHeight(Config.WINDOW_HEIGHT * 0.05);
            processButton.setOnAction(e -> gameController.showAssayProcess());
            AnchorPane.setLeftAnchor(processButton, Config.WINDOW_WIDTH * 0.595);
            AnchorPane.setTopAnchor(processButton, Config.WINDOW_HEIGHT * 0.625);
            root.getChildren().add(processButton);

            // Back button - bottom left
            Button backButton = createInteriorButton("← Back");
            backButton.setPrefWidth(Config.WINDOW_WIDTH * 0.08);
            backButton.setPrefHeight(Config.WINDOW_HEIGHT * 0.04);
            backButton.setOnAction(e -> gameController.showTownHub());
            AnchorPane.setLeftAnchor(backButton, Config.WINDOW_WIDTH * 0.02);
            AnchorPane.setBottomAnchor(backButton, Config.WINDOW_HEIGHT * 0.02);
            root.getChildren().add(backButton);

            // Bulletin board on left wall - gold prices
            VBox bulletin = new VBox();
            bulletin.setSpacing(6);
            bulletin.setPadding(new Insets(10, 14, 10, 14));
            bulletin.setPrefWidth(Config.WINDOW_WIDTH * 0.14);
            bulletin.setBackground(new Background(new BackgroundFill(
                Color.web("#2c1f12", 0.88), new CornerRadii(4), null
            )));
            bulletin.setStyle("-fx-border-color: rgba(139,90,43,0.7); -fx-border-width: 2; -fx-border-radius: 4;");

            Label bulletinTitle = new Label("Gold Prices");
            bulletinTitle.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 14));
            bulletinTitle.setTextFill(WesternTheme.GOLD);

            int rawPricePerOz = (int)(Config.GOLD_PRICE_PER_OZ * Config.RAW_GOLD_SELL_RATE);
            int barPrice = Config.BAR_SIZE_OZ * Config.GOLD_PRICE_PER_OZ;

            bulletin.getChildren().add(bulletinTitle);
            bulletin.getChildren().add(createPriceRow("Gold:", "$" + Config.GOLD_PRICE_PER_OZ + "/oz"));
            bulletin.getChildren().add(createPriceRow("Raw:", "$" + rawPricePerOz + "/oz"));
            bulletin.getChildren().add(createPriceRow("Bar:", "$" + barPrice + "/bar"));

            AnchorPane.setLeftAnchor(bulletin, Config.WINDOW_WIDTH * 0.08);
            AnchorPane.setTopAnchor(bulletin, Config.WINDOW_HEIGHT * 0.252);
            root.getChildren().add(bulletin);
        }
    }

    private void initializeSellPanel() {
        int rawGold = player.getRawGold();

        // Calculate smelt info
        int numBars = rawGold / Config.BAR_SIZE_OZ;
        int leftoverOz = rawGold % Config.BAR_SIZE_OZ;
        // Bottom panel
        HBox panel = new HBox();
        panel.setAlignment(Pos.CENTER);
        panel.setSpacing(20);
        panel.setPadding(new Insets(20));
        panel.setBackground(new Background(new BackgroundFill(
            Color.web("#1a1410", 0.85), null, null
        )));
        AnchorPane.setBottomAnchor(panel, 0.0);
        AnchorPane.setLeftAnchor(panel, 0.0);
        AnchorPane.setRightAnchor(panel, 0.0);

        // Header: raw gold amount
        VBox headerBox = new VBox();
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setSpacing(4);
        Label headerLabel = new Label("Raw Gold");
        headerLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 16));
        headerLabel.setTextFill(Color.web("#c9b58c"));
        Label rawGoldLabel = new Label(rawGold + " oz");
        rawGoldLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 24));
        rawGoldLabel.setTextFill(WesternTheme.GOLD);
        headerBox.getChildren().addAll(headerLabel, rawGoldLabel);
        panel.getChildren().add(headerBox);

        // Sell Raw card with ounce selector
        {
            int[] selectedOz = {1};
            int pricePerOz = (int)(Config.GOLD_PRICE_PER_OZ * Config.RAW_GOLD_SELL_RATE);

            VBox sellRawCard = new VBox();
            sellRawCard.setAlignment(Pos.CENTER);
            sellRawCard.setSpacing(8);
            sellRawCard.setPadding(new Insets(12));
            sellRawCard.setPrefWidth(Config.WINDOW_WIDTH * 0.28);
            sellRawCard.setBackground(new Background(new BackgroundFill(
                Color.web("#2a2018", 0.7), new CornerRadii(8), null
            )));
            sellRawCard.setStyle("-fx-border-color: rgba(255,215,0,0.3); -fx-border-width: 1; -fx-border-radius: 8;");

            Label sellTitle = new Label("Sell Raw");
            sellTitle.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 16));
            sellTitle.setTextFill(WesternTheme.GOLD);

            Label sellDetail = new Label("Sell gold as-is at 80% market rate ($" + pricePerOz + "/oz)");
            sellDetail.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.NORMAL, 11));
            sellDetail.setTextFill(Color.web("#c9b58c", 0.8));
            sellDetail.setWrapText(true);
            sellDetail.setMaxWidth(Config.WINDOW_WIDTH * 0.26);

            Label countLabel = new Label("1 oz");
            countLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 16));
            countLabel.setTextFill(WesternTheme.GOLD);
            countLabel.setAlignment(Pos.CENTER);
            countLabel.setPrefWidth(100);

            Label revenueLabel = new Label("Revenue: $" + pricePerOz);
            revenueLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 14));
            revenueLabel.setTextFill(Color.LIGHTGREEN);
            revenueLabel.setAlignment(Pos.CENTER);

            Button minusBtn = createInteriorButton("-");
            minusBtn.setPrefWidth(32);
            minusBtn.setPrefHeight(26);
            Button plusBtn = createInteriorButton("+");
            plusBtn.setPrefWidth(32);
            plusBtn.setPrefHeight(26);

            HBox counterRow = new HBox(minusBtn, countLabel, plusBtn);
            counterRow.setAlignment(Pos.CENTER);
            counterRow.setSpacing(8);

            Button sellBtn = createInteriorButton("Sell");
            sellBtn.setPrefWidth(Config.WINDOW_WIDTH * 0.1);
            Button sellAllBtn = createInteriorButton("Sell All");
            sellAllBtn.setPrefWidth(Config.WINDOW_WIDTH * 0.1);

            HBox buttonRow = new HBox(sellBtn, sellAllBtn);
            buttonRow.setAlignment(Pos.CENTER);
            buttonRow.setSpacing(10);

            Runnable updateSellLabels = () -> {
                countLabel.setText(selectedOz[0] + " oz");
                int rev = (int)(selectedOz[0] * Config.GOLD_PRICE_PER_OZ * Config.RAW_GOLD_SELL_RATE);
                revenueLabel.setText("Revenue: $" + rev);
                minusBtn.setDisable(selectedOz[0] <= 1);
                plusBtn.setDisable(selectedOz[0] >= rawGold);
            };

            minusBtn.setOnAction(e -> {
                if (selectedOz[0] > 1) {
                    selectedOz[0]--;
                    updateSellLabels.run();
                }
            });
            plusBtn.setOnAction(e -> {
                if (selectedOz[0] < rawGold) {
                    selectedOz[0]++;
                    updateSellLabels.run();
                }
            });
            sellBtn.setOnAction(e -> {
                player.sellRawGold(selectedOz[0]);
                gameController.showAssayOffice();
            });
            sellAllBtn.setOnAction(e -> {
                player.sellRawGold();
                gameController.showAssayOffice();
            });

            // Initial button states
            minusBtn.setDisable(true);
            plusBtn.setDisable(rawGold <= 1);

            sellRawCard.getChildren().addAll(sellTitle, sellDetail, counterRow, revenueLabel, buttonRow);
            panel.getChildren().add(sellRawCard);
        }

        // Smelt Gold card
        if (numBars == 0) {
            VBox smeltCard = createOptionCard(
                "Smelt Gold",
                "Need at least " + Config.BAR_SIZE_OZ + " oz to create a bar",
                "",
                WesternTheme.GOLD
            );
            Button smeltBtn = createInteriorButton("Need " + Config.BAR_SIZE_OZ + " oz");
            smeltBtn.setPrefWidth(Config.WINDOW_WIDTH * 0.22);
            smeltBtn.setDisable(true);
            smeltCard.getChildren().add(smeltBtn);
            panel.getChildren().add(smeltCard);
        } else {
            // Bar count selector
            int[] selectedBars = {1};

            VBox smeltCard = new VBox();
            smeltCard.setAlignment(Pos.CENTER);
            smeltCard.setSpacing(8);
            smeltCard.setPadding(new Insets(12));
            smeltCard.setPrefWidth(Config.WINDOW_WIDTH * 0.28);
            smeltCard.setBackground(new Background(new BackgroundFill(
                Color.web("#2a2018", 0.7), new CornerRadii(8), null
            )));
            smeltCard.setStyle("-fx-border-color: rgba(255,215,0,0.3); -fx-border-width: 1; -fx-border-radius: 8;");

            Label smeltTitle = new Label("Smelt Gold");
            smeltTitle.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 16));
            smeltTitle.setTextFill(WesternTheme.GOLD);

            String smeltDetail = numBars + " bar" + (numBars != 1 ? "s" : "") +
                " available from " + (numBars * Config.BAR_SIZE_OZ) + " oz" +
                (leftoverOz > 0 ? " (" + leftoverOz + " oz stays as raw)" : "");
            Label smeltDetailLabel = new Label(smeltDetail);
            smeltDetailLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.NORMAL, 11));
            smeltDetailLabel.setTextFill(Color.web("#c9b58c", 0.8));
            smeltDetailLabel.setWrapText(true);
            smeltDetailLabel.setMaxWidth(Config.WINDOW_WIDTH * 0.26);

            Label countLabel = new Label("1 bar");
            countLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 16));
            countLabel.setTextFill(WesternTheme.GOLD);
            countLabel.setAlignment(Pos.CENTER);
            countLabel.setPrefWidth(100);

            Label costLabel = new Label("Cost: $" + Config.SMELT_COST_PER_BAR);
            costLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 14));
            costLabel.setTextFill(Color.LIGHTGREEN);
            costLabel.setAlignment(Pos.CENTER);

            Button minusBtn = createInteriorButton("-");
            minusBtn.setPrefWidth(32);
            minusBtn.setPrefHeight(26);
            Button plusBtn = createInteriorButton("+");
            plusBtn.setPrefWidth(32);
            plusBtn.setPrefHeight(26);

            HBox counterRow = new HBox(minusBtn, countLabel, plusBtn);
            counterRow.setAlignment(Pos.CENTER);
            counterRow.setSpacing(8);

            Button smeltBtn = createInteriorButton("Smelt");
            smeltBtn.setPrefWidth(Config.WINDOW_WIDTH * 0.1);
            Button smeltAllBtn = createInteriorButton("Smelt All");
            smeltAllBtn.setPrefWidth(Config.WINDOW_WIDTH * 0.1);

            HBox buttonRow = new HBox(smeltBtn, smeltAllBtn);
            buttonRow.setAlignment(Pos.CENTER);
            buttonRow.setSpacing(10);

            // Update labels and button states when counter changes
            Runnable updateSmeltLabels = () -> {
                countLabel.setText(selectedBars[0] + " bar" + (selectedBars[0] != 1 ? "s" : ""));
                int cost = selectedBars[0] * Config.SMELT_COST_PER_BAR;
                costLabel.setText("Cost: $" + cost);
                smeltBtn.setDisable(player.getGold() < cost);
                minusBtn.setDisable(selectedBars[0] <= 1);
                plusBtn.setDisable(selectedBars[0] >= numBars);
            };

            minusBtn.setOnAction(e -> {
                if (selectedBars[0] > 1) {
                    selectedBars[0]--;
                    updateSmeltLabels.run();
                }
            });
            plusBtn.setOnAction(e -> {
                if (selectedBars[0] < numBars) {
                    selectedBars[0]++;
                    updateSmeltLabels.run();
                }
            });
            smeltBtn.setOnAction(e -> {
                player.smeltGold(selectedBars[0]);
                gameController.showAssayOffice();
            });
            smeltAllBtn.setOnAction(e -> {
                player.smeltGold(numBars);
                gameController.showAssayOffice();
            });

            // Initial button states
            smeltBtn.setDisable(player.getGold() < Config.SMELT_COST_PER_BAR);
            smeltAllBtn.setDisable(player.getGold() < numBars * Config.SMELT_COST_PER_BAR);
            minusBtn.setDisable(true);
            plusBtn.setDisable(numBars <= 1);

            smeltCard.getChildren().addAll(smeltTitle, smeltDetailLabel, counterRow, costLabel, buttonRow);
            panel.getChildren().add(smeltCard);
        }

        // Back button
        Button backButton = createInteriorButton("← Back");
        backButton.setPrefWidth(Config.WINDOW_WIDTH * 0.08);
        backButton.setOnAction(e -> gameController.showAssayOffice());
        panel.getChildren().add(backButton);

        root.getChildren().add(panel);
    }

    private VBox createOptionCard(String title, String detail, String valueText, Color valueColor) {
        VBox card = new VBox();
        card.setAlignment(Pos.CENTER);
        card.setSpacing(6);
        card.setPadding(new Insets(12));
        card.setPrefWidth(Config.WINDOW_WIDTH * 0.28);
        card.setBackground(new Background(new BackgroundFill(
            Color.web("#2a2018", 0.7), new CornerRadii(8), null
        )));
        card.setStyle("-fx-border-color: rgba(255,215,0,0.3); -fx-border-width: 1; -fx-border-radius: 8;");

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 16));
        titleLabel.setTextFill(WesternTheme.GOLD);

        Label detailLabel = new Label(detail);
        detailLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.NORMAL, 11));
        detailLabel.setTextFill(Color.web("#c9b58c", 0.8));
        detailLabel.setWrapText(true);
        detailLabel.setMaxWidth(Config.WINDOW_WIDTH * 0.26);

        Label valueLabel = new Label(valueText);
        valueLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 18));
        valueLabel.setTextFill(valueColor);

        card.getChildren().addAll(titleLabel, detailLabel, valueLabel);
        return card;
    }

    private HBox createPriceRow(String label, String value) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER);

        Label nameLabel = new Label(label);
        nameLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.NORMAL, 12));
        nameLabel.setTextFill(Color.web("#c9b58c"));
        HBox.setHgrow(nameLabel, Priority.ALWAYS);

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 12));
        valueLabel.setTextFill(WesternTheme.GOLD);

        row.getChildren().addAll(nameLabel, valueLabel);
        return row;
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
