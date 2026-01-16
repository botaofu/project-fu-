package de.tum.cit.fop.maze.game;

import de.tum.cit.fop.maze.Framework.Player;

public class GameState {
    private Player player;
    private int currentLevel;
    private int score;
    private float timeElapsed;
    private boolean isPaused;
    private boolean isGameOver;
    private boolean isVictory;
    private String currentMapFile;

    public GameState() {
        this.currentLevel = 1;
        this.score = 0;
        this.timeElapsed = 0f;
        this.isPaused = false;
        this.isGameOver = false;
        this.isVictory = false;
    }

    public void update(float delta) {
        if (!isPaused && !isGameOver && !isVictory) {
            timeElapsed += delta;
        }
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(int level) {
        this.currentLevel = level;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void addScore(int points) {
        this.score += points;
    }

    public float getTimeElapsed() {
        return timeElapsed;
    }

    public void setTimeElapsed(float time) {
        this.timeElapsed = time;
    }

    public boolean isPaused() {
        return isPaused;
    }

    public void setPaused(boolean paused) {
        this.isPaused = paused;
    }

    public boolean isGameOver() {
        return isGameOver;
    }

    public void setGameOver(boolean gameOver) {
        this.isGameOver = gameOver;
    }

    public boolean isVictory() {
        return isVictory;
    }

    public void setVictory(boolean victory) {
        this.isVictory = victory;
    }

    public String getCurrentMapFile() {
        return currentMapFile;
    }

    public void setCurrentMapFile(String mapFile) {
        this.currentMapFile = mapFile;
    }

    public void reset() {
        this.currentLevel = 1;
        this.score = 0;
        this.timeElapsed = 0f;
        this.isPaused = false;
        this. isGameOver = false;
        this.isVictory = false;
    }
}