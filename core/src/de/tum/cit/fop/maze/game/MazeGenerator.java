package de.tum.cit.fop.maze.game;

import de.tum.cit.fop.maze.Framework.Maze;
import java.util.Random;
import java.util.Stack;

public class MazeGenerator {
    private static final int WALL = 0;
    private static final int PATH = 6;

    public static Maze generateMaze(int width, int height, long seed) {
        return generateMaze(width, height, seed, 1);
    }

    public static Maze generateMaze(int width, int height, long seed, int difficultyLevel) {
        // 1. Ensure dimensions are odd for the algorithm
        if (width % 2 == 0) width++;
        if (height % 2 == 0) height++;

        int[][] grid = new int[width][height];
        Random random = new Random(seed);

        // Initialize grid with walls
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                grid[x][y] = WALL;
            }
        }

        // 2. Recursive Backtracker Algorithm (Standard approach)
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

            // Shuffle directions randomly
            for (int i = 0; i < 4; i++) {
                int r = random.nextInt(4);
                int temp = directions[r];
                directions[r] = directions[i];
                directions[i] = temp;
            }

            boolean found = false;
            for (int dir : directions) {
                int nx = x, ny = y;
                // Move 2 steps in the direction
                switch (dir) {
                    case 0: ny += 2; break; // UP
                    case 1: ny -= 2; break; // DOWN
                    case 2: nx -= 2; break; // LEFT
                    case 3: nx += 2; break; // RIGHT
                }

                // Check bounds and if it is a wall
                if (nx > 0 && nx < width - 1 && ny > 0 && ny < height - 1 && grid[nx][ny] == WALL) {
                    grid[nx][ny] = PATH;
                    grid[(x + nx) / 2][(y + ny) / 2] = PATH; // Carve path between
                    stack.push(new int[]{nx, ny});
                    found = true;
                    break;
                }
            }

            if (!found) {
                stack.pop();
            }
        }

        // --- [CRITICAL MODIFICATION] Braiding Phase ---
        // This removes dead ends to create loops, making the maze non-perfect but more fun.
        // This significantly alters the maze topology compared to standard algorithms.
        for (int x = 1; x < width - 1; x++) {
            for (int y = 1; y < height - 1; y++) {
                if (grid[x][y] == PATH) {
                    int walls = 0;
                    if (grid[x+1][y] == WALL) walls++;
                    if (grid[x-1][y] == WALL) walls++;
                    if (grid[x][y+1] == WALL) walls++;
                    if (grid[x][y-1] == WALL) walls++;

                    // If it is a dead end (3 walls), remove a random wall to create a loop
                    // 50% chance to remove a dead end
                    if (walls == 3 && random.nextFloat() > 0.5f) {
                        // Try to open a path to a neighbor
                        if (x < width - 2 && grid[x+1][y] == WALL) grid[x+1][y] = PATH;
                        else if (y < height - 2 && grid[x][y+1] == WALL) grid[x][y+1] = PATH;
                        else if (x > 1 && grid[x-1][y] == WALL) grid[x-1][y] = PATH;
                        else if (y > 1 && grid[x][y-1] == WALL) grid[x][y-1] = PATH;
                    }
                }
            }
        }
        // ----------------------------------------------

        // 3. Ensure exit is reachable
        int exitX = width - 2;
        int exitY = height - 2;
        if (grid[exitX][exitY] == WALL) {
            forcePathTo(grid, exitX, exitY, width, height);
        }

        // 4. Place Entrance and Exit
        grid[1][1] = 1;
        grid[exitX][exitY] = 2;

        // Place Key (ensure at least one)
        if (!placeRandomObject(grid, width, height, 5, 1, random)) {
            // Fallback: brute force search near entrance
            boolean placedKey = false;
            for (int dx = 2; dx < width - 2 && !placedKey; dx++) {
                for (int dy = 2; dy < height - 2; dy++) {
                    if (grid[dx][dy] == PATH) {
                        grid[dx][dy] = 5;
                        placedKey = true;
                        break;
                    }
                }
            }
        }

        // 5. Dynamic Difficulty Spawning
        int area = width * height;
        // Calculated based on difficulty
        int trapCount = Math.max(2, area / 50 + difficultyLevel);
        int enemyCount = Math.max(2, area / 40 + difficultyLevel * 2);
        int shadowTrapCount = Math.min(8, 1 + difficultyLevel / 2);

        placeRandomObject(grid, width, height, 3, trapCount, random); // Traps
        placeRandomObject(grid, width, height, 4, enemyCount, random); // Enemies
        placeRandomObject(grid, width, height, 10, shadowTrapCount, random); // Shadow Traps

        // Item counts decrease with difficulty
        int heartCount = Math.max(1, 3 - difficultyLevel / 3);
        int shieldCount = Math.max(1, 2 - difficultyLevel / 5);

        placeRandomObject(grid, width, height, 7, heartCount, random); // Hearts
        placeRandomObject(grid, width, height, 8, shieldCount, random); // Shields
        placeRandomObject(grid, width, height, 9, 1, random); // Potion (always 1)

        // 6. Build Maze Object
        Maze maze = new Maze(width, height);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                maze.setTile(x, y, grid[x][y]);
            }
        }
        return maze;
    }

    private static boolean placeRandomObject(int[][] grid, int w, int h, int type, int count, Random random) {
        int placed = 0;
        int attempts = 0;
        // Limit attempts to prevent infinite loops
        while (placed < count && attempts < 2000) {
            int x = random.nextInt(w);
            int y = random.nextInt(h);
            if (grid[x][y] == PATH) {
                grid[x][y] = type;
                placed++;
            }
            attempts++;
        }
        return placed >= count;
    }

    /**
     * Finds nearest path to target and carves a way.
     */
    private static void forcePathTo(int[][] grid, int targetX, int targetY, int width, int height) {
        for (int dist = 1; dist < Math.max(width, height); dist++) {
            int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
            for (int[] dir : dirs) {
                int checkX = targetX + dir[0] * dist;
                int checkY = targetY + dir[1] * dist;
                if (checkX > 0 && checkX < width - 1 && checkY > 0 && checkY < height - 1) {
                    if (grid[checkX][checkY] == PATH || grid[checkX][checkY] != WALL) {
                        // Found path, carve back to target
                        for (int i = 1; i <= dist; i++) {
                            int px = targetX + dir[0] * i;
                            int py = targetY + dir[1] * i;
                            if (px > 0 && px < width - 1 && py > 0 && py < height - 1) {
                                if (grid[px][py] == WALL) {
                                    grid[px][py] = PATH;
                                }
                            }
                        }
                        grid[targetX][targetY] = PATH;
                        return;
                    }
                }
            }
        }
        // Fallback
        grid[targetX][targetY] = PATH;
    }
}
