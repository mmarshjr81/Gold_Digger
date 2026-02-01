package com.golddiggers.model;

import com.golddiggers.util.Config;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the player character with gold, energy, tools, and claims.
 */
public class Player {
    private String name;
    private int gold;
    private int totalGoldMined;      // Cumulative across all rounds (win condition)
    private float energy;
    private float maxEnergy;

    // Separate tool slots
    private DiggingTool equippedDiggingTool;
    private RecoveryTool equippedRecoveryTool;

    private List<DiggingTool> diggingInventory;
    private List<RecoveryTool> recoveryInventory;
    private List<Claim> ownedClaims;

    // Mining statistics for current round
    private int currentClaimCost;
    private int currentOuncesMined;      // Total ounces found
    private int currentOuncesRecovered;  // After recovery rate applied
    private int rawGold = 0;              // Unprocessed gold waiting to be sold
    private int goldBars = 0;             // Smelted gold bars ready to sell at bank


    public Player(String name) {
        this.name = name;
        this.gold = Config.PLAYER_START_GOLD;
        this.totalGoldMined = 0;
        this.energy = Config.MAX_ENERGY;
        this.maxEnergy = Config.MAX_ENERGY;
        this.diggingInventory = new ArrayList<>();
        this.recoveryInventory = new ArrayList<>();
        this.ownedClaims = new ArrayList<>();

        // Start with basic tools
        this.equippedDiggingTool = new Shovel();
        this.equippedRecoveryTool = new GoldPan();
        this.diggingInventory.add(equippedDiggingTool);
        this.recoveryInventory.add(equippedRecoveryTool);

        // Initialize stats
        resetRoundStats();
    }

    /**
     * Reset mining statistics for a new round.
     */
    public void resetRoundStats() {
        this.currentClaimCost = 0;
        this.currentOuncesMined = 0;
        this.currentOuncesRecovered = 0;
        // rawGold and goldBars are inventory - persist across rounds
    }

    /**
     * Set the cost of the current claim being mined.
     */
    public void setCurrentClaimCost(int cost) {
        this.currentClaimCost = cost;
    }

    /**
     * Record gold mined during current round.
     * @param ounces Total ounces found in deposit
     */
    public void recordGoldMined(int ounces) {
        this.currentOuncesMined += ounces;

        // Calculate recovered amount based on recovery tool
        int recovered = (int)(ounces * equippedRecoveryTool.getRecoveryRate());
        this.currentOuncesRecovered += recovered;

        // Store as raw gold (will be sold at Assay Office)
        this.rawGold += recovered;
    }

    /**
     * Get profit from current round.
     */
    public int getCurrentProfit() {
        return (currentOuncesRecovered * Config.GOLD_PRICE_PER_OZ) - currentClaimCost;
    }

    /**
     * Sell all raw gold at the Assay Office at 80% market rate.
     * @return Revenue earned from selling
     */
    public int sellRawGold() {
        return sellRawGold(rawGold);
    }

    /**
     * Sell a specific amount of raw gold at 80% market rate.
     * @param ounces Number of ounces to sell (clamped to available)
     * @return Revenue earned from selling
     */
    public int sellRawGold(int ounces) {
        int toSell = Math.min(ounces, rawGold);
        if (toSell <= 0) return 0;
        int revenue = (int)(toSell * Config.GOLD_PRICE_PER_OZ * Config.RAW_GOLD_SELL_RATE);
        this.gold += revenue;
        this.totalGoldMined += revenue;
        this.rawGold -= toSell;
        return revenue;
    }

    /**
     * Smelt raw gold into bars at the Assay Office.
     * Leftover gold below 100 oz stays as raw gold.
     * @return Number of bars created (0 if not enough gold or can't afford)
     */
    public int smeltGold() {
        return smeltGold(rawGold / Config.BAR_SIZE_OZ);
    }

    public int smeltGold(int count) {
        int maxBars = rawGold / Config.BAR_SIZE_OZ;
        int numBars = Math.min(count, maxBars);
        if (numBars <= 0) return 0;
        int smeltCost = numBars * Config.SMELT_COST_PER_BAR;
        if (gold < smeltCost) return 0;
        gold -= smeltCost;
        rawGold -= numBars * Config.BAR_SIZE_OZ;
        goldBars += numBars;
        return numBars;
    }

    /**
     * Sell all gold bars at the Bank at full market rate.
     * @return Revenue earned from selling bars
     */
    public int sellGoldBars() {
        return sellGoldBars(goldBars);
    }

