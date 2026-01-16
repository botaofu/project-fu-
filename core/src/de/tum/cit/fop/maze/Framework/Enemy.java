package de.tum.cit.fop.maze.Framework;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

public abstract class Enemy extends Object {
    public enum EnemyState {
        PATROL, CHASE, EVADE, RETREAT
    }

    protected EnemyState state = EnemyState.PATROL;
    protected float moveSpeed = 3f;
    protected float detectionRange = 10f;
    protected float moveCooldown = 0f;
    protected float moveCooldownMax = 0.5f;
    protected Vector2 patrolTarget;
    protected Vector2 lastPlayerPosition;

    protected boolean isProvoked = false;

    public Enemy(int x, int y, TextureRegion texture) {
        super(x, y, texture);
        this.patrolTarget = new Vector2(x, y);
        this.lastPlayerPosition = new Vector2(x, y);
    }

    public abstract void update(float delta, Vector2 playerPos, Player. CanWalkHere canWalkHere);

    protected void moveTowardsPlayer(Vector2 playerPos, Player.CanWalkHere canWalkHere) {
        float dx = playerPos.x - gridPosition.x;
        float dy = playerPos.y - gridPosition.y;
        boolean tryXFirst = Math.abs(dx) > Math.abs(dy);

        if (tryXFirst) {
            if (dx != 0 && tryMove((dx > 0 ? 1 : -1), 0, canWalkHere)) return;
            if (dy != 0 && tryMove(0, (dy > 0 ? 1 : -1), canWalkHere)) return;
        } else {
            if (dy != 0 && tryMove(0, (dy > 0 ? 1 : -1), canWalkHere)) return;
            if (dx != 0 && tryMove((dx > 0 ? 1 : -1), 0, canWalkHere)) return;
        }
    }

    protected void moveAwayFromPlayer(Vector2 playerPos, Player.CanWalkHere canWalkHere) {
        float dx = gridPosition.x - playerPos.x;
        float dy = gridPosition.y - playerPos.y;
        boolean tryXFirst = Math.abs(dx) > Math.abs(dy);

        if (tryXFirst) {
            if (dx != 0 && tryMove((dx > 0 ? 1 : -1), 0, canWalkHere)) return;
            if (dy != 0 && tryMove(0, (dy > 0 ? 1 : -1), canWalkHere)) return;
        } else {
            if (dy != 0 && tryMove(0, (dy > 0 ? 1 : -1), canWalkHere)) return;
            if (dx != 0 && tryMove((dx > 0 ? 1 : -1), 0, canWalkHere)) return;
        }
    }

    private boolean tryMove(int dx, int dy, Player.CanWalkHere canWalkHere) {
        int newX = (int) (gridPosition.x + dx);
        int newY = (int) (gridPosition.y + dy);
        if (canWalkHere.canWalk(newX, newY)) {
            gridPosition.add(dx, dy);
            return true;
        }
        return false;
    }

    protected float distanceToPlayer(Vector2 playerPos) {
        return gridPosition.dst(playerPos);
    }

    public void provoke() {
        this.isProvoked = true;
    }

    public EnemyState getState() {
        return state;
    }

    public void setState(EnemyState state) {
        this.state = state;
    }
}