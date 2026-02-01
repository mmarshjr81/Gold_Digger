package com.golddiggers.model;

/**
 * Base class for digging tools.
 * Affects energy cost and digging speed.
 */
public abstract class DiggingTool {
    protected String name;
    protected int cost;
    protected float efficiency;  // Higher = less energy, faster digging

    public DiggingTool(String name, int cost, float efficiency) {
        this.name = name;
        this.cost = cost;
        this.efficiency = efficiency;
    }

    public abstract String getDescription();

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

    @Override
    public String toString() {
        return name + " ($" + cost + ")";
    }
}
