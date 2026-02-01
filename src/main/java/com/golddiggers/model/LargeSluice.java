package com.golddiggers.model;

/**
 * Large Sluice - advanced recovery tool.
 * Recovers 90% of gold from deposits.
 */
public class LargeSluice extends RecoveryTool {
    public LargeSluice() {
        super("Large Sluice", 10000, 0.90f);
    }

    @Override
    public String getDescription() {
        return "Advanced recovery tool. Recovers 90% of gold from deposits.";
    }
}
