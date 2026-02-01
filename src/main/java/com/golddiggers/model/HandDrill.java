package com.golddiggers.model;

/**
 * Hand Drill - advanced digging tool.
 * Fastest digging with minimal energy cost.
 */
public class HandDrill extends DiggingTool {
    public HandDrill() {
        super("Hand Drill", 10000, 2.0f);
    }

    @Override
    public String getDescription() {
        return "Advanced digging tool. 2x efficiency - very fast, minimal energy.";
    }
}
