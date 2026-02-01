package com.golddiggers.util;

/**
 * Game configuration constants and balance values.
 */
public class Config {
    // Terrain
    public static final int CLAIM_WIDTH = 100;
    public static final int CLAIM_DEPTH = 50;
    public static final int TILE_SIZE = 32;  // Doubled from 16 for larger graphics

    // Player
    public static final float MAX_ENERGY = 100f;
    public static final float ENERGY_REGEN = 2.0f;  // Energy regenerated per second

    // Mining
    public static final float BASE_ENERGY_COST = 5f;  // Halved from 10f for easier digging

    // Economy
    public static final int PLAYER_START_GOLD = 1000;
    public static final int NPC_START_GOLD = 1000;
    public static final int GOLD_PRICE_PER_OZ = 20;
    public static final int AUCTION_STARTING_BID = 100;
    public static final int BAR_SIZE_OZ = 100;
    public static final int SMELT_COST_PER_BAR = 25;
    public static final double RAW_GOLD_SELL_RATE = 0.8;

    // Game
    public static final int MAX_ROUNDS = 15;  // Continue until all claims are mined (15 total in 3x5 grid)
    public static final int MINING_TIME_LIMIT = 12000;  // 200 minutes in seconds (doubled from 100)

    // Terrain Generation
    public static final int SKY_HEIGHT = 5;          // AIR rows at top before ground starts
    public static final int GRAVEL_LAYER_END = 15;
    public static final int CLAY_LAYER_END = 35;
    public static final int MIN_GOLD_DEPOSITS = 120;  // Increased 500% (6x from 20)
    public static final int MAX_GOLD_DEPOSITS = 180;  // Increased 500% (6x from 30)

    // Window - will be set dynamically based on screen resolution
    public static int WINDOW_WIDTH = 1600;
    public static int WINDOW_HEIGHT = 1100;

    /**
     * Initialize window size based on screen resolution.
     * Should be called at application start.
     */
    public static void initializeWindowSize(double screenWidth, double screenHeight) {
        // Use 90% of screen size or our default, whichever is smaller
        WINDOW_WIDTH = (int)Math.min(screenWidth * 0.9, 1600);
        WINDOW_HEIGHT = (int)Math.min(screenHeight * 0.9, 1100);

        System.out.println("Screen size: " + (int)screenWidth + "x" + (int)screenHeight);
        System.out.println("Window size: " + WINDOW_WIDTH + "x" + WINDOW_HEIGHT);
    }

    private Config() {
        // Prevent instantiation
    }
}
