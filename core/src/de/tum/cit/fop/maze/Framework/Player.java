package de.tum.cit.fop.maze.Framework;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

// 继承框架的 Object
public class Player extends de.tum.cit.fop.maze.Framework.Object {

    // ✅ 1. 移动检测接口
    @FunctionalInterface
    public interface CanWalkHere {
        boolean canWalk(float x, float y);
    }

    // --- 基础属性 ---
    private float moveSpeed = 5f;
    private float runSpeedMultiplier = 1.5f;
    private boolean isRunning = false;

    // --- 生命与耐力 ---
    private int lives = 2;
    private int health = 100;
    private int maxHealth = 100;

    public float stamina = 100f;
    public float maxStamina = 100f;
    private boolean hasKey = false;

    // --- 道具状态 ---
    private boolean hasShield = false;
    private float berserkTimer = 0f;

    // --- 动画状态 ---
    private float stateTime = 0f;
    private boolean isMoving = false;
    private int facingDirection = 1;

    // --- 移动与物理 ---
    private Vector2 visualPosition;
    private Vector2 velocity;
    private float baseSpeed = 4f;
    private float runSpeedBonus = 2f;

    // --- 冷却与状态 ---
    private boolean canTakeDamage = true;
    private float damageTimer = 0f;
    private float damageDuration = 1f;
    private float attackCooldown = 0f;
    private float attackDuration = 0.4f;
    private boolean isAttacking = false;

    // 经验和等级
    private int experience = 0;
    private int level = 1;
    private int score = 0;

    // ==========================================
    // ✅ 2. 修复构造函数 (解决报错的关键)
    // ==========================================

    // 我们只保留这一个主构造函数，防止 "引用不明确" 的报错
    // 同时也修复了 "float 转 int" 的报错
    public Player(float x, float y, CanWalkHere collider) {
        // 父类 Object 需要 (int, int, TextureRegion)
        // 我们强制把 x, y 转为 int，第三个参数传 null (反正会有动画覆盖)
        super((int)x, (int)y, null);

        this.visualPosition = new Vector2(x, y);
        this.velocity = new Vector2(0, 0);
    }

    // 这是一个辅助构造函数，GameController 调用 new Player(x, y, null) 时会走上面那个
    // 如果 GameController 调用 new Player(x, y) 则走这个
    public Player(float x, float y) {
        this(x, y, null);
    }

    // ==========================================

    @Override
    public void update(float delta) {
        stateTime += delta;

        // 计时器更新
        if (attackCooldown > 0) attackCooldown -= delta;
        if (attackCooldown <= 0) isAttacking = false;

        if (damageTimer > 0) {
            damageTimer -= delta;
            if (damageTimer <= 0) canTakeDamage = true;
        }

        if (berserkTimer > 0) berserkTimer -= delta;

        // 耐力自动恢复
        if (!isRunning && stamina < maxStamina) {
            stamina += 15 * delta;
            if (stamina > maxStamina) stamina = maxStamina;
        }
    }

