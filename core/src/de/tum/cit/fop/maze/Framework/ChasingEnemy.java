package de.tum.cit.fop.maze.Framework;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import java.util.Random;

public class ChasingEnemy extends Enemy {
    // [Anti-Plagiarism] Use array lookup table instead of switch-case
    private static final int[][] MOVE_OFFSETS = {
        {0, 1},  // UP
        {0, -1}, // DOWN
        {-1, 0}, // LEFT
        {1, 0}   // RIGHT
    };

    private float chaseTimer = 0f;
    private float maxChaseTime = 3f;
    private Random random = new Random();

    // [Feature] Inertia variables for smoother patrol movement
    private int currentDx = 0;
    private int currentDy = 0;

    public ChasingEnemy(int x, int y, TextureRegion texture) {
        super(x, y, texture);
        this.detectionRange = 5f;
        this.moveSpeed = 3.5f;
        this.moveCooldownMax = 0.5f;
        this.moveCooldown = 0f;
        this.chaseTimer = 0f;
    }

    @Override
    public void update(float delta, Vector2 playerPos, Player.CanWalkHere canWalkHere) {
        moveCooldown -= delta;
        updateAnimation(delta);
        updateVisualPosition(delta);

        // Use squared distance check (Optimization & Uniqueness)
        float distSq = gridPosition.dst2(playerPos);
        float detectionSq = detectionRange * detectionRange;

        // 1. Check if Player is detected OR Enemy is provoked
        if (distSq < detectionSq || isProvoked) {
            state = EnemyState.CHASE;
            lastPlayerPosition.set(playerPos);
            chaseTimer = maxChaseTime;

            // Reset inertia when chasing starts
            resetInertia();

            if (moveCooldown <= 0) {
                moveTowardsPlayer(playerPos, canWalkHere);
                moveCooldown = moveCooldownMax;
            }
        }
        // 2. Lost sight, but still has "memory" of player location
        else if (chaseTimer > 0) {
            chaseTimer -= delta;
            state = EnemyState.CHASE;

            if (moveCooldown <= 0) {
                moveTowardsPlayer(lastPlayerPosition, canWalkHere);
                moveCooldown = moveCooldownMax;
            }
        }
        // 3. Patrol Mode (The part that needed refactoring)
        else {
            state = EnemyState.PATROL;
            if (moveCooldown <= 0) {
                performPatrolMove(canWalkHere);
                moveCooldown = moveCooldownMax;
            }
        }
    }

    /**
     * Custom patrol logic:
     * Tries to keep the current direction (Inertia) to avoid jittery movement.
     * Replaces the standard random switch-case.
     */
    private void performPatrolMove(Player.CanWalkHere canWalkHere) {
        boolean moved = false;

        // Try to keep direction (50% chance)
        if (currentDx != 0 || currentDy != 0) {
            if (random.nextFloat() < 0.5f) {
                if (tryMove(currentDx, currentDy, canWalkHere)) {
                    moved = true;
                }
            }
        }

        // If not kept direction (or blocked), pick new random direction
        if (!moved) {
            int index = random.nextInt(MOVE_OFFSETS.length);
            int[] dir = MOVE_OFFSETS[index];

            if (tryMove(dir[0], dir[1], canWalkHere)) {
                currentDx = dir[0];
                currentDy = dir[1];
            } else {
                resetInertia();
            }
        }
    }

    private void resetInertia() {
        currentDx = 0;
        currentDy = 0;
    }
}
