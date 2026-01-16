package de.tum.cit.fop.maze.Framework;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import java.util.Random;
import de.tum.cit.fop.maze.Framework.Player.CanWalkHere;

public class ChasingEnemy extends Enemy {
    private float chaseTimer = 0f;
    private float maxChaseTime = 3f;
    private Random random = new Random();
    private int[] directions = {0, 1, 2, 3};

    public ChasingEnemy(int x, int y, TextureRegion texture) {
        super(x, y, texture);
        this.detectionRange = 5f;
        this.moveSpeed = 3.5f;
        this.moveCooldownMax = 0.4f;
        this.moveCooldown = 0f;
        this.chaseTimer = 0f;
    }

    @Override
    public void update(float delta, Vector2 playerPos, Player.CanWalkHere canWalkHere) {
        moveCooldown -= delta;
        float distance = distanceToPlayer(playerPos);

        if (distance < detectionRange || isProvoked) {
            state = EnemyState.CHASE;
            lastPlayerPosition.set(playerPos);
            chaseTimer = maxChaseTime;

            if (moveCooldown <= 0) {
                moveTowardsPlayer(playerPos, canWalkHere);
                moveCooldown = moveCooldownMax;
            }
        } else if (chaseTimer > 0) {
            chaseTimer -= delta;
            state = EnemyState.CHASE;
            if (moveCooldown <= 0) {
                moveTowardsPlayer(lastPlayerPosition, canWalkHere);
                moveCooldown = moveCooldownMax;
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