package de.tum.cit.fop.maze.Framework;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.util.Properties;

public class MazeLoader {

    public static Maze loadMaze(String filePath) {
        FileHandle file = Gdx.files.internal(filePath);
        Properties properties = new Properties();

        try {
            properties.load(file.read());
        } catch (Exception e) {
            Gdx.app.error("MazeLoader", "Failed to load maze: " + filePath, e);
            return new Maze(0, 0);
        }

        int width = Integer.parseInt(properties.getProperty("Width", "15"));
        int height = Integer.parseInt(properties.getProperty("Height", "15"));

        Maze maze = new Maze(width, height);

        for (String key : properties.stringPropertyNames()) {
            if (!key.equals("Width") && !key.equals("Height")) {
                String[] coords = key.split(",");
                if (coords.length == 2) {
                    int x = Integer.parseInt(coords[0]);
                    int y = Integer.parseInt(coords[1]);
                    int type = Integer.parseInt(properties.getProperty(key));
                    maze.setTile(x, y, type);
                }
            }
        }

        return maze;
    }

    public static String[] getAllMapFiles() {
        try {
            com.badlogic.gdx.files.FileHandle mapsDir = Gdx.files.internal("maps");

            if (!mapsDir.exists()) {
                Gdx.app.error("MazeLoader", "Maps folder not found!");
                return new String[0];
            }

            com.badlogic.gdx.files.FileHandle[] files = mapsDir.list();
            java.util.List<String> mapFiles = new java.util.ArrayList<>();

            Gdx.app.log("MazeLoader", "Found " + files.length + " files in maps folder");

            for (com.badlogic.gdx.files.FileHandle file : files) {
                Gdx.app.log("MazeLoader", "  File: " + file.name());
                if (file.name().endsWith(".properties")) {
                    mapFiles.add(file.name());
                    Gdx.app.log("MazeLoader", "    -> Added to map list");
                }
            }

            Gdx.app.log("MazeLoader", "Total map files:  " + mapFiles.size());
            return mapFiles.toArray(new String[0]);
        } catch (Exception e) {
            Gdx.app.error("MazeLoader", "Error loading map files:  " + e.getMessage());
            return new String[0];
        }
    }
}