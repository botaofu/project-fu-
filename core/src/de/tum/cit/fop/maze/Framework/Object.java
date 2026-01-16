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
    public void render(SpriteBatch batch, float pixelsPerUnit) {
        if (texture != null) {
            batch.draw(
                    texture,
                    gridPosition. x * pixelsPerUnit,
                    gridPosition.y * pixelsPerUnit,
                    width * pixelsPerUnit / 16,
                    height * pixelsPerUnit / 16
            );
        }
    }

    public Vector2 getGridPosition() {
        return gridPosition;
    }

    public void setGridPosition(int x, int y) {
        this.gridPosition. set(x, y);
    }
    public boolean collidesWith(Object other) {
        return gridPosition.x == other.gridPosition.x &&
                gridPosition.y == other.gridPosition.y;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }
}