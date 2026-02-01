package com.golddiggers.controller;

import com.golddiggers.model.*;
import com.golddiggers.util.Config;

/**
 * Handles mining mechanics: digging, energy consumption, and gold extraction.
 */
public class MiningController {
    private Player player;
    private Claim currentClaim;

    public MiningController(Player player, Claim claim) {
        this.player = player;
        this.currentClaim = claim;
    }

    /**
     * Attempt to dig at the specified grid position.
     *
     * @param gridX Grid X coordinate
     * @param gridY Grid Y coordinate
     * @return Result of the dig attempt
     */
    public DigResult dig(int gridX, int gridY) {
        TerrainGrid terrain = currentClaim.getTerrain();
        TerrainCell cell = terrain.getCell(gridX, gridY);

        // Validation
        if (cell == null) {
            return new DigResult(false, "Out of bounds", 0, 0);
        }

        if (cell.isExcavated()) {
            return new DigResult(false, "Already excavated", 0, 0);
        }

        if (cell.getType() == TerrainType.AIR) {
            return new DigResult(false, "Nothing to dig", 0, 0);
        }

        // Calculate energy cost
        float energyCost = calculateEnergyCost(cell);

        // Check if player has enough energy
        if (!player.hasEnergy(energyCost)) {
            return new DigResult(false, "Not enough energy", 0, energyCost);
        }

        // Consume energy
        player.consumeEnergy(energyCost);

        // Excavate the cell
        cell.setExcavated(true);

        // Reveal adjacent cells (fog of war)
        revealAdjacentCells(terrain, gridX, gridY);

        // Check for gold
        int goldMined = extractGold(terrain, gridX, gridY);

        return new DigResult(true, "Success", goldMined, energyCost);
    }

    /**
     * Calculate energy cost based on terrain hardness and digging tool efficiency.
     */
    private float calculateEnergyCost(TerrainCell cell) {
        float baseEnergy = Config.BASE_ENERGY_COST;
        float hardness = cell.getHardness();
        float toolEfficiency = player.getEquippedDiggingTool().getEfficiency();

        // Higher hardness = more energy
        // Higher efficiency = less energy
        return baseEnergy * hardness / toolEfficiency;
    }

    /**
     * Extract gold from the cell if present.
     */
    private int extractGold(TerrainGrid terrain, int gridX, int gridY) {
        GoldDeposit deposit = terrain.getGoldAt(gridX, gridY);
        if (deposit == null) {
            return 0;
        }

        // Get raw gold amount (in ounces)
        int rawOunces = deposit.getAmount();

        // Record mining with recovery tool's rate
        player.recordGoldMined(rawOunces);

        // Remove deposit from terrain
        terrain.removeGold(gridX, gridY);

        // Return recovered amount for display
        int recoveredOunces = (int)(rawOunces * player.getEquippedRecoveryTool().getRecoveryRate());
        return recoveredOunces;
    }

    /**
     * Reveal cells adjacent to the dug cell (fog of war mechanic).
     */
    private void revealAdjacentCells(TerrainGrid terrain, int centerX, int centerY) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                int x = centerX + dx;
                int y = centerY + dy;

                TerrainCell cell = terrain.getCell(x, y);
                if (cell != null) {
                    cell.setRevealed(true);
                }
            }
        }
    }

    /**
     * Check if a grid position is adjacent to the miner's position.
     *
     * @param minerX Miner's grid X
     * @param minerY Miner's grid Y
     * @param targetX Target grid X
     * @param targetY Target grid Y
     * @return True if adjacent (including diagonals)
     */
    public boolean isAdjacent(int minerX, int minerY, int targetX, int targetY) {
        int dx = Math.abs(targetX - minerX);
        int dy = Math.abs(targetY - minerY);
        return dx <= 1 && dy <= 1 && !(dx == 0 && dy == 0);
    }

    /**
     * Check if the miner can move to a position (no solid terrain blocking).
     */
    public boolean canMoveTo(TerrainGrid terrain, int gridX, int gridY) {
        TerrainCell cell = terrain.getCell(gridX, gridY);
        if (cell == null) {
            return false;  // Out of bounds
        }

        // Can move to air or excavated cells
        return cell.getType() == TerrainType.AIR || cell.isExcavated();
    }

    /**
     * Update the mining timer.
     *
     * @param deltaTime Time elapsed in seconds
     * @return True if time is still remaining
     */
    public boolean updateTime(float deltaTime) {
        return currentClaim.updateTime(deltaTime);
    }

    // Getters
    public Player getPlayer() {
        return player;
    }

    public Claim getCurrentClaim() {
        return currentClaim;
    }

    /**
     * Result of a dig attempt.
     */
    public static class DigResult {
        private final boolean success;
        private final String message;
        private final int goldMined;
        private final float energyCost;

        public DigResult(boolean success, String message, int goldMined, float energyCost) {
            this.success = success;
            this.message = message;
            this.goldMined = goldMined;
            this.energyCost = energyCost;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public int getGoldMined() {
            return goldMined;
        }

        public float getEnergyCost() {
            return energyCost;
        }
    }
}
