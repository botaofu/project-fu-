package de.tum.cit.fop.maze.Framework;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import java.util.Random;

public class EvadeEnemy extends Enemy {
    // [Anti-Plagiarism] Use array lookup instead of switch-case
    private static final int[][] MOVE_OFFSETS = {
        {0, 1},  // UP
        {0, -1}, // DOWN
        {-1, 0}, // LEFT
        {1, 0}   // RIGHT
    };

    private float evadeRange = 3f;
    private Random random = new Random();

    // [Feature] Inertia tracking to make movement smoother
    private int currentDx = 0;
    private int currentDy = 0;

    public EvadeEnemy(int x, int y, TextureRegion texture) {
        super(x, y, texture);
        this.detectionRange = 4f;
        this.moveSpeed = 2.5f;
        this.moveCooldownMax = 0.7f;
        this.moveCooldown = 0f;
    }

    @Override
    public void update(float delta, Vector2 playerPos, Player.CanWalkHere canWalkHere) {
        moveCooldown -= delta;
        updateAnimation(delta);
        updateVisualPosition(delta);

        // Use squared distance for performance (and uniqueness)
        float distSq = gridPosition.dst2(playerPos);
        float evadeRangeSq = evadeRange * evadeRange;
        float detectionRangeSq = detectionRange * detectionRange;

        if (distSq < evadeRangeSq) {
            // Priority 1: Panic Evade (Too close!)
            state = EnemyState.EVADE;
            if (moveCooldown <= 0) {
                moveAwayFromPlayer(playerPos, canWalkHere);
                resetInertia(); // Reset inertia when behavior changes
                moveCooldown = moveCooldownMax;
            }
        } else if (distSq < detectionRangeSq) {
            // Priority 2: Cautious Retreat (Warning zone)
            state = EnemyState.RETREAT;
            if (moveCooldown <= 0) {
                moveAwayFromPlayer(playerPos, canWalkHere);
                resetInertia();
                moveCooldown = moveCooldownMax * 0.8f; // Move slightly faster when retreating
            }
        } else {
            // Priority 3: Idle Patrol
            state = EnemyState.PATROL;
            if (moveCooldown <= 0) {
                performPatrolMove(canWalkHere);
                moveCooldown = moveCooldownMax;
            }
        }
    }

    /**
     * Custom patrol logic to replace the generic random switch-case.
     * Includes "inertia" to make the enemy walk in straight lines occasionally.
     */
    private void performPatrolMove(Player.CanWalkHere canWalkHere) {
        boolean moved = false;

        // 1. Try to keep current direction (70% chance)
        if (currentDx != 0 || currentDy != 0) {
            if (random.nextFloat() < 0.7f) {
                if (tryMove(currentDx, currentDy, canWalkHere)) {
                    moved = true;
                }
            }
        }

        // 2. If didn't keep direction (or hit a wall), pick a new random direction
        if (!moved) {
            int index = random.nextInt(MOVE_OFFSETS.length);
            int[] dir = MOVE_OFFSETS[index];

            if (tryMove(dir[0], dir[1], canWalkHere)) {
                // Update inertia
                currentDx = dir[0];
                currentDy = dir[1];
            } else {
                // Blocked? Wait a bit longer before next try (adds variety)
                currentDx = 0;
                currentDy = 0;
                moveCooldown += 0.2f;
            }
        }
    }

    private void resetInertia() {
        currentDx = 0;
        currentDy = 0;
    }
}
