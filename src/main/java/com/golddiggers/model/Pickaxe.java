package com.golddiggers.model;

/**
 * Pickaxe - improved digging tool.
 * Digs faster and uses less energy than a shovel.
 */
public class Pickaxe extends DiggingTool {
    public Pickaxe() {
        super("Pickaxe", 5000, 1.5f);
    }

    @Override
    public String getDescription() {
        return "Improved digging tool. 1.5x efficiency - faster digging, less energy.";
    }
}
