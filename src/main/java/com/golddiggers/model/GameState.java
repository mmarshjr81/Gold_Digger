package com.golddiggers.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Central game state containing player, NPCs, claims, and current round info.
 */
public class GameState {
    private Player player;
    private List<NPC> npcs;
    private int currentRound;
    private Claim currentClaim;         // Currently being mined
    private List<Claim> availableClaims; // Claims available for auction

    // Track all claim purchases across rounds
    private Map<Integer, ClaimPurchase> claimPurchaseHistory; // claim index -> purchase info

    // Track round results
    private List<RoundResult> roundResults; // Results for each round

    public GameState() {
        this.player = new Player("Player");
        this.npcs = new ArrayList<>();
        this.currentRound = 1;
        this.availableClaims = new ArrayList<>();
        this.claimPurchaseHistory = new HashMap<>();
        this.roundResults = new ArrayList<>();

        // Create NPC competitors with different personalities
        // NPC 1: Tycoon - Moderate aggression, high greed
        NPC tycoon = new NPC("Augustus Goldwell", 0.5f, 0.6f);
        this.npcs.add(tycoon);

        // NPC 2: Gambler - High aggression, moderate greed
        NPC gambler = new NPC("Wild Bill Henderson", 0.75f, 0.5f);
        this.npcs.add(gambler);
    }

    /**
     * Record a claim purchase.
     */
    public void recordClaimPurchase(int claimIndex, String buyerName, int price, int round) {
        claimPurchaseHistory.put(claimIndex, new ClaimPurchase(buyerName, price, round));
    }

    /**
     * Check if a claim has been purchased.
     */
    public boolean isClaimPurchased(int claimIndex) {
        return claimPurchaseHistory.containsKey(claimIndex);
    }

    /**
     * Get purchase info for a claim.
     */
    public ClaimPurchase getClaimPurchase(int claimIndex) {
        return claimPurchaseHistory.get(claimIndex);
    }

    /**
     * Record round results.
     */
    public void recordRoundResult(RoundResult result) {
        roundResults.add(result);
    }

    /**
     * Get all round results.
     */
    public List<RoundResult> getRoundResults() {
        return roundResults;
    }

    /**
     * Inner class to track claim purchases.
     */
    public static class ClaimPurchase {
        private String buyerName;
        private int price;
        private int round;

        public ClaimPurchase(String buyerName, int price, int round) {
            this.buyerName = buyerName;
            this.price = price;
            this.round = round;
        }

        public String getBuyerName() {
            return buyerName;
        }

        public int getPrice() {
            return price;
        }

        public int getRound() {
            return round;
        }
    }

    /**
     * Inner class to track round results.
     */
    public static class RoundResult {
        private int round;
        private String claimName;
        private String miner;
        private int claimCost;
        private int ouncesMined;
        private int ouncesRecovered;
        private int profit;

        public RoundResult(int round, String claimName, String miner, int claimCost,
                          int ouncesMined, int ouncesRecovered, int profit) {
            this.round = round;
            this.claimName = claimName;
            this.miner = miner;
            this.claimCost = claimCost;
            this.ouncesMined = ouncesMined;
            this.ouncesRecovered = ouncesRecovered;
            this.profit = profit;
        }

        public int getRound() { return round; }
        public String getClaimName() { return claimName; }
        public String getMiner() { return miner; }
        public int getClaimCost() { return claimCost; }
        public int getOuncesMined() { return ouncesMined; }
        public int getOuncesRecovered() { return ouncesRecovered; }
        public int getProfit() { return profit; }
    }

    /**
     * Start a new round.
     */
    public void nextRound() {
        currentRound++;
        currentClaim = null;
        // Don't clear available claims - they persist across rounds
        // Only purchased claims are blocked out
    }

    /**
     * Get the leaderboard sorted by total gold mined.
     */
    public List<String> getLeaderboard() {
        List<String> leaderboard = new ArrayList<>();

        // Add player
        leaderboard.add(player.getName() + ": $" + player.getTotalGoldMined());

        // Add NPCs
        for (NPC npc : npcs) {
            leaderboard.add(npc.getName() + ": $" + npc.getTotalGoldMined());
        }

        // Sort by total gold (descending)
        leaderboard.sort((a, b) -> {
            int goldA = Integer.parseInt(a.split("\\$")[1]);
            int goldB = Integer.parseInt(b.split("\\$")[1]);
            return goldB - goldA;
        });

        return leaderboard;
    }

    /**
     * Determine the winner based on total gold mined.
     */
    public String getWinner() {
        String winner = player.getName();
        int maxGold = player.getTotalGoldMined();

        for (NPC npc : npcs) {
            if (npc.getTotalGoldMined() > maxGold) {
                maxGold = npc.getTotalGoldMined();
                winner = npc.getName();
            }
        }

        return winner;
    }

    // Getters and Setters
    public Player getPlayer() {
        return player;
    }

    public List<NPC> getNpcs() {
        return npcs;
    }

    public int getCurrentRound() {
        return currentRound;
    }

    public void setCurrentRound(int round) {
        this.currentRound = round;
    }

    public Claim getCurrentClaim() {
        return currentClaim;
    }

    public void setCurrentClaim(Claim currentClaim) {
        this.currentClaim = currentClaim;
    }

    public List<Claim> getAvailableClaims() {
        return availableClaims;
    }

    public void setAvailableClaims(List<Claim> availableClaims) {
        this.availableClaims = availableClaims;
    }
}
