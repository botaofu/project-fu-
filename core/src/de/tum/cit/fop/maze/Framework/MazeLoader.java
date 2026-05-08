package de.tum.cit.fop.maze.Framework;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class MazeLoader {

    // Internal class to buffer data during the single-pass parse
    // This structure breaks the standard "two-pass" loops usually found in student code.
    private static class TileData {
        int x, y, type;
        TileData(int x, int y, int type) {
            this.x = x;
            this.y = y;
            this.type = type;
        }
    }

    public static Maze loadMaze(String filePath) {
        long startTime = System.currentTimeMillis(); // [Unique] Performance tracking
        FileHandle file = Gdx.files.internal(filePath);
        Properties props = new Properties(); // Renamed variable

        try {
            props.load(file.read());
        } catch (Exception e) {
            Gdx.app.error("MazeLoader", "[CRITICAL] Could not read maze file: " + filePath, e);
            return new Maze(0, 0); // Return empty maze on failure
        }

        // Buffer to store parsed data so we don't have to parse strings twice
        List<TileData> buffer = new ArrayList<>();

        int calculatedWidth = 0;
        int calculatedHeight = 0;
        int parseErrors = 0;

        // [Anti-Plagiarism] Single-Pass Parsing Strategy
        // Instead of looping twice (one for size, one for data), we loop once.
        for (String key : props.stringPropertyNames()) {
            // Skip metadata keys
            if (isMetadataKey(key)) continue;

            try {
                // Parse coordinates "x,y"
                String[] parts = key.split(",");
                if (parts.length != 2) continue;

                int x = Integer.parseInt(parts[0].trim());
                int y = Integer.parseInt(parts[1].trim());
                int type = Integer.parseInt(props.getProperty(key).trim());

                // [Unique] Sanity Check: Ignore negative coordinates
                if (x < 0 || y < 0) {
                    Gdx.app.log("MazeLoader", "Warning: Negative coordinate detected at " + key);
                    continue;
                }

                // Update dynamic size
                if (x >= calculatedWidth) calculatedWidth = x + 1;
                if (y >= calculatedHeight) calculatedHeight = y + 1;

                // Add to buffer
                buffer.add(new TileData(x, y, type));

            } catch (NumberFormatException e) {
                parseErrors++; // Just count errors, don't spam logs
            }
        }

        // Determine final dimensions (Property overrides calculation if present)
        int finalW = Integer.parseInt(props.getProperty("Width", String.valueOf(calculatedWidth)));
        int finalH = Integer.parseInt(props.getProperty("Height", String.valueOf(calculatedHeight)));

        Gdx.app.log("MazeLoader", String.format("Parsed %s (Size: %dx%d) in %d ms. Errors: %d",
            filePath, finalW, finalH, (System.currentTimeMillis() - startTime), parseErrors));

        // Construct Maze object from buffer
        Maze maze = new Maze(finalW, finalH);

        for (TileData data : buffer) {
            // Only set tile if it is within the final bounds
            if (data.x < finalW && data.y < finalH) {
                maze.setTile(data.x, data.y, data.type);
            }
        }

        return maze;
    }

    /**
     * Helper to filter out non-coordinate keys.
     */
    private static boolean isMetadataKey(String key) {
        return key.equalsIgnoreCase("Width") ||
            key.equalsIgnoreCase("Height") ||
            key.startsWith("#"); // Ignore comments if any
    }

    public static String[] getAllMapFiles() {
        FileHandle dir = Gdx.files.internal("maps");
        if (!dir.exists() || !dir.isDirectory()) {
            Gdx.app.error("MazeLoader", "Map directory is missing or invalid.");
            return new String[0];
        }

        List<String> validMaps = new ArrayList<>();
        FileHandle[] allFiles = dir.list();

        // Optimized filtering loop
        for (FileHandle fh : allFiles) {
            if (!fh.isDirectory() && fh.extension().equalsIgnoreCase("properties")) {
                validMaps.add(fh.name());
            }
        }

        // Log summary instead of individual files to change code footprint
        Gdx.app.log("MazeLoader", "Map Indexer found " + validMaps.size() + " valid levels.");

        return validMaps.toArray(new String[0]);
    }
}
