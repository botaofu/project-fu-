package de.tum.cit.fop.maze.effects;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * ParticleSystem - Advanced particle effects for the game.
 * Supports various effect types like explosions, sparkles, trails, etc.
 */
public class ParticleSystem {
    private static ParticleSystem instance;
    private List<Particle> particles;
    private ShapeRenderer shapeRenderer;

    public enum EffectType {
        EXPLOSION,      // 爆炸效果
        SPARKLE,        // 闪光效果
        TRAIL,          // 拖尾效果
        HEAL,           // 治疗效果
        DAMAGE,         // 伤害效果
        COLLECT,        // 收集效果
        PORTAL,         // 传送门效果
        DUST,           // 灰尘效果
        FIRE,           // 火焰效果
        ICE,            // 冰霜效果
        MAGIC           // 魔法效果
    }

    /**
     * Single particle data.
     */
    private static class Particle {
        Vector2 position;
        Vector2 velocity;
        Color color;
        float size;
        float life;
        float maxLife;
        float rotation;
        float rotationSpeed;
        boolean fadeOut;
        boolean shrink;

        Particle(float x, float y, float vx, float vy, Color color, float size, float life) {
            this.position = new Vector2(x, y);
            this.velocity = new Vector2(vx, vy);
            this.color = new Color(color);
            this.size = size;
            this.life = life;
            this.maxLife = life;
            this.rotation = MathUtils.random(360f);
            this.rotationSpeed = MathUtils.random(-180f, 180f);
            this.fadeOut = true;
            this.shrink = true;
        }

        void update(float delta) {
            position.add(velocity.x * delta, velocity.y * delta);
            velocity.scl(0.98f); // 阻力
            life -= delta;
            rotation += rotationSpeed * delta;

            if (fadeOut) {
                color.a = Math.max(0, life / maxLife);
            }
        }

        boolean isDead() {
            return life <= 0;
        }

        float getScale() {
            if (shrink) {
                return size * (life / maxLife);
            }
            return size;
        }
    }

    private ParticleSystem() {
        particles = new ArrayList<>();
        shapeRenderer = new ShapeRenderer();
    }

    public static ParticleSystem getInstance() {
        if (instance == null) {
            instance = new ParticleSystem();
        }
        return instance;
    }

    /**
     * Spawn particles at a location with a specific effect type.
     */
    public void spawn(float x, float y, EffectType type) {
        switch (type) {
            case EXPLOSION:
                spawnExplosion(x, y);
                break;
            case SPARKLE:
                spawnSparkle(x, y);
                break;
            case TRAIL:
                spawnTrail(x, y);
                break;
            case HEAL:
                spawnHeal(x, y);
                break;
            case DAMAGE:
                spawnDamage(x, y);
                break;
            case COLLECT:
                spawnCollect(x, y);
                break;
            case PORTAL:
                spawnPortal(x, y);
                break;
            case DUST:
                spawnDust(x, y);
                break;
            case FIRE:
                spawnFire(x, y);
                break;
            case ICE:
                spawnIce(x, y);
                break;
            case MAGIC:
                spawnMagic(x, y);
                break;
        }
    }

    private void spawnExplosion(float x, float y) {
        for (int i = 0; i < 20; i++) {
            float angle = MathUtils.random(360f);
            float speed = MathUtils.random(50f, 150f);
            float vx = MathUtils.cosDeg(angle) * speed;
            float vy = MathUtils.sinDeg(angle) * speed;
            Color color = new Color(1f, MathUtils.random(0.3f, 0.8f), 0f, 1f);
            particles.add(new Particle(x, y, vx, vy, color, MathUtils.random(2f, 5f), MathUtils.random(0.3f, 0.8f)));
        }
    }

    private void spawnSparkle(float x, float y) {
        for (int i = 0; i < 8; i++) {
            float angle = MathUtils.random(360f);
            float speed = MathUtils.random(20f, 60f);
            float vx = MathUtils.cosDeg(angle) * speed;
            float vy = MathUtils.sinDeg(angle) * speed;
            Color color = new Color(1f, 1f, MathUtils.random(0.5f, 1f), 1f);
            particles.add(new Particle(x, y, vx, vy, color, MathUtils.random(1f, 3f), MathUtils.random(0.2f, 0.5f)));
        }
    }

    private void spawnTrail(float x, float y) {
        float vx = MathUtils.random(-10f, 10f);
        float vy = MathUtils.random(-5f, 15f);
        Color color = new Color(0.8f, 0.8f, 1f, 0.6f);
        particles.add(new Particle(x, y, vx, vy, color, MathUtils.random(1f, 2f), 0.3f));
    }

    private void spawnHeal(float x, float y) {
        for (int i = 0; i < 12; i++) {
            float offsetX = MathUtils.random(-10f, 10f);
            float vy = MathUtils.random(30f, 80f);
            Color color = new Color(0.2f, 1f, 0.3f, 1f);
            particles.add(new Particle(x + offsetX, y, 0, vy, color, MathUtils.random(2f, 4f), MathUtils.random(0.5f, 1f)));
        }
    }

