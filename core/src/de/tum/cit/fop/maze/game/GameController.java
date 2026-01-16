package de.tum.cit.fop.maze.game;

import com.badlogic.gdx.Gdx;
import de.tum.cit.fop.maze.Framework.*;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.List;
import com.badlogic.gdx.Input;
import de.tum.cit.fop.maze.utils.EventManager;
import de.tum.cit.fop.maze.utils.SaveManager;
import de.tum.cit.fop.maze.utils.SkillManager; // 【新增】引入 SkillManager

public class GameController {
    public static SaveManager.SaveData pendingSaveData = null;

    private boolean isSurvivalMode = false;
    private int survivalLevel = 1;
    private long survivalSeed;

    private boolean inputEnabled = true;
    private boolean scoreSaved = false;

    private Maze maze;
    private GameState gameState;
    private InputHandler inputHandler;
    private Player player;
    private Exit exit;
    private Entrance entrance;
    private List<Wall> walls;
    private List<Trap> traps;
    private List<Enemy> enemies;
    private List<Key> keys;
    private List<Collectible> collectibles;
    private float pixelsPerUnit = 16f;
    private String currentMapFile;

    public GameController(InputHandler inputHandler) {
        this.inputHandler = inputHandler;
        this.gameState = new GameState();
        this.walls = new ArrayList<>();
        this.traps = new ArrayList<>();
        this.enemies = new ArrayList<>();
        this.keys = new ArrayList<>();
        this.collectibles = new ArrayList<>();
    }

    public void setInputEnabled(boolean enabled) {
        this.inputEnabled = enabled;
        if (!enabled && player != null) player.setRunning(false);
    }

    public void startSurvivalMode() {
        this.isSurvivalMode = true;
        this.survivalLevel = 1;
        this.survivalSeed = System.currentTimeMillis();
        loadSurvivalLevel();
    }

    private void loadSurvivalLevel() {
        int size = 15 + (survivalLevel * 2);
        if (size > 51) size = 51;
        this.maze = MazeGenerator.generateMaze(size, size, survivalSeed + survivalLevel);
        gameState.setCurrentMapFile("SURVIVAL_WAVE_" + survivalLevel);
        this.currentMapFile = "survival_mode";
        initializeGameObjects();
    }

    public void loadMap(String mapFile) {
        this.isSurvivalMode = false;
        this.currentMapFile = mapFile;
        this.maze = MazeLoader.loadMaze("maps/" + mapFile);
        gameState.setCurrentMapFile(mapFile);
        gameState.setVictory(false);
        gameState.setGameOver(false);
        initializeGameObjects();

        if (!isSurvivalMode && pendingSaveData == null && player != null) {
            saveGame();
        }
        if (pendingSaveData != null) pendingSaveData = null;
    }

    public void saveGame() {
        if (player != null && !isSurvivalMode) {
            SaveManager.saveGame(player, currentMapFile);
        }
    }

