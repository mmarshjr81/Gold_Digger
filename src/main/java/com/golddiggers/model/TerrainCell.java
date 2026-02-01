package com.golddiggers.model;

/**
 * Represents a single cell in the terrain grid.
 * Tracks the terrain type, whether it's been excavated, and fog of war status.
 */
public class TerrainCell {
    private TerrainType type;
    private boolean excavated;
    private boolean revealed;

    public TerrainCell(TerrainType type) {
        this.type = type;
        this.excavated = false;
        this.revealed = false;
    }

    /**
     * @return The hardness of this cell based on terrain type
     */
    public float getHardness() {
        return type.getBaseHardness();
    }

    // Getters and Setters
    public TerrainType getType() {
        return type;
    }

    public void setType(TerrainType type) {
        this.type = type;
    }

    public boolean isExcavated() {
        return excavated;
    }

    public void setExcavated(boolean excavated) {
        this.excavated = excavated;
    }

    public boolean isRevealed() {
        return revealed;
    }

    public void setRevealed(boolean revealed) {
        this.revealed = revealed;
    }
}
