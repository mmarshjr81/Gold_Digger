package com.golddiggers.view;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Old West visual theme constants and styling utilities.
 * Provides consistent 1849 Gold Rush era aesthetic across all views.
 */
public class WesternTheme {

    // Color palette - Old West browns, golds, and earth tones
    public static final Color DARK_WOOD = Color.web("#2b1f13");
    public static final Color MEDIUM_WOOD = Color.web("#3d2817");
    public static final Color LIGHT_WOOD = Color.web("#4a3622");
    public static final Color WOOD_HIGHLIGHT = Color.web("#8b7355");
    public static final Color SADDLE_BROWN = Color.web("#8b4513");
    public static final Color GOLD = Color.web("#FFD700");
    public static final Color AGED_PAPER = Color.web("#f4e8d0");
    public static final Color INK_BLACK = Color.web("#1a1a1a");
    public static final Color DUST = Color.web("#c9b58c");

    // Font family - use serif for Old West feel
    public static final String FONT_FAMILY = "Georgia";
    public static final String FALLBACK_FONT = "Serif";

    /**
     * Style a button with Old West wooden appearance.
     */
    public static void styleWoodenButton(Button button) {
        button.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #8b6f47, #6b5533);" +
            "-fx-text-fill: #f4e8d0;" +
            "-fx-border-color: #4a3622;" +
            "-fx-border-width: 2px;" +
            "-fx-border-radius: 4px;" +
            "-fx-background-radius: 4px;" +
            "-fx-padding: 8px 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.4), 4, 0, 2, 2);"
        );

        // Hover effect
        button.setOnMouseEntered(e -> button.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #9b7f57, #7b6543);" +
            "-fx-text-fill: white;" +
            "-fx-border-color: #6a4c2e;" +
            "-fx-border-width: 2px;" +
            "-fx-border-radius: 4px;" +
            "-fx-background-radius: 4px;" +
            "-fx-padding: 8px 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.6), 6, 0, 2, 2);" +
            "-fx-cursor: hand;"
        ));

        button.setOnMouseExited(e -> button.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #8b6f47, #6b5533);" +
            "-fx-text-fill: #f4e8d0;" +
            "-fx-border-color: #4a3622;" +
            "-fx-border-width: 2px;" +
            "-fx-border-radius: 4px;" +
            "-fx-background-radius: 4px;" +
            "-fx-padding: 8px 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.4), 4, 0, 2, 2);"
        ));
    }

    /**
     * Style a button with gold/special appearance for primary actions.
     */
    public static void styleGoldButton(Button button) {
        button.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #d4af37, #aa8b2e);" +
            "-fx-text-fill: #1a1a1a;" +
            "-fx-border-color: #8b7355;" +
            "-fx-border-width: 2px;" +
            "-fx-border-radius: 4px;" +
            "-fx-background-radius: 4px;" +
            "-fx-padding: 10px 20px;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 13px;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(212, 175, 55, 0.5), 6, 0, 0, 0);"
        );

        button.setOnMouseEntered(e -> button.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #e4bf47, #ba9b3e);" +
            "-fx-text-fill: #000;" +
            "-fx-border-color: #9b8465;" +
            "-fx-border-width: 2px;" +
            "-fx-border-radius: 4px;" +
            "-fx-background-radius: 4px;" +
            "-fx-padding: 10px 20px;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 13px;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(212, 175, 55, 0.8), 8, 0, 0, 0);" +
            "-fx-cursor: hand;"
        ));

        button.setOnMouseExited(e -> button.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #d4af37, #aa8b2e);" +
            "-fx-text-fill: #1a1a1a;" +
            "-fx-border-color: #8b7355;" +
            "-fx-border-width: 2px;" +
            "-fx-border-radius: 4px;" +
            "-fx-background-radius: 4px;" +
            "-fx-padding: 10px 20px;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 13px;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(212, 175, 55, 0.5), 6, 0, 0, 0);"
        ));
    }

    /**
     * Create a wooden panel background.
     */
    public static Background createWoodenBackground() {
        BackgroundFill fill = new BackgroundFill(
            MEDIUM_WOOD,
            new CornerRadii(4),
            null
        );
        return new Background(fill);
    }

    /**
     * Create a paper/parchment style background.
     */
    public static Background createParchmentBackground() {
        BackgroundFill fill = new BackgroundFill(
            AGED_PAPER,
            new CornerRadii(2),
            null
        );
        return new Background(fill);
    }

    /**
     * Create a wooden panel border.
     */
    public static Border createWoodenBorder() {
        return new Border(new BorderStroke(
            WOOD_HIGHLIGHT,
            BorderStrokeStyle.SOLID,
            new CornerRadii(4),
            new BorderWidths(2)
        ));
    }

    /**
     * Create a decorative frame border (thicker, with shadows).
     */
    public static Border createFrameBorder() {
        return new Border(
            new BorderStroke(
                DARK_WOOD,
                BorderStrokeStyle.SOLID,
                new CornerRadii(4),
                new BorderWidths(4)
            ),
            new BorderStroke(
                WOOD_HIGHLIGHT,
                BorderStrokeStyle.SOLID,
                new CornerRadii(4),
                new BorderWidths(2, 2, 2, 2),
                new Insets(2)
            )
        );
    }

    /**
     * Create a title label with Old West styling.
     */
    public static Label createTitleLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 34));
        label.setTextFill(GOLD);
        label.setStyle(
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 2, 0, 2, 2);"
        );
        return label;
    }

    /**
     * Create a subtitle label.
     */
    public static Label createSubtitleLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font(FONT_FAMILY, FontWeight.NORMAL, 18));
        label.setTextFill(AGED_PAPER);
        return label;
    }

    /**
     * Create a heading label.
     */
    public static Label createHeadingLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 22));
        label.setTextFill(DUST);
        label.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 2, 0, 1, 1);");
        return label;
    }

    /**
     * Create body text label.
     */
    public static Label createBodyLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font(FONT_FAMILY, FontWeight.NORMAL, 13));
        label.setTextFill(AGED_PAPER);
        return label;
    }

    /**
     * Create a decorative divider line.
     */
    public static Region createDivider() {
        Region divider = new Region();
        divider.setPrefHeight(2);
        divider.setStyle("-fx-background-color: #8b7355;");
        return divider;
    }

    /**
     * Add wooden panel styling to a pane.
     */
    public static void styleAsWoodenPanel(Region pane) {
        pane.setBackground(createWoodenBackground());
        pane.setBorder(createWoodenBorder());
        pane.setStyle(
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.4), 8, 0, 2, 2);"
        );
    }

    /**
     * Add parchment/paper styling to a pane.
     */
    public static void styleAsParchment(Region pane) {
        pane.setBackground(createParchmentBackground());
        pane.setBorder(new Border(new BorderStroke(
            INK_BLACK,
            BorderStrokeStyle.SOLID,
            new CornerRadii(2),
            new BorderWidths(1)
        )));
        pane.setStyle(
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 4, 0, 2, 2);"
        );
    }
}
