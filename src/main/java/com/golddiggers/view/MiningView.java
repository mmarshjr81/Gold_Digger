package com.golddiggers.view;

import com.golddiggers.controller.MiningController;
import com.golddiggers.model.*;
import com.golddiggers.util.Config;
import com.golddiggers.util.SoundManager;
import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.HashSet;
import java.util.Set;

/**
 * Main mining screen with side-scrolling terrain view.
 * Handles rendering, camera, input, and HUD.
 */
public class MiningView {
    private static final int CANVAS_WIDTH = 1440;
    private static final int CANVAS_HEIGHT = 720;
    private static final int TILE_SIZE = 48;  // Scaled up 50% from 32

    // Components
    private BorderPane root;
    private Canvas canvas;
    private GraphicsContext gc;
    private TerrainRenderer terrainRenderer;
    private MinerSprite minerSprite;
    private MiningController miningController;
    private com.golddiggers.controller.GameController gameController;
    private ParticleSystem particleSystem;

    // Camera
    private double cameraX = 0;
    private double cameraY = 0;

    // Miner position (grid coordinates)
    private int minerGridX = 0;
    private int minerGridY = 0;

    // Input tracking
    private Set<KeyCode> pressedKeys = new HashSet<>();
    private Set<KeyCode> processedKeys = new HashSet<>();  // Track keys already processed for single-move

    // Animation
    private AnimationTimer gameLoop;
    private long lastFrameTime = 0;

    // HUD state
    private String statusMessage = "Click adjacent tiles to dig!";
    private long statusMessageTime = 0;
    private boolean miningComplete = false;

    public MiningView(Player player, Claim claim) {
        this(player, claim, null);
    }

    public MiningView(Player player, Claim claim, com.golddiggers.controller.GameController gameController) {
        this.miningController = new MiningController(player, claim);
        this.terrainRenderer = new TerrainRenderer();
        this.minerSprite = new MinerSprite();
        this.particleSystem = new ParticleSystem();
        this.gameController = gameController;

        // Initialize miner position at surface
        this.minerGridX = claim.getTerrain().getWidth() / 2;
        this.minerGridY = findSurfaceLevel(claim.getTerrain(), minerGridX) - 1;

        // Reveal starting area
        revealStartingArea(claim.getTerrain());

        initializeUI();
        setupInputHandlers();
        startGameLoop();
    }

    /**
     * Initialize the UI layout.
     */
    private void initializeUI() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #2b2b2b;");

        // Canvas for terrain and miner
        canvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
        gc = canvas.getGraphicsContext2D();

