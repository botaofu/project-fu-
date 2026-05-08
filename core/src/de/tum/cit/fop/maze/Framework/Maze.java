package de.tum.cit.fop.maze.Framework;

import java.util.HashMap;
import java.util.Map;

public class Maze {
    private Map<String, Integer> mazeData;
    private int width;
    private int height;

    public Maze(int width, int height) {
        this.width = width;
        this.height = height;
        this.mazeData = new HashMap<>();
    }


    public void setTile(int x, int y, int type) {
        mazeData.put(x + "," + y, type);
    }

    public int getTile(int x, int y) {
        return mazeData.getOrDefault(x + "," + y, -1);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public Map<String, Integer> getMazeData() {
        return mazeData;
    }

    public boolean isWall(int x, int y) {
        return getTile(x, y) == 0;
    }

    /**
     * 判断某个坐标是否可以通行
     */
    public boolean isWalkable(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return false;
        }

        int tile = getTile(x, y);

        // 只有墙体(0)不可通行，未定义格子(-1)视为可通行地板
        return tile != 0;
    }
}