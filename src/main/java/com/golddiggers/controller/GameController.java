package com.golddiggers.controller;

import com.golddiggers.model.*;
import com.golddiggers.util.SoundManager;
import com.golddiggers.view.*;
import javafx.stage.Stage;

/**
 * Main game controller that manages phases and transitions.
 * Orchestrates the game loop: Town → Auction → Mining → Evaluation → Repeat
 */
public class GameController {
    public enum Phase {
        TOWN,           // Visit store, buy tools
        AUCTION,        // Bid on claims
        MINING,         // Extract gold
        EVALUATION,     // See results, leaderboard
        GAME_OVER       // Final winner display
    }

    private Stage stage;
    private GameState gameState;
    private Phase currentPhase;
    private TerrainGenerator terrainGenerator;
    private NPCController npcController;

    // Current views
    private TownView townView;
    private AuctionView auctionView;
    private MiningView miningView;
    private EvaluationView evaluationView;

    // Current round data
    private Claim currentClaim;

    public GameController(Stage stage) {
        this.stage = stage;
        this.gameState = new GameState();
        this.terrainGenerator = new TerrainGenerator();
        this.npcController = new NPCController(gameState.getNpcs());
        this.currentPhase = Phase.TOWN;

        // Start the game
        startNewGame();
    }

    /**
     * Start a new game from the beginning.
     */
    public void startNewGame() {
        System.out.println("\n=== Starting New Game ===");
        System.out.println("Round: " + gameState.getCurrentRound() + " of " + com.golddiggers.util.Config.MAX_ROUNDS);
        transitionTo(Phase.TOWN);
    }

    /**
     * Transition to a new game phase.
     */
    public void transitionTo(Phase newPhase) {
        System.out.println("Transitioning to: " + newPhase);
        currentPhase = newPhase;

        // Clean up previous view
        cleanupCurrentView();

        switch (newPhase) {
            case TOWN -> showTownPhase();
            case AUCTION -> showAuctionPhase();
            case MINING -> showMiningPhase();
            case EVALUATION -> showEvaluationPhase();
            case GAME_OVER -> showGameOver();
        }
    }

    /**
     * Show the town phase.
     */
    private void showTownPhase() {
        System.out.println("\n=== TOWN PHASE ===");
        System.out.println("Player Gold: $" + gameState.getPlayer().getGold());

        // Play town music
        SoundManager.playMusic("town_theme.mp3");

        // NPC executes town phase (buy tools if needed)
        npcController.executeTownPhase();

        // Create and show town view
        townView = new TownView(gameState.getPlayer(), this);
        stage.setScene(townView.getScene());
    }

    /**
     * Show the auction phase.
     */
    private void showAuctionPhase() {
        System.out.println("\n=== AUCTION PHASE ===");

        // Play auction music
        SoundManager.playMusic("auction_theme.mp3");

        // Generate claims for auction
        generateClaimsForAuction();

        // Create and show auction view
        auctionView = new AuctionView(gameState, this);
        stage.setScene(auctionView.getScene());
    }

    /**
     * Generate claims for the auction.
     * Only generates on first round - subsequent rounds use persistent grid.
     */
    private void generateClaimsForAuction() {
        // Only generate claims on the first round
        if (gameState.getCurrentRound() == 1) {
            gameState.getAvailableClaims().clear();

            // Generate 15 claims for 3x5 grid
            for (int i = 0; i < 15; i++) {
                Claim claim = terrainGenerator.generateClaim();
                gameState.getAvailableClaims().add(claim);
            }

            System.out.println("Generated " + gameState.getAvailableClaims().size() + " claims for auction");
        } else {
            System.out.println("Using persistent claim grid (" + gameState.getAvailableClaims().size() + " claims available)");
        }
    }

