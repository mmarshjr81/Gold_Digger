package com.golddiggers.view;

import com.golddiggers.controller.GameController;
import com.golddiggers.util.Config;
import javafx.concurrent.Worker;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.web.WebView;
import java.net.URL;

/**
 * Town Hall interior - shows the town hall scene with a button on the table.
 * Clicking the table button leads to the auction.
 */
public class TownHallView {
    private AnchorPane root;
    private GameController gameController;

    public TownHallView(GameController gameController) {
        this.gameController = gameController;
        initializeUI();
    }

    private void initializeUI() {
        root = new AnchorPane();

        // Background SVG via WebView
        WebView webView = new WebView();
        webView.setPrefSize(Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT);
        webView.setContextMenuEnabled(false);
        webView.setStyle("-fx-background-color: transparent;");

        URL svgUrl = getClass().getResource("/images/town hall/town_hall_scene.svg");
        if (svgUrl != null) {
            webView.getEngine().load(svgUrl.toString());
            webView.getEngine().getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
                if (newState == Worker.State.SUCCEEDED) {
                    try {
                        webView.getEngine().executeScript(
                            "document.documentElement.style.cssText='overflow:hidden;margin:0;padding:0;';" +
                            "if(document.body) document.body.style.cssText='overflow:hidden;margin:0;padding:0;';" +
                            "var svg=document.querySelector('svg');" +
                            "if(svg){svg.setAttribute('width','100%');svg.setAttribute('height','100%');}"
                        );
                    } catch (Exception e) {
                        // Ignore - SVG documents may not have a body element
                    }
                }
            });
        } else {
            root.setBackground(new Background(new BackgroundFill(
                WesternTheme.DARK_WOOD, null, null
            )));
        }

        AnchorPane.setTopAnchor(webView, 0.0);
        AnchorPane.setLeftAnchor(webView, 0.0);
        root.getChildren().add(webView);

        // Auction button on the table (~50% x, ~54% y)
        Button auctionButton = createInteriorButton("Buy Claim");
        auctionButton.setPrefWidth(Config.WINDOW_WIDTH * 0.12);
        auctionButton.setPrefHeight(Config.WINDOW_HEIGHT * 0.06);
        auctionButton.setOnAction(e -> gameController.onTownPhaseComplete());
        AnchorPane.setLeftAnchor(auctionButton, Config.WINDOW_WIDTH * 0.44);
        AnchorPane.setTopAnchor(auctionButton, Config.WINDOW_HEIGHT * 0.51);
        root.getChildren().add(auctionButton);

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
