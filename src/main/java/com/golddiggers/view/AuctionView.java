package com.golddiggers.view;

import com.golddiggers.controller.AuctionController;
import com.golddiggers.controller.GameController;
import com.golddiggers.model.*;
import com.golddiggers.util.Config;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.*;

/**
 * Auction phase view - 3x5 grid of claims for direct purchase.
 * Player and NPCs each purchase one claim before mining begins.
 */
public class AuctionView {
    private BorderPane root;
    private GameState gameState;
    private GameController gameController;
    private AuctionController auctionController;

    // Purchase tracking
    private Set<Integer> purchasedClaimIndices = new HashSet<>();
    private Map<String, Claim> purchases = new HashMap<>(); // Who bought what
    private boolean playerHasPurchased = false;

    // UI elements
    private Label goldLabel;
    private Label statusLabel;
    private GridPane claimGrid;
    private VBox detailsPanel;
    private Claim selectedClaim;
    private int selectedClaimIndex = -1;

    public AuctionView(GameState gameState, GameController gameController) {
        this.gameState = gameState;
        this.gameController = gameController;
        this.auctionController = new AuctionController(gameState, gameController.getNpcController());

        // Load previously purchased claims
        loadPreviousPurchases();

        initializeUI();
    }

    /**
     * Load previously purchased claims from game state.
     */
    private void loadPreviousPurchases() {
        List<Claim> claims = gameState.getAvailableClaims();
        for (int i = 0; i < claims.size(); i++) {
            if (gameState.isClaimPurchased(i)) {
                purchasedClaimIndices.add(i);
                GameState.ClaimPurchase purchase = gameState.getClaimPurchase(i);
                purchases.put(purchase.getBuyerName(), claims.get(i));
            }
        }
    }

    /**
     * Initialize the UI.
     */
    private void initializeUI() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #2b1f13;");

        // Title area
        VBox titleBox = createTitleArea();
        root.setTop(titleBox);

        // Main content: Grid on left, details on right
        HBox mainContent = new HBox(16);
        mainContent.setPadding(new Insets(16));
        mainContent.setAlignment(Pos.CENTER);

        // Create 3x5 claim grid
        VBox gridBox = createClaimGrid();

        // Create details panel
        detailsPanel = createDetailsPanel();

        mainContent.getChildren().addAll(gridBox, detailsPanel);
        root.setCenter(mainContent);

        // Bottom bar with back button - consistent with other screens
        HBox bottomBar = new HBox();
        bottomBar.setPadding(new Insets(Config.WINDOW_HEIGHT * 0.02));
        bottomBar.setStyle("-fx-background-color: #1a1410;");

        Button backButton = new Button("← Back");
        backButton.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        backButton.setStyle("-fx-background-color: rgba(26,20,16,0.7); -fx-text-fill: rgba(255,215,0,0.9); " +
            "-fx-border-color: rgba(255,215,0,0.35); -fx-border-width: 2; -fx-border-radius: 6; -fx-background-radius: 6;");
        backButton.setPrefWidth(Config.WINDOW_WIDTH * 0.08);
        backButton.setPrefHeight(Config.WINDOW_HEIGHT * 0.04);
        backButton.setOnAction(event -> gameController.showTownHall());
        bottomBar.getChildren().add(backButton);

