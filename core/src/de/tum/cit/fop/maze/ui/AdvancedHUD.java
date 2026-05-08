package de.tum.cit.fop.maze.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import de.tum.cit.fop.maze.Framework.Player;
import de.tum.cit.fop.maze.game.GameState;

/**
 * AdvancedHUD - A modern, animated HUD system with visual effects.
 */
public class AdvancedHUD {
    private ShapeRenderer shapeRenderer;
    private BitmapFont font;
    private GlyphLayout layout;

    // Animation values
    private float displayedHealth = 100f;
    private float displayedStamina = 100f;
    private int displayedScore = 0;
    private int displayedLives = 3;

    // Pulse effects
    private float healthPulse = 0f;
    private float staminaPulse = 0f;
    private float scorePulse = 0f;
    
    // Exit arrow indicator
    private float exitAngle = 0f;
    private float exitArrowPulse = 0f;
    
    // Survival mode
    private boolean survivalMode = false;
    private int survivalWave = 1;

    // Colors
    private static final Color HEALTH_COLOR = new Color(0.9f, 0.2f, 0.2f, 1f);
    private static final Color HEALTH_BG_COLOR = new Color(0.3f, 0.1f, 0.1f, 0.8f);
    private static final Color STAMINA_COLOR = new Color(0.2f, 0.7f, 0.9f, 1f);
    private static final Color STAMINA_BG_COLOR = new Color(0.1f, 0.2f, 0.3f, 0.8f);
    private static final Color SHIELD_COLOR = new Color(0.3f, 0.8f, 1f, 1f);
    private static final Color BERSERK_COLOR = new Color(1f, 0.5f, 0.1f, 1f);
    private static final Color PANEL_COLOR = new Color(0.1f, 0.1f, 0.15f, 0.85f);
    private static final Color BORDER_COLOR = new Color(0.4f, 0.4f, 0.5f, 1f);

    // Layout constants
    private static final float PADDING = 15f;
    private static final float BAR_WIDTH = 200f;
    private static final float BAR_HEIGHT = 20f;
    private static final float CORNER_RADIUS = 5f;

    public AdvancedHUD(BitmapFont font) {
        this.shapeRenderer = new ShapeRenderer();
        this.font = font;
        this.layout = new GlyphLayout();
    }

    /**
     * Update HUD animations.
     */
    public void update(float delta, Player player, GameState gameState) {
        if (player == null || gameState == null) return;

        // Smooth health bar animation
        float targetHealth = player.getHealth();
        float healthDiff = targetHealth - displayedHealth;
        displayedHealth += healthDiff * delta * 8f;
        if (Math.abs(healthDiff) > 5) {
            healthPulse = 1f;
        }

        // Smooth stamina bar animation
        float targetStamina = player.getStamina();
        float staminaDiff = targetStamina - displayedStamina;
        displayedStamina += staminaDiff * delta * 10f;
        if (Math.abs(staminaDiff) > 10) {
            staminaPulse = 0.5f;
        }

        // Score animation
        int targetScore = gameState.getScore();
        if (targetScore != displayedScore) {
            int scoreDiff = targetScore - displayedScore;
            displayedScore += Math.max(1, Math.abs(scoreDiff) / 10) * Math.signum(scoreDiff);
            if (displayedScore > targetScore) displayedScore = targetScore;
            scorePulse = 1f;
        }

        // Lives change detection
        if (player.getLives() != displayedLives) {
            displayedLives = player.getLives();
            healthPulse = 1f;
        }

        // Decay pulse effects
        healthPulse = Math.max(0, healthPulse - delta * 3f);
        staminaPulse = Math.max(0, staminaPulse - delta * 3f);
        scorePulse = Math.max(0, scorePulse - delta * 2f);
    }