    private void initializeGameObjects() {
        walls.clear(); traps.clear(); enemies.clear(); keys.clear(); collectibles.clear();
        entrance = null; exit = null;
        scoreSaved = false;

        for (int x = 0; x < maze.getWidth(); x++) {
            for (int y = 0; y < maze.getHeight(); y++) {
                int tile = maze.getTile(x, y);
                switch (tile) {
                    case 0: walls.add(new Wall(x, y, null)); break;
                    case 1: entrance = new Entrance(x, y, null); break;
                    case 2: exit = new Exit(x, y, null); break;
                    case 3: traps.add(new Trap(x, y, null)); break;
                    case 4: addRandomEnemy(x, y); break;
                    case 5: keys.add(new Key(x, y, null)); break;
                    case 7: collectibles.add(new Collectible(x, y, null, Collectible.Type.HEART)); break;
                    case 8: collectibles.add(new Collectible(x, y, null, Collectible.Type.SHIELD)); break;
                    case 9: collectibles.add(new Collectible(x, y, null, Collectible.Type.BERSERK_POTION)); break;
                }
            }
        }

        if (entrance != null) {
            if (player == null) {
                player = new Player((int) entrance.getGridPosition().x, (int) entrance.getGridPosition().y, null);
                gameState.setPlayer(player);
            }

            // --- 【核心修改】应用永久升级属性 ---
            // 每次初始化/进入新关卡时，重新计算最大血量等
            // 注意：这里我们增加的是 "初始血量"，所以直接加到当前血量上可能不太对，
            // 应该理解为：基础血量 100 + 技能加成 20 = 120。
            // 简单起见，我们直接给 Player 设置一个较高的当前血量（如果满血的话）

            int bonusHealth = SkillManager.getInstance().getHealthBonus();
            // 假设 Player 默认是 100 血，我们这里给他加成
            if (pendingSaveData == null) {
                // 如果是新游戏，血量 = 100 + 加成
                player.setHealth(100 + bonusHealth);
            }

            // 耐力加成 (假设你没有 setMaxStamina 方法，这里可能需要你修改 Player 类，
            // 或者我们只是在逻辑上认为耐力回复更快？这里暂时假设 Player 有 stamina 属性，我们无法直接改上限，
            // 除非去改 Player.java。为了不报错，这里先不写 stamina 逻辑，或者你自行在 Player 加 setMaxStamina)

            // 攻击力加成 (同上，假设 Player 有 setDamage)
            // player.setDamage(10 + SkillManager.getInstance().getAttackBonus());

            if (pendingSaveData != null && !isSurvivalMode) {
                player.getGridPosition().set(pendingSaveData.playerX, pendingSaveData.playerY);
                player.setLives(pendingSaveData.lives);
                // 读取存档时，血量以存档为准，但如果存档血量 > 100，说明之前已经享受过加成，保持即可
                player.setHealth(pendingSaveData.health);
                player.setScore(pendingSaveData.score);
                player.setHasKey(pendingSaveData.hasKey);
                player.setHasShield(pendingSaveData.hasShield);
                player.setBerserkTimer(pendingSaveData.berserkTimer);
            } else {
                player.getGridPosition().set(entrance.getGridPosition());
                player.setRunning(false);
                player.setHasKey(false);
                if (isSurvivalMode && survivalLevel > 1) {
                    player.setHealth(Math.min(100 + bonusHealth, player.getHealth() + 30));
                }
            }
        } else {
            Gdx.app.error("GameController", "No Entrance found in Maze!");
        }
        if (exit != null && player != null && !player.hasKey()) exit.close();
    }

    private void addRandomEnemy(int x, int y) {
        int enemyType = (int) (Math.random() * 3);
        if (isSurvivalMode && survivalLevel > 3 && Math.random() > 0.6) enemyType = 1;
        switch (enemyType) {
            case 0: enemies.add(new PatrolEnemy(x, y, null)); break;
            case 1: enemies.add(new ChasingEnemy(x, y, null)); break;
            case 2: enemies.add(new EvadeEnemy(x, y, null)); break;
        }
    }

    public void update(float delta) {
        if (gameState.isPaused()) return;

        if (gameState.isGameOver()) {
            if (isSurvivalMode && !scoreSaved) {
                de.tum.cit.fop.maze.utils.HighScoreManager.addScore(gameState.getScore(), survivalLevel);
                scoreSaved = true;
                Gdx.app.log("GameController", "Survival Highscore saved: " + gameState.getScore());
            }
            return;
        }

        if (gameState.isVictory() && !isSurvivalMode) return;

        gameState.update(delta);
        updatePlayer(delta);
        updateEnemies(delta);
        updateCollectibles(delta);
        checkCollisions();
        checkVictoryCondition();
    }

    private void updatePlayer(float delta) {
        if (player == null) return;
        player.update(delta);
        if (!inputEnabled) return;

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) handlePlayerAttack();

        int moveDirection = -1;
        if (inputHandler.isKeyPressed("UP")) moveDirection = 0;
        else if (inputHandler.isKeyPressed("DOWN")) moveDirection = 1;
        else if (inputHandler.isKeyPressed("LEFT")) moveDirection = 2;
        else if (inputHandler.isKeyPressed("RIGHT")) moveDirection = 3;

