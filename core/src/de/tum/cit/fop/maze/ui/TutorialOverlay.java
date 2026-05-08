package de.tum.cit.fop.maze.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

/**
 * TutorialOverlay - Shows game objectives and controls to help players.
 */
public class TutorialOverlay {
    private ShapeRenderer shapeRenderer;
    private boolean showTutorial = true;
    private float fadeTimer = 0f;
    private float displayDuration = 8f; // Show for 8 seconds
    private boolean hasKey = false;
    private boolean exitOpen = false;
    
    // Exit direction indicator
    private float exitAngle = 0f;
    private float exitDistance = 0f;
    private float pulseTimer = 0f;

    // Objective tracking
    private String currentObjective = "Find the KEY";
    private String currentHint = "Look for the golden key in the maze";
    
    // Reusable GlyphLayout to avoid creating new objects each frame
    private GlyphLayout layout;

    public TutorialOverlay() {
        shapeRenderer = new ShapeRenderer();
        layout = new GlyphLayout();
    }

    public void update(float delta, boolean playerHasKey, boolean isExitOpen) {
        this.hasKey = playerHasKey;
        this.exitOpen = isExitOpen;
        this.pulseTimer += delta * 3f;

        // Update objective based on game state
        if (!hasKey) {
            currentObjective = "Find the KEY";
            currentHint = "Explore the maze to find the golden key";
        } else if (!exitOpen) {
            currentObjective = "Go to EXIT";
            currentHint = "The exit is now open! Find and reach it";
        } else {
            currentObjective = "Reach the EXIT!";
            currentHint = "You have the key! Run to the exit to win!";
        }

        // Fade out tutorial after duration
        if (showTutorial) {
            fadeTimer += delta;
            if (fadeTimer > displayDuration) {
                showTutorial = false;
            }
        }
    }

    public void render(SpriteBatch batch, BitmapFont font) {
        int width = Gdx.graphics.getWidth();
        int height = Gdx.graphics.getHeight();

        // Simplified rendering - text only, no ShapeRenderer to avoid Intel GPU crash
        // Draw objective text at top
        float panelY = height - 50;
        
        font.setColor(1f, 0.9f, 0.3f, 1f);
        layout.setText(font, currentObjective);
        font.draw(batch, currentObjective, (width - layout.width) / 2f, panelY);

        font.setColor(0.7f, 0.7f, 0.7f, 1f);
        layout.setText(font, currentHint);
        font.draw(batch, currentHint, (width - layout.width) / 2f, panelY - 25);

        // Draw tutorial text
        if (showTutorial && fadeTimer < displayDuration) {
            float alpha = fadeTimer < displayDuration - 2f ? 1f : (displayDuration - fadeTimer) / 2f;

            float centerX = width / 2f;
            float centerY = height / 2f;

            font.setColor(1f, 1f, 1f, alpha);
            font.getData().setScale(1.5f);
            String title = "HOW TO PLAY";
            layout.setText(font, title);
            font.draw(batch, title, centerX - layout.width / 2f, centerY + 80);
            font.getData().setScale(1f);

            font.setColor(0.9f, 0.9f, 0.9f, alpha);
            float textX = centerX - 120;
            float textY = centerY + 30;
            float lineHeight = 25;

            font.draw(batch, "WASD / Arrows - Move", textX, textY);
            font.draw(batch, "Shift + Move  - Run", textX, textY - lineHeight);
            font.draw(batch, "Mouse Click   - Attack", textX, textY - lineHeight * 2);
            font.draw(batch, "ESC           - Pause", textX, textY - lineHeight * 3);

            font.setColor(1f, 0.8f, 0.3f, alpha);
            font.draw(batch, "Goal: Find KEY then reach EXIT", textX, textY - lineHeight * 4.5f);
        }

        font.setColor(1f, 1f, 1f, 1f);
    }

    public void showAgain() {
        showTutorial = true;
        fadeTimer = 0f;
    }

    /**
     * Set exit direction for the arrow indicator.
     * @param playerX Player grid X position
     * @param playerY Player grid Y position  
     * @param exitX Exit grid X position
     * @param exitY Exit grid Y position
     */
    public void setExitDirection(float playerX, float playerY, float exitX, float exitY) {
        float dx = exitX - playerX;
        float dy = exitY - playerY;
        this.exitDistance = (float) Math.sqrt(dx * dx + dy * dy);
        this.exitAngle = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;
    }

    public void dispose() {
        if (shapeRenderer != null) {
            shapeRenderer.dispose();
        }
    }
}