    /**
     * Render the HUD.
     */
    public void render(SpriteBatch batch, Player player, GameState gameState) {
        if (player == null || gameState == null) return;

        batch.end();

        int screenWidth = Gdx.graphics.getWidth();
        int screenHeight = Gdx.graphics.getHeight();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        // 设置shapeRenderer使用与batch相同的投影矩阵
        shapeRenderer.setProjectionMatrix(batch.getProjectionMatrix());
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Draw main panel background
        float panelWidth = BAR_WIDTH + PADDING * 3 + 60;
        float panelHeight = 120;
        drawRoundedRect(PADDING - 5, screenHeight - panelHeight - PADDING + 5, panelWidth, panelHeight, 8f, PANEL_COLOR);

        // Draw health bar
        float healthY = screenHeight - PADDING - BAR_HEIGHT - 10;
        drawBar(PADDING + 50, healthY, BAR_WIDTH, BAR_HEIGHT, displayedHealth / 100f, HEALTH_COLOR, HEALTH_BG_COLOR, healthPulse);

        // Draw stamina bar
        float staminaY = healthY - BAR_HEIGHT - 10;
        drawBar(PADDING + 50, staminaY, BAR_WIDTH, BAR_HEIGHT * 0.7f, displayedStamina / 100f, STAMINA_COLOR, STAMINA_BG_COLOR, staminaPulse);

        // Draw shield indicator if active
        if (player.hasShield()) {
            float shieldY = staminaY - 25;
            shapeRenderer.setColor(SHIELD_COLOR);
            shapeRenderer.circle(PADDING + 20, shieldY, 8);
        }

        // Draw berserk indicator if active
        if (player.isBerserk()) {
            float berserkY = staminaY - 25;
            shapeRenderer.setColor(BERSERK_COLOR);
            float berserkX = player.hasShield() ? PADDING + 45 : PADDING + 20;
            for (int i = 0; i < 3; i++) {
                float angle = i * 120 + Gdx.graphics.getFrameId() * 2;
                float x = berserkX + MathUtils.cosDeg(angle) * 5;
                float y = berserkY + MathUtils.sinDeg(angle) * 5;
                shapeRenderer.circle(x, y, 4);
            }
        }

        // Draw lives as hearts
        float livesY = screenHeight - PADDING - 8;
        for (int i = 0; i < displayedLives; i++) {
            float heartX = PADDING + 10 + i * 18;
            drawHeart(heartX, livesY, 7f, healthPulse > 0 ? 1.2f : 1f);
        }

        // Draw score panel (top right)
        float scorePanelWidth = 210;
        float scorePanelX = screenWidth - scorePanelWidth - PADDING;
        drawRoundedRect(scorePanelX+10, screenHeight - 75 - PADDING, scorePanelWidth, 80, 8f, PANEL_COLOR);

        // Draw key indicator if player has key
        if (player.hasKey()) {
            float keyX = scorePanelX + 15;
            float keyY = screenHeight - PADDING - 30;
            shapeRenderer.setColor(1f, 0.85f, 0.2f, 1f);
            shapeRenderer.circle(keyX, keyY, 6);
            shapeRenderer.rect(keyX - 2, keyY - 15, 4, 12);
        }
        
        // Draw exit direction arrow (below stamina bar, more visible)
        float arrowX = PADDING + 130;
        float arrowY = staminaY - 55;
        drawExitArrow(arrowX, arrowY, exitAngle, 35f);

        shapeRenderer.end();

        // Draw text
        batch.begin();

        // Health text
        font.setColor(1f, 1f, 1f, 1f);
        String healthText = "HP";
        font.draw(batch, healthText, PADDING + 15, healthY + BAR_HEIGHT - 3);

        // Stamina text
        String staminaText = "SP";
        font.draw(batch, staminaText, PADDING + 15, staminaY + BAR_HEIGHT * 0.7f - 1);

        // Score text with pulse effect
        String scoreText = "SCORE: " + displayedScore;
        layout.setText(font, scoreText);
        float scoreX = scorePanelX + (scorePanelWidth - layout.width);
        float scoreY = screenHeight - PADDING - 18;
        
        if (scorePulse > 0) {
            font.setColor(1f, 1f, 0.5f, 1f);
        } else {
            font.setColor(1f, 1f, 1f, 1f);
        }
        font.draw(batch, scoreText, scoreX-10, scoreY+5);

        // Time display
        float time = gameState.getTimeElapsed();
        int minutes = (int) (time / 60);
        int seconds = (int) (time % 60);
        String timeText = String.format("%02d:%02d", minutes, seconds);
        layout.setText(font, timeText);
        float timeX = scorePanelX + (scorePanelWidth - layout.width) / 2;
        font.setColor(0.8f, 0.8f, 0.8f, 1f);
        font.draw(batch, timeText, timeX+15, scoreY - 25);
        
        // Draw survival wave indicator (left side, below arrow)
        if (survivalMode) {
            String waveText = "WAVE " + survivalWave;
            layout.setText(font, waveText);
            float waveX = PADDING + 80;
            float waveY = staminaY - 90;
            font.setColor(0f, 1f, 1f, 1f); // Cyan color
            font.draw(batch, waveText, waveX, waveY);
        }

        font.setColor(1f, 1f, 1f, 1f);
    }
    
    /**
     * Set survival mode state for HUD display.
     */
    public void setSurvivalMode(boolean survivalMode, int wave) {
        this.survivalMode = survivalMode;
        this.survivalWave = wave;
    }

