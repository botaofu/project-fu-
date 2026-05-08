package de.tum.cit.fop.maze.Framework; // 请确保包名正确

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils; // 需要导入这个用于随机数
import com.badlogic.gdx.math.Vector2;

public abstract class Enemy extends Object {

    public interface EnemyCollisionChecker {
        boolean isOccupiedByEnemy(int x, int y, Enemy self);
    }
    public enum EnemyState {
        PATROL, CHASE, EVADE, RETREAT
    }

    public enum Direction {
        DOWN, LEFT, RIGHT, UP
    }

    public enum EnemyType {
        ORANGE_CHAR(0), BLUE_CHAR(1), RED_CHAR(2), SKELETON(3),
        YELLOW_SLIME(4), BROWN_CREATURE(5), GHOST(6), SPIDER(7);

        private final int textureIndex;
        EnemyType(int index) { this.textureIndex = index; }
        public int getTextureRow() { return textureIndex; }
    }

    protected EnemyState state = EnemyState.PATROL;
    protected Direction direction = Direction.DOWN;
    protected EnemyType enemyType = EnemyType.ORANGE_CHAR;
    protected float moveSpeed = 3f;

    protected Vector2 visualPosition;
    protected float lerpSpeed = 5f;
    protected float detectionRange = 10f;
    protected float moveCooldown = 0f;
    protected float moveCooldownMax = 0.6f;
    protected Vector2 patrolTarget;
    protected Vector2 lastPlayerPosition;
    protected float animationTimer = 0f;

    protected boolean isProvoked = false;

    // --- 新增：血量属性 ---
    protected int maxHealth;
    protected int currentHealth;

    protected EnemyCollisionChecker enemyCollisionChecker;

    public Enemy(int x, int y, TextureRegion texture) {
        super(x, y, texture);
        this.patrolTarget = new Vector2(x, y);
        this.lastPlayerPosition = new Vector2(x, y);
        this.visualPosition = new Vector2(x, y);

        // --- 改动 1: 初始化随机血量 (100 - 1000) ---
        this.maxHealth = MathUtils.random(100, 1000);
        this.currentHealth = this.maxHealth;
    }

    public Enemy(int x, int y, TextureRegion texture, EnemyType type) {
        this(x, y, texture);
        this.enemyType = type;
    }

    // --- 新增：受伤逻辑 (实现“被攻击了去攻击人物”) ---
    public void takeDamage(int amount) {
        this.currentHealth -= amount;

        // 受伤反馈：立刻被激怒，并切换到追逐状态
        this.isProvoked = true;
        this.state = EnemyState.CHASE;

        if (this.currentHealth <= 0) {
            this.currentHealth = 0;
            // 这里可以添加死亡逻辑，比如从列表中移除或播放动画
        }
    }

    // --- 改动 3: 优化的移动逻辑 (防卡墙) ---
    protected void moveTowardsPlayer(Vector2 playerPos, Player.CanWalkHere canWalkHere) {
        float dx = playerPos.x - gridPosition.x;
        float dy = playerPos.y - gridPosition.y;

        // 确定理想的移动方向
        int signX = (dx > 0) ? 1 : -1;
        int signY = (dy > 0) ? 1 : -1;

        boolean preferX = Math.abs(dx) > Math.abs(dy);

        // 尝试顺序：
        // 1. 最优方向 (距离最远轴)
        // 2. 次优方向 (距离较近轴)
        // 3. 侧面绕行 (如果最优方向堵住了，尝试往非目标方向走一步来绕过墙角)

        if (preferX) {
            // 方案 A: 优先试 X，通了就走
            if (dx != 0 && tryMove(signX, 0, canWalkHere)) return;
            // 方案 B: X 走不通，试 Y，通了就走
            if (dy != 0 && tryMove(0, signY, canWalkHere)) return;

            // 方案 C (防卡墙关键):
            // 如果 X 和 Y 都走不通（比如卡在直角墙角），尝试往反方向的 Y 走一步
            // 这样可以让怪物“滑”过墙角
            if (tryMove(0, -signY, canWalkHere)) return;
            if (tryMove(0, (MathUtils.randomBoolean() ? 1 : -1), canWalkHere)) return; // 实在不行随机动一下

        } else {
            // 方案 A: 优先试 Y
            if (dy != 0 && tryMove(0, signY, canWalkHere)) return;
            // 方案 B: Y 走不通，试 X
            if (dx != 0 && tryMove(signX, 0, canWalkHere)) return;

            // 方案 C (防卡墙): 尝试侧向绕行
            if (tryMove(-signX, 0, canWalkHere)) return;
            if (tryMove((MathUtils.randomBoolean() ? 1 : -1), 0, canWalkHere)) return;
        }
    }

