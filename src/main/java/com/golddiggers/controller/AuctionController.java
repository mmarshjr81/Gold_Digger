package com.golddiggers.controller;

import com.golddiggers.model.*;
import com.golddiggers.util.Config;
import java.util.List;

/**
 * Controls auction logic and NPC bidding.
 */
public class AuctionController {
    private GameState gameState;
    private NPCController npcController;
    private Claim currentClaim;
    private int currentBid;
    private String highBidder;

    public AuctionController(GameState gameState, NPCController npcController) {
        this.gameState = gameState;
        this.npcController = npcController;
        this.currentBid = 0;
        this.highBidder = null;
    }

    /**
     * Start an auction for a specific claim.
     */
    public void startAuction(Claim claim) {
        this.currentClaim = claim;
        this.currentBid = Config.AUCTION_STARTING_BID; // Fixed starting bid of $100
        this.highBidder = null;

        System.out.println("Auction started for: " + claim.getName());
        System.out.println("Estimated Value: $" + claim.getEstimatedValue());
        System.out.println("Starting Bid: $" + currentBid);
    }

    /**
     * Place a bid.
     */
    public boolean placeBid(String bidder, int amount) {
        // Validate bid
        if (amount <= currentBid) {
            System.out.println("Bid too low!");
            return false;
        }

        // Check if player has enough gold
        if (bidder.equals(gameState.getPlayer().getName())) {
            if (gameState.getPlayer().getGold() < amount) {
                System.out.println("Not enough gold!");
                return false;
            }
        }

        // Accept bid
        currentBid = amount;
        highBidder = bidder;

        System.out.println(bidder + " bid $" + amount);
        return true;
    }

    /**
     * Have NPCs potentially counter-bid (all NPCs get a chance).
     */
    public boolean npcCounterBid() {
        if (gameState.getNpcs().isEmpty()) {
            return false;
        }

        boolean anyBid = false;

        // Give each NPC a chance to counter-bid
        for (NPC npc : gameState.getNpcs()) {
            // Check if NPC should counter-bid
            if (npcController.shouldCounterBid(npc, currentBid, currentClaim)) {
                int npcBid = currentBid + 50 + (int)(Math.random() * 100); // Bid current + 50-150

                // Make sure NPC has enough gold
                if (npc.getGold() >= npcBid) {
                    currentBid = npcBid;
                    highBidder = npc.getName();
                    System.out.println(npc.getName() + " counter-bid $" + npcBid);
                    anyBid = true;
                    // Don't break - let other NPCs potentially counter-bid this new bid
                }
            }
        }

        return anyBid;
    }

    /**
     * Finish the auction and award the claim.
     */
    public AuctionResult finishAuction() {
        if (highBidder == null) {
            System.out.println("No bids - auction failed");
            return new AuctionResult(null, currentClaim, 0);
        }

        // Deduct gold from winner
        if (highBidder.equals(gameState.getPlayer().getName())) {
            gameState.getPlayer().deductGold(currentBid);
        } else {
            // NPC won
            for (NPC npc : gameState.getNpcs()) {
                if (npc.getName().equals(highBidder)) {
                    npc.deductGold(currentBid);
                    break;
                }
            }
        }

        System.out.println(highBidder + " won " + currentClaim.getName() + " for $" + currentBid);
        return new AuctionResult(highBidder, currentClaim, currentBid);
    }

    /**
     * Get minimum next bid.
     */
    public int getMinimumBid() {
        return currentBid + 50; // Minimum increment of $50
    }

    // Getters
    public Claim getCurrentClaim() {
        return currentClaim;
    }

    public int getCurrentBid() {
        return currentBid;
    }

    public String getHighBidder() {
        return highBidder;
    }

    /**
     * Result of an auction.
     */
    public static class AuctionResult {
        private final String winner;
        private final Claim claim;
        private final int finalBid;

        public AuctionResult(String winner, Claim claim, int finalBid) {
            this.winner = winner;
            this.claim = claim;
            this.finalBid = finalBid;
        }

        public String getWinner() {
            return winner;
        }

        public Claim getClaim() {
            return claim;
        }

        public int getFinalBid() {
            return finalBid;
        }
    }
}