    /**
     * Draw a progress bar with glow effect.
     */
    private void drawBar(float x, float y, float width, float height, float progress, Color fillColor, Color bgColor, float pulse) {
        progress = MathUtils.clamp(progress, 0f, 1f);

        // Background
        shapeRenderer.setColor(bgColor);
        shapeRenderer.rect(x, y, width, height);

        // Fill with pulse effect
        float pulseWidth = width * progress;
        Color glowColor = new Color(fillColor.r, fillColor.g, fillColor.b, fillColor.a * (1f + pulse * 0.5f));
        shapeRenderer.setColor(glowColor);
        shapeRenderer.rect(x, y, pulseWidth, height);

        // Highlight on top
        shapeRenderer.setColor(1f, 1f, 1f, 0.2f);
        shapeRenderer.rect(x, y + height * 0.6f, pulseWidth, height * 0.3f);

        // Border
        shapeRenderer.setColor(BORDER_COLOR);
        shapeRenderer.rectLine(x, y, x + width, y, 1);
        shapeRenderer.rectLine(x, y + height, x + width, y + height, 1);
        shapeRenderer.rectLine(x, y, x, y + height, 1);
        shapeRenderer.rectLine(x + width, y, x + width, y + height, 1);
    }

    /**
     * Draw a rounded rectangle.
     */
    private void drawRoundedRect(float x, float y, float width, float height, float radius, Color color) {
        shapeRenderer.setColor(color);
        // Main body
        shapeRenderer.rect(x + radius, y, width - radius * 2, height);
        shapeRenderer.rect(x, y + radius, width, height - radius * 2);
        // Corners
        shapeRenderer.circle(x + radius, y + radius, radius);
        shapeRenderer.circle(x + width - radius, y + radius, radius);
        shapeRenderer.circle(x + radius, y + height - radius, radius);
        shapeRenderer.circle(x + width - radius, y + height - radius, radius);
    }

    /**
     * Draw a heart shape.
     */
    private void drawHeart(float x, float y, float size, float scale) {
        size *= scale;
        shapeRenderer.setColor(HEALTH_COLOR);
        shapeRenderer.circle(x - size * 0.3f, y, size * 0.5f);
        shapeRenderer.circle(x + size * 0.3f, y, size * 0.5f);
        shapeRenderer.triangle(
            x - size * 0.8f, y - size * 0.1f,
            x + size * 0.8f, y - size * 0.1f,
            x, y - size * 1.2f
        );
    }

    /**
     * Draw exit direction arrow indicator.
     */
    private void drawExitArrow(float centerX, float centerY, float angle, float size) {
        // Pulsing effect
        float pulse = 1f + MathUtils.sin(exitArrowPulse) * 0.15f;
        size *= pulse;
        
        // 1. Draw circle background FIRST - solid black for contrast
        shapeRenderer.setColor(0.1f, 0.1f, 0.1f, 1f);
        shapeRenderer.circle(centerX, centerY, size * 0.85f);
        
        // 2. Draw white border ring
        shapeRenderer.setColor(1f, 1f, 1f, 1f);
        for (int i = 0; i < 36; i++) {
            float a1 = i * 10 * MathUtils.degreesToRadians;
            float a2 = (i + 1) * 10 * MathUtils.degreesToRadians;
            shapeRenderer.rectLine(
                centerX + MathUtils.cos(a1) * size * 0.9f,
                centerY + MathUtils.sin(a1) * size * 0.9f,
                centerX + MathUtils.cos(a2) * size * 0.9f,
                centerY + MathUtils.sin(a2) * size * 0.9f,
                3f
            );
        }
        
        // 3. Calculate arrow points
        float rad = angle * MathUtils.degreesToRadians;
        float tipX = centerX + MathUtils.cos(rad) * size * 0.75f;
        float tipY = centerY + MathUtils.sin(rad) * size * 0.75f;
        
        float backAngle1 = rad + MathUtils.PI * 0.8f;
        float backAngle2 = rad - MathUtils.PI * 0.8f;
        float backX1 = centerX + MathUtils.cos(backAngle1) * size * 0.5f;
        float backY1 = centerY + MathUtils.sin(backAngle1) * size * 0.5f;
        float backX2 = centerX + MathUtils.cos(backAngle2) * size * 0.5f;
        float backY2 = centerY + MathUtils.sin(backAngle2) * size * 0.5f;
        
        // 4. Draw arrow triangle LAST - bright orange for visibility
        shapeRenderer.setColor(1f, 0.5f, 0f, 1f);
        shapeRenderer.triangle(tipX, tipY, backX1, backY1, backX2, backY2);
    }
    
    /**
     * Set exit direction for the arrow indicator.
     */
    public void setExitDirection(float playerX, float playerY, float exitX, float exitY) {
        float dx = exitX - playerX;
        float dy = exitY - playerY;
        this.exitAngle = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;
    }
    
    /**
     * Update exit arrow pulse animation.
     */
    public void updateExitArrow(float delta) {
        exitArrowPulse += delta * 4f;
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
