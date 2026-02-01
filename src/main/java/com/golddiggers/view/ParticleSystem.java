package com.golddiggers.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Manages particle effects for visual feedback (digging, gold collection, etc.)
 */
public class ParticleSystem {
    private List<Particle> particles = new ArrayList<>();
    private Random random = new Random();

    /**
     * Create dirt/dust particles when digging terrain.
     */
    public void createDigParticles(double x, double y, Color terrainColor) {
        // Create 8-12 particles
        int count = 8 + random.nextInt(5);
        for (int i = 0; i < count; i++) {
            double vx = (random.nextDouble() - 0.5) * 60; // Horizontal velocity
            double vy = -20 - random.nextDouble() * 40;   // Upward velocity
            double life = 0.5 + random.nextDouble() * 0.5; // 0.5-1 second lifespan

            // Vary the color slightly
            Color particleColor = terrainColor.deriveColor(
                random.nextDouble() * 20 - 10, // Hue shift
                1.0,
                0.8 + random.nextDouble() * 0.4, // Brightness variation
                0.8  // Alpha
            );

            particles.add(new Particle(x, y, vx, vy, life, particleColor, 6));  // Doubled from 3 to 6
        }
    }

    /**
     * Create gold sparkle particles when collecting gold.
     */
    public void createGoldParticles(double x, double y) {
        // Create 15-20 sparkle particles
        int count = 15 + random.nextInt(6);
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 30 + random.nextDouble() * 50;
            double vx = Math.cos(angle) * speed;
            double vy = Math.sin(angle) * speed;
            double life = 0.8 + random.nextDouble() * 0.4; // 0.8-1.2 seconds

            // Gold colors
            Color[] goldColors = {
                Color.GOLD,
                Color.rgb(255, 223, 0),
                Color.rgb(255, 255, 150),
                Color.rgb(255, 200, 50)
            };
            Color particleColor = goldColors[random.nextInt(goldColors.length)];

            particles.add(new Particle(x, y, vx, vy, life, particleColor, 8));  // Doubled from 4 to 8
        }
    }

    /**
     * Update all particles (movement, lifetime).
     */
    public void update(double deltaTime) {
        Iterator<Particle> iterator = particles.iterator();
        while (iterator.hasNext()) {
            Particle p = iterator.next();
            p.update(deltaTime);
            if (p.isDead()) {
                iterator.remove();
            }
        }
    }

    /**
     * Render all particles to the canvas.
     */
    public void render(GraphicsContext gc, double cameraX, double cameraY) {
        for (Particle p : particles) {
            p.render(gc, cameraX, cameraY);
        }
    }

    /**
     * Individual particle with position, velocity, and lifetime.
     */
    private static class Particle {
        double x, y;           // Position
        double vx, vy;         // Velocity
        double life;           // Remaining lifetime (seconds)
        double maxLife;        // Initial lifetime
        Color color;
        double size;

        // Physics
        private static final double GRAVITY = 150.0; // Pixels per second squared
        private static final double DRAG = 0.98;     // Air resistance

        public Particle(double x, double y, double vx, double vy, double life, Color color, double size) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.life = life;
            this.maxLife = life;
            this.color = color;
            this.size = size;
        }

        public void update(double deltaTime) {
            // Apply gravity
            vy += GRAVITY * deltaTime;

            // Apply drag
            vx *= Math.pow(DRAG, deltaTime * 60);
            vy *= Math.pow(DRAG, deltaTime * 60);

            // Update position
            x += vx * deltaTime;
            y += vy * deltaTime;

            // Decrease lifetime
            life -= deltaTime;
        }

        public void render(GraphicsContext gc, double cameraX, double cameraY) {
            double screenX = x - cameraX;
            double screenY = y - cameraY;

            // Fade out as particle dies
            double alpha = Math.max(0, life / maxLife);
            Color fadedColor = Color.rgb(
                (int)(color.getRed() * 255),
                (int)(color.getGreen() * 255),
                (int)(color.getBlue() * 255),
                alpha * color.getOpacity()
            );

            gc.setFill(fadedColor);
            gc.fillOval(screenX - size / 2, screenY - size / 2, size, size);
        }

        public boolean isDead() {
            return life <= 0;
        }
    }
}
