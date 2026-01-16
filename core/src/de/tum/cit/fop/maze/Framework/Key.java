package de.tum.cit.fop.maze.Framework;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Key extends Object {
    private boolean collected = false;

    public Key(int x, int y, TextureRegion texture) {
        super(x, y, texture);
    }

    public void collect() {
        collected = true;
    }

    public boolean isCollected() {
        return collected;
    }
}