    /**
     * Show the mining phase.
     */
    private void showMiningPhase() {
        System.out.println("\n=== MINING PHASE ===");
        System.out.println("Mining claim: " + currentClaim.getName());

        // Play mining music
        SoundManager.playMusic("mining_theme.mp3");

        // Reset player energy and stats for new claim
        gameState.getPlayer().setEnergy(gameState.getPlayer().getMaxEnergy());
        gameState.getPlayer().resetRoundStats();
        gameState.getPlayer().setCurrentClaimCost(currentClaim.getEstimatedValue());

        // Create and show mining view (pass this controller for callbacks)
        miningView = new MiningView(gameState.getPlayer(), currentClaim, this);
        stage.setScene(miningView.getScene());

        // NPC mines their claim (simulated)
        npcController.executeMiningPhase(gameState);
    }

    /**
     * Show the evaluation phase.
     */
    private void showEvaluationPhase() {
        System.out.println("\n=== EVALUATION PHASE ===");

        // Play town music for evaluation
        SoundManager.playMusic("town_theme.mp3");

        // Create and show evaluation view
        evaluationView = new EvaluationView(gameState, this, false);
        stage.setScene(evaluationView.getScene());
    }

    /**
     * Show the game over screen.
     */
    private void showGameOver() {
        System.out.println("\n=== GAME OVER ===");
        System.out.println("Winner: " + gameState.getWinner());
        System.out.println("\nFinal Standings:");
        for (String entry : gameState.getLeaderboard()) {
            System.out.println("  " + entry);
        }

        // Auto-sell all player gold before final tally
        Player player = gameState.getPlayer();
        player.smeltGold();
        player.sellGoldBars();
        player.sellRawGold();

        // Play menu music for game over
        SoundManager.playMusic("menu_theme.mp3");

        // Show final evaluation view
        evaluationView = new EvaluationView(gameState, this, true);
        stage.setScene(evaluationView.getScene());
    }

    /**
     * Called when town phase is complete.
     */
    public void onTownPhaseComplete() {
        transitionTo(Phase.AUCTION);
    }

    /**
     * Called when a claim is won at auction.
     */
    public void onClaimWon(Claim claim, String winner) {
        System.out.println(winner + " won " + claim.getName() + " for $" + claim.getEstimatedValue());

        if (winner.equals(gameState.getPlayer().getName())) {
            // Player won - go to mining
            this.currentClaim = claim;
            gameState.setCurrentClaim(claim);
            gameState.getPlayer().addClaim(claim);
            transitionTo(Phase.MINING);
        } else {
            // NPC won - skip to next round
            System.out.println("NPC won the auction. Moving to next round...");
            gameState.getNpcs().get(0).addClaim(claim);
            onMiningPhaseComplete();
        }
    }

    /**
     * Called when mining phase is complete.
     */
    public void onMiningPhaseComplete() {
        transitionTo(Phase.EVALUATION);
    }

    /**
     * Called when evaluation phase is complete.
     */
    public void onEvaluationComplete() {
        // Check if game is over (all 25 claims purchased)
        int totalClaims = gameState.getAvailableClaims().size();
        int purchasedClaims = 0;
        for (int i = 0; i < totalClaims; i++) {
            if (gameState.isClaimPurchased(i)) {
                purchasedClaims++;
            }
        }

        if (purchasedClaims >= totalClaims) {
            // All claims are purchased - game over
            transitionTo(Phase.GAME_OVER);
        } else {
            // Next round - NPCs execute town phase automatically
            gameState.nextRound();
            System.out.println("\n=== Round " + gameState.getCurrentRound() + " (" + purchasedClaims + "/" + totalClaims + " claims purchased) ===");

            // Execute NPC town phase (buy tools if needed)
            npcController.executeTownPhase();

            // Go directly to auction (skip town view for faster gameplay)
            transitionTo(Phase.AUCTION);
        }
    }

