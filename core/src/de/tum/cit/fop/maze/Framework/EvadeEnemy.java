package de.tum.cit.fop.maze.Framework;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import java.util.Random;

public class EvadeEnemy extends Enemy {
    private float evadeRange = 3f;
    private Random random = new Random();
    private int[] directions = {0, 1, 2, 3};

    public EvadeEnemy(int x, int y, TextureRegion texture) {
        super(x, y, texture);
        this.detectionRange = 4f;
        this.moveSpeed = 2.5f;
        this.moveCooldownMax = 0.6f;
        this.moveCooldown = 0f;
    }

    @Override
    public void update(float delta, Vector2 playerPos, Player.CanWalkHere canWalkHere) {
        moveCooldown -= delta;
        float distance = distanceToPlayer(playerPos);

        if (distance < evadeRange) {
            state = EnemyState.EVADE;
            if (moveCooldown <= 0) {
                moveAwayFromPlayer(playerPos, canWalkHere);
                moveCooldown = moveCooldownMax;
            }
        } else if (distance < detectionRange) {
            state = EnemyState.RETREAT;
            if (moveCooldown <= 0) {
                moveAwayFromPlayer(playerPos, canWalkHere);
                moveCooldown = moveCooldownMax * 0.8f;
            }
        } else {
            state = EnemyState.PATROL;
            if (moveCooldown <= 0) {
                int randomDir = directions[random.nextInt(4)];
                int dx = 0, dy = 0;
                switch (randomDir) {
                    case 0: dy = 1; break;
                    case 1: dy = -1; break;
                    case 2: dx = -1; break;
                    case 3: dx = 1; break;
                }
                if (canWalkHere.canWalk((int)(gridPosition.x + dx), (int)(gridPosition.y + dy))) {
                    gridPosition.add(dx, dy);
                }
                moveCooldown = moveCooldownMax;
            }
        }
    }
}