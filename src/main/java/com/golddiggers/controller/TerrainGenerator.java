package com.golddiggers.controller;

import com.golddiggers.model.*;
import com.golddiggers.util.Config;
import java.util.Random;

/**
 * Generates procedural terrain with layered geology and gold deposits.
 */
public class TerrainGenerator {
    private Random random;

    public TerrainGenerator() {
        this.random = new Random();
    }

    public TerrainGenerator(long seed) {
        this.random = new Random(seed);
    }

    /**
     * Generate a new terrain grid with layers and gold deposits.
     */
    public TerrainGrid generate() {
        return generate(Config.CLAIM_WIDTH, Config.CLAIM_DEPTH);
    }

    /**
     * Generate a terrain grid with specified dimensions.
     */
    public TerrainGrid generate(int width, int depth) {
        TerrainGrid grid = new TerrainGrid(width, depth);

        // Layer 1: Gravel (below sky to GRAVEL_LAYER_END)
        fillLayer(grid, Config.SKY_HEIGHT, Config.GRAVEL_LAYER_END, TerrainType.GRAVEL);

        // Layer 2: Clay (GRAVEL_LAYER_END to CLAY_LAYER_END)
        fillLayer(grid, Config.GRAVEL_LAYER_END, Config.CLAY_LAYER_END, TerrainType.CLAY);

        // Layer 3: Bedrock (CLAY_LAYER_END to bottom)
        fillLayer(grid, Config.CLAY_LAYER_END, depth, TerrainType.BEDROCK);

        // Add variation at layer boundaries for realism
        addLayerVariation(grid, Config.GRAVEL_LAYER_END, TerrainType.GRAVEL, TerrainType.CLAY);
        addLayerVariation(grid, Config.CLAY_LAYER_END, TerrainType.CLAY, TerrainType.BEDROCK);

        // Place gold deposits
        placeGold(grid);

        return grid;
    }

    /**
     * Fill a horizontal layer with a specific terrain type.
     */
    private void fillLayer(TerrainGrid grid, int startY, int endY, TerrainType type) {
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = startY; y < endY && y < grid.getDepth(); y++) {
                TerrainCell cell = grid.getCell(x, y);
                if (cell != null) {
                    cell.setType(type);
                }
            }
        }
    }

    /**
     * Add natural variation at layer boundaries.
     * Makes the transition between layers look more organic.
     */
    private void addLayerVariation(TerrainGrid grid, int boundaryY, TerrainType topType, TerrainType bottomType) {
        for (int x = 0; x < grid.getWidth(); x++) {
            // Random ±2 tiles variation
            int variation = random.nextInt(5) - 2;  // -2 to +2
            int adjustedY = boundaryY + variation;

            if (adjustedY >= 0 && adjustedY < grid.getDepth()) {
                // Add some cells of the opposite type
                if (random.nextDouble() < 0.3) {  // 30% chance
                    TerrainCell cell = grid.getCell(x, adjustedY);
                    if (cell != null) {
                        cell.setType(random.nextBoolean() ? topType : bottomType);
                    }
                }
            }
        }
    }

    /**
     * Place gold deposits throughout the terrain.
     * More gold appears in the clay layer.
     */
    private void placeGold(TerrainGrid grid) {
        int goldCount = Config.MIN_GOLD_DEPOSITS +
                       random.nextInt(Config.MAX_GOLD_DEPOSITS - Config.MIN_GOLD_DEPOSITS + 1);

        for (int i = 0; i < goldCount; i++) {
            int x = random.nextInt(grid.getWidth());
            int y = Config.SKY_HEIGHT + random.nextInt(grid.getDepth() - Config.SKY_HEIGHT - 5); // Not in sky or too deep

            // Check if position already has gold
            if (grid.getGoldAt(x, y) != null) {
                continue;  // Skip this iteration
            }

            TerrainCell cell = grid.getCell(x, y);
            if (cell == null) continue;

            // More gold in clay layer
            if (cell.getType() == TerrainType.CLAY) {
                int amount = 10 + random.nextInt(21); // 10-30 oz
                grid.addGoldDeposit(new GoldDeposit(x, y, amount));
            }
            // Less gold in gravel
            else if (cell.getType() == TerrainType.GRAVEL && random.nextDouble() < 0.4) {
                int amount = 5 + random.nextInt(11); // 5-15 oz
                grid.addGoldDeposit(new GoldDeposit(x, y, amount));
            }
            // Rare gold in bedrock
            else if (cell.getType() == TerrainType.BEDROCK && random.nextDouble() < 0.1) {
                int amount = 15 + random.nextInt(26); // 15-40 oz (rare but valuable)
                grid.addGoldDeposit(new GoldDeposit(x, y, amount));
            }
        }
    }

    /**
     * Generate a claim with a random name.
     */
    public Claim generateClaim() {
        String name = generateClaimName();
        TerrainGrid terrain = generate();
        return new Claim(name, terrain);
    }

    /**
     * Generate a thematic claim name.
     */
    private String generateClaimName() {
        String[] prefixes = {"Sutter's", "Golden", "Lucky", "Rich", "Hidden", "Prospector's", "Fortune", "Eagle"};
        String[] suffixes = {"Ridge", "Creek", "Valley", "Gulch", "Mine", "Claim", "Diggings", "Point"};

        String prefix = prefixes[random.nextInt(prefixes.length)];
        String suffix = suffixes[random.nextInt(suffixes.length)];

        return prefix + " " + suffix;
    }
}
