package com.golddiggers.controller;

import com.golddiggers.model.*;
import com.golddiggers.util.Config;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controls NPC behavior across all game phases.
 * Implements simple AI for town decisions and mining simulation.
 */
public class NPCController {
    private List<NPC> npcs;

    public NPCController(List<NPC> npcs) {
        this.npcs = npcs;
    }

    /**
     * Execute town phase for all NPCs.
     * NPCs may buy tools if they have enough gold.
     */
    public void executeTownPhase() {
        for (NPC npc : npcs) {
            // Upgrade digging tools (cost + $500 cushion for next claim bid)
            if (npc.getGold() >= 10500 && npc.getEquippedDiggingTool() instanceof Pickaxe) {
                HandDrill drill = new HandDrill();
                if (npc.purchaseDiggingTool(drill)) {
                    System.out.println(npc.getName() + " upgraded to Hand Drill!");
                }
            } else if (npc.getGold() >= 5500 && npc.getEquippedDiggingTool() instanceof Shovel) {
                Pickaxe pickaxe = new Pickaxe();
                if (npc.purchaseDiggingTool(pickaxe)) {
                    System.out.println(npc.getName() + " upgraded to Pickaxe!");
                }
            }

            // Upgrade recovery tools (cost + $500 cushion for next claim bid)
            if (npc.getGold() >= 10500 && npc.getEquippedRecoveryTool() instanceof SmallSluice) {
                LargeSluice largeSluice = new LargeSluice();
                if (npc.purchaseRecoveryTool(largeSluice)) {
                    System.out.println(npc.getName() + " upgraded to Large Sluice!");
                }
            } else if (npc.getGold() >= 5500 && npc.getEquippedRecoveryTool() instanceof GoldPan) {
                SmallSluice smallSluice = new SmallSluice();
                if (npc.purchaseRecoveryTool(smallSluice)) {
                    System.out.println(npc.getName() + " upgraded to Small Sluice!");
                }
            }
        }
    }

    /**
     * Calculate how much an NPC is willing to bid on a claim.
     * Based on estimated value and NPC's personality (aggression, greed).
     *
     * @param npc The NPC making the bid
     * @param claim The claim being bid on
     * @return Bid amount
     */
    public int calculateNPCBid(NPC npc, Claim claim) {
        int estimatedValue = claim.getEstimatedValue();
        int availableGold = npc.getGold();

        // Base bid: 50-70% of estimated value
        double bidRatio = 0.5 + (npc.getAggression() * 0.2); // 0.5 to 0.7
        int maxBid = (int)(estimatedValue * bidRatio);

        // Don't bid more than 40% of available gold
        maxBid = Math.min(maxBid, (int)(availableGold * 0.4));

        // Add some randomness (±10%)
        double variance = 0.9 + (Math.random() * 0.2);
        maxBid = (int)(maxBid * variance);

        return Math.max(0, maxBid);
    }

    /**
     * Determine if NPC should counter-bid in an auction.
     *
     * @param npc The NPC
     * @param currentBid Current high bid
     * @param claim The claim being bid on
     * @return True if NPC should counter-bid
     */
    public boolean shouldCounterBid(NPC npc, int currentBid, Claim claim) {
        // Can't bid if not enough gold
        if (npc.getGold() < currentBid + 50) {
            return false;
        }

        // Calculate max willing to pay
        int maxBid = calculateNPCBid(npc, claim);

        // Counter-bid if current bid is still below max
        // Factor in aggression (more aggressive = more likely to bid)
        return currentBid < maxBid && Math.random() < (0.5 + npc.getAggression() * 0.3);
    }

