package de.tum.cit.fop.maze.effects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * ScreenEffects - Full screen visual effects like screen shake, flash, fade, etc.
 */
public class ScreenEffects {
    private static ScreenEffects instance;

    // Screen shake
    private float shakeIntensity = 0f;
    private float shakeDuration = 0f;
    private float shakeTimer = 0f;
    private float shakeOffsetX = 0f;
    private float shakeOffsetY = 0f;

    // Screen flash
    private Color flashColor = new Color(1, 1, 1, 0);
    private float flashDuration = 0f;
    private float flashTimer = 0f;

    // Screen fade
    private Color fadeColor = new Color(0, 0, 0, 0);
    private float fadeTargetAlpha = 0f;
    private float fadeDuration = 0f;
    private float fadeTimer = 0f;
    private boolean fading = false;

    // Vignette effect
    private float vignetteIntensity = 0f;
    private float vignetteTargetIntensity = 0f;

    // Damage overlay
    private float damageOverlayAlpha = 0f;

    private ShapeRenderer shapeRenderer;

    private ScreenEffects() {
        shapeRenderer = new ShapeRenderer();
    }

    public static ScreenEffects getInstance() {
        if (instance == null) {
            instance = new ScreenEffects();
        }
        return instance;
    }

    /**
     * Trigger screen shake effect.
     */
    public void shake(float intensity, float duration) {
        this.shakeIntensity = intensity;
        this.shakeDuration = duration;
        this.shakeTimer = duration;
    }

    /**
     * Trigger screen flash effect.
     */
    public void flash(Color color, float duration) {
        this.flashColor = new Color(color.r, color.g, color.b, 1f);
        this.flashDuration = duration;
        this.flashTimer = duration;
    }

    /**
     * Flash white (for hits, etc.)
     */
    public void flashWhite(float duration) {
        flash(Color.WHITE, duration);
    }

    /**
     * Flash red (for damage) - subtle effect
     */
    public void flashRed(float duration) {
        flash(new Color(1f, 0.2f, 0.2f, 0.3f), duration);
    }

    /**
     * Fade to black.
     */
    public void fadeToBlack(float duration) {
        fadeColor = new Color(0, 0, 0, fadeColor.a);
        fadeTargetAlpha = 1f;
        fadeDuration = duration;
        fadeTimer = 0f;
        fading = true;
    }

    /**
     * Fade from black.
     */
    public void fadeFromBlack(float duration) {
        fadeColor = new Color(0, 0, 0, 1f);
        fadeTargetAlpha = 0f;
        fadeDuration = duration;
        fadeTimer = 0f;
        fading = true;
    }

    /**
     * Set vignette intensity (0-1).
     */
    public void setVignette(float intensity) {
        this.vignetteTargetIntensity = Math.max(0, Math.min(1, intensity));
    }

    /**
     * Show damage overlay.
     */
    public void showDamageOverlay() {
        this.damageOverlayAlpha = 0.5f;
    }

    /**
     * Update all effects.
     */
    public void update(float delta) {
        // Update screen shake
        if (shakeTimer > 0) {
            shakeTimer -= delta;
            float progress = shakeTimer / shakeDuration;
            float currentIntensity = shakeIntensity * progress;
            shakeOffsetX = (float) (Math.random() * 2 - 1) * currentIntensity;
            shakeOffsetY = (float) (Math.random() * 2 - 1) * currentIntensity;
        } else {
            shakeOffsetX = 0;
            shakeOffsetY = 0;
        }

        // Update screen flash
        if (flashTimer > 0) {
            flashTimer -= delta;
            flashColor.a = flashTimer / flashDuration;
        } else {
            flashColor.a = 0;
        }

        // Update fade
        if (fading) {
            fadeTimer += delta;
            float progress = Math.min(1f, fadeTimer / fadeDuration);
            float startAlpha = fadeTargetAlpha == 1f ? 0f : 1f;
            fadeColor.a = startAlpha + (fadeTargetAlpha - startAlpha) * progress;

            if (fadeTimer >= fadeDuration) {
                fading = false;
                fadeColor.a = fadeTargetAlpha;
            }
        }

        // Update vignette
        vignetteIntensity += (vignetteTargetIntensity - vignetteIntensity) * delta * 5f;

        // Update damage overlay
        if (damageOverlayAlpha > 0) {
            damageOverlayAlpha -= delta * 2f;
            if (damageOverlayAlpha < 0) damageOverlayAlpha = 0;
        }
    }

    /**
     * Render screen effects (call after game rendering).
     */
    public void render() {
        int width = Gdx.graphics.getWidth();
        int height = Gdx.graphics.getHeight();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Render damage overlay
        if (damageOverlayAlpha > 0) {
            shapeRenderer.setColor(1f, 0f, 0f, damageOverlayAlpha * 0.3f);
            shapeRenderer.rect(0, 0, width, height);
        }

        // Render vignette
        if (vignetteIntensity > 0.01f) {
            renderVignette(width, height);
        }

        // Render flash
        if (flashColor.a > 0.01f) {
            shapeRenderer.setColor(flashColor);
            shapeRenderer.rect(0, 0, width, height);
        }

        // Render fade
        if (fadeColor.a > 0.01f) {
            shapeRenderer.setColor(fadeColor);
            shapeRenderer.rect(0, 0, width, height);
        }

        shapeRenderer.end();
    }

    /**
     * Render vignette effect.
     */
    private void renderVignette(int width, int height) {
        int steps = 20;
        float maxAlpha = vignetteIntensity * 0.7f;

        for (int i = 0; i < steps; i++) {
            float progress = (float) i / steps;
            float alpha = maxAlpha * progress * progress;
            shapeRenderer.setColor(0, 0, 0, alpha);

            float borderSize = (1f - progress) * Math.min(width, height) * 0.3f;

            // Top
            shapeRenderer.rect(0, height - borderSize / steps, width, borderSize / steps);
            // Bottom
            shapeRenderer.rect(0, 0, width, borderSize / steps);
            // Left
            shapeRenderer.rect(0, 0, borderSize / steps, height);
            // Right
            shapeRenderer.rect(width - borderSize / steps, 0, borderSize / steps, height);
        }
    }

    /**
     * Get shake offset for camera.
     */
    public float getShakeOffsetX() {
        return shakeOffsetX;
    }

    public float getShakeOffsetY() {
        return shakeOffsetY;
    }

    /**
     * Check if currently fading.
     */
    public boolean isFading() {
        return fading;
    }

    /**
     * Reset all effects.
     */
    public void reset() {
        shakeTimer = 0;
        flashTimer = 0;
        fading = false;
        fadeColor.a = 0;
        damageOverlayAlpha = 0;
        vignetteIntensity = 0;
        vignetteTargetIntensity = 0;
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
