package com.golddiggers.util;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;
import java.io.File;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Manages all game audio - sound effects and background music.
 * Supports loading, playing, and volume control for audio files.
 */
public class SoundManager {
    private static final String SOUND_DIR = "/sounds/";
    private static final String MUSIC_DIR = "/music/";

    // Sound effect cache
    private static Map<SoundEffect, MediaPlayer> soundEffects = new HashMap<>();

    // Background music player
    private static MediaPlayer musicPlayer;

    // Volume settings (0.0 to 1.0)
    private static double sfxVolume = 1.0;
    private static double musicVolume = 0.25;
    private static boolean sfxEnabled = true;
    private static boolean musicEnabled = true;

    /**
     * Sound effect enum for all game sounds.
     */
    public enum SoundEffect {
        DIG_GRAVEL("dig_gravel.wav"),
        DIG_CLAY("dig_clay.wav"),
        DIG_BEDROCK("dig_bedrock.wav"),
        GOLD_FOUND("gold_found.wav");

        private final String fileName;

        SoundEffect(String fileName) {
            this.fileName = fileName;
        }

        public String getFileName() {
            return fileName;
        }
    }

    /**
     * Initialize the sound system and preload sound effects.
     */
    public static void initialize() {
        System.out.println("Initializing Sound Manager...");

        // Preload all sound effects
        for (SoundEffect effect : SoundEffect.values()) {
            try {
                loadSoundEffect(effect);
            } catch (Exception e) {
                System.err.println("Warning: Could not load sound: " + effect.getFileName());
                // Continue loading other sounds
            }
        }

        System.out.println("Sound Manager initialized. " + soundEffects.size() + " sounds loaded.");
    }

    /**
     * Load a sound effect into memory.
     */
    private static void loadSoundEffect(SoundEffect effect) {
        try {
            URL soundURL = SoundManager.class.getResource(SOUND_DIR + effect.getFileName());

            if (soundURL != null) {
                Media sound = new Media(soundURL.toString());
                MediaPlayer player = new MediaPlayer(sound);
                player.setVolume(sfxVolume);
                soundEffects.put(effect, player);
            } else {
                // Sound file not found - create placeholder
                System.out.println("Note: Audio file not found: " + effect.getFileName());
            }
        } catch (Exception e) {
            System.err.println("Error loading sound effect: " + effect.getFileName());
            e.printStackTrace();
        }
    }

    /**
     * Play a sound effect.
     */
    public static void playSound(SoundEffect effect) {
        if (!sfxEnabled) return;

        MediaPlayer player = soundEffects.get(effect);
        if (player != null) {
            // Stop and reset if already playing
            player.stop();
            player.seek(Duration.ZERO);
            player.setVolume(sfxVolume);
            player.play();
        } else {
            // Fallback: Try to load and play
            try {
                loadSoundEffect(effect);
                player = soundEffects.get(effect);
                if (player != null) {
                    player.play();
                }
            } catch (Exception e) {
                // Silently fail - audio is optional
            }
        }
    }

    /**
     * Play a sound effect with custom volume.
     */
    public static void playSound(SoundEffect effect, double volume) {
        if (!sfxEnabled) return;

        MediaPlayer player = soundEffects.get(effect);
        if (player != null) {
            player.stop();
            player.seek(Duration.ZERO);
            player.setVolume(volume * sfxVolume);
            player.play();
        }
    }

    /**
     * Start playing background music (loops infinitely).
     */
    public static void playMusic(String musicFileName) {
        if (!musicEnabled) return;

        try {
            // Stop current music if playing
            if (musicPlayer != null) {
                musicPlayer.stop();
                musicPlayer.dispose();
            }

            URL musicURL = SoundManager.class.getResource(MUSIC_DIR + musicFileName);

            if (musicURL != null) {
                Media music = new Media(musicURL.toString());
                musicPlayer = new MediaPlayer(music);
                musicPlayer.setVolume(musicVolume);
                musicPlayer.setCycleCount(MediaPlayer.INDEFINITE); // Loop forever
                musicPlayer.play();
                System.out.println("Playing background music: " + musicFileName);
            } else {
                System.out.println("Note: Music file not found: " + musicFileName);
            }
        } catch (Exception e) {
            System.err.println("Error loading music: " + musicFileName);
            e.printStackTrace();
        }
    }

    /**
     * Stop background music.
     */
    public static void stopMusic() {
        if (musicPlayer != null) {
            musicPlayer.stop();
        }
    }

    /**
     * Pause background music.
     */
    public static void pauseMusic() {
        if (musicPlayer != null) {
            musicPlayer.pause();
        }
    }

    /**
     * Resume background music.
     */
    public static void resumeMusic() {
        if (musicPlayer != null && musicEnabled) {
            musicPlayer.play();
        }
    }

    /**
     * Set sound effects volume (0.0 to 1.0).
     */
    public static void setSfxVolume(double volume) {
        sfxVolume = Math.max(0.0, Math.min(1.0, volume));

        // Update all loaded sound effects
        for (MediaPlayer player : soundEffects.values()) {
            if (player != null) {
                player.setVolume(sfxVolume);
            }
        }
    }

    /**
     * Set music volume (0.0 to 1.0).
     */
    public static void setMusicVolume(double volume) {
        musicVolume = Math.max(0.0, Math.min(1.0, volume));

        if (musicPlayer != null) {
            musicPlayer.setVolume(musicVolume);
        }
    }

    /**
     * Enable or disable sound effects.
     */
    public static void setSfxEnabled(boolean enabled) {
        sfxEnabled = enabled;
    }

    /**
     * Enable or disable background music.
     */
    public static void setMusicEnabled(boolean enabled) {
        musicEnabled = enabled;

        if (!enabled && musicPlayer != null) {
            musicPlayer.pause();
        } else if (enabled && musicPlayer != null) {
            musicPlayer.play();
        }
    }

    /**
     * Get current SFX volume.
     */
    public static double getSfxVolume() {
        return sfxVolume;
    }

    /**
     * Get current music volume.
     */
    public static double getMusicVolume() {
        return musicVolume;
    }

    /**
     * Check if SFX is enabled.
     */
    public static boolean isSfxEnabled() {
        return sfxEnabled;
    }

    /**
     * Check if music is enabled.
     */
    public static boolean isMusicEnabled() {
        return musicEnabled;
    }

    /**
     * Clean up all audio resources.
     */
    public static void dispose() {
        // Stop and dispose all sound effects
        for (MediaPlayer player : soundEffects.values()) {
            if (player != null) {
                player.stop();
                player.dispose();
            }
        }
        soundEffects.clear();

        // Stop and dispose music
        if (musicPlayer != null) {
            musicPlayer.stop();
            musicPlayer.dispose();
            musicPlayer = null;
        }

        System.out.println("Sound Manager disposed.");
    }
}
