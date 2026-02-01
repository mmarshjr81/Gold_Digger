package com.golddiggers.view;

import com.golddiggers.controller.GameController;
import com.golddiggers.model.Player;
import com.golddiggers.util.Config;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Bank sell screen - allows the player to sell gold bars for cash.
 */
public class BankSellView {
    private AnchorPane root;
    private Player player;
    private GameController gameController;

    public BankSellView(Player player, GameController gameController) {
        this.player = player;
        this.gameController = gameController;
        initializeUI();
    }

    private void initializeUI() {
        root = new AnchorPane();
        root.setBackground(new Background(new BackgroundFill(
            WesternTheme.DARK_WOOD, null, null
        )));

        int bars = player.getGoldBars();
        int revenuePerBar = Config.BAR_SIZE_OZ * Config.GOLD_PRICE_PER_OZ;
        // Center panel
        VBox centerPanel = new VBox();
        centerPanel.setAlignment(Pos.CENTER);
        centerPanel.setSpacing(20);
        centerPanel.setPadding(new Insets(30));
        centerPanel.setPrefWidth(Config.WINDOW_WIDTH * 0.5);

        // Title
        Label titleLabel = new Label("Sell Gold Bars");
        titleLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 28));
        titleLabel.setTextFill(WesternTheme.GOLD);
        titleLabel.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 3, 0, 1, 2);");
        centerPanel.getChildren().add(titleLabel);

        // Bars count
        Label barsLabel = new Label(bars + " Gold Bar" + (bars != 1 ? "s" : "") + " available");
        barsLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 22));
        barsLabel.setTextFill(WesternTheme.GOLD);
        centerPanel.getChildren().add(barsLabel);

        // Price info
        Label priceLabel = new Label("$" + revenuePerBar + " per bar (" + Config.BAR_SIZE_OZ + " oz @ $" + Config.GOLD_PRICE_PER_OZ + "/oz)");
        priceLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.NORMAL, 14));
        priceLabel.setTextFill(Color.web("#c9b58c", 0.8));
        centerPanel.getChildren().add(priceLabel);

        // Quantity selector
        HBox quantityRow = new HBox(12);
        quantityRow.setAlignment(Pos.CENTER);

        Label quantityLabel = new Label("How many:");
        quantityLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.NORMAL, 16));
        quantityLabel.setTextFill(Color.web("#c9b58c"));

        SpinnerValueFactory.IntegerSpinnerValueFactory factory = bars > 0
            ? new SpinnerValueFactory.IntegerSpinnerValueFactory(1, bars, bars)
            : new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 0, 0);
        Spinner<Integer> quantitySpinner = new Spinner<>(factory);
        quantitySpinner.setPrefWidth(100);
        quantitySpinner.setEditable(true);
        quantitySpinner.setStyle(
            "-fx-background-color: #2a2018;" +
            "-fx-border-color: rgba(255,215,0,0.4);" +
            "-fx-border-width: 2;" +
            "-fx-text-fill: rgba(255,215,0,0.9);" +
            "-fx-font-size: 16;"
        );
        quantitySpinner.setDisable(bars <= 0);

        quantityRow.getChildren().addAll(quantityLabel, quantitySpinner);
        centerPanel.getChildren().add(quantityRow);

        // Revenue (updates dynamically with spinner)
        Label revenueLabel = new Label("Revenue: $" + (bars * revenuePerBar));
        revenueLabel.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 20));
        revenueLabel.setTextFill(Color.LIGHTGREEN);
        centerPanel.getChildren().add(revenueLabel);

        quantitySpinner.valueProperty().addListener((obs, oldVal, newVal) -> {
            int count = (newVal != null) ? newVal : 0;
            revenueLabel.setText("Revenue: $" + (count * revenuePerBar));
        });

        // Buttons
        HBox buttonsRow = new HBox(16);
        buttonsRow.setAlignment(Pos.CENTER);

        Button sellButton = createInteriorButton("Sell");
        sellButton.setPrefWidth(Config.WINDOW_WIDTH * 0.14);
        sellButton.setDisable(bars <= 0);
        sellButton.setOnAction(e -> {
            quantitySpinner.commitValue();
            Integer val = quantitySpinner.getValue();
            if (val != null && val > 0) {
                player.sellGoldBars(val);
                gameController.showBankSellBars();
            }
        });

        Button sellAllButton = createInteriorButton("Sell All");
        sellAllButton.setPrefWidth(Config.WINDOW_WIDTH * 0.14);
        sellAllButton.setDisable(bars <= 0);
        sellAllButton.setOnAction(e -> {
            player.sellGoldBars();
            gameController.showBank();
        });

        Button backButton = createInteriorButton("← Back");
        backButton.setPrefWidth(Config.WINDOW_WIDTH * 0.12);
        backButton.setOnAction(e -> gameController.showBank());

        buttonsRow.getChildren().addAll(sellButton, sellAllButton, backButton);
        centerPanel.getChildren().add(buttonsRow);

        // Center the panel
        AnchorPane.setTopAnchor(centerPanel, Config.WINDOW_HEIGHT * 0.15);
        AnchorPane.setLeftAnchor(centerPanel, Config.WINDOW_WIDTH * 0.25);
        root.getChildren().add(centerPanel);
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