    // 保持原样的远离逻辑，或者也可以应用类似的防卡墙逻辑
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
        // 如果都被堵死，尝试随机方向逃跑
        int randomDir = MathUtils.random(0, 3);
        int rdx = 0, rdy = 0;
        switch(randomDir) {
            case 0: rdx = 1; break;
            case 1: rdx = -1; break;
            case 2: rdy = 1; break;
            case 3: rdy = -1; break;
        }
        tryMove(rdx, rdy, canWalkHere);
    }

    protected void updateVisualPosition(float delta) {
        if (visualPosition == null) {
            visualPosition = new Vector2(gridPosition);
        }
        visualPosition.x += (gridPosition.x - visualPosition.x) * lerpSpeed * delta;
        visualPosition.y += (gridPosition.y - visualPosition.y) * lerpSpeed * delta;
    }

    public Vector2 getVisualPosition() {
        return visualPosition != null ? visualPosition : gridPosition;
    }

    public EnemyType getEnemyType() { return enemyType; }
    public void setEnemyType(EnemyType type) { this.enemyType = type; }

    public abstract void update(float delta, Vector2 playerPos, Player.CanWalkHere canWalkHere);

    public void update(float delta, Vector2 playerPos, Player.CanWalkHere canWalkHere, EnemyCollisionChecker enemyChecker) {
        this.enemyCollisionChecker = enemyChecker;
        update(delta, playerPos, canWalkHere);
    }

    protected boolean tryMove(int dx, int dy, Player.CanWalkHere canWalkHere) {
        int newX = (int) (gridPosition.x + dx);
        int newY = (int) (gridPosition.y + dy);

        if (!canWalkHere.canWalk(newX, newY)) {
            return false;
        }
        if (enemyCollisionChecker != null && enemyCollisionChecker.isOccupiedByEnemy(newX, newY, this)) {
            return false;
        }
        gridPosition.add(dx, dy);
        if (dx > 0) direction = Direction.RIGHT;
        else if (dx < 0) direction = Direction.LEFT;
        else if (dy > 0) direction = Direction.UP;
        else if (dy < 0) direction = Direction.DOWN;
        return true;
    }

    protected float distanceToPlayer(Vector2 playerPos) {
        return gridPosition.dst(playerPos);
    }

    public void provoke() {
        this.isProvoked = true;
    }

    public EnemyState getState() { return state; }
    public void setState(EnemyState state) { this.state = state; }
    public Direction getDirection() { return direction; }

    public void adjustSpeedForLevel(int level) {
        this.moveCooldownMax = Math.max(0.25f, 0.8f - (level - 1) * 0.05f);
    }

    public float getMoveCooldownMax() { return moveCooldownMax; }
    public void setMoveCooldownMax(float cooldown) { this.moveCooldownMax = cooldown; }

    public int getAnimationFrame() {
        return ((int)(animationTimer * 6)) % 3;
    }

    protected void updateAnimation(float delta) {
        animationTimer += delta;
    }

    // Getter for health (UI可能需要)
    public int getCurrentHealth() { return currentHealth; }
    public int getMaxHealth() { return maxHealth; }
}