    /**
     * Execute mining phase for all NPCs.
     * Simulates NPC mining without visualization.
     */
    public void executeMiningPhase(GameState gameState) {
        for (NPC npc : npcs) {
            // Only mine if NPC owns claims
            if (npc.getOwnedClaims().isEmpty()) {
                continue;
            }

            // Get the most recent claim
            Claim claim = npc.getOwnedClaims().get(npc.getOwnedClaims().size() - 1);

            int claimCost = claim.getEstimatedValue();

            // Energy-constrained mining with deposit-aware search pattern.
            // NPCs dig down columns toward actual gold deposits, paying energy
            // only for the terrain above each deposit (same cost formula as player).
            float totalEnergy = Config.MAX_ENERGY + Config.ENERGY_REGEN * 300f;
            float toolEfficiency = npc.getEquippedDiggingTool().getEfficiency();

            // Get actual deposits sorted by depth — mine shallowest first
            List<GoldDeposit> deposits = new ArrayList<>(claim.getTerrain().getAllGoldDeposits());
            deposits.sort((a, b) -> Integer.compare(a.getY(), b.getY()));

            // Simulate column-based mining: track how deep each column has been dug
            Map<Integer, Integer> columnDepth = new HashMap<>();
            float energyRemaining = totalEnergy;
            int ouncesMined = 0;

            for (GoldDeposit deposit : deposits) {
                int colX = deposit.getX();
                int startY = columnDepth.getOrDefault(colX, Config.SKY_HEIGHT);
                if (deposit.getY() < startY) continue;

                // Energy to dig from current column depth down to this deposit
                float costToReach = calculateDigCost(startY, deposit.getY(), toolEfficiency);
                if (energyRemaining >= costToReach) {
                    ouncesMined += deposit.getAmount();
                    energyRemaining -= costToReach;
                    columnDepth.put(colX, deposit.getY() + 1);
                }
                // Don't break — a deeper deposit in an already-started column
                // may be cheaper to reach than starting a new one
            }

            // Apply base extraction efficiency
            ouncesMined = (int)(ouncesMined * 0.7256f);

            // Apply recovery rate from recovery tool
            float recoveryRate = npc.getEquippedRecoveryTool().getRecoveryRate();
            int ouncesRecovered = (int)(ouncesMined * recoveryRate);

            // Process gold through smelt/sell pipeline (same as player)
            int goldBefore = npc.getGold();
            npc.addRawGold(ouncesRecovered);
            npc.smeltGold();
            npc.sellGoldBars();
            npc.sellRawGold();
            int goldMined = npc.getGold() - goldBefore;

            // Calculate profit
            int profit = goldMined - claimCost;

            // Record round result
            GameState.RoundResult result = new GameState.RoundResult(
                gameState.getCurrentRound(),
                claim.getName(),
                npc.getName(),
                claimCost,
                ouncesMined,
                ouncesRecovered,
                profit
            );
            gameState.recordRoundResult(result);

            System.out.println(npc.getName() + " mined " + ouncesRecovered + " oz ($" + goldMined + ") from " + claim.getName());
        }
    }

    /**
     * Calculate energy cost to dig a column from fromY down to toY.
     * Uses the same per-tile formula as the player: BASE_ENERGY_COST * hardness / toolEfficiency.
     */
    private float calculateDigCost(int fromY, int toY, float toolEfficiency) {
        float cost = 0;
        for (int y = fromY; y <= toY; y++) {
            float hardness;
            if (y < Config.GRAVEL_LAYER_END) {
                hardness = TerrainType.GRAVEL.getBaseHardness();
            } else if (y < Config.CLAY_LAYER_END) {
                hardness = TerrainType.CLAY.getBaseHardness();
            } else {
                hardness = TerrainType.BEDROCK.getBaseHardness();
            }
            cost += Config.BASE_ENERGY_COST * hardness / toolEfficiency;
        }
        return cost;
    }

    /**
     * Select which claim an NPC prefers at auction.
     * Based on estimated value and greed.
     *
     * @param npc The NPC
     * @param claims Available claims
     * @return Preferred claim (or null if none)
     */
    public Claim selectPreferredClaim(NPC npc, List<Claim> claims) {
        if (claims.isEmpty()) {
            return null;
        }

        // Simple AI: Pick highest estimated value
        // (In future, could factor in greed for risk/reward)
        Claim bestClaim = claims.get(0);
        int bestValue = bestClaim.getEstimatedValue();

        for (Claim claim : claims) {
            if (claim.getEstimatedValue() > bestValue) {
                bestClaim = claim;
                bestValue = claim.getEstimatedValue();
            }
        }

        return bestClaim;
    }

    // Getters
    public List<NPC> getNpcs() {
        return npcs;
    }
}