        root.setBottom(bottomBar);
    }

    /**
     * Create the title area.
     */
    private VBox createTitleArea() {
        VBox titleBox = new VBox(8);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(16));
        titleBox.setStyle("-fx-background-color: #1a1410;");

        Label titleLabel = new Label("CLAIM OFFICE - Select Your Claim");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        titleLabel.setTextFill(Color.GOLD);

        goldLabel = new Label("Your Gold: $" + gameState.getPlayer().getGold());
        goldLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        goldLabel.setTextFill(Color.LIGHTGREEN);

        statusLabel = new Label("Click any claim to view details");
        statusLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
        statusLabel.setTextFill(Color.WHEAT);

        titleBox.getChildren().addAll(titleLabel, goldLabel, statusLabel);
        return titleBox;
    }

    /**
     * Create the 3x5 claim grid.
     */
    private VBox createClaimGrid() {
        VBox gridBox = new VBox(8);
        gridBox.setAlignment(Pos.CENTER);

        Label gridLabel = new Label("Available Claims");
        gridLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        gridLabel.setTextFill(Color.WHEAT);

        claimGrid = new GridPane();
        claimGrid.setHgap(6);
        claimGrid.setVgap(6);
        claimGrid.setPadding(new Insets(8));
        claimGrid.setStyle("-fx-background-color: #3d2817; -fx-border-color: #8b7355; -fx-border-width: 2;");

        // Create 3x5 grid of claim buttons
        List<Claim> claims = gameState.getAvailableClaims();
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 5; col++) {
                int index = row * 5 + col;
                if (index < claims.size()) {
                    Button claimButton = createClaimButton(claims.get(index), index);
                    claimGrid.add(claimButton, col, row);
                }
            }
        }

        gridBox.getChildren().addAll(gridLabel, claimGrid);
        return gridBox;
    }

    /**
     * Create a button for a claim in the grid.
     */
    private Button createClaimButton(Claim claim, int index) {
        Button button = new Button();
        button.setPrefSize(80, 64);
        button.setFont(Font.font("Arial", FontWeight.BOLD, 9));

        // Check if already purchased
        String buttonText;
        if (gameState.isClaimPurchased(index)) {
            GameState.ClaimPurchase purchase = gameState.getClaimPurchase(index);
            String ownerShort = purchase.getBuyerName().equals("Player") ? "You" :
                               purchase.getBuyerName().substring(0, Math.min(8, purchase.getBuyerName().length()));
            buttonText = String.format("SOLD\n%s\nRnd %d", ownerShort, purchase.getRound());
        } else {
            buttonText = String.format("%s\n$%,d",
                shortenName(claim.getName()),
                claim.getEstimatedValue());
        }
        button.setText(buttonText);

        // Default style
        updateClaimButtonStyle(button, index);

        // Click handler
        button.setOnAction(event -> selectClaim(claim, index));

        return button;
    }

    /**
     * Shorten claim name for button display.
     */
    private String shortenName(String name) {
        String[] words = name.split(" ");
        if (words.length >= 2) {
            return words[0] + "\n" + words[1];
        }
        return name.length() > 12 ? name.substring(0, 12) : name;
    }

    /**
     * Update claim button style based on state.
     */
    private void updateClaimButtonStyle(Button button, int index) {
        if (purchasedClaimIndices.contains(index)) {
            // Sold
            button.setStyle("-fx-background-color: #696969; -fx-text-fill: #a0a0a0;");
            button.setDisable(true);
        } else if (selectedClaimIndex == index) {
            // Selected
            button.setStyle("-fx-background-color: #228b22; -fx-text-fill: white;");
        } else {
            // Available
            button.setStyle("-fx-background-color: #8b4513; -fx-text-fill: white;");
        }
    }

    /**
     * Select a claim to view details.
     */
    private void selectClaim(Claim claim, int index) {
        selectedClaim = claim;
        selectedClaimIndex = index;

        // Update button styles
        refreshClaimButtons();

        // Update details panel
        updateDetailsPanel();

        statusLabel.setText("Claim selected. Review details and purchase below.");
    }

    /**
     * Refresh all claim button styles.
     */
    private void refreshClaimButtons() {
        List<Claim> claims = gameState.getAvailableClaims();
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 5; col++) {
                int index = row * 5 + col;
                if (index < claims.size()) {
                    Button button = (Button) claimGrid.getChildren().get(index);
                    updateClaimButtonStyle(button, index);
                }
            }
        }
    }

    /**
     * Create the details panel.
     */
    private VBox createDetailsPanel() {
        VBox panel = new VBox(12);
        panel.setAlignment(Pos.TOP_CENTER);
        panel.setPadding(new Insets(16));
        panel.setStyle("-fx-background-color: #3d2817; -fx-border-color: #8b7355; -fx-border-width: 2;");
        panel.setPrefWidth(280);
        panel.setPrefHeight(400);

        Label instructionLabel = new Label("Select a claim from the grid\nto view details");
        instructionLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        instructionLabel.setTextFill(Color.WHEAT);
        instructionLabel.setAlignment(Pos.CENTER);
        instructionLabel.setWrapText(true);

        panel.getChildren().add(instructionLabel);
        return panel;
    }

    /**
     * Update the details panel with selected claim info.
     */
    private void updateDetailsPanel() {
        detailsPanel.getChildren().clear();

        if (selectedClaim == null) {
            Label noSelectionLabel = new Label("No claim selected");
            noSelectionLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
            noSelectionLabel.setTextFill(Color.LIGHTGRAY);
            detailsPanel.getChildren().add(noSelectionLabel);
            return;
        }

        // Claim name
        Label nameLabel = new Label(selectedClaim.getName());
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 19));
        nameLabel.setTextFill(Color.GOLD);
        nameLabel.setWrapText(true);
        nameLabel.setAlignment(Pos.CENTER);

        // Separator
        Region separator1 = new Region();
        separator1.setPrefHeight(2);
        separator1.setStyle("-fx-background-color: #8b7355;");

        // Details
        VBox detailsBox = new VBox(6);
        detailsBox.setAlignment(Pos.CENTER_LEFT);
        detailsBox.setPadding(new Insets(8));

        Label sizeLabel = new Label(String.format("Size: %d × %d tiles",
            selectedClaim.getTerrain().getWidth(),
            selectedClaim.getTerrain().getDepth()));
        sizeLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 11));
        sizeLabel.setTextFill(Color.LIGHTGRAY);

        int depositCount = selectedClaim.getTerrain().getAllGoldDeposits().size();
        Label depositsLabel = new Label("Gold Deposits: " + depositCount);
        depositsLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 11));
        depositsLabel.setTextFill(Color.WHEAT);

        Label valueLabel = new Label(String.format("Purchase Price: $%,d",
            selectedClaim.getEstimatedValue()));
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        valueLabel.setTextFill(Color.LIGHTGREEN);

        detailsBox.getChildren().addAll(sizeLabel, depositsLabel, valueLabel);

        // Separator
        Region separator2 = new Region();
        separator2.setPrefHeight(2);
        separator2.setStyle("-fx-background-color: #8b7355;");

        // Purchase button
        Button purchaseButton = new Button("Purchase This Claim");
        purchaseButton.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        purchaseButton.setPrefWidth(200);
        purchaseButton.setPrefHeight(40);

        // Check if player can afford it
        boolean canAfford = gameState.getPlayer().getGold() >= selectedClaim.getEstimatedValue();
        boolean isAvailable = !purchasedClaimIndices.contains(selectedClaimIndex);

        if (!canAfford) {
            purchaseButton.setStyle("-fx-background-color: #696969; -fx-text-fill: #a0a0a0;");
            purchaseButton.setDisable(true);
            Label cantAffordLabel = new Label("Not enough gold!");
            cantAffordLabel.setTextFill(Color.DARKRED);
            cantAffordLabel.setFont(Font.font("Arial", FontWeight.BOLD, 10));
            detailsPanel.getChildren().addAll(nameLabel, separator1, detailsBox, separator2, cantAffordLabel, purchaseButton);
        } else if (!isAvailable) {
            purchaseButton.setStyle("-fx-background-color: #696969; -fx-text-fill: #a0a0a0;");
            purchaseButton.setDisable(true);
            Label soldLabel = new Label("Already sold");
            soldLabel.setTextFill(Color.DARKRED);
            soldLabel.setFont(Font.font("Arial", FontWeight.BOLD, 10));
            detailsPanel.getChildren().addAll(nameLabel, separator1, detailsBox, separator2, soldLabel, purchaseButton);
        } else {
            purchaseButton.setStyle("-fx-background-color: #228b22; -fx-text-fill: white;");
            purchaseButton.setOnAction(event -> purchaseClaim());
            detailsPanel.getChildren().addAll(nameLabel, separator1, detailsBox, separator2, purchaseButton);
        }
    }

    /**
     * Purchase the selected claim.
     */
    private void purchaseClaim() {
        if (selectedClaim == null || playerHasPurchased) {
            System.out.println("Purchase cancelled: " + (selectedClaim == null ? "no claim selected" : "already purchased"));
            return;
        }

        int price = selectedClaim.getEstimatedValue();

        if (gameState.getPlayer().getGold() < price) {
            statusLabel.setText("Not enough gold!");
            statusLabel.setTextFill(Color.DARKRED);
            System.out.println("Purchase failed: Player has $" + gameState.getPlayer().getGold() + " but claim costs $" + price);
            return;
        }

        // Player purchases claim
        System.out.println("\n=== Player Purchase ===");
        System.out.println("Claim: " + selectedClaim.getName());
        System.out.println("Price: $" + price);
        System.out.println("Claim index: " + selectedClaimIndex);

        gameState.getPlayer().deductGold(price);
        gameState.getPlayer().addClaim(selectedClaim);
        gameState.setCurrentClaim(selectedClaim);

        purchases.put(gameState.getPlayer().getName(), selectedClaim);
        purchasedClaimIndices.add(selectedClaimIndex);
        playerHasPurchased = true;

        // Record purchase in game state
        gameState.recordClaimPurchase(selectedClaimIndex, "Player", price, gameState.getCurrentRound());

        System.out.println("✓ Player purchased successfully. Starting NPC purchases in 1.5s...");

        // Update UI
        goldLabel.setText("Your Gold: $" + gameState.getPlayer().getGold());
        statusLabel.setText("Claim purchased! NPCs are now selecting their claims...");
        statusLabel.setTextFill(Color.LIGHTGREEN);

        refreshClaimButtons();
        detailsPanel.getChildren().clear();

        Label purchasedLabel = new Label("✓ Claim Purchased!\n\nNPCs are selecting...");
        purchasedLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        purchasedLabel.setTextFill(Color.LIGHTGREEN);
        purchasedLabel.setAlignment(Pos.CENTER);
        purchasedLabel.setWrapText(true);
        detailsPanel.getChildren().add(purchasedLabel);

        // Have NPCs purchase their claims after a delay
        new Thread(() -> {
            try {
                Thread.sleep(1500); // Delay for realism
                javafx.application.Platform.runLater(() -> npcsPurchaseClaims());
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    /**
     * Have NPCs purchase claims.
     */
    private void npcsPurchaseClaims() {
        List<Claim> claims = gameState.getAvailableClaims();
        List<NPC> npcs = gameState.getNpcs();

        System.out.println("\n=== NPC Purchase Phase ===");
        System.out.println("Total claims available: " + claims.size());
        System.out.println("Already purchased: " + purchasedClaimIndices.size());
        System.out.println("Number of NPCs: " + npcs.size());

        for (NPC npc : npcs) {
            System.out.println("\n" + npc.getName() + " has $" + npc.getGold());

            // Find best affordable claim for this NPC
            Claim bestClaim = null;
            int bestIndex = -1;
            int bestValue = 0;

            for (int i = 0; i < claims.size(); i++) {
                if (purchasedClaimIndices.contains(i)) {
                    continue; // Already sold
                }

                Claim claim = claims.get(i);
                int price = claim.getEstimatedValue();

                // NPC can afford it and it's better value
                if (npc.getGold() >= price && claim.getActualValue() > bestValue) {
                    bestClaim = claim;
                    bestIndex = i;
                    bestValue = claim.getActualValue();
                }
            }

            // Purchase best claim
            if (bestClaim != null) {
                int price = bestClaim.getEstimatedValue();
                npc.deductGold(price);
                npc.addClaim(bestClaim);
                purchases.put(npc.getName(), bestClaim);
                purchasedClaimIndices.add(bestIndex);

                // Record purchase in game state
                gameState.recordClaimPurchase(bestIndex, npc.getName(), price, gameState.getCurrentRound());

                System.out.println("✓ " + npc.getName() + " purchased: " + bestClaim.getName() + " for $" + price + " (actual value: $" + bestClaim.getActualValue() + ")");
            } else {
                System.out.println("✗ " + npc.getName() + " could not find an affordable claim!");
            }
        }

        // Refresh UI to show sold claims
        refreshClaimButtons();

        // Show summary and transition
        showPurchaseSummary();
    }

    /**
     * Show purchase summary and transition to mining.
     */
    private void showPurchaseSummary() {
        detailsPanel.getChildren().clear();

        VBox summaryBox = new VBox(10);
        summaryBox.setAlignment(Pos.TOP_CENTER);
        summaryBox.setPadding(new Insets(8));

        Label summaryTitle = new Label("Claims Purchased");
        summaryTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        summaryTitle.setTextFill(Color.GOLD);

        // Show who bought what
        for (Map.Entry<String, Claim> entry : purchases.entrySet()) {
            Label purchaseLabel = new Label(entry.getKey() + ":\n" + entry.getValue().getName());
            purchaseLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 10));
            purchaseLabel.setTextFill(Color.WHEAT);
            purchaseLabel.setWrapText(true);
            summaryBox.getChildren().add(purchaseLabel);
        }

        summaryBox.getChildren().add(summaryTitle);
        detailsPanel.getChildren().add(summaryBox);

        statusLabel.setText("All claims purchased. Visit the claim to start mining.");
    }

    public Scene getScene() {
        return new Scene(root, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT);
    }

    public BorderPane getRoot() {
        return root;
    }
}
