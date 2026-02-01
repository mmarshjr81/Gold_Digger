package com.golddiggers.model;

/**
 * Represents a gold deposit at a specific location in the terrain.
 */
public class GoldDeposit {
    private int x;
    private int y;
    private int amount;         // Ounces of gold
    private float richness;     // Quality multiplier (future use)

    public GoldDeposit(int x, int y, int amount) {
        this.x = x;
        this.y = y;
        this.amount = amount;
        this.richness = 1.0f;   // Default richness
    }

    public GoldDeposit(int x, int y, int amount, float richness) {
        this.x = x;
        this.y = y;
        this.amount = amount;
        this.richness = richness;
    }

    // Getters and Setters
    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public float getRichness() {
        return richness;
    }

    public void setRichness(float richness) {
        this.richness = richness;
    }
}
