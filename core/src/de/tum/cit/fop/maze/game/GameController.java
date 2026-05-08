package de.tum.cit.fop.maze.game;

import com.badlogic.gdx.Gdx;
import de.tum.cit.fop.maze.Framework.*;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.List;
import com.badlogic.gdx.Input;
import de.tum.cit.fop.maze.utils.AudioManager;
import de.tum.cit.fop.maze.utils.EventManager;
import de.tum.cit.fop.maze.utils.SaveManager;
import de.tum.cit.fop.maze.utils.SkillManager;
import de.tum.cit.fop.maze.ui.ItemPickupNotification;
import de.tum.cit.fop.maze.effects.ParticleSystem;
import de.tum.cit.fop.maze.effects.ScreenEffects;
import java.util.Iterator; // 导入迭代器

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
    private List<ShadowTrap> shadowTraps;
    private List<Enemy> enemies;
    private List<Key> keys;
    private List<Collectible> collectibles;
    private List<Floor> floors;
    private List<LaserBeam> laserBeams;
    private float pixelsPerUnit = 16f;
    private String currentMapFile;
    private int currentLevelNumber = 1;

    // 敌人生成计数器
    private int enemySpawnCounter = 0;
    private java.util.Random enemyTypeRandom = new java.util.Random();

    public GameController(InputHandler inputHandler) {
        this.inputHandler = inputHandler;
        this.gameState = new GameState();
        this.walls = new ArrayList<>();
        this.floors = new ArrayList<>();
        this.traps = new ArrayList<>();
        this.shadowTraps = new ArrayList<>();
        this.enemies = new ArrayList<>();
        this.keys = new ArrayList<>();
        this.collectibles = new ArrayList<>();
        this.laserBeams = new ArrayList<>();
    }

    public void setInputEnabled(boolean enabled) {
        this.inputEnabled = enabled;
        if (!enabled && player != null) player.setRunning(false);
    }

    public void startSurvivalMode() {
        this.isSurvivalMode = true;
        this.survivalLevel = 1;
        this.survivalSeed = System.currentTimeMillis();
        this.scoreSaved = false;
        gameState.reset();
        loadSurvivalLevel();
    }

    private void loadSurvivalLevel() {
        int savedHealth = 100;
        int savedLives = 3;
        boolean savedShield = false;
        float savedBerserk = 0;
        if (player != null) {
            savedHealth = player.getHealth();
            savedLives = player.getLives();
            savedShield = player.hasShield();
            savedBerserk = player.getBerserkTimer();
        }

        int size = 15 + (survivalLevel * 2);
        if (size > 51) size = 51;
        this.maze = MazeGenerator.generateMaze(size, size, survivalSeed + survivalLevel, survivalLevel);
        gameState.setCurrentMapFile("SURVIVAL_WAVE_" + survivalLevel);
        this.currentMapFile = "survival_mode";
        initializeGameObjects();

        if (player != null && survivalLevel > 1) {
            player.setHealth(Math.min(100, savedHealth + 20));
            player.setLives(savedLives);
            player.setHasShield(savedShield);
            player.setBerserkTimer(savedBerserk);
            gameState.addScore(survivalLevel * 100);
        }
    }

    public void loadMap(String mapFile) {
        this.isSurvivalMode = false;
        this.currentMapFile = mapFile;
        this.maze = MazeLoader.loadMaze("maps/" + mapFile);
        gameState.setCurrentMapFile(mapFile);
        gameState.setVictory(false);
        gameState.setGameOver(false);

        try {
            String numStr = mapFile.replace("level-", "").replace(".properties", "");
            this.currentLevelNumber = Integer.parseInt(numStr);
        } catch (Exception e) {
            this.currentLevelNumber = 1;
        }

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
        walls.clear(); traps.clear(); shadowTraps.clear(); enemies.clear(); keys.clear(); collectibles.clear(); floors.clear(); laserBeams.clear();
        entrance = null; exit = null;
        enemySpawnCounter = 0;
        scoreSaved = false;

        for (int x = 0; x < maze.getWidth(); x++) {
            for (int y = 0; y < maze.getHeight(); y++) {
                int tile = maze.getTile(x, y);
                if (tile != 0 && tile != 1 && tile != 2)
                {
                    floors.add(new Floor(x,y, null));
                }
                switch (tile) {
                    case 0: walls.add(new Wall(x, y, null)); break;
                    case 1: entrance = new Entrance(x, y, null); break;
                    case 2:
                        exit = new Exit(x, y, null);
                        Gdx.app.log("GameController", "Exit loaded at: " + x + ", " + y);
                        break;
                    case 3: traps.add(new Trap(x, y, null)); break;
                    case 4: addRandomEnemy(x, y); break;
                    case 5:
                        keys.add(new Key(x, y, null));
                        Gdx.app.log("GameController", "Key loaded at: " + x + ", " + y);
                        break;
                    case 7: collectibles.add(new Collectible(x, y, null, Collectible.Type.HEART)); break;
                    case 8: collectibles.add(new Collectible(x, y, null, Collectible.Type.SHIELD)); break;
                    case 9: collectibles.add(new Collectible(x, y, null, Collectible.Type.BERSERK_POTION)); break;
                    case 10: shadowTraps.add(new ShadowTrap(x, y, null)); break;
                }
            }
        }

        if (!isSurvivalMode) {
            spawnCollectiblesOnFloors();
        } else {
            spawnLaserBeams(survivalLevel);
        }

        if (entrance != null) {
            if (player == null) {
                int entranceX = (int) entrance.getGridPosition().x;
                int entranceY = (int) entrance.getGridPosition().y;
                player = new Player(entranceX, entranceY, null);
                gameState.setPlayer(player);
            }

            int bonusHealth = SkillManager.getInstance().getHealthBonus();
            if (pendingSaveData == null) {
                player.setHealth(100 + bonusHealth);
            }

            if (pendingSaveData != null && !isSurvivalMode) {
                player.getGridPosition().set(pendingSaveData.playerX, pendingSaveData.playerY);
                player.resetVisualPosition();
                player.setLives(pendingSaveData.lives);
                player.setHealth(pendingSaveData.health);
                player.setScore(pendingSaveData.score);
                player.setHasKey(pendingSaveData.hasKey);
                player.setHasShield(pendingSaveData.hasShield);
                player.setBerserkTimer(pendingSaveData.berserkTimer);
            } else {
                float cx = entrance.getGridPosition().x + 0.5f;
                float cy = entrance.getGridPosition().y + 0.5f;
                player.getGridPosition().set(cx, cy);
                player.resetVisualPosition();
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
        int behaviorType = (int) (Math.random() * 3);
        if (isSurvivalMode && survivalLevel > 3 && Math.random() > 0.6) behaviorType = 1;

        Enemy.EnemyType visualType = getEnemyTypeForLevel();

        Enemy enemy;
        switch (behaviorType) {
            case 0: enemy = new PatrolEnemy(x, y, null); break;
            case 1: enemy = new ChasingEnemy(x, y, null); break;
            case 2: enemy = new EvadeEnemy(x, y, null); break;
            default: enemy = new PatrolEnemy(x, y, null); break;
        }
        enemy.setEnemyType(visualType);
        int currentLevel = isSurvivalMode ? survivalLevel : currentLevelNumber;
        enemy.adjustSpeedForLevel(currentLevel);
        enemies.add(enemy);
    }

    private Enemy.EnemyType getEnemyTypeForLevel() {
        Enemy.EnemyType[] types = Enemy.EnemyType.values();
        int typeIndex = enemyTypeRandom.nextInt(types.length);
        enemySpawnCounter++;
        return types[typeIndex];
    }

    private void spawnCollectiblesOnFloors() {
        if (floors.isEmpty()) return;
        java.util.Random rand = new java.util.Random();
        java.util.List<Floor> availableFloors = new java.util.ArrayList<>(floors);

        availableFloors.removeIf(f -> {
            int fx = (int) f.getGridPosition().x;
            int fy = (int) f.getGridPosition().y;
            if (entrance != null) {
                int ex = (int) entrance.getGridPosition().x;
                int ey = (int) entrance.getGridPosition().y;
                if (Math.abs(fx - ex) <= 2 && Math.abs(fy - ey) <= 2) return true;
            }
            if (exit != null) {
                int ex = (int) exit.getGridPosition().x;
                int ey = (int) exit.getGridPosition().y;
                if (Math.abs(fx - ex) <= 1 && Math.abs(fy - ey) <= 1) return true;
            }
            for (Key k : keys) {
                if (fx == (int) k.getGridPosition().x && fy == (int) k.getGridPosition().y) return true;
            }
            for (Trap t : traps) {
                if (fx == (int) t.getGridPosition().x && fy == (int) t.getGridPosition().y) return true;
            }
            return false;
        });

        if (availableFloors.size() < 6) return;
        java.util.Collections.shuffle(availableFloors, rand);
        int index = 0;

        int levelNum = 1;
        if (currentMapFile != null) {
            try {
                String numStr = currentMapFile.replace("level-", "").replace(".properties", "");
                levelNum = Integer.parseInt(numStr);
            } catch (Exception e) {
                levelNum = 1;
            }
        }

        int heartCount = 2 + rand.nextInt(3);
        for (int i = 0; i < heartCount && index < availableFloors.size(); i++) {
            Floor f = availableFloors.get(index++);
            collectibles.add(new Collectible((int) f.getGridPosition().x, (int) f.getGridPosition().y, null, Collectible.Type.HEART));
        }

        int shieldCount = 1 + rand.nextInt(3);
        for (int i = 0; i < shieldCount && index < availableFloors.size(); i++) {
            Floor f = availableFloors.get(index++);
            collectibles.add(new Collectible((int) f.getGridPosition().x, (int) f.getGridPosition().y, null, Collectible.Type.SHIELD));
        }

        int potionCount = 1 + rand.nextInt(2);
        for (int i = 0; i < potionCount && index < availableFloors.size(); i++) {
            Floor f = availableFloors.get(index++);
            collectibles.add(new Collectible((int) f.getGridPosition().x, (int) f.getGridPosition().y, null, Collectible.Type.BERSERK_POTION));
        }

        int shadowCount = Math.min(8, 3 + levelNum / 2 + rand.nextInt(3));
        for (int i = 0; i < shadowCount && index < availableFloors.size(); i++) {
            Floor f = availableFloors.get(index++);
            shadowTraps.add(new ShadowTrap((int) f.getGridPosition().x, (int) f.getGridPosition().y, null));
        }

        spawnLaserBeams(levelNum);
    }

    private void spawnLaserBeams(int levelNum) {
        java.util.Random rand = new java.util.Random();
        int laserCount = Math.min(8, 3 + levelNum / 2 + rand.nextInt(3));
        if (isSurvivalMode) {
            laserCount = Math.min(10, 4 + survivalLevel / 2);
        }
        java.util.Set<String> occupiedCells = new java.util.HashSet<>();
        java.util.Set<String> itemCells = new java.util.HashSet<>();
        for (Collectible c : collectibles) itemCells.add((int)c.getGridPosition().x + "," + (int)c.getGridPosition().y);
        for (Key k : keys) itemCells.add((int)k.getGridPosition().x + "," + (int)k.getGridPosition().y);

        java.util.List<int[]> walkablePositions = new java.util.ArrayList<>();
        for (int x = 2; x < maze.getWidth() - 2; x++) {
            for (int y = 2; y < maze.getHeight() - 2; y++) {
                if (maze.isWalkable(x, y)) {
                    boolean nearEntrance = entrance != null && Math.abs(x - entrance.getGridPosition().x) <= 3 && Math.abs(y - entrance.getGridPosition().y) <= 3;
                    boolean nearExit = exit != null && Math.abs(x - exit.getGridPosition().x) <= 2 && Math.abs(y - exit.getGridPosition().y) <= 2;
                    if (!nearEntrance && !nearExit) walkablePositions.add(new int[]{x, y});
                }
            }
        }

        if (walkablePositions.isEmpty()) return;
        java.util.Collections.shuffle(walkablePositions, rand);
        int placed = 0;
        for (int i = 0; i < walkablePositions.size() && placed < laserCount; i++) {
            int[] pos = walkablePositions.get(i);
            int x = pos[0];
            int y = pos[1];
            if (occupiedCells.contains(x + "," + y)) continue;

            if (rand.nextBoolean()) {
                int startX = x, endX = x;
                while (startX > 0 && maze.isWalkable(startX - 1, y)) startX--;
                while (endX < maze.getWidth() - 1 && maze.isWalkable(endX + 1, y)) endX++;
                int laserStart = startX + 1;
                int laserEnd = endX - 1;
                int length = laserEnd - laserStart + 1;

                if (length >= 2 && length <= 6 && laserEnd > laserStart) {
                    boolean overlaps = false;
                    for (int lx = laserStart; lx <= laserEnd; lx++) {
                        String key = lx + "," + y;
                        if (occupiedCells.contains(key) || itemCells.contains(key)) {
                            overlaps = true;
                            break;
                        }
                    }
                    if (!overlaps) {
                        LaserBeam laser = new LaserBeam(laserStart, y, laserEnd, y);
                        int minY = y, maxY = y;
                        boolean canMoveUp = true;
                        for (int checkY = y - 1; checkY >= y - 2 && canMoveUp; checkY--) {
                            for (int lx = laserStart; lx <= laserEnd; lx++) {
                                if (!maze.isWalkable(lx, checkY)) { canMoveUp = false; break; }
                            }
                            if (canMoveUp) minY = checkY;
                        }
                        boolean canMoveDown = true;
                        for (int checkY = y + 1; checkY <= y + 2 && canMoveDown; checkY++) {
                            for (int lx = laserStart; lx <= laserEnd; lx++) {
                                if (!maze.isWalkable(lx, checkY)) { canMoveDown = false; break; }
                            }
                            if (canMoveDown) maxY = checkY;
                        }
                        if (maxY > minY) laser.enableMovement(minY, maxY);
                        laserBeams.add(laser);
                        for (int lx = laserStart; lx <= laserEnd; lx++) occupiedCells.add(lx + "," + y);
                        placed++;
                        continue;
                    }
                }
            }
            int startY = y, endY = y;
            while (startY > 0 && maze.isWalkable(x, startY - 1)) startY--;
            while (endY < maze.getHeight() - 1 && maze.isWalkable(x, endY + 1)) endY++;
            int laserStart = startY + 1;
            int laserEnd = endY - 1;
            int length = laserEnd - laserStart + 1;

            if (length >= 2 && length <= 6 && laserEnd > laserStart) {
                boolean overlaps = false;
                for (int ly = laserStart; ly <= laserEnd; ly++) {
                    String key = x + "," + ly;
                    if (occupiedCells.contains(key) || itemCells.contains(key)) {
                        overlaps = true;
                        break;
                    }
                }
                if (!overlaps) {
                    LaserBeam laser = new LaserBeam(x, laserStart, x, laserEnd);
                    int minX = x, maxX = x;
                    boolean canMoveLeft = true;
                    for (int checkX = x - 1; checkX >= x - 2 && canMoveLeft; checkX--) {
                        for (int ly = laserStart; ly <= laserEnd; ly++) {
                            if (!maze.isWalkable(checkX, ly)) { canMoveLeft = false; break; }
                        }
                        if (canMoveLeft) minX = checkX;
                    }
                    boolean canMoveRight = true;
                    for (int checkX = x + 1; checkX <= x + 2 && canMoveRight; checkX++) {
                        for (int ly = laserStart; ly <= laserEnd; ly++) {
                            if (!maze.isWalkable(checkX, ly)) { canMoveRight = false; break; }
                        }
                        if (canMoveRight) maxX = checkX;
                    }
                    if (maxX > minX) laser.enableMovement(minX, maxX);
                    laserBeams.add(laser);
                    for (int ly = laserStart; ly <= laserEnd; ly++) occupiedCells.add(x + "," + ly);
                    placed++;
                }
            }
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

        if (player != null && player.isAttacking() && player.getStateTime() < delta) {
            handlePlayerAttack();
        }

        updateEnemies(delta);
        updateCollectibles(delta);
        updateShadowTraps(delta);
        updateLaserBeams(delta);
        checkCollisions();
        checkVictoryCondition();
    }

    private void updateLaserBeams(float delta) {
        if (player == null) return;
        for (LaserBeam laser : laserBeams) {
            laser.update(delta);
            if (laser.checkCollision(player.getGridPosition()) && player.canTakeDamage()) {
                player.takeDamage(laser.getDamage());
                AudioManager.getInstance().playLifeLost();
                float px = player.getGridPosition().x * pixelsPerUnit;
                float py = player.getGridPosition().y * pixelsPerUnit;
                ParticleSystem.getInstance().spawn(px, py, ParticleSystem.EffectType.DAMAGE);
                ScreenEffects.getInstance().shake(2f, 0.15f);
                player.setCanTakeDamage(false);
            }
        }
    }

    private void updatePlayer(float delta) {
        if (player == null) return;
        player.update(delta);
        if (!inputEnabled) return;

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) handlePlayerAttack();

        float dx = 0, dy = 0;
        if (inputHandler.isKeyPressed("UP")) dy += 1;
        if (inputHandler.isKeyPressed("DOWN")) dy -= 1;
        if (inputHandler.isKeyPressed("LEFT")) dx -= 1;
        if (inputHandler.isKeyPressed("RIGHT")) dx += 1;

        // 如果同时按下对角线，简单的加减会导致 (1,1)
        // 你的 Player.move 应该会处理归一化，或者我们在这里不处理归一化
        // 现有的逻辑覆盖：
        // if (inputHandler.isKeyPressed("UP")&&inputHandler.isKeyPressed("LEFT")) dx -= 1;dy += 1;
        // 这种手动组合写法其实有点冗余，上面的四个单独判断已经足够了，
        // 除非你想覆盖某些按键冲突。最简单的写法就是上面四行。

        player.setRunning(inputHandler.isKeyPressed("RUN"));
        player.move(dx, dy, delta, (x, y) -> canWalkAtFloat(x, y));
    }

    private void updateEnemies(float delta) {
        if (player == null) return;
        Vector2 p = player.getGridPosition();

        Enemy.EnemyCollisionChecker enemyChecker = (x, y, self) -> {
            for (Enemy other : enemies) {
                if (other != self && (int)other.getGridPosition().x == x && (int)other.getGridPosition().y == y) {
                    return true;
                }
            }
            return false;
        };

        // --- 【关键修改】使用迭代器遍历并移除死亡敌人 ---
        Iterator<Enemy> iterator = enemies.iterator();
        while (iterator.hasNext()) {
            Enemy e = iterator.next();
            e.update(delta, p, (x,y)->canWalkAt(x,y), enemyChecker);

            // 检查怪物是否死亡
            if (e.getCurrentHealth() <= 0) {
                // 播放死亡特效
                float visualX = e.getVisualPosition().x * pixelsPerUnit;
                float visualY = e.getVisualPosition().y * pixelsPerUnit;
                ParticleSystem.getInstance().spawn(visualX, visualY, ParticleSystem.EffectType.EXPLOSION);

                // 加分
                gameState.addScore(100);
                EventManager.trigger(EventManager.EventType.ENEMY_KILLED, 1);
                EventManager.trigger(EventManager.EventType.SCORE_CHANGED, gameState.getScore());
                AudioManager.getInstance().playEnemyHit(); // 或者 playEnemyDeath
                SkillManager.getInstance().addXP(20);

                // 移除
                iterator.remove();
            }
        }
    }

    private void updateCollectibles(float delta) {
        for (Collectible c : collectibles) c.update(delta);
        collectibles.removeIf(Collectible::isExpired);
    }

    private void updateShadowTraps(float delta) {
        if (player == null) return;
        Vector2 playerPos = player.getGridPosition();
        for (ShadowTrap st : shadowTraps) {
            st.update(delta, playerPos);
        }
    }

    private void checkCollisions() {
        if (player == null) return;
        for (Trap t : traps) if (player.collidesWith(t)) {
            t.trigger();
            if (t.isTriggered()&& player.canTakeDamage()) {
                player.takeDamage(20);
                AudioManager.getInstance().playLifeLost();
                float px = player.getGridPosition().x * pixelsPerUnit;
                float py = player.getGridPosition().y * pixelsPerUnit;
                ParticleSystem.getInstance().spawn(px, py, ParticleSystem.EffectType.DAMAGE);
                ScreenEffects.getInstance().shake(1.5f, 0.1f);
                ScreenEffects.getInstance().flashRed(0.05f);
                if (player.getLives()<=0) gameState.setGameOver(true);
                player.setCanTakeDamage(false);
            }
        }
        for (ShadowTrap st : shadowTraps) {
            if (st.checkCollision(player.getGridPosition())) {
                player.takeDamage(st.getDamage());
                AudioManager.getInstance().playLifeLost();
                float px = player.getGridPosition().x * pixelsPerUnit;
                float py = player.getGridPosition().y * pixelsPerUnit;
                ParticleSystem.getInstance().spawn(px, py, ParticleSystem.EffectType.DAMAGE);
                ScreenEffects.getInstance().shake(2.5f, 0.2f);
                ScreenEffects.getInstance().flashRed(0.1f);
                ItemPickupNotification.getInstance().showShadowTrapHit();
                if (player.getLives()<=0) gameState.setGameOver(true);
            }
        }
        for (Enemy e : enemies) if (player.collidesWith(e)) {
            if(player.canTakeDamage()) {
                player.takeDamage(10 + (int) (Math.random() * 21));
                AudioManager.getInstance().playLifeLost();
                float px = player.getGridPosition().x * pixelsPerUnit;
                float py = player.getGridPosition().y * pixelsPerUnit;
                ParticleSystem.getInstance().spawn(px, py, ParticleSystem.EffectType.DAMAGE);
                ScreenEffects.getInstance().shake(2f, 0.15f);
                ScreenEffects.getInstance().flashRed(0.08f);
                if (player.getLives() <= 0) gameState.setGameOver(true);
                player.setCanTakeDamage(false);
            }
        }

        for (Key k : keys) {
            if (!k.isCollected() && player.collidesWith(k)) {
                k.collect();
                player.collectKey();
                gameState.addScore(50);
                EventManager.trigger(EventManager.EventType.SCORE_CHANGED, gameState.getScore());
                AudioManager.getInstance().playKeyCollected();
                float kx = k.getGridPosition().x * pixelsPerUnit;
                float ky = k.getGridPosition().y * pixelsPerUnit;
                ParticleSystem.getInstance().spawn(kx, ky, ParticleSystem.EffectType.SPARKLE);
                ParticleSystem.getInstance().spawn(kx, ky, ParticleSystem.EffectType.COLLECT);
                ItemPickupNotification.getInstance().showKeyPickup();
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
                AudioManager.getInstance().playCollectItem();
                float cx = c.getGridPosition().x * pixelsPerUnit;
                float cy = c.getGridPosition().y * pixelsPerUnit;
                if (c.getType() == Collectible.Type.HEART) {
                    ParticleSystem.getInstance().spawn(cx, cy, ParticleSystem.EffectType.HEAL);
                    ItemPickupNotification.getInstance().showHeartPickup();
                } else if (c.getType() == Collectible.Type.SHIELD) {
                    ParticleSystem.getInstance().spawn(cx, cy, ParticleSystem.EffectType.ICE);
                    ItemPickupNotification.getInstance().showShieldPickup();
                } else {
                    ParticleSystem.getInstance().spawn(cx, cy, ParticleSystem.EffectType.MAGIC);
                    ItemPickupNotification.getInstance().showBerserkPickup();
                }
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

    public void handlePlayerAttack() {
        if (!player.attack()) return;

        AudioManager.getInstance().playAttack();

        float px = player.getVisualPosition().x + 0f;
        float py = player.getVisualPosition().y + 0.3f;
        float innerCircleRadius = 0.85f;
        float sectorRadius = 1.7f;
        float sectorAngle = 130f;
        int dir = player.getFacingDirection();

        // 计算攻击力：基础攻击 + 技能加成
        int damage = 300 + SkillManager.getInstance().getAttackBonus();

        for (Enemy e : enemies) {
            float ex = e.getGridPosition().x + 0.5f;
            float ey = e.getGridPosition().y + 0.5f;

            float dx = ex - px;
            float dy = ey - py;
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            boolean isHit = false;

            if (distance <= innerCircleRadius) {
                isHit = true;
            } else if (distance <= sectorRadius) {
                float lookX = 0, lookY = 0;
                switch (player.getFacingDirection()) {
                    case 0: lookY = 1; break;
                    case 1: lookY = -1; break;
                    case 2, 4, 6: lookX = -1; break;
                    case 3, 5, 7: lookX = 1; break;
                }
                float unitDx = dx / distance;
                float unitDy = dy / distance;
                float dotProduct = (unitDx * lookX) + (unitDy * lookY);
                float threshold = (float) Math.cos(Math.toRadians(sectorAngle / 2f));
                if (dotProduct >= threshold) {
                    isHit = true;
                }
            }

            if (isHit) {
                // --- 【核心修改】不再秒杀，而是扣血 ---
                e.takeDamage(damage);

                // 受击反馈特效
                float visualX = ex * pixelsPerUnit;
                float visualY = ey * pixelsPerUnit;
                ParticleSystem.getInstance().spawn(visualX, visualY, ParticleSystem.EffectType.DAMAGE);
                ScreenEffects.getInstance().shake(1f, 0.1f);

                // 播放受击音效
                AudioManager.getInstance().playEnemyHit();

                // 死亡逻辑统一交给 updateEnemies 处理，这里不再 remove
                Gdx.app.log("Attack", "Hit enemy! Damage: " + damage + " HP left: " + e.getCurrentHealth());
            }
        }
    }

    private boolean canWalkAtTile(int tileX, int tileY) {
        if (maze == null) return false;
        if (tileX < 0 || tileY < 0 || tileX >= maze.getWidth() || tileY >= maze.getHeight()) return false;
        if (!maze.isWalkable(tileX, tileY)) return false;
        for (Wall w : walls) {
            if ((int)w.getGridPosition().x == tileX && (int)w.getGridPosition().y == tileY) return false;
        }
        return true;
    }

    private boolean canWalkAtFloat(float x, float y) {
        if (maze == null) return false;
        int tileX = (int) Math.floor(x);
        int tileY = (int) Math.floor(y);
        return canWalkAtTile(tileX, tileY);
    }

    private boolean canWalkAt(float x, float y) {
        return canWalkAtTile((int)Math.floor(x), (int)Math.floor(y));
    }

    private void checkVictoryCondition() {
        if (player != null && player.hasKey() && exit != null && exit.isOpen()) {
            if (player.collidesWith(exit)) {
                if (isSurvivalMode) {
                    survivalLevel++;
                    EventManager.trigger(EventManager.EventType.LEVEL_CHANGED, survivalLevel);
                    SkillManager.getInstance().addXP(50);
                    loadSurvivalLevel();
                } else {
                    if (!gameState.isVictory()) {
                        gameState.setVictory(true);
                        gameState.addScore((int) (100 - gameState.getTimeElapsed()));
                        EventManager.trigger(EventManager.EventType.SCORE_CHANGED, gameState.getScore());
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
    public List<Floor> getFloors() { return floors; }
    public List<Collectible> getCollectibles() { return collectibles; }
    public List<ShadowTrap> getShadowTraps() { return shadowTraps; }
    public List<LaserBeam> getLaserBeams() { return laserBeams; }
    public int getCurrentLevelNumber() { return currentLevelNumber; }
    public float getPixelsPerUnit() { return pixelsPerUnit; }
    public void setPixelsPerUnit(float pixelsPerUnit) { this.pixelsPerUnit = pixelsPerUnit; }
    public boolean isSurvivalMode() { return isSurvivalMode; }
    public int getSurvivalLevel() { return survivalLevel; }

    public void reset() {
        gameState.reset();
        walls.clear(); traps.clear(); shadowTraps.clear(); enemies.clear(); keys.clear(); collectibles.clear();
        player = null;
        pendingSaveData = null;
        scoreSaved = false;
    }

    public void saveHighScoreIfNeeded() {
        if (isSurvivalMode && !scoreSaved) {
            de.tum.cit.fop.maze.utils.HighScoreManager.addScore(gameState.getScore(), survivalLevel);
            scoreSaved = true;
            Gdx.app.log("GameController", "Survival Highscore saved: " + gameState.getScore() + ", level: " + survivalLevel);
        }
    }
}
