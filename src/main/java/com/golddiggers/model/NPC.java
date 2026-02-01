package com.golddiggers.model;

import com.golddiggers.util.Config;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents an NPC competitor in the gold rush.
 * NPCs have simplified mechanics compared to the player.
 */
public class NPC {
    private String name;
    private int gold;
    private int totalGoldMined;

    // Separate tool slots
    private DiggingTool equippedDiggingTool;
    private RecoveryTool equippedRecoveryTool;

    private List<Claim> ownedClaims;

    // Gold inventory (mirrors Player pipeline)
    private int rawGold = 0;
    private int goldBars = 0;

    // AI personality traits
    private float aggression;       // 0-1, affects bidding behavior
    private float greed;            // 0-1, affects claim selection

    public NPC(String name) {
        this(name, 0.5f, 0.5f);  // Default moderate traits
    }

    public NPC(String name, float aggression, float greed) {
        this.name = name;
        this.gold = Config.NPC_START_GOLD;
        this.totalGoldMined = 0;

        // Start with basic tools
        this.equippedDiggingTool = new Shovel();
        this.equippedRecoveryTool = new GoldPan();

        this.ownedClaims = new ArrayList<>();
        this.aggression = aggression;
        this.greed = greed;
    }

    /**
     * Add gold to NPC's reserves.
     */
    public void addGold(int amount) {
        this.gold += amount;
        this.totalGoldMined += amount;
    }

    /**
     * Deduct gold from NPC.
     * @return True if NPC had enough gold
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
            equippedRecoveryTool = tool;
            return true;
        }
        return false;
    }

    /**
     * Add a claim to NPC's owned claims.
     */
    public void addClaim(Claim claim) {
        ownedClaims.add(claim);
    }

    /**
     * Store recovered gold as raw gold inventory.
     */
    public void addRawGold(int ounces) {
        this.rawGold += ounces;
    }

    public int getRawGold() {
        return rawGold;
    }

    public int getGoldBars() {
        return goldBars;
    }

    /**
     * Smelt all available raw gold into bars.
     * @return Number of bars created
     */
    public int smeltGold() {
        return smeltGold(rawGold / Config.BAR_SIZE_OZ);
    }

    /**
     * Smelt a specific number of bars from raw gold.
     * If NPC can't afford all bars, smells only what is affordable.
     * @param count Number of bars to smelt
     * @return Number of bars actually created
     */
    public int smeltGold(int count) {
        int maxBars = rawGold / Config.BAR_SIZE_OZ;
        int numBars = Math.min(count, maxBars);
        if (numBars <= 0) return 0;
        // Smelt only as many bars as we can afford
        int affordableBars = Math.min(numBars, gold / Config.SMELT_COST_PER_BAR);
        if (affordableBars <= 0) return 0;
        int smeltCost = affordableBars * Config.SMELT_COST_PER_BAR;
        gold -= smeltCost;
        rawGold -= affordableBars * Config.BAR_SIZE_OZ;
        goldBars += affordableBars;
        return affordableBars;
    }

    /**
     * Sell all raw gold at 80% market rate.
     * @return Revenue earned
     */
    public int sellRawGold() {
        int revenue = (int)(rawGold * Config.GOLD_PRICE_PER_OZ * Config.RAW_GOLD_SELL_RATE);
        this.gold += revenue;
        this.totalGoldMined += revenue;
        this.rawGold = 0;
        return revenue;
    }

    /**
     * Sell all gold bars at full market rate.
     * @return Revenue earned
     */
    public int sellGoldBars() {
        int revenue = goldBars * Config.BAR_SIZE_OZ * Config.GOLD_PRICE_PER_OZ;
        this.gold += revenue;
        this.totalGoldMined += revenue;
        this.goldBars = 0;
        return revenue;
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

    public List<Claim> getOwnedClaims() {
        return ownedClaims;
    }

    public float getAggression() {
        return aggression;
    }

    public void setAggression(float aggression) {
        this.aggression = aggression;
    }

    public float getGreed() {
        return greed;
    }

    public void setGreed(float greed) {
        this.greed = greed;
    }

    /**
     * Legacy method for compatibility.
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
        // For now, just deduct gold
        return deductGold(tool.getCost());
    }

    /**
     * Legacy setter for compatibility.
     * @deprecated Use setEquippedDiggingTool() or setEquippedRecoveryTool()
     */
    @Deprecated
    public void setEquippedTool(Tool tool) {
        // Do nothing - deprecated
    }
}
