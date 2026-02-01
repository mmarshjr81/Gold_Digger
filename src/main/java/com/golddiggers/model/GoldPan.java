package com.golddiggers.model;

/**
 * Gold Pan - basic recovery tool.
 * Recovers 60% of gold from deposits.
 */
public class GoldPan extends RecoveryTool {
    public GoldPan() {
        super("Gold Pan", 50, 0.60f);
    }

    @Override
    public String getDescription() {
        return "Basic recovery tool. Recovers 60% of gold from deposits.";
    }
}
