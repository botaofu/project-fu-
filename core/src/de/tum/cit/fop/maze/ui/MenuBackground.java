package de.tum.cit.fop.maze.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * MenuBackground - Premium animated background for menu screens.
 * Features: Aurora effect, shooting stars, floating orbs, and dynamic lighting.
 */
public class MenuBackground {
    private ShapeRenderer shapeRenderer;
    private List<Star> stars;
    private List<FloatingParticle> particles;
    private List<ShootingStar> shootingStars;
    private List<FloatingOrb> orbs;
    private float time = 0f;

    // Premium color palette
    private static final Color TOP_COLOR = new Color(0.02f, 0.02f, 0.08f, 1f);
    private static final Color MID_COLOR = new Color(0.05f, 0.03f, 0.12f, 1f);
    private static final Color BOTTOM_COLOR = new Color(0.08f, 0.04f, 0.18f, 1f);
    
    // Aurora colors
    private static final Color AURORA_1 = new Color(0.2f, 0.8f, 0.6f, 0.15f);
    private static final Color AURORA_2 = new Color(0.4f, 0.3f, 0.9f, 0.12f);
    private static final Color AURORA_3 = new Color(0.8f, 0.2f, 0.6f, 0.1f);

    private static class Star {
        float x, y;
        float size;
        float twinkleSpeed;
        float twinkleOffset;

        Star(float x, float y) {
            this.x = x;
            this.y = y;
            this.size = MathUtils.random(1f, 3f);
            this.twinkleSpeed = MathUtils.random(1f, 3f);
            this.twinkleOffset = MathUtils.random(0f, MathUtils.PI2);
        }

        float getAlpha(float time) {
            return 0.3f + 0.7f * (0.5f + 0.5f * MathUtils.sin(time * twinkleSpeed + twinkleOffset));
        }
    }

    private static class FloatingParticle {
        float x, y;
        float vx, vy;
        float size;
        Color color;
        float life;

        FloatingParticle(int screenWidth, int screenHeight) {
            reset(screenWidth, screenHeight, true);
        }

        void reset(int screenWidth, int screenHeight, boolean randomY) {
            x = MathUtils.random(0, screenWidth);
            y = randomY ? MathUtils.random(0, screenHeight) : -20;
            vx = MathUtils.random(-10f, 10f);
            vy = MathUtils.random(20f, 50f);
            size = MathUtils.random(2f, 6f);
            float hue = MathUtils.random(0.5f, 0.8f);
            color = new Color(hue * 0.5f, hue * 0.3f, hue, MathUtils.random(0.3f, 0.6f));
            life = 1f;
        }

        void update(float delta, int screenWidth, int screenHeight) {
            x += vx * delta;
            y += vy * delta;

            if (y > screenHeight + 20 || x < -20 || x > screenWidth + 20) {
                reset(screenWidth, screenHeight, false);
            }
        }
    }

    // Shooting star effect
    private static class ShootingStar {
        float x, y;
        float vx, vy;
        float length;
        float life;
        float maxLife;
        boolean active;

        ShootingStar() {
            active = false;
        }

        void spawn(int screenWidth, int screenHeight) {
            x = MathUtils.random(screenWidth * 0.3f, screenWidth);
            y = MathUtils.random(screenHeight * 0.5f, screenHeight);
            float speed = MathUtils.random(400f, 800f);
            float angle = MathUtils.random(200f, 240f);
            vx = MathUtils.cosDeg(angle) * speed;
            vy = MathUtils.sinDeg(angle) * speed;
            length = MathUtils.random(30f, 80f);
            maxLife = MathUtils.random(0.5f, 1.2f);
            life = maxLife;
            active = true;
        }

        void update(float delta) {
            if (!active) return;
            x += vx * delta;
            y += vy * delta;
            life -= delta;
            if (life <= 0) active = false;
        }
    }

    // Floating magical orb
    private static class FloatingOrb {
        float x, y;
        float baseY;
        float size;
        float phase;
        float speed;
        Color color;

