package com.golddiggers.view;

import com.golddiggers.util.Config;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.concurrent.Worker;
import javafx.scene.web.WebView;
import java.net.URL;

/**
 * Title screen displayed on game launch.
 * Shows the title_screen.svg artwork with a Start Game button overlay.
 */
public class TitleScreenView {
    private StackPane root;

    public TitleScreenView(Runnable onStartGame) {
        initializeUI(onStartGame);
    }

    private void initializeUI(Runnable onStartGame) {
        root = new StackPane();
        root.setBackground(new Background(new BackgroundFill(
            Color.web("#1a1410"), null, null
        )));

        // Load SVG via WebView (JavaFX ImageView does not support SVG)
        WebView webView = new WebView();
        webView.setPrefSize(Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT);
        webView.setContextMenuEnabled(false);
        webView.setStyle("-fx-background-color: transparent;");

        URL svgUrl = getClass().getResource("/images/title screen/title_screen.svg");
        if (svgUrl != null) {
            webView.getEngine().load(svgUrl.toString());
            // Suppress scrollbars once content loads
            webView.getEngine().getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
                if (newState == Worker.State.SUCCEEDED) {
                    try {
                        webView.getEngine().executeScript(
                            "document.documentElement.style.cssText='overflow:hidden;margin:0;padding:0;';" +
                            "if(document.body) document.body.style.cssText='overflow:hidden;margin:0;padding:0;';"
                        );
                    } catch (Exception e) {
                        // Ignore - SVG documents may not have a body element
                    }
                }
            });
        } else {
            System.err.println("Warning: Title screen SVG not found at /images/title screen/title_screen.svg");
        }

        // Start button overlay at bottom center
        VBox buttonOverlay = new VBox();
        buttonOverlay.setAlignment(Pos.BOTTOM_CENTER);
        buttonOverlay.setPadding(new Insets(0, 0, 100, 0));

        Button startButton = new Button("START GAME");
        startButton.setFont(Font.font(WesternTheme.FONT_FAMILY, FontWeight.BOLD, 22));
        startButton.setPrefWidth(280);
        startButton.setPrefHeight(60);
        WesternTheme.styleGoldButton(startButton);
        startButton.setOnAction(e -> onStartGame.run());

        buttonOverlay.getChildren().add(startButton);

        root.getChildren().addAll(webView, buttonOverlay);
    }

    public Scene getScene() {
        return new Scene(root, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT);
    }
}