    /**
     * 移动逻辑
     */
    public void move(float dx, float dy, float delta, CanWalkHere canWalkHere) {
        if (isAttacking()) return;

        if (dx == 0 && dy == 0) {
            isMoving = false;
            return;
        }

        // 设置朝向 (8方向)
        if (dx>0 && dy>0) facingDirection = 5;
        else if (dx>0 && dy<0) facingDirection = 7;
        else if (dx<0 && dy>0) facingDirection = 4;
        else if (dx<0 && dy<0) facingDirection = 6;
        else if (dx>0) facingDirection = 3;
        else if (dx<0) facingDirection = 2;
        else if (dy>0) facingDirection = 0;
        else if (dy<0) facingDirection = 1;

        // 计算速度
        boolean effectiveRun = isRunning && stamina > 10;
        float speed = baseSpeed;
        if (effectiveRun) {
            speed += runSpeedBonus;
            stamina -= 10 * delta;
        }
        if (isBerserk()) speed *= 1.3f;

        // 归一化方向
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        if (len > 0) {
            dx /= len;
            dy /= len;
        }

        float moveAmount = speed * delta;
        float newX = visualPosition.x + dx * moveAmount;
        float newY = visualPosition.y + dy * moveAmount;

        // 碰撞边距
        float margin = 0.35f;
        boolean movedX = false, movedY = false;

        if (dx != 0 && canWalkHere != null) {
            float checkX = dx > 0 ? newX + margin : newX - margin;
            if (canWalkHere.canWalk(checkX, visualPosition.y)) {
                visualPosition.x = newX;
                movedX = true;
            }
        } else if (dx != 0) {
            visualPosition.x = newX;
            movedX = true;
        }

        if (dy != 0 && canWalkHere != null) {
            float checkY = dy > 0 ? newY + margin : newY - margin;
            if (canWalkHere.canWalk(visualPosition.x, checkY)) {
                visualPosition.y = newY;
                movedY = true;
            }
        } else if (dy != 0) {
            visualPosition.y = newY;
            movedY = true;
        }

        // ✅ 3. 修复这里的类型转换报错 (float -> int)
        // 父类的 setGridPosition 需要 int
        setGridPosition((int)visualPosition.x, (int)visualPosition.y);

        isMoving = movedX || movedY;
    }

    // --- 核心：受伤逻辑 ---
    public void takeDamage(int amount) {
        if (!canTakeDamage || lives <= 0) return;

        if (hasShield) {
            hasShield = false;
            damageTimer = 1.0f;
            return;
        }

        this.health -= amount;
        this.damageTimer = damageDuration;
        this.canTakeDamage = false;

        if (this.health <= 0) {
            this.lives--;
            if (this.lives > 0) {
                this.health = this.maxHealth;
            } else {
                this.health = 0;
            }
        }
    }

    // 兼容无参调用
    public void takeDamage() { takeDamage(20); }

    public boolean attack() {
        if (attackCooldown <= 0) {
            isAttacking = true;
            attackCooldown = attackDuration;
            stateTime = 0;
            return true;
        }
        return false;
    }

    // ==========================================
    // 补全商店和道具系统需要的方法
    // ==========================================

    public void heal(int amount) {
        this.health += amount;
        if (this.health > this.maxHealth) {
            this.health = this.maxHealth;
        }
    }

    public void restoreStamina(float amount) {
        this.stamina += amount;
        if (this.stamina > this.maxStamina) {
            this.stamina = this.maxStamina;
        }
    }

    public void activateShield() {
        this.hasShield = true;
    }

    public void activateBerserk(float duration) {
        this.berserkTimer = duration;
        this.stamina = maxStamina;
    }

    public void addLife() {
        this.lives++;
        this.health = Math.min(this.health + 50, maxHealth);
    }

    // ==========================================

    // --- Getters & Setters ---
    public int getHealth() { return health; }
    public void setHealth(int health) { this.health = health; }
    public float getStamina() { return stamina; }
    public void setStamina(float stamina) { this.stamina = stamina; }

    public boolean isAttacking() { return isAttacking; }
    public boolean isMoving() { return isMoving; }
    public float getStateTime() { return stateTime; }
    public int getFacingDirection() { return facingDirection; }
    public void setFacingDirection(int dir) { this.facingDirection = dir; }

    public void setRunning(boolean running) { isRunning = running; }
    public boolean isRunning() { return isRunning; }

    public void collectKey() { hasKey = true; }

    public Vector2 getVisualPosition() { return visualPosition; }

    public void resetVisualPosition() {
        visualPosition.set(getGridPosition().x, getGridPosition().y);
    }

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

    public float getBerserkTimer() { return berserkTimer; }
    public void setBerserkTimer(float berserkTimer) { this.berserkTimer = berserkTimer; }
    public boolean isBerserk() { return berserkTimer > 0; }

    public void setHasShield(boolean hasShield) { this.hasShield = hasShield; }
    public boolean hasShield() { return hasShield; }

    public boolean canTakeDamage() { return canTakeDamage; }
    public void setCanTakeDamage(boolean value) { this.canTakeDamage = value; }
}