        // Center canvas in BorderPane
        StackPane canvasContainer = new StackPane(canvas);
        canvasContainer.setStyle("-fx-background-color: #1a1a1a;");
        root.setCenter(canvasContainer);
    }

    /**
     * Setup keyboard and mouse input handlers.
     */
    private void setupInputHandlers() {
        // Keyboard input - one move per key press
        canvas.setFocusTraversable(true);
        canvas.setOnKeyPressed(event -> {
            KeyCode key = event.getCode();

            // Only process if this key hasn't been processed yet (one move per press)
            if (!processedKeys.contains(key)) {
                processedKeys.add(key);
                handleSingleKeyPress(key);
            }

            event.consume();
        });

        canvas.setOnKeyReleased(event -> {
            // Remove from processed keys when released, allowing another press
            processedKeys.remove(event.getCode());
            event.consume();
        });

        // Mouse input for digging
        canvas.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                handleMouseClick(event.getX(), event.getY());
            }
        });
    }

    /**
     * Handle mouse click for digging.
     */
    private void handleMouseClick(double screenX, double screenY) {
        // Convert screen coordinates to grid coordinates
        int gridX = (int)((screenX + cameraX) / TILE_SIZE);
        int gridY = (int)((screenY + cameraY) / TILE_SIZE);

        // Check if adjacent to miner
        if (!miningController.isAdjacent(minerGridX, minerGridY, gridX, gridY)) {
            setStatusMessage("Too far! Move closer to dig.");
            return;
        }

        // Get terrain cell before digging (for particle color)
        TerrainGrid terrain = miningController.getCurrentClaim().getTerrain();
        TerrainCell cell = terrain.getCell(gridX, gridY);
        Color terrainColor = cell != null ? Color.web(cell.getType().getHexColor()) : Color.BROWN;

        // Attempt to dig
        MiningController.DigResult result = miningController.dig(gridX, gridY);

        if (result.isSuccess()) {
            minerSprite.startDigging();

            // Play dig sound based on terrain type
            if (cell != null) {
                switch (cell.getType()) {
                    case GRAVEL  -> SoundManager.playSound(SoundManager.SoundEffect.DIG_GRAVEL);
                    case CLAY    -> SoundManager.playSound(SoundManager.SoundEffect.DIG_CLAY);
                    case BEDROCK -> SoundManager.playSound(SoundManager.SoundEffect.DIG_BEDROCK);
                    default      -> {}
                }
            }

            // Create dig particles at the tile location
            double particleX = gridX * TILE_SIZE + TILE_SIZE / 2;
            double particleY = gridY * TILE_SIZE + TILE_SIZE / 2;
            particleSystem.createDigParticles(particleX, particleY, terrainColor);

            if (result.getGoldMined() > 0) {
                SoundManager.playSound(SoundManager.SoundEffect.GOLD_FOUND);
                setStatusMessage("Found " + result.getGoldMined() + " oz gold!");
                // Create gold sparkle particles
                particleSystem.createGoldParticles(particleX, particleY);
            } else {
                setStatusMessage("Excavated terrain. Energy: -" + (int)result.getEnergyCost());
            }

            // Stop digging animation after short delay
            new Thread(() -> {
                try {
                    Thread.sleep(300);
                    minerSprite.stopDigging();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        } else {
            setStatusMessage(result.getMessage());
        }
    }

    /**
     * Start the game loop for rendering and updates.
     */
    private void startGameLoop() {
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastFrameTime == 0) {
                    lastFrameTime = now;
                    return;
                }

                double deltaTime = (now - lastFrameTime) / 1_000_000_000.0;
                lastFrameTime = now;

                update(deltaTime);
                render();
            }
        };
        gameLoop.start();
    }

    /**
     * Update game state.
     */
    private void update(double deltaTime) {
        // Check if mining is complete
        if (miningComplete) {
            return;
        }

        // Regenerate energy over time
        Player player = miningController.getPlayer();
        player.restoreEnergy((float)(com.golddiggers.util.Config.ENERGY_REGEN * deltaTime));

        // Handle keyboard movement
        handleMovement(deltaTime);

        // Update miner animation
        minerSprite.update(deltaTime);

        // Update particles
        particleSystem.update(deltaTime);

        // Update camera to follow miner
        updateCamera();

        // Update timer
        boolean timeRemaining = miningController.updateTime((float)deltaTime);

        // Check if time expired (energy no longer ends mining)
        if (!timeRemaining) {
            onMiningComplete();
        }
    }

    /**
     * Called when mining phase is complete.
     */
    private void onMiningComplete() {
        if (miningComplete) {
            return;  // Already handled
        }

        miningComplete = true;
        stop();  // Stop the game loop

        if (gameController != null) {
            System.out.println("\n=== Mining Complete ===");
            System.out.println("Gold Collected: $" + miningController.getPlayer().getTotalGoldMined());
            gameController.onMiningPhaseComplete();
        } else {
            // Standalone mode (for testing)
            setStatusMessage("Time's up! Mining complete.");
        }
    }

    /**
     * Handle single key press for one-tile movement.
     */
    private void handleSingleKeyPress(KeyCode key) {
        int newGridX = minerGridX;
        int newGridY = minerGridY;

        // Determine movement direction
        if (key == KeyCode.W || key == KeyCode.UP) {
            newGridY--;
        } else if (key == KeyCode.S || key == KeyCode.DOWN) {
            newGridY++;
        } else if (key == KeyCode.A || key == KeyCode.LEFT) {
            newGridX--;
        } else if (key == KeyCode.D || key == KeyCode.RIGHT) {
            newGridX++;
        } else {
            return; // Not a movement key
        }

        // Check if movement is valid
        if (newGridX != minerGridX || newGridY != minerGridY) {
            TerrainGrid terrain = miningController.getCurrentClaim().getTerrain();
            if (miningController.canMoveTo(terrain, newGridX, newGridY)) {
                minerGridX = newGridX;
                minerGridY = newGridY;

                // Reveal area around miner
                revealAreaAroundMiner(terrain);
            }
        }
    }

    /**
     * Handle WASD/Arrow key movement (no longer used - kept for compatibility).
     */
    private void handleMovement(double deltaTime) {
        // Movement now handled by handleSingleKeyPress for one-tile-per-press behavior
    }

    /**
     * Update camera to keep miner centered (or at least visible).
     */
    private void updateCamera() {
        // Center camera on miner
        double targetCameraX = minerGridX * TILE_SIZE - CANVAS_WIDTH / 2.0;
        double targetCameraY = minerGridY * TILE_SIZE - CANVAS_HEIGHT / 2.0;

        // Clamp camera to terrain bounds
        TerrainGrid terrain = miningController.getCurrentClaim().getTerrain();
        double maxCameraX = terrain.getWidth() * TILE_SIZE - CANVAS_WIDTH;
        double maxCameraY = terrain.getDepth() * TILE_SIZE - CANVAS_HEIGHT;

        cameraX = Math.max(0, Math.min(targetCameraX, maxCameraX));
        cameraY = Math.max(-100, Math.min(targetCameraY, maxCameraY)); // Allow seeing sky
    }

    /**
     * Render everything to canvas.
     */
    private void render() {
        // Clear canvas
        gc.setFill(Color.rgb(26, 26, 26));
        gc.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

        // Render sky
        terrainRenderer.renderSky(gc, cameraY);

        // Render terrain
        TerrainGrid terrain = miningController.getCurrentClaim().getTerrain();
        terrainRenderer.render(gc, terrain, cameraX, cameraY);

        // Render miner
        double minerScreenX = minerGridX * TILE_SIZE - cameraX;
        double minerScreenY = minerGridY * TILE_SIZE - cameraY;
        minerSprite.render(gc, minerScreenX, minerScreenY);

        // Render particles (on top of everything)
        particleSystem.render(gc, cameraX, cameraY);

        // Render HUD (last, so it's always on top)
        renderHUD();
    }

    /**
     * Render HUD elements (energy bar, gold, timer, etc.)
     */
    private void renderHUD() {
        Player player = miningController.getPlayer();
        Claim claim = miningController.getCurrentClaim();

        // HUD background
        gc.setFill(Color.rgb(0, 0, 0, 0.7));
        gc.fillRect(10, 10, 240, 80);

        // Text styling
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 11));

        // Gold display
        gc.fillText("Cash: $" + player.getGold(), 20, 24);
        gc.fillText("Raw Gold: " + player.getRawGold() + " oz", 20, 40);

        // Energy bar
        gc.fillText("Energy:", 20, 56);
        renderEnergyBar(player.getEnergy(), player.getMaxEnergy(), 64, 48);

        // Timer
        int timeRemaining = claim.getTimeRemaining();
        int minutes = timeRemaining / 60;
        int seconds = timeRemaining % 60;
        gc.fillText(String.format("Time: %02d:%02d", minutes, seconds), 20, 76);

        // Tool info
        gc.fillText("Dig: " + player.getEquippedDiggingTool().getName(), CANVAS_WIDTH - 160, 24);
        gc.fillText("Recovery: " + player.getEquippedRecoveryTool().getName(), CANVAS_WIDTH - 160, 40);

        // Status message
        long currentTime = System.currentTimeMillis();
        if (currentTime - statusMessageTime < 3000) {  // Show for 3 seconds
            gc.setFont(Font.font("Arial", FontWeight.NORMAL, 10));
            gc.fillText(statusMessage, CANVAS_WIDTH / 2 - 80, CANVAS_HEIGHT - 24);
        }
    }

    /**
     * Render energy bar.
     */
    private void renderEnergyBar(float current, float max, double x, double y) {
        double barWidth = 160;
        double barHeight = 16;

        // Background
        gc.setFill(Color.rgb(50, 50, 50));
        gc.fillRect(x, y, barWidth, barHeight);

        // Energy fill
        double fillWidth = (current / max) * barWidth;
        Color energyColor = current > max * 0.5 ? Color.LIGHTGREEN :
                           current > max * 0.25 ? Color.YELLOW : Color.RED;
        gc.setFill(energyColor);
        gc.fillRect(x, y, fillWidth, barHeight);

        // Border
        gc.setStroke(Color.WHITE);
        gc.strokeRect(x, y, barWidth, barHeight);

        // Text
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        gc.fillText((int)current + "/" + (int)max, x + barWidth / 2 - 16, y + 11);
    }

    /**
     * Set a status message to display temporarily.
     */
    private void setStatusMessage(String message) {
        this.statusMessage = message;
        this.statusMessageTime = System.currentTimeMillis();
    }

    /**
     * Find the surface level (first non-air cell) at a given X coordinate.
     */
    private int findSurfaceLevel(TerrainGrid terrain, int x) {
        for (int y = 0; y < terrain.getDepth(); y++) {
            TerrainCell cell = terrain.getCell(x, y);
            if (cell != null && cell.getType() != TerrainType.AIR) {
                return y;
            }
        }
        return 0;
    }

    /**
     * Reveal the starting area around the miner.
     */
    private void revealStartingArea(TerrainGrid terrain) {
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                TerrainCell cell = terrain.getCell(minerGridX + dx, minerGridY + dy);
                if (cell != null) {
                    cell.setRevealed(true);
                }
            }
        }
    }

    /**
     * Reveal area around the miner as they move.
     */
    private void revealAreaAroundMiner(TerrainGrid terrain) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                TerrainCell cell = terrain.getCell(minerGridX + dx, minerGridY + dy);
                if (cell != null) {
                    cell.setRevealed(true);
                }
            }
        }
    }

    /**
     * Stop the game loop.
     */
    public void stop() {
        if (gameLoop != null) {
            gameLoop.stop();
        }
    }

    /**
     * Get the scene for this view.
     */
    public Scene getScene() {
        Scene scene = new Scene(root, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT);
        canvas.requestFocus();  // Ensure canvas gets keyboard input
        return scene;
    }

    public BorderPane getRoot() {
        return root;
    }
}
