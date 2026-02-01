package com.golddiggers.model;

/**
 * Shovel - basic digging tool.
 * Standard efficiency for digging.
 */
public class Shovel extends DiggingTool {
    public Shovel() {
        super("Shovel", 0, 1.0f);  // Free starting tool
    }

    @Override
    public String getDescription() {
        return "Basic digging tool. Standard efficiency.";
    }
}
