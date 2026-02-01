package com.golddiggers.model;

/**
 * Represents different types of terrain layers in the mining claim.
 * Each type has different hardness (mining difficulty) and color for rendering.
 */
public enum TerrainType {
    AIR(0.0f, "#87CEEB"),           // Sky blue - no mining cost
    GRAVEL(0.3f, "#A0826D"),        // Light brown - easy to mine
    CLAY(0.6f, "#D2691E"),          // Orange - moderate difficulty
    BEDROCK(1.0f, "#696969");       // Dark gray - hardest to mine

    private final float baseHardness;
    private final String hexColor;

    TerrainType(float baseHardness, String hexColor) {
        this.baseHardness = baseHardness;
        this.hexColor = hexColor;
    }

    /**
     * @return The base hardness value (0-1), affects energy cost for mining
     */
    public float getBaseHardness() {
        return baseHardness;
    }

    /**
     * @return Hex color code for rendering this terrain type
     */
    public String getHexColor() {
        return hexColor;
    }
}
