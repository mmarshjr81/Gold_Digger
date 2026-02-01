package com.golddiggers.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Renders the miner character sprite.
 * Uses simple colored shapes as placeholder until sprites are added.
 */
public class MinerSprite {
    private static final int TILE_SIZE = 48;  // Scaled up 50% from 32
    private static final int SPRITE_SIZE = 28;  // Doubled from 14 for larger graphics

    private double animationTimer = 0;
    private boolean isDigging = false;

    /**
     * Render the miner at the specified screen position.
     *
     * @param gc Graphics context
     * @param screenX Screen X position (already camera-adjusted)
     * @param screenY Screen Y position (already camera-adjusted)
     */
    public void render(GraphicsContext gc, double screenX, double screenY) {
        // Center sprite in tile
        double offsetX = screenX + (TILE_SIZE - SPRITE_SIZE) / 2.0;
        double offsetY = screenY + (TILE_SIZE - SPRITE_SIZE) / 2.0;

        if (isDigging) {
            renderDiggingAnimation(gc, offsetX, offsetY);
        } else {
            renderIdle(gc, offsetX, offsetY);
        }
    }

    /**
     * Render idle miner sprite (scaled 2x).
     */
    private void renderIdle(GraphicsContext gc, double x, double y) {
        // Head (beige circle)
        gc.setFill(Color.rgb(235, 200, 170));
        gc.fillOval(x + 6, y + 4, 16, 16);  // Doubled all values

        // Hat (brown)
        gc.setFill(Color.rgb(139, 90, 43));
        gc.fillRect(x + 4, y + 2, 20, 6);   // Doubled all values
        gc.fillRect(x + 8, y - 2, 12, 6);   // Doubled all values

        // Body (blue shirt)
        gc.setFill(Color.rgb(70, 130, 180));
        gc.fillRect(x + 6, y + 18, 16, 10);  // Doubled all values

        // Legs (brown pants)
        gc.setFill(Color.rgb(101, 67, 33));
        gc.fillRect(x + 6, y + 26, 6, 6);   // Doubled all values
        gc.fillRect(x + 16, y + 26, 6, 6);  // Doubled all values

        // Outline
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1.0);  // Doubled from 0.5
        gc.strokeOval(x + 6, y + 4, 16, 16);  // Doubled all values
    }

    /**
     * Render digging animation with tool swing (scaled 2x).
     */
    private void renderDiggingAnimation(GraphicsContext gc, double x, double y) {
        // Render miner
        renderIdle(gc, x, y);

        // Tool (pickaxe/shovel) - animate swinging
        double swingAngle = Math.sin(animationTimer * 8) * 30; // Oscillate ±30 degrees

        gc.save();
        gc.translate(x + 14, y + 20);  // Doubled from 7, 10
        gc.rotate(swingAngle);

        // Tool handle (brown)
        gc.setFill(Color.rgb(139, 90, 43));
        gc.fillRect(-2, 0, 4, 16);  // Doubled all values

        // Tool head (gray)
        gc.setFill(Color.GRAY);
        gc.fillRect(-6, 14, 12, 6);  // Doubled all values

        gc.restore();
    }

    /**
     * Update animation state.
     *
     * @param deltaTime Time since last update in seconds
     */
    public void update(double deltaTime) {
        if (isDigging) {
            animationTimer += deltaTime;
        } else {
            animationTimer = 0;
        }
    }

    /**
     * Start digging animation.
     */
    public void startDigging() {
        this.isDigging = true;
        this.animationTimer = 0;
    }

    /**
     * Stop digging animation.
     */
    public void stopDigging() {
        this.isDigging = false;
        this.animationTimer = 0;
    }

    public boolean isDigging() {
        return isDigging;
    }
}
