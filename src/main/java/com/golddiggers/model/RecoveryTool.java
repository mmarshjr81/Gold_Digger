package com.golddiggers.model;

/**
 * Base class for recovery tools.
 * Determines how much gold is recovered from each deposit.
 */
public abstract class RecoveryTool {
    protected String name;
    protected int cost;
    protected float recoveryRate;  // Percentage of gold recovered (0.0 to 1.0)

    public RecoveryTool(String name, int cost, float recoveryRate) {
        this.name = name;
        this.cost = cost;
        this.recoveryRate = recoveryRate;
    }

    public abstract String getDescription();

    // Getters
    public String getName() {
        return name;
    }

    public int getCost() {
        return cost;
    }

    public float getRecoveryRate() {
        return recoveryRate;
    }

    @Override
    public String toString() {
        return name + " ($" + cost + ")";
    }
}