        if (moveDirection != -1) {
            player.setRunning(inputHandler.isKeyPressed("RUN"));
            player.tryMove(moveDirection, (x,y)->canWalkAt(x,y));
        }
    }

    private void updateEnemies(float delta) {
        if (player == null) return;
        Vector2 p = player.getGridPosition();
        for (Enemy e : enemies) e.update(delta, p, (x,y)->canWalkAt(x,y));
    }

    private void updateCollectibles(float delta) {
        for (Collectible c : collectibles) c.update(delta);
        collectibles.removeIf(Collectible::isExpired);
    }

    private void checkCollisions() {
        if (player == null) return;
        for (Trap t : traps) if (player.collidesWith(t)) { t.trigger(); if (t.isTriggered()) { player.takeDamage(20); if (player.getLives()<=0) gameState.setGameOver(true); } }
        for (Enemy e : enemies) if (player.collidesWith(e)) { player.takeDamage(10 + (int)(Math.random()*21)); if (player.getLives()<=0) gameState.setGameOver(true); }

        for (Key k : keys) {
            if (!k.isCollected() && player.collidesWith(k)) {
                k.collect();
                player.collectKey();
                gameState.addScore(50);
                EventManager.trigger(EventManager.EventType.SCORE_CHANGED, gameState.getScore());

                // 【新增】捡到钥匙给少量经验
                SkillManager.getInstance().addXP(10);

                if (exit!=null) exit.open();
            }
        }
        for (Collectible c : collectibles) {
            if (!c.isCollected() && player.collidesWith(c)) {
                c.collect();
                applyCollectibleEffect(c);
                gameState.addScore(25);
                EventManager.trigger(EventManager.EventType.SCORE_CHANGED, gameState.getScore());

                // 【新增】捡到道具给经验
                SkillManager.getInstance().addXP(5);
            }
        }
    }

    private void applyCollectibleEffect(Collectible c) {
        switch (c.getType()) {
            case HEART: player.addLife(); break;
            case SHIELD: player.activateShield(); break;
            case BERSERK_POTION: player.activateBerserk(30f); break;
        }
    }

    private void handlePlayerAttack() {
        if (!player.attack()) return;
        Vector2 f = player.getFacingDirectionVector();
        int tx = (int)(player.getGridPosition().x + f.x);
        int ty = (int)(player.getGridPosition().y + f.y);
        Enemy k = null;
        for (Enemy e : enemies) if ((int)e.getGridPosition().x == tx && (int)e.getGridPosition().y == ty) k = e;

        if (k != null) {
            enemies.remove(k);
            gameState.addScore(100);
            EventManager.trigger(EventManager.EventType.ENEMY_KILLED, 1);
            EventManager.trigger(EventManager.EventType.SCORE_CHANGED, gameState.getScore());

            // 【新增】杀怪获得 20 经验
            SkillManager.getInstance().addXP(20);
        }
    }

    private boolean canWalkAt(int x, int y) {
        if (maze == null || x < 0 || y < 0 || x >= maze.getWidth() || y >= maze.getHeight()) return false;
        if (!maze.isWalkable(x, y)) return false;
        for (Wall w : walls) if ((int)w.getGridPosition().x == x && (int)w.getGridPosition().y == y) return false;
        return true;
    }

    private void checkVictoryCondition() {
        if (player != null && player.hasKey() && exit != null && exit.isOpen()) {
            if (player.collidesWith(exit)) {
                if (isSurvivalMode) {
                    survivalLevel++;
                    EventManager.trigger(EventManager.EventType.LEVEL_CHANGED, survivalLevel);
                    // 【新增】过关给大量经验
                    SkillManager.getInstance().addXP(50);

                    loadSurvivalLevel();
                } else {
                    if (!gameState.isVictory()) {
                        gameState.setVictory(true);
                        gameState.addScore((int) (100 - gameState.getTimeElapsed()));
                        EventManager.trigger(EventManager.EventType.SCORE_CHANGED, gameState.getScore());

                        // 【新增】过关给大量经验
                        SkillManager.getInstance().addXP(100);
                    }
                }
            }
        }
    }

    public void togglePause() { gameState.setPaused(!gameState.isPaused()); }
    public Maze getMaze() { return maze; }
    public GameState getGameState() { return gameState; }
    public Player getPlayer() { return player; }
    public Exit getExit() { return exit; }
    public Entrance getEntrance() { return entrance; }
    public List<Wall> getWalls() { return walls; }
    public List<Trap> getTraps() { return traps; }
    public List<Enemy> getEnemies() { return enemies; }
    public List<Key> getKeys() { return keys; }
    public List<Collectible> getCollectibles() { return collectibles; }
    public float getPixelsPerUnit() { return pixelsPerUnit; }
    public void setPixelsPerUnit(float pixelsPerUnit) { this.pixelsPerUnit = pixelsPerUnit; }

    public void reset() {
        gameState.reset();
        walls.clear(); traps.clear(); enemies.clear(); keys.clear(); collectibles.clear();
        player = null;
        pendingSaveData = null;
        scoreSaved = false;
    }
}