    public int sellGoldBars(int count) {
        int numToSell = Math.min(count, goldBars);
        int revenue = numToSell * Config.BAR_SIZE_OZ * Config.GOLD_PRICE_PER_OZ;
        this.gold += revenue;
        this.totalGoldMined += revenue;
        this.goldBars -= numToSell;
        return revenue;
    }

    public int getRawGold() {
        return rawGold;
    }

    public int getGoldBars() {
        return goldBars;
    }

    /**
     * Consume energy for mining actions.
     * @param amount Energy to consume
     * @return True if player had enough energy
     */
    public boolean consumeEnergy(float amount) {
        if (energy >= amount) {
            energy -= amount;
            return true;
        }
        return false;
    }

    /**
     * Check if player has enough energy for an action.
     */
    public boolean hasEnergy(float amount) {
        return energy >= amount;
    }

    /**
     * Restore energy (for future power-ups or between rounds)
     */
    public void restoreEnergy(float amount) {
        energy = Math.min(maxEnergy, energy + amount);
    }

    /**
     * Add gold to player's current cash (without affecting mining stats).
     */
    public void addGold(int amount) {
        this.gold += amount;
        this.totalGoldMined += amount;
    }

    /**
     * Deduct gold (for purchases, auction bids, etc.)
     * @return True if player had enough gold
     */
    public boolean deductGold(int amount) {
        if (gold >= amount) {
            gold -= amount;
            return true;
        }
        return false;
    }

    /**
     * Purchase and equip a new digging tool.
     */
    public boolean purchaseDiggingTool(DiggingTool tool) {
        if (deductGold(tool.getCost())) {
            diggingInventory.add(tool);
            equippedDiggingTool = tool;
            return true;
        }
        return false;
    }

    /**
     * Purchase and equip a new recovery tool.
     */
    public boolean purchaseRecoveryTool(RecoveryTool tool) {
        if (deductGold(tool.getCost())) {
            recoveryInventory.add(tool);
            equippedRecoveryTool = tool;
            return true;
        }
        return false;
    }

    /**
     * Add a claim to owned claims.
     */
    public void addClaim(Claim claim) {
        ownedClaims.add(claim);
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public int getGold() {
        return gold;
    }

    public void setGold(int gold) {
        this.gold = gold;
    }

    public int getTotalGoldMined() {
        return totalGoldMined;
    }

    public float getEnergy() {
        return energy;
    }

    public void setEnergy(float energy) {
        this.energy = energy;
    }

    public float getMaxEnergy() {
        return maxEnergy;
    }

    public DiggingTool getEquippedDiggingTool() {
        return equippedDiggingTool;
    }

    public void setEquippedDiggingTool(DiggingTool tool) {
        this.equippedDiggingTool = tool;
    }

    public RecoveryTool getEquippedRecoveryTool() {
        return equippedRecoveryTool;
    }

    public void setEquippedRecoveryTool(RecoveryTool tool) {
        this.equippedRecoveryTool = tool;
    }

    public List<DiggingTool> getDiggingInventory() {
        return diggingInventory;
    }

    public List<RecoveryTool> getRecoveryInventory() {
        return recoveryInventory;
    }

    public List<Claim> getOwnedClaims() {
        return ownedClaims;
    }

    // Mining statistics getters
    public int getCurrentClaimCost() {
        return currentClaimCost;
    }

    public int getCurrentOuncesMined() {
        return currentOuncesMined;
    }

    public int getCurrentOuncesRecovered() {
        return currentOuncesRecovered;
    }

    /**
     * Legacy method for compatibility - returns digging tool.
     * @deprecated Use getEquippedDiggingTool() instead
     */
    @Deprecated
    public Tool getEquippedTool() {
        // Return a legacy Tool object for compatibility
        return new Tool("Legacy", 0, equippedDiggingTool.getEfficiency(),
                       equippedRecoveryTool.getRecoveryRate(), 100) {
            @Override
            public String getDescription() {
                return equippedDiggingTool.getDescription();
            }
        };
    }

    /**
     * Legacy method for compatibility.
     * @deprecated Use purchaseDiggingTool() or purchaseRecoveryTool()
     */
    @Deprecated
    public boolean purchaseTool(Tool tool) {
        // For now, assume it's a digging tool
        if (deductGold(tool.getCost())) {
            return true;
        }
        return false;
    }

    /**
     * Legacy method for compatibility.
     * @deprecated Use getDiggingInventory() or getRecoveryInventory()
     */
    @Deprecated
    public List<Tool> getInventory() {
        // Return empty list for compatibility
        return new ArrayList<>();
    }
}
