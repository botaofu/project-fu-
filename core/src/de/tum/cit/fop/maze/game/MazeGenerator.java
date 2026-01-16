package de.tum.cit.fop.maze.game;

import de.tum.cit.fop.maze.Framework.Maze;
import java.util.Random;
import java.util.Stack;

public class MazeGenerator {
    private static final int WALL = 0;
    private static final int PATH = 1; // 临时标记，最终会转换

    public static Maze generateMaze(int width, int height, long seed) {
        // 1. 强制宽高为奇数
        if (width % 2 == 0) width++;
        if (height % 2 == 0) height++;

        int[][] grid = new int[width][height];
        Random random = new Random(seed);

        // 初始化全为墙
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                grid[x][y] = WALL;
            }
        }

        // 2. 递归回溯算法生成路径
        Stack<int[]> stack = new Stack<>();
        int startX = 1;
        int startY = 1;
        grid[startX][startY] = PATH;
        stack.push(new int[]{startX, startY});

        int[] directions = {0, 1, 2, 3};

        while (!stack.isEmpty()) {
            int[] current = stack.peek();
            int x = current[0];
            int y = current[1];

            // 随机打乱方向
            for (int i = 0; i < 4; i++) {
                int r = random.nextInt(4);
                int temp = directions[r];
                directions[r] = directions[i];
                directions[i] = temp;
            }

            boolean found = false;
            for (int dir : directions) {
                int nx = x, ny = y;
                switch (dir) {
                    case 0: ny += 2; break;
                    case 1: ny -= 2; break;
                    case 2: nx -= 2; break;
                    case 3: nx += 2; break;
                }

                if (nx > 0 && nx < width - 1 && ny > 0 && ny < height - 1 && grid[nx][ny] == WALL) {
                    grid[nx][ny] = PATH;
                    grid[(x + nx) / 2][(y + ny) / 2] = PATH;
                    stack.push(new int[]{nx, ny});
                    found = true;
                    break;
                }
            }

            if (!found) {
                stack.pop();
            }
        }

        // 3. 放置关键元素
        grid[1][1] = 1; // 入口 (左下)
        grid[width - 2][height - 2] = 2; // 出口 (右上)

        placeRandomObject(grid, width, height, 5, 1, random); // 钥匙

        // 4. 根据地图大小动态生成敌人和障碍
        int area = width * height;
        placeRandomObject(grid, width, height, 3, area / 50, random); // 陷阱
        placeRandomObject(grid, width, height, 4, area / 40, random); // 敌人

        placeRandomObject(grid, width, height, 7, 2, random); // 爱心
        placeRandomObject(grid, width, height, 8, 1, random); // 护盾
        placeRandomObject(grid, width, height, 9, 1, random); // 药水

        // 5. 【修复重点】手动填充 Maze 对象，防止数据丢失
        Maze maze = new Maze(width, height);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (grid[x][y] != 0) {
                    maze.setTile(x, y, grid[x][y]);
                }
            }
        }
        return maze;
    }

    private static void placeRandomObject(int[][] grid, int w, int h, int type, int count, Random random) {
        int placed = 0;
        int attempts = 0;
        while (placed < count && attempts < 2000) {
            int x = random.nextInt(w);
            int y = random.nextInt(h);
            if (grid[x][y] == PATH) {
                grid[x][y] = type;
                placed++;
            }
            attempts++;
        }
    }
}