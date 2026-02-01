package com.golddiggers.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents the 2D grid of terrain for a mining claim.
 * Uses a grid-based system where [0][0] is top-left, y increases downward.
 */
public class TerrainGrid {
    private final int width;
    private final int depth;
    private final int tileSize;

    private TerrainCell[][] cells;
    private Map<String, GoldDeposit> goldDeposits;  // Key: "x,y"

    public TerrainGrid(int width, int depth) {
        this(width, depth, 16);  // Default 16x16 pixel tiles
    }

    public TerrainGrid(int width, int depth, int tileSize) {
        this.width = width;
        this.depth = depth;
        this.tileSize = tileSize;

        // Initialize grid with AIR
        this.cells = new TerrainCell[width][depth];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < depth; y++) {
                cells[x][y] = new TerrainCell(TerrainType.AIR);
            }
        }

        this.goldDeposits = new HashMap<>();
    }

    /**
     * Get the terrain cell at the specified grid coordinates.
     * @param x Grid x coordinate
     * @param y Grid y coordinate (0 = surface, increases downward)
     * @return The terrain cell, or null if out of bounds
     */
    public TerrainCell getCell(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= depth) {
            return null;
        }
        return cells[x][y];
    }

    /**
     * Get the gold deposit at the specified location, if any.
     * @param x Grid x coordinate
     * @param y Grid y coordinate
     * @return The gold deposit, or null if none exists
     */
    public GoldDeposit getGoldAt(int x, int y) {
        return goldDeposits.get(makeKey(x, y));
    }

    /**
     * Add a gold deposit at the specified location.
     */
    public void addGoldDeposit(GoldDeposit deposit) {
        goldDeposits.put(makeKey(deposit.getX(), deposit.getY()), deposit);
    }

    /**
     * Remove the gold deposit at the specified location.
     */
    public void removeGold(int x, int y) {
        goldDeposits.remove(makeKey(x, y));
    }

    /**
     * Get all gold deposits in the terrain.
     */
    public List<GoldDeposit> getAllGoldDeposits() {
        return new ArrayList<>(goldDeposits.values());
    }

    /**
     * Calculate the total actual value of all gold in this terrain.
     */
    public int calculateTotalGoldValue() {
        return goldDeposits.values().stream()
                .mapToInt(GoldDeposit::getAmount)
                .sum();
    }

    private String makeKey(int x, int y) {
        return x + "," + y;
    }

    // Getters
    public int getWidth() {
        return width;
    }

    public int getDepth() {
        return depth;
    }

    public int getTileSize() {
        return tileSize;
    }
}
