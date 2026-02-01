package com.golddiggers.view;

import com.golddiggers.controller.GameController;
import com.golddiggers.model.*;
import com.golddiggers.util.Config;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.application.Platform;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Evaluation phase view - shows round results and leaderboard.
 * Displays total gold mined and standings.
 */
public class EvaluationView {
    private BorderPane root;
    private GameState gameState;
    private GameController gameController;
    private boolean isGameOver;

    public EvaluationView(GameState gameState, GameController gameController, boolean isGameOver) {
        this.gameState = gameState;
        this.gameController = gameController;
        this.isGameOver = isGameOver;

        // Record round results
        recordRoundResult();

        initializeUI();
    }

    /**
     * Record the results from this round.
     */
    private void recordRoundResult() {
        Player player = gameState.getPlayer();
        Claim claim = gameState.getCurrentClaim();

        if (claim != null) {
            // Calculate profit using same smelt/sell pipeline as NPCs:
            // bars sell at full rate, leftover raw sells at 80%, minus smelt cost
            int recovered = player.getCurrentOuncesRecovered();
            int bars = recovered / Config.BAR_SIZE_OZ;
            int leftoverRaw = recovered - (bars * Config.BAR_SIZE_OZ);
            int barRevenue = bars * Config.BAR_SIZE_OZ * Config.GOLD_PRICE_PER_OZ;
            int smeltCost = bars * Config.SMELT_COST_PER_BAR;
            int rawRevenue = (int)(leftoverRaw * Config.GOLD_PRICE_PER_OZ * Config.RAW_GOLD_SELL_RATE);
            int profit = barRevenue - smeltCost + rawRevenue - player.getCurrentClaimCost();

            GameState.RoundResult result = new GameState.RoundResult(
                gameState.getCurrentRound(),
                claim.getName(),
                "Player",
                player.getCurrentClaimCost(),
                player.getCurrentOuncesMined(),
                player.getCurrentOuncesRecovered(),
                profit
            );
            gameState.recordRoundResult(result);
        }
    }

    /**
     * Initialize the UI.
     */
    private void initializeUI() {
        root = new BorderPane();

        // Title area
        VBox titleBox = createTitleArea();
        root.setTop(titleBox);

        // Results area - wrapped in ScrollPane
        VBox resultsBox = createResultsArea();
        ScrollPane scrollPane = new ScrollPane(resultsBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);
        root.setCenter(scrollPane);

        if (isGameOver) {
            // Use game_over.png as full background
            Image bgImage = new Image(EvaluationView.class.getResourceAsStream("/images/game over/game_over.png"));
            BackgroundImage bgImg = new BackgroundImage(bgImage,
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER, new BackgroundSize(100, 100, true, true, false, false));
            root.setBackground(new Background(bgImg));
            scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        } else {
            root.setStyle("-fx-background-color: #1a1410;");
            scrollPane.setStyle("-fx-background: #1a1410; -fx-background-color: #1a1410;");
        }

        // Button area
        HBox buttonBox = createButtonArea();
        root.setBottom(buttonBox);
    }

    /**
     * Create the title area.
     */
    private VBox createTitleArea() {
        VBox titleBox = new VBox(8);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(24));
        titleBox.setStyle("-fx-background-color: #2b1f13;");

        String titleText = isGameOver ? "GAME OVER!" : "Round " + gameState.getCurrentRound() + " Results";
        Label titleLabel = new Label(titleText);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        titleLabel.setTextFill(isGameOver ? Color.GOLD : Color.WHEAT);

        if (isGameOver) {
            String winner = getWinnerByRecoveredValue();
            Label winnerLabel = new Label("Winner: " + winner);
            winnerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
            winnerLabel.setTextFill(Color.LIGHTGREEN);

            titleBox.getChildren().addAll(titleLabel, winnerLabel);
        } else {
            titleBox.getChildren().add(titleLabel);
        }

