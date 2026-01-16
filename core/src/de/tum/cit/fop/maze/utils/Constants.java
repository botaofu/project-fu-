package de.tum.cit.fop.maze.utils;

public class Constants {
    public static final int TILE_SIZE = 16;
    public static final int PIXELS_PER_UNIT = 32;

    public static final float PLAYER_MOVE_SPEED = 5f;
    public static final float PLAYER_RUN_MULTIPLIER = 1.5f;

    public static final int TILE_WALL = 0;
    public static final int TILE_ENTRANCE = 1;
    public static final int TILE_EXIT = 2;
    public static final int TILE_TRAP = 3;
    public static final int TILE_ENEMY = 4;
    public static final int TILE_KEY = 5;

    public static final float CAMERA_ZOOM_MIN = 0.5f;
    public static final float CAMERA_ZOOM_MAX = 2f;
    public static final float CAMERA_ZOOM_STEP = 0.1f;

    public static final String ASSETS_PATH = "assets/";
    public static final String MAPS_PATH = "maps/";
    public static final String SPRITES_PATH = "sprites/";
    public static final String AUDIO_PATH = "audio/";
}