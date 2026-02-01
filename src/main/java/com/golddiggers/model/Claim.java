package com.golddiggers.model;

import com.golddiggers.util.Config;

/**
 * Represents a mining claim that can be auctioned and mined.
 */
public class Claim {
    private String name;
    private TerrainGrid terrain;
    private int estimatedValue;     // Purchase price (15% of actual value)
    private int actualValue;        // Total gold value on the claim
    private int timeLimit;          // Time allowed for mining (seconds)
    private int timeRemaining;      // Current time left

    public Claim(String name, TerrainGrid terrain) {
        this.name = name;
        this.terrain = terrain;
        this.actualValue = terrain.calculateTotalGoldValue();
        this.estimatedValue = calculateEstimate();
        this.timeLimit = Config.MINING_TIME_LIMIT;
        this.timeRemaining = timeLimit;
    }

    /**
     * Calculate the purchase price for the claim.
     * Set at 15% of the actual gold value on the claim.
     * This is what players pay to acquire the claim.
     */
    private int calculateEstimate() {
        return (int)(actualValue * 0.15);  // 15% of actual value
    }

    /**
     * Update the time remaining.
     * @param delta Time elapsed in seconds
     * @return True if time is still remaining
     */
    public boolean updateTime(float delta) {
        timeRemaining -= delta;
        return timeRemaining > 0;
    }

    /**
     * Check if the claim's time has expired.
     */
    public boolean isTimeExpired() {
        return timeRemaining <= 0;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public TerrainGrid getTerrain() {
        return terrain;
    }

    public int getEstimatedValue() {
        return estimatedValue;
    }

    public int getActualValue() {
        return actualValue;
    }

    public int getTimeLimit() {
        return timeLimit;
    }

    public int getTimeRemaining() {
        return timeRemaining;
    }

    public void setTimeRemaining(int timeRemaining) {
        this.timeRemaining = timeRemaining;
    }

    @Override
    public String toString() {
        return name + " (Est: $" + estimatedValue + ")";
    }
}
