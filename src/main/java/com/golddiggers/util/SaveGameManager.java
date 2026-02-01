package com.golddiggers.util;

import com.golddiggers.model.*;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages saving and loading game state to/from disk.
 * Uses simple custom serialization format for portability.
 */
public class SaveGameManager {
    private static final String SAVE_DIR = System.getProperty("user.home") + "/.golddiggers";
    private static final String AUTO_SAVE_FILE = "autosave.sav";
    private static final String SAVE_EXTENSION = ".sav";

    /**
     * Save the current game state to a file.
     */
    public static boolean saveGame(GameState gameState, String fileName) {
        try {
            // Create save directory if it doesn't exist
            Files.createDirectories(Paths.get(SAVE_DIR));

            String fullPath = SAVE_DIR + "/" + fileName + SAVE_EXTENSION;

            try (PrintWriter writer = new PrintWriter(new FileWriter(fullPath))) {
                // Write save file header
                writer.println("# Gold Diggers 1849 - Save Game");
                writer.println("# Saved: " + LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                writer.println();

                // Write game state
                writer.println("[GAME]");
                writer.println("round=" + gameState.getCurrentRound());
                writer.println();

                // Write player state
                Player player = gameState.getPlayer();
                writer.println("[PLAYER]");
                writer.println("name=" + player.getName());
                writer.println("gold=" + player.getGold());
                writer.println("totalGoldMined=" + player.getTotalGoldMined());
                writer.println("energy=" + player.getEnergy());
                writer.println("maxEnergy=" + player.getMaxEnergy());
                writer.println("equippedDiggingTool=" + player.getEquippedDiggingTool().getClass().getSimpleName());
                writer.println("equippedRecoveryTool=" + player.getEquippedRecoveryTool().getClass().getSimpleName());
                writer.println();

                // Write NPCs
                List<NPC> npcs = gameState.getNpcs();
                writer.println("[NPCS]");
                writer.println("npcCount=" + npcs.size());
                for (int i = 0; i < npcs.size(); i++) {
                    NPC npc = npcs.get(i);
                    writer.println();
                    writer.println("[NPC" + i + "]");
                    writer.println("name=" + npc.getName());
                    writer.println("gold=" + npc.getGold());
                    writer.println("totalGoldMined=" + npc.getTotalGoldMined());
                    writer.println("aggression=" + npc.getAggression());
                    writer.println("greed=" + npc.getGreed());
                    writer.println("equippedDiggingTool=" + npc.getEquippedDiggingTool().getClass().getSimpleName());
                    writer.println("equippedRecoveryTool=" + npc.getEquippedRecoveryTool().getClass().getSimpleName());
                }

                writer.println();
                writer.println("[END]");
            }

            System.out.println("Game saved to: " + fullPath);
            return true;

        } catch (IOException e) {
            System.err.println("Failed to save game: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Load game state from a file.
     */
    public static GameState loadGame(String fileName) {
        try {
            String fullPath = SAVE_DIR + "/" + fileName + SAVE_EXTENSION;

            if (!Files.exists(Paths.get(fullPath))) {
                System.err.println("Save file not found: " + fullPath);
                return null;
            }

            GameState gameState = new GameState();
            Player player = gameState.getPlayer();
            List<NPC> npcs = gameState.getNpcs();

            String currentSection = "";
            NPC currentNPC = null;
            int npcIndex = -1;

            try (BufferedReader reader = new BufferedReader(new FileReader(fullPath))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();

                    // Skip comments and empty lines
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }

                    // Section headers
                    if (line.startsWith("[") && line.endsWith("]")) {
                        currentSection = line.substring(1, line.length() - 1);

                        // Handle NPC sections
                        if (currentSection.startsWith("NPC")) {
                            npcIndex = Integer.parseInt(currentSection.substring(3));
                            if (npcIndex < npcs.size()) {
                                currentNPC = npcs.get(npcIndex);
                            }
                        }
                        continue;
                    }

                    // Parse key=value pairs
                    String[] parts = line.split("=", 2);
                    if (parts.length != 2) continue;

                    String key = parts[0].trim();
                    String value = parts[1].trim();

                    // Parse based on current section
                    switch (currentSection) {
                        case "GAME":
                            if (key.equals("round")) {
                                gameState.setCurrentRound(Integer.parseInt(value));
                            }
                            break;

                        case "PLAYER":
                            parsePlayerData(player, key, value);
                            break;
                    }

                    // Parse NPC data
                    if (currentSection.startsWith("NPC") && currentNPC != null) {
                        parseNPCData(currentNPC, key, value);
                    }
                }
            }

            System.out.println("Game loaded from: " + fullPath);
            return gameState;

        } catch (IOException e) {
            System.err.println("Failed to load game: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Parse player data from save file.
     */
    private static void parsePlayerData(Player player, String key, String value) {
        switch (key) {
            case "gold":
                player.setGold(Integer.parseInt(value));
                break;
            case "energy":
                player.setEnergy(Float.parseFloat(value));
                break;
            case "equippedDiggingTool":
                DiggingTool diggingTool = createDiggingToolFromName(value);
                if (diggingTool != null) {
                    player.setEquippedDiggingTool(diggingTool);
                }
                break;
            case "equippedRecoveryTool":
                RecoveryTool recoveryTool = createRecoveryToolFromName(value);
                if (recoveryTool != null) {
                    player.setEquippedRecoveryTool(recoveryTool);
                }
                break;
            // Legacy support for old saves
            case "equippedTool":
                // Try to convert old tool to new system
                DiggingTool legacyDigging = createDiggingToolFromName(value);
                RecoveryTool legacyRecovery = createRecoveryToolFromName(value);
                if (legacyDigging != null) {
                    player.setEquippedDiggingTool(legacyDigging);
                }
                if (legacyRecovery != null) {
                    player.setEquippedRecoveryTool(legacyRecovery);
                }
                break;
        }
    }

    /**
     * Parse NPC data from save file.
     */
    private static void parseNPCData(NPC npc, String key, String value) {
        switch (key) {
            case "gold":
                npc.setGold(Integer.parseInt(value));
                break;
            case "equippedDiggingTool":
                DiggingTool diggingTool = createDiggingToolFromName(value);
                if (diggingTool != null) {
                    npc.setEquippedDiggingTool(diggingTool);
                }
                break;
            case "equippedRecoveryTool":
                RecoveryTool recoveryTool = createRecoveryToolFromName(value);
                if (recoveryTool != null) {
                    npc.setEquippedRecoveryTool(recoveryTool);
                }
                break;
            // Legacy support
            case "equippedTool":
                DiggingTool legacyDigging = createDiggingToolFromName(value);
                RecoveryTool legacyRecovery = createRecoveryToolFromName(value);
                if (legacyDigging != null) {
                    npc.setEquippedDiggingTool(legacyDigging);
                }
                if (legacyRecovery != null) {
                    npc.setEquippedRecoveryTool(legacyRecovery);
                }
                break;
        }
    }

    /**
     * Create a digging tool instance from its class name.
     */
    private static DiggingTool createDiggingToolFromName(String className) {
        switch (className) {
            case "Shovel":
                return new Shovel();
            case "Pickaxe":
                return new Pickaxe();
            case "HandDrill":
                return new HandDrill();
            // Legacy support
            case "RockerBox":
                return new Pickaxe(); // Convert old RockerBox to Pickaxe
            default:
                return new Shovel(); // Default fallback
        }
    }

    /**
     * Create a recovery tool instance from its class name.
     */
    private static RecoveryTool createRecoveryToolFromName(String className) {
        switch (className) {
            case "GoldPan":
                return new GoldPan();
            case "SmallSluice":
                return new SmallSluice();
            case "LargeSluice":
                return new LargeSluice();
            // Legacy support
            case "Pan":
                return new GoldPan(); // Convert old Pan to GoldPan
            case "RockerBox":
                return new SmallSluice(); // Convert old RockerBox to SmallSluice
            default:
                return new GoldPan(); // Default fallback
        }
    }

    /**
     * Auto-save the game (used on exit or phase transitions).
     */
    public static boolean autoSave(GameState gameState) {
        return saveGame(gameState, AUTO_SAVE_FILE.replace(SAVE_EXTENSION, ""));
    }

    /**
     * Load the auto-save file.
     */
    public static GameState loadAutoSave() {
        return loadGame(AUTO_SAVE_FILE.replace(SAVE_EXTENSION, ""));
    }

    /**
     * Check if an auto-save exists.
     */
    public static boolean autoSaveExists() {
        String fullPath = SAVE_DIR + "/" + AUTO_SAVE_FILE;
        return Files.exists(Paths.get(fullPath));
    }

    /**
     * List all saved games.
     */
    public static List<String> listSaveGames() {
        List<String> saves = new ArrayList<>();

        try {
            Path saveDir = Paths.get(SAVE_DIR);
            if (!Files.exists(saveDir)) {
                return saves;
            }

            Files.list(saveDir)
                .filter(path -> path.toString().endsWith(SAVE_EXTENSION))
                .forEach(path -> {
                    String fileName = path.getFileName().toString();
                    saves.add(fileName.replace(SAVE_EXTENSION, ""));
                });

        } catch (IOException e) {
            System.err.println("Failed to list save games: " + e.getMessage());
        }

        return saves;
    }

    /**
     * Delete a save game.
     */
    public static boolean deleteSave(String fileName) {
        try {
            String fullPath = SAVE_DIR + "/" + fileName + SAVE_EXTENSION;
            return Files.deleteIfExists(Paths.get(fullPath));
        } catch (IOException e) {
            System.err.println("Failed to delete save: " + e.getMessage());
            return false;
        }
    }
}
