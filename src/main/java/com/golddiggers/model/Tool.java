package com.golddiggers.model;

/**
 * Abstract base class for mining tools.
 * Each tool has different efficiency (mining speed) and extraction rate (gold recovery).
 */
public abstract class Tool {
    protected String name;
    protected int cost;
    protected float efficiency;         // 1.0 = baseline mining speed
    protected float extractionRate;     // 0.7 = 70% gold recovery, 30% loss
    protected int durability;           // Not used in MVP
    protected int currentDurability;

    public Tool(String name, int cost, float efficiency, float extractionRate, int durability) {
        this.name = name;
        this.cost = cost;
        this.efficiency = efficiency;
        this.extractionRate = extractionRate;
        this.durability = durability;
        this.currentDurability = durability;
    }

    /**
     * @return Description of this tool for UI display
     */
    public abstract String getDescription();

    /**
     * Degrade the tool with use (not implemented in MVP)
     */
    public void degrade() {
        // Future: reduce currentDurability
    }

    /**
     * @return True if the tool is broken and needs replacement
     */
    public boolean isBroken() {
        return currentDurability <= 0;
    }

    // Getters
    public String getName() {
        return name;
    }

    public int getCost() {
        return cost;
    }

    public float getEfficiency() {
        return efficiency;
    }

    public float getExtractionRate() {
        return extractionRate;
    }

    public int getDurability() {
        return durability;
    }

    public int getCurrentDurability() {
        return currentDurability;
    }

    @Override
    public String toString() {
        return name + " ($" + cost + ")";
    }
}
