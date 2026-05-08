package de.tum.cit.fop.maze.Framework;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

public abstract class Object {
    protected Vector2 gridPosition;

    protected TextureRegion texture;

    protected float width = 16;
    protected float height = 16;

    public Object(int x, int y, TextureRegion texture) {
        this.gridPosition = new Vector2(x, y);
        this.texture = texture;
    }

    public void update(float delta) {
    }

    public Vector2 getGridPosition() {
        return gridPosition;
    }

    public void setGridPosition(int x, int y) {
        this.gridPosition. set(x, y);
    }
    public boolean collidesWith(Object other) {
        int x1 = (int)Math.floor(this.gridPosition.x);
        int y1 = (int)Math.floor(this.gridPosition.y);
        int x2 = (int)Math.floor(other.gridPosition.x);
        int y2 = (int)Math.floor(other.gridPosition.y);
        return x1 == x2 && y1 == y2;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }
}