    private void spawnDamage(float x, float y) {
        for (int i = 0; i < 15; i++) {
            float angle = MathUtils.random(360f);
            float speed = MathUtils.random(30f, 100f);
            float vx = MathUtils.cosDeg(angle) * speed;
            float vy = MathUtils.sinDeg(angle) * speed;
            Color color = new Color(1f, 0.1f, 0.1f, 1f);
            particles.add(new Particle(x, y, vx, vy, color, MathUtils.random(2f, 4f), MathUtils.random(0.2f, 0.5f)));
        }
    }

    private void spawnCollect(float x, float y) {
        for (int i = 0; i < 10; i++) {
            float angle = i * 36f;
            float speed = 50f;
            float vx = MathUtils.cosDeg(angle) * speed;
            float vy = MathUtils.sinDeg(angle) * speed;
            Color color = new Color(1f, 0.9f, 0.2f, 1f);
            particles.add(new Particle(x, y, vx, vy, color, 3f, 0.4f));
        }
    }

    private void spawnPortal(float x, float y) {
        for (int i = 0; i < 25; i++) {
            float angle = MathUtils.random(360f);
            float radius = MathUtils.random(5f, 20f);
            float px = x + MathUtils.cosDeg(angle) * radius;
            float py = y + MathUtils.sinDeg(angle) * radius;
            float vx = MathUtils.cosDeg(angle + 90) * 30f;
            float vy = MathUtils.sinDeg(angle + 90) * 30f;
            Color color = new Color(0.5f, 0.2f, 1f, 1f);
            particles.add(new Particle(px, py, vx, vy, color, MathUtils.random(1f, 3f), MathUtils.random(0.3f, 0.7f)));
        }
    }

    private void spawnDust(float x, float y) {
        for (int i = 0; i < 5; i++) {
            float vx = MathUtils.random(-20f, 20f);
            float vy = MathUtils.random(5f, 20f);
            Color color = new Color(0.6f, 0.5f, 0.4f, 0.5f);
            particles.add(new Particle(x + MathUtils.random(-5f, 5f), y, vx, vy, color, MathUtils.random(2f, 4f), MathUtils.random(0.3f, 0.6f)));
        }
    }

    private void spawnFire(float x, float y) {
        for (int i = 0; i < 8; i++) {
            float vx = MathUtils.random(-15f, 15f);
            float vy = MathUtils.random(40f, 80f);
            float r = MathUtils.random(0.8f, 1f);
            float g = MathUtils.random(0.2f, 0.6f);
            Color color = new Color(r, g, 0f, 1f);
            particles.add(new Particle(x + MathUtils.random(-5f, 5f), y, vx, vy, color, MathUtils.random(3f, 6f), MathUtils.random(0.2f, 0.5f)));
        }
    }

    private void spawnIce(float x, float y) {
        for (int i = 0; i < 10; i++) {
            float angle = MathUtils.random(360f);
            float speed = MathUtils.random(20f, 50f);
            float vx = MathUtils.cosDeg(angle) * speed;
            float vy = MathUtils.sinDeg(angle) * speed;
            Color color = new Color(0.7f, 0.9f, 1f, 0.8f);
            particles.add(new Particle(x, y, vx, vy, color, MathUtils.random(2f, 4f), MathUtils.random(0.4f, 0.8f)));
        }
    }

    private void spawnMagic(float x, float y) {
        for (int i = 0; i < 15; i++) {
            float angle = MathUtils.random(360f);
            float speed = MathUtils.random(10f, 40f);
            float vx = MathUtils.cosDeg(angle) * speed;
            float vy = MathUtils.sinDeg(angle) * speed + 20f;
            float hue = MathUtils.random(0.5f, 0.9f);
            Color color = new Color(hue, 0.3f, 1f, 1f);
            particles.add(new Particle(x, y, vx, vy, color, MathUtils.random(1f, 3f), MathUtils.random(0.5f, 1f)));
        }
    }

    /**
     * Update all particles.
     */
    public void update(float delta) {
        Iterator<Particle> iter = particles.iterator();
        while (iter.hasNext()) {
            Particle p = iter.next();
            p.update(delta);
            if (p.isDead()) {
                iter.remove();
            }
        }
    }

    /**
     * Render all particles using ShapeRenderer.
     */
    public void render(SpriteBatch batch) {
        if (particles.isEmpty()) return;

        batch.end();

        shapeRenderer.setProjectionMatrix(batch.getProjectionMatrix());
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (Particle p : particles) {
            shapeRenderer.setColor(p.color);
            float scale = p.getScale();
            shapeRenderer.circle(p.position.x, p.position.y, scale);
        }

        shapeRenderer.end();

        batch.begin();
    }

    /**
     * Clear all particles.
     */
    public void clear() {
        particles.clear();
    }

    /**
     * Get particle count.
     */
    public int getParticleCount() {
        return particles.size();
    }

    /**
     * Dispose resources.
     */
    public void dispose() {
        if (shapeRenderer != null) {
            shapeRenderer.dispose();
        }
    }
}
