package com.golddiggers.view;

import com.golddiggers.model.*;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.Random;

/**
 * Renders terrain grid to JavaFX Canvas with tile-based rendering.
 * Optimized to only render visible tiles within camera viewport.
 */
public class TerrainRenderer {
    private static final int TILE_SIZE = 48;  // Scaled up 50% from 32
    private Random random = new Random();

    /**
     * Render the terrain grid with camera offset.
     * Only renders tiles visible in the viewport for performance.
     *
     * @param gc Graphics context
     * @param terrain Terrain grid to render
     * @param cameraX Camera X offset in pixels
     * @param cameraY Camera Y offset in pixels
     */
    public void render(GraphicsContext gc, TerrainGrid terrain, double cameraX, double cameraY) {
        double canvasWidth = gc.getCanvas().getWidth();
        double canvasHeight = gc.getCanvas().getHeight();

        // Calculate visible tile range
        int startX = Math.max(0, (int)(cameraX / TILE_SIZE));
        int endX = Math.min(terrain.getWidth(), (int)((cameraX + canvasWidth) / TILE_SIZE) + 1);
        int startY = Math.max(0, (int)(cameraY / TILE_SIZE));
        int endY = Math.min(terrain.getDepth(), (int)((cameraY + canvasHeight) / TILE_SIZE) + 1);

        // Render visible tiles
        for (int x = startX; x < endX; x++) {
            for (int y = startY; y < endY; y++) {
                TerrainCell cell = terrain.getCell(x, y);
                if (cell == null) continue;

                double screenX = x * TILE_SIZE - cameraX;
                double screenY = y * TILE_SIZE - cameraY;

                // Skip excavated cells (they're air/empty)
                if (cell.isExcavated()) {
                    continue;
                }

                // Render based on visibility
                if (!cell.isRevealed()) {
                    // Fog of war - black tiles
                    gc.setFill(Color.BLACK);
                    gc.fillRect(screenX, screenY, TILE_SIZE, TILE_SIZE);
                } else {
                    // Render terrain type
                    renderTerrainCell(gc, cell, screenX, screenY);

                    // Draw gold overlay if present
                    GoldDeposit deposit = terrain.getGoldAt(x, y);
                    if (deposit != null) {
                        renderGold(gc, deposit, screenX, screenY);
                    }
                }

                // Draw subtle grid lines for clarity (scaled)
                gc.setStroke(Color.rgb(0, 0, 0, 0.1));
                gc.setLineWidth(1.0);  // Doubled from 0.5 to 1.0
                gc.strokeRect(screenX, screenY, TILE_SIZE, TILE_SIZE);
            }
        }
    }

    /**
     * Render a single terrain cell based on its type.
     */
    private void renderTerrainCell(GraphicsContext gc, TerrainCell cell, double x, double y) {
        Color color = Color.web(cell.getType().getHexColor());
        gc.setFill(color);
        gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);

        // Add texture variation for visual interest
        addTerrainTexture(gc, cell.getType(), x, y);
    }

    /**
     * Add simple texture patterns to terrain for visual variety.
     */
    private void addTerrainTexture(GraphicsContext gc, TerrainType type, double x, double y) {
        // Use position-based seed for consistent textures per tile
        int seed = ((int)x * 73856093) ^ ((int)y * 19349663);
        random.setSeed(seed);

        switch (type) {
            case GRAVEL:
                // Small dots pattern with random placement (scaled 2x)
                gc.setFill(Color.rgb(0, 0, 0, 0.15));
                for (int i = 0; i < 8; i++) {  // More dots for larger tiles
                    double dotX = x + random.nextInt(TILE_SIZE - 4);
                    double dotY = y + random.nextInt(TILE_SIZE - 4);
                    gc.fillOval(dotX, dotY, 4, 4);  // Doubled from 2 to 4
                }
                // Color variation
                gc.setFill(Color.rgb(139, 90, 60, random.nextDouble() * 0.2));
                gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);
                break;

            case CLAY:
                // Horizontal wavy lines with slight variation (scaled 2x)
                gc.setFill(Color.rgb(0, 0, 0, 0.1));
                for (int i = 0; i < 5; i++) {  // More lines for larger tiles
                    int yPos = 6 + (i * 6);  // Doubled spacing
                    gc.fillRect(x, y + yPos, TILE_SIZE, 2);  // Doubled thickness
                }
                // Add some color variation
                gc.setFill(Color.rgb(184, 76, 24, random.nextDouble() * 0.15));
                gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);
                break;

            case BEDROCK:
                // Cracks pattern
                gc.setFill(Color.rgb(0, 0, 0, 0.3));
                gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);
                // Add some lighter specks (minerals) (scaled 2x)
                gc.setFill(Color.rgb(150, 150, 150, random.nextDouble() * 0.3));
                for (int i = 0; i < 4; i++) {  // More specks
                    double speckX = x + random.nextInt(TILE_SIZE - 2);
                    double speckY = y + random.nextInt(TILE_SIZE - 2);
                    gc.fillRect(speckX, speckY, 2, 2);  // Doubled from 1 to 2
                }
                break;

            case AIR:
                // No texture for air
                break;
        }
    }

    /**
     * Render gold deposit with prominent glowing indicator (scaled 2x).
     */
    private void renderGold(GraphicsContext gc, GoldDeposit deposit, double x, double y) {
        // Outer glow (pulsing effect)
        gc.setFill(Color.rgb(255, 215, 0, 0.3));
        gc.fillOval(x + 3, y + 3, 42, 42);

        // Middle glow
        gc.setFill(Color.rgb(255, 215, 0, 0.5));
        gc.fillOval(x + 9, y + 9, 30, 30);

        // Gold nugget (main)
        gc.setFill(Color.GOLD);
        gc.fillOval(x + 12, y + 12, 24, 24);

        // Highlight for shine
        gc.setFill(Color.rgb(255, 255, 200, 0.7));
        gc.fillOval(x + 15, y + 15, 12, 12);

        // Sparkle effect for larger deposits
        if (deposit.getAmount() > 20) {
            gc.setFill(Color.rgb(255, 255, 255, 0.8));
            // Star sparkle points
            gc.fillOval(x + 22, y + 6, 4, 4);   // Top
            gc.fillOval(x + 22, y + 38, 4, 4);  // Bottom
            gc.fillOval(x + 6, y + 22, 4, 4);   // Left
            gc.fillOval(x + 39, y + 22, 4, 4);  // Right
        }
    }

    /**
     * Render the sky/air above ground.
     */
    public void renderSky(GraphicsContext gc, double cameraY) {
        // Only render if camera can see above ground
        if (cameraY < 0) {
            gc.setFill(Color.web("#87CEEB")); // Sky blue
            gc.fillRect(0, 0, gc.getCanvas().getWidth(), -cameraY);
        }
    }

    public static int getTileSize() {
        return TILE_SIZE;
    }
}