        FloatingOrb(int screenWidth, int screenHeight) {
            x = MathUtils.random(0, screenWidth);
            baseY = MathUtils.random(screenHeight * 0.2f, screenHeight * 0.8f);
            y = baseY;
            size = MathUtils.random(15f, 40f);
            phase = MathUtils.random(0f, MathUtils.PI2);
            speed = MathUtils.random(0.5f, 1.5f);
            float hue = MathUtils.random(0f, 1f);
            if (hue < 0.33f) {
                color = new Color(0.3f, 0.7f, 1f, 0.3f); // Cyan
            } else if (hue < 0.66f) {
                color = new Color(0.8f, 0.3f, 1f, 0.25f); // Purple
            } else {
                color = new Color(1f, 0.5f, 0.3f, 0.2f); // Orange
            }
        }

        void update(float delta, float time) {
            y = baseY + MathUtils.sin(time * speed + phase) * 30f;
        }
    }

    public MenuBackground() {
        shapeRenderer = new ShapeRenderer();
        stars = new ArrayList<>();
        particles = new ArrayList<>();
        shootingStars = new ArrayList<>();
        orbs = new ArrayList<>();

        int screenWidth = Gdx.graphics.getWidth();
        int screenHeight = Gdx.graphics.getHeight();

        // Create more stars for premium look
        for (int i = 0; i < 200; i++) {
            stars.add(new Star(MathUtils.random(0, screenWidth), MathUtils.random(0, screenHeight)));
        }

        // Create floating particles
        for (int i = 0; i < 40; i++) {
            particles.add(new FloatingParticle(screenWidth, screenHeight));
        }

        // Create shooting stars pool
        for (int i = 0; i < 5; i++) {
            shootingStars.add(new ShootingStar());
        }

        // Create floating orbs
        for (int i = 0; i < 6; i++) {
            orbs.add(new FloatingOrb(screenWidth, screenHeight));
        }
    }

    public void update(float delta) {
        time += delta;

        int screenWidth = Gdx.graphics.getWidth();
        int screenHeight = Gdx.graphics.getHeight();

        for (FloatingParticle p : particles) {
            p.update(delta, screenWidth, screenHeight);
        }

        // Update shooting stars
        for (ShootingStar ss : shootingStars) {
            ss.update(delta);
        }

        // Randomly spawn shooting stars
        if (MathUtils.random() < 0.005f) {
            for (ShootingStar ss : shootingStars) {
                if (!ss.active) {
                    ss.spawn(screenWidth, screenHeight);
                    break;
                }
            }
        }

        // Update orbs
        for (FloatingOrb orb : orbs) {
            orb.update(delta, time);
        }
    }

    public void render() {
        int width = Gdx.graphics.getWidth();
        int height = Gdx.graphics.getHeight();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Simple gradient background (reduced GPU load)
        for (int y = 0; y < height; y += 8) {
            float t = (float) y / height;
            shapeRenderer.setColor(
                TOP_COLOR.r + (BOTTOM_COLOR.r - TOP_COLOR.r) * t,
                TOP_COLOR.g + (BOTTOM_COLOR.g - TOP_COLOR.g) * t,
                TOP_COLOR.b + (BOTTOM_COLOR.b - TOP_COLOR.b) * t,
                1f
            );
            shapeRenderer.rect(0, y, width, 8);
        }

        // Draw stars (simplified)
        for (Star star : stars) {
            float alpha = star.getAlpha(time);
            shapeRenderer.setColor(1f, 1f, 1f, alpha);
            shapeRenderer.circle(star.x, star.y, star.size);
        }

        // Draw moon (simplified)
        float moonX = width * 0.85f;
        float moonY = height * 0.8f;
        float moonRadius = 40f;

        // Moon glow (reduced layers)
        for (int i = 3; i > 0; i--) {
            float glowRadius = moonRadius + i * 10;
            float alpha = 0.1f * (1f - (float) i / 4);
            shapeRenderer.setColor(0.9f, 0.9f, 1f, alpha);
            shapeRenderer.circle(moonX, moonY, glowRadius);
        }

        // Moon body
        shapeRenderer.setColor(0.95f, 0.95f, 1f, 1f);
        shapeRenderer.circle(moonX, moonY, moonRadius);

        shapeRenderer.end();
    }

    public void resize(int width, int height) {
        // Redistribute stars
        stars.clear();
        for (int i = 0; i < 200; i++) {
            stars.add(new Star(MathUtils.random(0, width), MathUtils.random(0, height)));
        }
        // Redistribute orbs
        orbs.clear();
        for (int i = 0; i < 6; i++) {
            orbs.add(new FloatingOrb(width, height));
        }
    }

    public void dispose() {
        if (shapeRenderer != null) {
            shapeRenderer.dispose();
        }
    }
}
