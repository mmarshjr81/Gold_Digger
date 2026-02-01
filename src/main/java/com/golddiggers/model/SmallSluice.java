package com.golddiggers.model;

/**
 * Small Sluice - improved recovery tool.
 * Recovers 75% of gold from deposits.
 */
public class SmallSluice extends RecoveryTool {
    public SmallSluice() {
        super("Small Sluice", 5000, 0.75f);
    }

    @Override
    public String getDescription() {
        return "Improved recovery tool. Recovers 75% of gold from deposits.";
    }
}