    /**
     * Called when player chooses to go to town after evaluation.
     */
    public void onGoToTown() {
        // Check if game is over (all 25 claims purchased)
        int totalClaims = gameState.getAvailableClaims().size();
        int purchasedClaims = 0;
        for (int i = 0; i < totalClaims; i++) {
            if (gameState.isClaimPurchased(i)) {
                purchasedClaims++;
            }
        }

        if (purchasedClaims >= totalClaims) {
            // All claims are purchased - game over
            transitionTo(Phase.GAME_OVER);
        } else {
            // Next round - go to town first
            gameState.nextRound();
            System.out.println("\n=== Round " + gameState.getCurrentRound() + " (" + purchasedClaims + "/" + totalClaims + " claims purchased) ===");

            // Execute NPC town phase (buy tools if needed)
            npcController.executeTownPhase();

            // Show town view for player
            transitionTo(Phase.TOWN);
        }
    }

    /**
     * Show the claim scene for the player's current claim.
     */
    public void showClaimScene() {
        Claim claim = gameState.getCurrentClaim();
        if (claim != null) {
            ClaimSceneView claimView = new ClaimSceneView(claim, this);
            stage.setScene(claimView.getScene());
        }
    }

    /**
     * Start mining the player's current claim.
     * Called from ClaimSceneView after the claim has already been purchased.
     */
    public void startMining() {
        Claim claim = gameState.getCurrentClaim();
        if (claim != null) {
            this.currentClaim = claim;
            transitionTo(Phase.MINING);
        }
    }

    /**
     * Show the General Store interior scene.
     */
    public void showGeneralStoreInterior() {
        GeneralStoreInteriorView interiorView = new GeneralStoreInteriorView(this);
        stage.setScene(interiorView.getScene());
    }

    /**
     * Show the tool purchase screen (accessed from General Store interior).
     */
    public void showToolShop() {
        GeneralStoreView storeView = new GeneralStoreView(gameState.getPlayer(), this);
        stage.setScene(storeView.getScene());
    }

    /**
     * Show the Town Hall interior scene.
     */
    public void showTownHall() {
        TownHallView townHallView = new TownHallView(this);
        stage.setScene(townHallView.getScene());
    }

    /**
     * Show the Saloon interior scene.
     */
    public void showSaloonInterior() {
        SaloonInteriorView saloonView = new SaloonInteriorView(this);
        stage.setScene(saloonView.getScene());
    }

    /**
     * Show the Assay Office interior scene.
     */
    public void showAssayOffice() {
        AssayOfficeView assayView = new AssayOfficeView(this, gameState.getPlayer(), false);
        stage.setScene(assayView.getScene());
    }

    /**
     * Show the Assay Office gold processing screen.
     */
    public void showAssayProcess() {
        AssayOfficeView processView = new AssayOfficeView(this, gameState.getPlayer(), true);
        stage.setScene(processView.getScene());
    }

    /**
     * Show the Bank interior scene.
     */
    public void showBank() {
        BankInteriorView bankView = new BankInteriorView(this);
        stage.setScene(bankView.getScene());
    }

    /**
     * Show the Bank sell bars screen.
     */
    public void showBankSellBars() {
        BankSellView sellView = new BankSellView(gameState.getPlayer(), this);
        stage.setScene(sellView.getScene());
    }

    /**
     * Return to the town hub (e.g. after visiting the general store).
     */
    public void showTownHub() {
        townView = new TownView(gameState.getPlayer(), this);
        stage.setScene(townView.getScene());
    }

    /**
     * Restart the game from scratch.
     */
    public void restartGame() {
        this.gameState = new GameState();
        this.npcController = new NPCController(gameState.getNpcs());
        startNewGame();
    }

    /**
     * Clean up the current view.
     */
    private void cleanupCurrentView() {
        if (miningView != null) {
            miningView.stop();
            miningView = null;
        }
        // Other views don't need cleanup
    }

    // Getters
    public GameState getGameState() {
        return gameState;
    }

    public Phase getCurrentPhase() {
        return currentPhase;
    }

    public TerrainGenerator getTerrainGenerator() {
        return terrainGenerator;
    }

    public NPCController getNpcController() {
        return npcController;
    }
}
