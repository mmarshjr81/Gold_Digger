package com.golddiggers.model;

/**
 * Gold Pan - slower but extracts gold more efficiently.
 * Good for players who prefer careful, high-recovery mining.
 */
public class Pan extends Tool {
    public Pan() {
        super("Gold Pan", 30, 0.6f, 0.95f, 150);
    }

    @Override
    public String getDescription() {
        return "Slower but extracts gold more efficiently. 95% recovery rate.";
    }
}
