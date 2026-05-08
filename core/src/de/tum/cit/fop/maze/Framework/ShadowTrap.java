package de.tum.cit.fop.maze.Framework;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

/**
 * ShadowTrap (Sandworm) - 平时躲在地底，玩家靠近时钻出的陷阱。
 */
public class ShadowTrap extends Object {
    private float visibilityRange = 2.5f;
    private float stateTime = 0f;
    private boolean isActive = false;
    private int damage = 30;
    private float cooldown = 0f;
    private float cooldownMax = 1.0f;

    // ✅ 这里修改为 int x, int y
    public ShadowTrap(int x, int y, TextureRegion texture) {
        super(x, y, texture);
    }

    // 在 ShadowTrap.java 中

    public void update(float delta, Vector2 playerPos) {
        if (cooldown > 0) cooldown -= delta;

        float dx = playerPos.x - gridPosition.x;
        float dy = playerPos.y - gridPosition.y;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        // 动画逻辑修改
        if (distance < visibilityRange) {
            isActive = true;
            stateTime += delta;

            // 【关键修改】设定一个时间上限（比如 0.5秒），代表沙虫完全钻出来所需的时间。
            // 一旦达到这个时间，就保持住，不要再增加了。
            if (stateTime > 0.5f) {
                stateTime = 0.5f;
            }
        } else {
            isActive = false;
            // 玩家离开时，时间倒流（倒放动画），缩回地里
            if (stateTime > 0) {
                stateTime -= delta * 2f;
            } else {
                stateTime = 0f;
            }
        }
    }

    public boolean checkCollision(Vector2 playerPos) {
        if (stateTime < 0.2f) return false;
        if (cooldown > 0) return false;

        // 碰撞检测
        if ((int)gridPosition.x == (int)playerPos.x && (int)gridPosition.y == (int)playerPos.y) {
            cooldown = cooldownMax;
            return true;
        }
        return false;
    }

    public float getStateTime() {
        return stateTime;
    }

    public boolean isActive() {
        return isActive || stateTime > 0;
    }

    public int getDamage() {
        return damage;
    }
}
