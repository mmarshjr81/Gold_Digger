package com.golddiggers.model;

/**
 * Rocker Box - faster digging, good gold recovery.
 * Mid-game upgrade that balances speed and extraction rate.
 */
public class RockerBox extends Tool {
    public RockerBox() {
        super("Rocker Box", 200, 1.5f, 0.85f, 100);
    }

    @Override
    public String getDescription() {
        return "Faster digging, good gold recovery. Mid-game upgrade.";
    }
}
