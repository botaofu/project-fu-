package de.tum.cit.fop.maze.Framework;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Collectible extends Object {
    public enum Type {
        HEART,          // 加命
        SHIELD,         // 护盾
        BERSERK_POTION  // 狂暴药水
    }

    private Type type;
    private boolean collected = false;

    public Collectible(int x, int y, TextureRegion texture, Type type) {
        super(x, y, texture);
        this.type = type;
    }

    public void update(float delta) {
        // 可以在这里加个上下浮动的动画效果
    }

    public void collect() {
        this.collected = true;
    }

    public boolean isCollected() {
        return collected;
    }

    // 判断是否“过期”或被捡走，用于从列表中移除
    public boolean isExpired() {
        return collected;
    }

    public Type getType() {
        return type;
    }
}