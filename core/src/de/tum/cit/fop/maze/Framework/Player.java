package de.tum.cit.fop.maze.Framework;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

public class Player extends Object {
    // --- 基础属性 ---
    private float moveSpeed = 5f;
    private float runSpeedMultiplier = 1.5f;
    private boolean isRunning = false;

    // --- 生命与耐力 ---
    private int lives = 3;
    private int health = 100;
    private int maxHealth = 100;

    public float stamina = 100f;
    public float maxStamina = 100f;
    private boolean hasKey = false;

    // --- 道具状态 ---
    private boolean hasShield = false;       // 是否有护盾
    private float berserkTimer = 0f;         // 狂暴剩余时间

    // --- 动画状态 ---
    private float stateTime = 0f;
    private boolean isMoving = false;
    private int facingDirection = 1;

    // --- 冷却计时器 ---
    private float moveTimer = 0f;
    private float walkDelay = 0.15f;
    private float runDelay = 0.10f;

    private float attackCooldown = 0f;
    private float attackDuration = 0.3f;

    // 受伤无敌时间
    private float damageTimer = 0f;
    private float damageDuration = 1.0f;

    private int experience = 0;
    private int level = 1;
    private int score = 0;

    public Player(int x, int y, TextureRegion texture) {
        super(x, y, texture);
    }

    @Override
    public void update(float delta) {
        stateTime += delta;
        if (attackCooldown > 0) attackCooldown -= delta;
        if (moveTimer > 0) moveTimer -= delta;
        if (damageTimer > 0) damageTimer -= delta;

        // 狂暴计时器倒数
        if (berserkTimer > 0) {
            berserkTimer -= delta;
        }

        // 耐力自动恢复
        if (stamina < maxStamina) {
            stamina += 15 * delta;
            if (stamina > maxStamina) stamina = maxStamina;
        }

        isMoving = false;
    }

    public boolean tryMove(int direction, CanWalkHere canWalkHere) {
        this.facingDirection = direction;
        if (moveTimer > 0 || isAttacking()) return false;
        Vector2 newPos = gridPosition.cpy();
        switch (direction) {
            case 0: newPos.y += 1; break;
            case 1: newPos.y -= 1; break;
            case 2: newPos.x -= 1; break;
            case 3: newPos.x += 1; break;
        }
        if (canWalkHere.canWalk((int) newPos.x, (int) newPos.y)) {
            gridPosition.set(newPos);
            this.isMoving = true;
            boolean effectiveRun = isRunning && stamina > 10;
            if (effectiveRun) {
                this.moveTimer = runDelay;
                this.stamina -= 5;
            } else {
                this.moveTimer = walkDelay;
            }
            return true;
        }
        return false;
    }

    // --- 核心：受伤逻辑 ---
    public void takeDamage(int amount) {
        if (damageTimer > 0 || lives <= 0) return;

        // 【护盾逻辑】如果有护盾，抵消本次伤害
        if (hasShield) {
            hasShield = false;
            damageTimer = 1.0f; // 依然给一点无敌时间
            return;
        }

        this.health -= amount;
        this.damageTimer = damageDuration;

        if (this.health <= 0) {
            this.lives--;
            if (this.lives > 0) {
                this.health = this.maxHealth;
            } else {
                this.health = 0;
            }
        }
    }

    public void takeDamage() { takeDamage(20); }

    public boolean attack() {
        if (attackCooldown <= 0) {
            attackCooldown = attackDuration;
            stateTime = 0;
            return true;
        }
        return false;
    }

    // --- 道具效果方法 ---
    public void addLife() {
        this.lives++;
        this.health = Math.min(this.health + 50, maxHealth);
    }

    public void activateShield() { this.hasShield = true; }
    public void activateBerserk(float duration) {
        this.berserkTimer = duration;
        this.stamina = maxStamina; // 顺便回满耐力
    }
    public boolean isBerserk() { return berserkTimer > 0; }
    public boolean hasShield() { return hasShield; }

    // --- Getters & Setters ---
    public int getHealth() { return health; }
    public void setHealth(int health) { this.health = health; }

    public void doAttackAnim() { attack(); }
    public boolean isAttacking() { return attackCooldown > 0; }
    public boolean isMoving() { return isMoving; }
    public float getStateTime() { return stateTime; }
    public int getFacingDirection() { return facingDirection; }

    public Vector2 getFacingDirectionVector() {
        switch (facingDirection) {
            case 0: return new Vector2(0, 1);
            case 1: return new Vector2(0, -1);
            case 2: return new Vector2(-1, 0);
            case 3: return new Vector2(1, 0);
            default: return new Vector2(0, -1);
        }
    }

    public void setRunning(boolean running) { isRunning = running; }
    public float getCurrentSpeed() {
        float speed = isRunning ? moveSpeed * runSpeedMultiplier : moveSpeed;
        if (isBerserk()) speed *= 1.2f;
        return speed;
    }
    public void collectKey() { hasKey = true; }
    public void addExperience(int exp) { experience += exp; if (experience >= 100 * level) levelUp(); }
    public void levelUp() { level++; experience = 0; lives++; }
    public int getLives() { return lives; }
    public boolean hasKey() { return hasKey; }
    public boolean isDamaged() { return damageTimer > 0; }
    public float getDamageProgress() { return 1f - (damageTimer / damageDuration); }
    public void setLives(int lives) { this.lives = lives; }
    public void setHasKey(boolean hasKey) { this.hasKey = hasKey; }
    public int getExperience() { return experience; }
    public int getLevel() { return level; }
    public void setExperience(int exp) { this.experience = exp; }
    public void setLevel(int level) { this.level = level; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public void addScore(int points) { this.score += points; }

    // --- 新增：用于存档的 Getter/Setter ---
    public float getBerserkTimer() { return berserkTimer; }
    public void setBerserkTimer(float berserkTimer) { this.berserkTimer = berserkTimer; }
    public void setHasShield(boolean hasShield) { this.hasShield = hasShield; }

    @FunctionalInterface
    public interface CanWalkHere {
        boolean canWalk(int x, int y);
    }
}