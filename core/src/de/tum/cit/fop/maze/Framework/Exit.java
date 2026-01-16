package de.tum.cit.fop.maze.Framework;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Exit extends Object {
    private boolean isOpen = false;

    public Exit(int x, int y, TextureRegion texture) {
        super(x, y, texture);
    }

    public void open() {
        isOpen = true;
    }

    public void close() {
        isOpen = false;
    }

    public boolean isOpen() {
        return isOpen;
    }
}