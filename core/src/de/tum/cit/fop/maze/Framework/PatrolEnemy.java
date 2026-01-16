package de.tum.cit.fop.maze.Framework;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import java.util.Random;

public class PatrolEnemy extends Enemy {
    private Random random = new Random();
    private int[] directions = {0, 1, 2, 3};

    public PatrolEnemy(int x, int y, TextureRegion texture) {
        super(x, y, texture);
        this.detectionRange = 4f;
        this.moveCooldownMax = 0.5f;
        this.moveCooldown = 0f;
    }

    @Override
    public void update(float delta, Vector2 playerPos, Player.CanWalkHere canWalkHere) {
        moveCooldown -= delta;
        float distance = distanceToPlayer(playerPos);

        // 修改点 2：如果距离够近，或者已经被激怒(isProvoked)，就开始追
        if (distance < detectionRange || isProvoked) {
            state = EnemyState.CHASE;

            if (moveCooldown <= 0) {
                moveTowardsPlayer(playerPos, canWalkHere);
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