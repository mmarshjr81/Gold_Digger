package com.golddiggers;

import com.golddiggers.controller.GameController;
import com.golddiggers.util.Config;
import com.golddiggers.util.SoundManager;
import com.golddiggers.view.TitleScreenView;
import javafx.application.Application;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.geometry.Rectangle2D;

/**
 * Main entry point for Gold Diggers 1849.
 * Launches the full game with all phases.
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Gold Diggers - 1849");

        // Get screen size and initialize window dimensions
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        Config.initializeWindowSize(screenBounds.getWidth(), screenBounds.getHeight());

        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║      GOLD DIGGERS - 1849               ║");
        System.out.println("║   California Gold Rush Adventure      ║");
        System.out.println("╚════════════════════════════════════════╝\n");

        // Initialize sound system
        SoundManager.initialize();

        // Play menu theme on title screen
        SoundManager.playMusic("menu_theme.mp3");

        // Show title screen - game starts when player clicks START
        TitleScreenView titleScreen = new TitleScreenView(() -> {
            new GameController(primaryStage);
        });
        primaryStage.setScene(titleScreen.getScene());

        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
