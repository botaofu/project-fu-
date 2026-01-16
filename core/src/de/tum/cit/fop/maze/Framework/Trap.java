package de.tum.cit.fop.maze.Framework;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Trap extends Object {
    private boolean isTriggered = false;
    private float triggerCooldown = 0f;

    public Trap(int x, int y, TextureRegion texture) {
        super(x, y, texture);
    }

    @Override
    public void update(float delta) {
        if (triggerCooldown > 0) {
            triggerCooldown -= delta;
        }
    }

    public void trigger() {
        if (triggerCooldown <= 0) {
            isTriggered = true;
            triggerCooldown = 0.5f;
        }
    }

    public boolean isTriggered() {
        return isTriggered;
    }

    public void reset() {
        isTriggered = false;
    }
}