        return titleBox;
    }

    /**
     * Create the results area with leaderboard.
     */
    private VBox createResultsArea() {
        VBox resultsBox = new VBox(16);
        resultsBox.setAlignment(Pos.CENTER);
        resultsBox.setPadding(new Insets(32));

        // Create round history display
        VBox historyBox = createRoundHistory();

        if (!isGameOver) {
            Label leaderboardLabel = new Label("LEADERBOARD");
            leaderboardLabel.setFont(Font.font("Arial", FontWeight.BOLD, 26));
            leaderboardLabel.setTextFill(Color.GOLD);

            VBox leaderboardBox = createLeaderboard();
            VBox statsBox = createRoundStats();
            resultsBox.getChildren().addAll(leaderboardLabel, leaderboardBox, historyBox, statsBox);
        } else {
            VBox summaryBox = createGameOverSummary();
            resultsBox.getChildren().addAll(summaryBox, historyBox);
        }

        return resultsBox;
    }

    /**
     * Create round history display grouped by player.
     */
    private VBox createRoundHistory() {
        VBox historyBox = new VBox(8);
        historyBox.setAlignment(Pos.CENTER);
        historyBox.setPadding(new Insets(12));
        historyBox.setStyle("-fx-background-color: #3d2817; -fx-border-color: #8b7355; -fx-border-width: 2;");
        historyBox.setPrefWidth(600);

        Label historyTitle = new Label("Round History by Player");
        historyTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        historyTitle.setTextFill(Color.WHEAT);

        historyBox.getChildren().add(historyTitle);

        // Get all results
        List<GameState.RoundResult> allResults = gameState.getRoundResults();

        if (allResults.isEmpty()) {
            Label noDataLabel = new Label("No mining data yet");
            noDataLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
            noDataLabel.setTextFill(Color.LIGHTGRAY);
            historyBox.getChildren().add(noDataLabel);
            return historyBox;
        }

        // Group results by player
        Map<String, List<GameState.RoundResult>> resultsByPlayer = new HashMap<>();
        for (GameState.RoundResult result : allResults) {
            resultsByPlayer.computeIfAbsent(result.getMiner(), k -> new ArrayList<>()).add(result);
        }

        // Display each player's results
        for (String playerName : resultsByPlayer.keySet()) {
            VBox playerSection = createPlayerSection(playerName, resultsByPlayer.get(playerName));
            historyBox.getChildren().add(playerSection);
        }

        return historyBox;
    }

    /**
     * Create a section for one player's results.
     */
    private VBox createPlayerSection(String playerName, List<GameState.RoundResult> results) {
        VBox section = new VBox(3);
        section.setAlignment(Pos.CENTER_LEFT);
        section.setPadding(new Insets(6));
        section.setStyle("-fx-background-color: #2b1f13; -fx-border-color: #4a3622; -fx-border-width: 1;");

        // Player name header
        Label nameLabel = new Label(playerName);
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        nameLabel.setTextFill(playerName.equals("Player") ? Color.LIGHTGREEN : Color.WHEAT);

        section.getChildren().add(nameLabel);

        // Display each round for this player
        for (GameState.RoundResult result : results) {
            HBox resultRow = createHistoryRow(result);
            section.getChildren().add(resultRow);
        }

        // Show player totals
        Region separator = new Region();
        separator.setPrefHeight(1);
        separator.setStyle("-fx-background-color: #8b7355;");
        section.getChildren().add(separator);

        HBox totalsRow = createTotalsRow(results);
        section.getChildren().add(totalsRow);

        return section;
    }

    /**
     * Create a history row for a single round result.
     */
    private HBox createHistoryRow(GameState.RoundResult result) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(4));

        Label roundLabel = new Label("R" + result.getRound());
        roundLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        roundLabel.setTextFill(Color.WHEAT);
        roundLabel.setPrefWidth(30);

        Label claimLabel = new Label(result.getClaimName().substring(0, Math.min(15, result.getClaimName().length())));
        claimLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 10));
        claimLabel.setTextFill(Color.LIGHTGRAY);
        claimLabel.setPrefWidth(120);

        Label costLabel = new Label(String.format("$%,d", result.getClaimCost()));
        costLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 10));
        costLabel.setTextFill(Color.LIGHTGRAY);
        costLabel.setPrefWidth(60);

        Label minedLabel = new Label(result.getOuncesMined() + " oz");
        minedLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 10));
        minedLabel.setTextFill(Color.WHEAT);
        minedLabel.setPrefWidth(50);

        Label recoveredLabel = new Label(result.getOuncesRecovered() + " oz");
        recoveredLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 10));
        recoveredLabel.setTextFill(Color.GOLD);
        recoveredLabel.setPrefWidth(50);

        Color profitColor = result.getProfit() >= 0 ? Color.LIGHTGREEN : Color.DARKRED;
        Label profitLabel = new Label(String.format("$%,d", result.getProfit()));
        profitLabel.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        profitLabel.setTextFill(profitColor);
        profitLabel.setPrefWidth(70);

        row.getChildren().addAll(roundLabel, claimLabel, costLabel, minedLabel, recoveredLabel, profitLabel);
        return row;
    }

    /**
     * Create totals row.
     */
    private HBox createTotalsRow(List<GameState.RoundResult> results) {
        int totalCost = 0;
        int totalMined = 0;
        int totalRecovered = 0;
        int totalProfit = 0;

        for (GameState.RoundResult result : results) {
            totalCost += result.getClaimCost();
            totalMined += result.getOuncesMined();
            totalRecovered += result.getOuncesRecovered();
            totalProfit += result.getProfit();
        }

        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(4));

        Label totalLabel = new Label("TOTAL");
        totalLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        totalLabel.setTextFill(Color.GOLD);
        totalLabel.setPrefWidth(150);

        Label costLabel = new Label(String.format("$%,d", totalCost));
        costLabel.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        costLabel.setTextFill(Color.LIGHTGRAY);
        costLabel.setPrefWidth(60);

        Label minedLabel = new Label(totalMined + " oz");
        minedLabel.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        minedLabel.setTextFill(Color.WHEAT);
        minedLabel.setPrefWidth(50);

        Label recoveredLabel = new Label(totalRecovered + " oz");
        recoveredLabel.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        recoveredLabel.setTextFill(Color.GOLD);
        recoveredLabel.setPrefWidth(50);

        Color profitColor = totalProfit >= 0 ? Color.LIGHTGREEN : Color.DARKRED;
        Label profitLabel = new Label(String.format("$%,d", totalProfit));
        profitLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        profitLabel.setTextFill(profitColor);
        profitLabel.setPrefWidth(70);

        row.getChildren().addAll(totalLabel, costLabel, minedLabel, recoveredLabel, profitLabel);
        return row;
    }

    /**
     * Determine the winner based on total value of gold recovered across all rounds.
     */
    private String getWinnerByRecoveredValue() {
        Map<String, Integer> recoveredValues = new HashMap<>();
        for (GameState.RoundResult result : gameState.getRoundResults()) {
            recoveredValues.merge(result.getMiner(),
                result.getOuncesRecovered() * Config.GOLD_PRICE_PER_OZ, Integer::sum);
        }

        String winner = "Player";
        int maxValue = 0;
        for (Map.Entry<String, Integer> entry : recoveredValues.entrySet()) {
            if (entry.getValue() > maxValue) {
                maxValue = entry.getValue();
                winner = entry.getKey();
            }
        }
        return winner;
    }

    /**
     * Create the game-over summary table showing per-player totals
     * sorted by total value of gold recovered.
     */
    private VBox createGameOverSummary() {
        VBox summaryBox = new VBox(8);
        summaryBox.setAlignment(Pos.CENTER);
        summaryBox.setPadding(new Insets(16));
        summaryBox.setStyle("-fx-background-color: #3d2817; -fx-border-color: #8b7355; -fx-border-width: 2;");
        summaryBox.setPrefWidth(620);

        Label summaryTitle = new Label("FINAL SUMMARY");
        summaryTitle.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        summaryTitle.setTextFill(Color.GOLD);
        summaryBox.getChildren().add(summaryTitle);

        // Aggregate results by player
        Map<String, int[]> playerStats = new HashMap<>(); // name -> [mined, recovered]
        for (GameState.RoundResult result : gameState.getRoundResults()) {
            playerStats.computeIfAbsent(result.getMiner(), k -> new int[2]);
            playerStats.get(result.getMiner())[0] += result.getOuncesMined();
            playerStats.get(result.getMiner())[1] += result.getOuncesRecovered();
        }

        // Sort by total value (recovered * price) descending
        List<Map.Entry<String, int[]>> sorted = new ArrayList<>(playerStats.entrySet());
        sorted.sort((a, b) -> b.getValue()[1] - a.getValue()[1]);

        // Header row
        HBox headerRow = new HBox(16);
        headerRow.setAlignment(Pos.CENTER);
        headerRow.setPadding(new Insets(6));
        headerRow.setStyle("-fx-background-color: #2b1f13;");

        headerRow.getChildren().addAll(
            createSummaryLabel("Rank", 50, Color.WHEAT, true),
            createSummaryLabel("Player", 160, Color.WHEAT, true),
            createSummaryLabel("Gold Mined", 100, Color.WHEAT, true),
            createSummaryLabel("Gold Recovered", 130, Color.WHEAT, true),
            createSummaryLabel("Total Value", 120, Color.WHEAT, true)
        );
        summaryBox.getChildren().add(headerRow);

        // Separator
        Region sep = new Region();
        sep.setPrefHeight(2);
        sep.setStyle("-fx-background-color: #8b7355;");
        summaryBox.getChildren().add(sep);

        // Data rows
        int rank = 1;
        for (Map.Entry<String, int[]> entry : sorted) {
            String name = entry.getKey();
            int mined = entry.getValue()[0];
            int recovered = entry.getValue()[1];
            int totalValue = recovered * Config.GOLD_PRICE_PER_OZ;
            boolean isPlayer = name.equals("Player");

            HBox row = new HBox(16);
            row.setAlignment(Pos.CENTER);
            row.setPadding(new Insets(8));
            if (isPlayer) {
                row.setStyle("-fx-background-color: #4a5f3d;");
            }

            String medal = rank == 1 ? "\uD83E\uDD47" : rank == 2 ? "\uD83E\uDD48" : rank == 3 ? "\uD83E\uDD49" : String.valueOf(rank);
            row.getChildren().addAll(
                createSummaryLabel(medal, 50, Color.GOLD, true),
                createSummaryLabel(name + (isPlayer ? " (You)" : ""), 160,
                    isPlayer ? Color.LIGHTGREEN : Color.WHITE, true),
                createSummaryLabel(mined + " oz", 100, Color.WHEAT, false),
                createSummaryLabel(recovered + " oz", 130, Color.GOLD, false),
                createSummaryLabel(String.format("$%,d", totalValue), 120, Color.LIGHTGREEN, true)
            );

            summaryBox.getChildren().add(row);
            rank++;
        }

        return summaryBox;
    }

    /**
     * Create a label for the summary table.
     */
    private Label createSummaryLabel(String text, double width, Color color, boolean bold) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", bold ? FontWeight.BOLD : FontWeight.NORMAL, 14));
        label.setTextFill(color);
        label.setPrefWidth(width);
        return label;
    }

    /**
     * Create the leaderboard display.
     */
    private VBox createLeaderboard() {
        VBox leaderboardBox = new VBox(12);
        leaderboardBox.setAlignment(Pos.CENTER);
        leaderboardBox.setPadding(new Insets(16));
        leaderboardBox.setStyle("-fx-background-color: #3d2817; -fx-border-color: #8b7355; -fx-border-width: 2;");
        leaderboardBox.setPrefWidth(480);

        // Header
        HBox headerBox = new HBox(16);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(8));

        Label rankHeader = new Label("Rank");
        rankHeader.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        rankHeader.setTextFill(Color.WHEAT);
        rankHeader.setPrefWidth(64);

        Label nameHeader = new Label("Name");
        nameHeader.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        nameHeader.setTextFill(Color.WHEAT);
        nameHeader.setPrefWidth(200);

        Label goldHeader = new Label("Oz Recovered");
        goldHeader.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        goldHeader.setTextFill(Color.WHEAT);
        goldHeader.setPrefWidth(120);

        headerBox.getChildren().addAll(rankHeader, nameHeader, goldHeader);
        leaderboardBox.getChildren().add(headerBox);

        // Add separator
        Separator separator = new Separator();
        leaderboardBox.getChildren().add(separator);

        // Get leaderboard entries
        int rank = 1;
        Player player = gameState.getPlayer();

        // Aggregate ounces recovered from round results
        Map<String, Integer> recoveredByPlayer = new HashMap<>();
        for (GameState.RoundResult result : gameState.getRoundResults()) {
            recoveredByPlayer.merge(result.getMiner(), result.getOuncesRecovered(), Integer::sum);
        }

        // Create sorted list
        java.util.List<LeaderboardEntry> entries = new java.util.ArrayList<>();
        entries.add(new LeaderboardEntry(player.getName(), recoveredByPlayer.getOrDefault(player.getName(), 0), true));
        for (NPC npc : gameState.getNpcs()) {
            entries.add(new LeaderboardEntry(npc.getName(), recoveredByPlayer.getOrDefault(npc.getName(), 0), false));
        }

        // Sort by ounces recovered (descending)
        entries.sort((a, b) -> b.ounces - a.ounces);

        // Display entries
        for (LeaderboardEntry entry : entries) {
            HBox rowBox = createLeaderboardRow(rank, entry);
            leaderboardBox.getChildren().add(rowBox);
            rank++;
        }

        return leaderboardBox;
    }

    /**
     * Create a leaderboard row.
     */
    private HBox createLeaderboardRow(int rank, LeaderboardEntry entry) {
        HBox rowBox = new HBox(16);
        rowBox.setAlignment(Pos.CENTER);
        rowBox.setPadding(new Insets(8));

        if (entry.isPlayer) {
            rowBox.setStyle("-fx-background-color: #4a5f3d;"); // Highlight player
        }

        // Rank medal
        String medal = rank == 1 ? "🥇" : rank == 2 ? "🥈" : rank == 3 ? "🥉" : String.valueOf(rank);
        Label rankLabel = new Label(medal);
        rankLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        rankLabel.setTextFill(Color.GOLD);
        rankLabel.setPrefWidth(64);
        rankLabel.setAlignment(Pos.CENTER);

        // Name
        Label nameLabel = new Label(entry.name + (entry.isPlayer ? " (You)" : ""));
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        nameLabel.setTextFill(entry.isPlayer ? Color.LIGHTGREEN : Color.WHITE);
        nameLabel.setPrefWidth(200);

        // Ounces recovered
        Label goldLabel = new Label(entry.ounces + " oz");
        goldLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        goldLabel.setTextFill(Color.GOLD);
        goldLabel.setPrefWidth(120);
        goldLabel.setAlignment(Pos.CENTER_RIGHT);

        rowBox.getChildren().addAll(rankLabel, nameLabel, goldLabel);
        return rowBox;
    }

    /**
     * Create round stats display.
     */
    private VBox createRoundStats() {
        VBox statsBox = new VBox(8);
        statsBox.setAlignment(Pos.CENTER);
        statsBox.setPadding(new Insets(16));
        statsBox.setStyle("-fx-background-color: #3d2817; -fx-border-color: #8b7355; -fx-border-width: 2;");

        Player player = gameState.getPlayer();

        Label statsTitle = new Label("Your Performance This Round");
        statsTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        statsTitle.setTextFill(Color.WHEAT);

        // Mining statistics
        Label claimCostLabel = new Label(String.format("Claim Cost: $%,d",
            player.getCurrentClaimCost()));
        claimCostLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
        claimCostLabel.setTextFill(Color.LIGHTGRAY);

        Label ouncesMinedLabel = new Label(String.format("Ounces Mined: %d oz",
            player.getCurrentOuncesMined()));
        ouncesMinedLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
        ouncesMinedLabel.setTextFill(Color.WHEAT);

        Label ouncesRecoveredLabel = new Label(String.format("Ounces Recovered: %d oz (%.0f%%)",
            player.getCurrentOuncesRecovered(),
            player.getEquippedRecoveryTool().getRecoveryRate() * 100));
        ouncesRecoveredLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
        ouncesRecoveredLabel.setTextFill(Color.GOLD);

        int profit = player.getCurrentProfit();
        Color profitColor = profit >= 0 ? Color.LIGHTGREEN : Color.DARKRED;
        Label profitLabel = new Label(String.format("Round Profit: $%,d", profit));
        profitLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        profitLabel.setTextFill(profitColor);

        // Separator
        Region separator = new Region();
        separator.setPrefHeight(2);
        separator.setStyle("-fx-background-color: #8b7355;");

        // Current tools
        Label toolsLabel = new Label("Current Tools:");
        toolsLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        toolsLabel.setTextFill(Color.WHEAT);

        Label diggingToolLabel = new Label("Digging: " + player.getEquippedDiggingTool().getName());
        diggingToolLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 11));
        diggingToolLabel.setTextFill(Color.LIGHTBLUE);

        Label recoveryToolLabel = new Label("Recovery: " + player.getEquippedRecoveryTool().getName());
        recoveryToolLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 11));
        recoveryToolLabel.setTextFill(Color.LIGHTBLUE);

        statsBox.getChildren().addAll(statsTitle, claimCostLabel, ouncesMinedLabel,
            ouncesRecoveredLabel, profitLabel, separator, toolsLabel,
            diggingToolLabel, recoveryToolLabel);
        return statsBox;
    }

    /**
     * Create the button area.
     */
    private HBox createButtonArea() {
        HBox buttonBox = new HBox(16);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(24));
        if (isGameOver) {
            buttonBox.setStyle("-fx-background-color: rgba(43, 31, 19, 0.7);");

            // Game over - show end game button
            Button endGameButton = new Button("End Game");
            endGameButton.setFont(Font.font("Arial", FontWeight.BOLD, 16));
            endGameButton.setStyle("-fx-background-color: #8b0000; -fx-text-fill: white;");
            endGameButton.setPrefWidth(160);
            endGameButton.setPrefHeight(40);

            endGameButton.setOnAction(event -> {
                Platform.exit();
            });

            buttonBox.getChildren().add(endGameButton);
        } else {
            buttonBox.setStyle("-fx-background-color: #2b1f13;");
            Button townButton = new Button("Go to Town");
            townButton.setFont(Font.font("Arial", FontWeight.BOLD, 16));
            townButton.setStyle("-fx-background-color: #228b22; -fx-text-fill: white;");
            townButton.setPrefWidth(200);
            townButton.setPrefHeight(40);

            townButton.setOnAction(event -> {
                gameController.onGoToTown();
            });

            buttonBox.getChildren().add(townButton);
        }

        return buttonBox;
    }

    public Scene getScene() {
        return new Scene(root, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT);
    }

    public BorderPane getRoot() {
        return root;
    }

    /**
     * Helper class for leaderboard entries.
     */
    private static class LeaderboardEntry {
        String name;
        int ounces;
        boolean isPlayer;

        LeaderboardEntry(String name, int ounces, boolean isPlayer) {
            this.name = name;
            this.ounces = ounces;
            this.isPlayer = isPlayer;
        }
    }

    /**
     * Simple separator line.
     */
    private static class Separator extends Region {
        public Separator() {
            setStyle("-fx-background-color: #8b7355;");
            setPrefHeight(2);
            setMaxWidth(Double.MAX_VALUE);
        }
    }
}
