package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer; // 引入多路输入
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage; // 引入 Stage
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport; // 引入 Viewport
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.utils.CameraController;
import de.tum.cit.fop.maze.game.GameController;
import de.tum.cit.fop.maze.Framework.*;
import de.tum.cit.fop.maze.game.GameState;
import de.tum.cit.fop.maze.utils.TextureManager;
import de.tum.cit.fop.maze.utils.DevConsole; // 引入控制台

public class GameScreen implements Screen {
    private MazeRunnerGame game;
    private GameController gameController;
    private CameraController cameraController;
    private OrthographicCamera camera;
    private OrthographicCamera hudCamera;
    private BitmapFont font;
    private SpriteBatch batch;
    private TextureManager textureManager;
    private String mapFile;

    // --- 新增 UI 相关变量 ---
    private Stage hudStage;
    private DevConsole devConsole;

    public GameScreen(MazeRunnerGame game, String mapFile) {
        this.game = game;
        this.mapFile = mapFile;
        this.batch = game.getSpriteBatch();
        this.font = game.getSkin().getFont("default");
        this.textureManager = game.getTextureManager();
        float visibleBlocksX = 20f; // You want to see 20 blocks horizontally
        float aspectRatio = (float)Gdx.graphics.getHeight() / Gdx.graphics.getWidth();
        float visibleBlocksY = visibleBlocksX * aspectRatio;

// Set the camera to show 20 blocks * pixelsPerUnit

        camera = new OrthographicCamera();
        //camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        hudCamera = new OrthographicCamera();
        hudCamera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        // 1. 初始化控制器
        gameController = new GameController(game.getInputHandler());
        camera.setToOrtho(false, visibleBlocksX * gameController.getPixelsPerUnit(), visibleBlocksY * gameController.getPixelsPerUnit());
        if (mapFile.equals("SURVIVAL")) {
            gameController.startSurvivalMode();
        } else {
            gameController.loadMap(mapFile);
        }

        cameraController = new CameraController(
                camera,
                Gdx.graphics.getWidth(),
                Gdx.graphics.getHeight(),
                gameController.getPixelsPerUnit()
        );

        if (gameController.getMaze() != null) {
            cameraController.setMazeSize(
                    gameController.getMaze().getWidth(),
                    gameController.getMaze().getHeight()
            );
        }

        // --- 2. 初始化 UI Stage 和 控制台 ---
        hudStage = new Stage(new ScreenViewport(), batch);
        devConsole = new DevConsole(game.getSkin(), gameController);
        hudStage.addActor(devConsole);

        // --- 3. 设置多路输入处理器 (InputMultiplexer) ---
        // 这样可以同时处理 UI 输入(点击/打字) 和 游戏输入(滚轮/按键)
        InputMultiplexer multiplexer = new InputMultiplexer();

        // 优先级 1: UI (控制台)
        multiplexer.addProcessor(hudStage);

        // 优先级 2: 滚轮缩放
        multiplexer.addProcessor(new InputAdapter() {
            @Override
            public boolean scrolled(float amountX, float amountY) {
                // 如果控制台打开了，滚轮应该用于滚动日志，而不是缩放地图
                if (devConsole.isConsoleOpen()) return false;

                if (amountY > 0) { cameraController.zoomOut(); return true; }
                else if (amountY < 0) { cameraController.zoomIn(); return true; }
                return false;
            }
        });

        // 将多路处理器设为全局输入
        Gdx.input.setInputProcessor(multiplexer);
    }

    @Override
    public void render(float delta) {
        handleInput();

        // --- 核心修改：如果控制台打开，暂停游戏逻辑更新 ---
        // 这样你在打字的时候，角色不会乱跑，怪物也不会动
        if (!devConsole.isConsoleOpen()) {
            gameController.update(delta);
        }

        if (gameController.getPlayer() != null) {
            cameraController.update(delta, gameController.getPlayer().getGridPosition());
        }

        ScreenUtils.clear(0.1f, 0.1f, 0.1f, 1);

        // 1. 渲染游戏世界
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        renderMaze();
        renderGameObjects();
        batch.end();

        // 2. 渲染原有 HUD (分数/生命值)
        renderHUD();

        // 3. 渲染 UI Stage (控制台) - 必须放在最后画，以此覆盖在最上层
        hudStage.act(delta);
        hudStage.draw();

        checkGameState();
    }

    private void handleInput() {
        // --- 监听 Y 键开启/关闭控制台 ---
        if (Gdx.input.isKeyJustPressed(Input.Keys.Y)) {
            devConsole.toggle();
        }

        // 如果控制台打开，屏蔽其他快捷键（如 ESC 暂停，Q 退出）
        if (devConsole.isConsoleOpen()) {
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) gameController.togglePause();

        if (gameController.getGameState().isPaused()) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
                gameController.saveGame();
                game.goToMenu();
            }
        } else {
            if (Gdx.input.isKeyPressed(Input.Keys.I)) cameraController.zoomIn();
            if (Gdx.input.isKeyPressed(Input.Keys.O)) cameraController.zoomOut();
        }
    }

    private void renderPlayer(Player player) {
        float ppu = gameController.getPixelsPerUnit();

        // 1. 确定动画名称
        String animName = "player_walk_down";
        boolean loop = true;
        int dir = player.getFacingDirection();

        if (player.isAttacking()) {
            loop = false; // 攻击动画不循环
            switch (dir) {
                case 0: animName = "player_attack_up"; break;
                case 1: animName = "player_attack_down"; break;
                case 2: animName = "player_attack_left"; break;
                case 3: animName = "player_attack_right"; break;
            }
        } else if (player.isMoving()) {
            loop = true;
            switch (dir) {
                case 0: animName = "player_walk_up"; break;
                case 1: animName = "player_walk_down"; break;
                case 2: animName = "player_walk_left"; break;
                case 3: animName = "player_walk_right"; break;
            }
        } else {
            // 站立状态（使用走路的第一帧）
            loop = false;
            switch (dir) {
                case 0: animName = "player_walk_up"; break;
                case 1: animName = "player_walk_down"; break;
                case 2: animName = "player_walk_left"; break;
                case 3: animName = "player_walk_right"; break;
            }
        }

        // 2. 获取动画帧
        TextureRegion[] frames = textureManager.getAnimation(animName);
        TextureRegion currentFrame = null;

        if (frames != null && frames.length > 0) {
            if (player.isAttacking()) {
                // 攻击动画播放逻辑
                // 根据 stateTime 计算播放到第几帧 (0.1f 是帧间隔)
                int index = (int)(player.getStateTime() / 0.1f);
                if (index >= frames.length) index = frames.length - 1; // 播完停在最后一帧
                currentFrame = frames[index];
            } else if (player.isMoving()) {
                // 走路动画循环播放
                int index = (int)(player.getStateTime() / 0.1f) % frames.length;
                currentFrame = frames[index];
            } else {
                // 站立显示第一帧
                currentFrame = frames[0];
            }
        } else {
            // 兜底：如果没有找到动画，使用默认图
            currentFrame = textureManager.getPlayer(0, 0);
        }

        // 3. 渲染
        if (currentFrame != null) {
            float x = player.getGridPosition().x * ppu;
            float y = player.getGridPosition().y * ppu;

            // --- 关键修复：攻击时修正 X 轴坐标 ---
            // 走路图片宽 1个单位(ppu)，攻击图片宽 2个单位(ppu*2)
            // 为了让中心点对齐，攻击时需要向左偏移 0.5 个单位
            if (player.isAttacking()) {
                x -= (ppu / 2);
            }

            // 状态染色（受伤变红，护盾变蓝等）
            if (player.isDamaged()) batch.setColor(1, 0.5f, 0.5f, 1);
            else if (player.isBerserk()) batch.setColor(1, 0.2f, 0.2f, 1);
            else if (player.hasShield()) batch.setColor(0.5f, 0.5f, 1, 1);
            else batch.setColor(1, 1, 1, 1);

            // 计算绘制宽度
            float width = player.isAttacking() ? ppu * 2 : ppu;

            batch.draw(currentFrame, x, y, width, ppu * 2);
            batch.setColor(1, 1, 1, 1); // 重置颜色
        }
    }

    private void renderMaze() {
        if (gameController.getMaze() == null) return;
        float ppu = gameController.getPixelsPerUnit();
        for (Wall w : gameController.getWalls()) renderObj(w, 0, 0, ppu);
        if (gameController.getEntrance() != null) renderObj(gameController.getEntrance(), 1, 0, ppu);
        if (gameController.getExit() != null) renderObj(gameController.getExit(), 2, 0, ppu);
        for (Trap t : gameController.getTraps()) renderObj(t, 3, 0, ppu);
        for (Key k : gameController.getKeys()) if(!k.isCollected()) renderObj(k, 4, 1, ppu, true);

        for (Collectible c : gameController.getCollectibles()) {
            if (!c.isCollected()) {
                TextureRegion t = null;
                switch (c.getType()) {
                    case HEART: t = textureManager.getHeart(); break;
                    case SHIELD: t = textureManager.getShield(); break;
                    case BERSERK_POTION: t = textureManager.getBerserkPotion(); break;
                }
                if (t != null) batch.draw(t, c.getGridPosition().x * ppu, c.getGridPosition().y * ppu, ppu, ppu);
            }
        }
    }

    private void renderGameObjects() {
        float ppu = gameController.getPixelsPerUnit();
        for (Enemy e : gameController.getEnemies()) {
            TextureRegion t = textureManager.getEnemy(0, 2);
            if(t!=null) batch.draw(t, e.getGridPosition().x*ppu, e.getGridPosition().y*ppu, ppu, ppu);
        }
        if (gameController.getPlayer() != null) renderPlayer(gameController.getPlayer());
    }

    private void renderObj(de.tum.cit.fop.maze.Framework.Object obj, int tx, int ty, float ppu) {
        renderObj(obj, tx, ty, ppu, false);
    }

    private void renderObj(de.tum.cit.fop.maze.Framework.Object obj, int tx, int ty, float ppu, boolean isObj) {
        float x = obj.getGridPosition().x;
        float y = obj.getGridPosition().y;
        if (obj instanceof Collectible) return;
        TextureRegion t = isObj ? textureManager.getObject(tx, ty) : textureManager.getTile(tx, ty);
        if(t != null) batch.draw(t, x * ppu, y * ppu, ppu, ppu);
    }

    private void renderHUD() {
        hudCamera.update();
        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();
        GameState gameState = gameController.getGameState();
        Player player = gameController.getPlayer();
        if (player != null) {
            font.setColor(1, 1, 1, 1);
            font.draw(batch, "Lives: " + player.getLives(), 20, Gdx.graphics.getHeight() - 20);
            int hp = player.getHealth();
            if (hp <= 30) font.setColor(1, 0, 0, 1); else font.setColor(0, 1, 0, 1);
            font.draw(batch, "HP: " + hp + "/100", 20, Gdx.graphics.getHeight() - 50);
            font.setColor(1, 1, 1, 1);
            font.draw(batch, "Stamina: " + (int)player.stamina, 20, Gdx.graphics.getHeight() - 80);
            font.draw(batch, "Score: " + gameState.getScore(), 20, Gdx.graphics.getHeight() - 110);

            if (gameController.getGameState().getCurrentMapFile().startsWith("SURVIVAL")) {
                font.setColor(0, 1, 1, 1);
                font.draw(batch, gameState.getCurrentMapFile(), 20, Gdx.graphics.getHeight() - 170);
            }

            if(player.hasKey()) {
                font.setColor(1, 1, 0, 1);
                font.draw(batch, "KEY: YES", 20, Gdx.graphics.getHeight() - 170);
            }
            if (gameController.getExit() != null) {
                float playerX = player.getGridPosition().x;
                float playerY = player.getGridPosition().y;
                float exitX = gameController.getExit().getGridPosition().x;
                float exitY = gameController.getExit().getGridPosition().y;
                double angleRad = Math.atan2(exitY - playerY, exitX - playerX);
                float angleDeg = (float) Math.toDegrees(angleRad);
                TextureRegion arrow = textureManager.getArrow();
                if (arrow != null) {
                    float drawX = Gdx.graphics.getWidth() / 2f - 16;
                    float drawY = Gdx.graphics.getHeight() - 60;
                    batch.draw(arrow, drawX, drawY, 16, 16, 32, 32, 1, 1, angleDeg);
                    font.draw(batch, "EXIT", drawX - 5, drawY - 5);
                }
            }
        }
        if (gameState.isPaused()) {
            font.setColor(1, 1, 1, 1);
            float centerX = Gdx.graphics.getWidth() / 2f;
            float centerY = Gdx.graphics.getHeight() / 2f;
            font.draw(batch, "PAUSED", centerX - 30, centerY + 40);
            font.draw(batch, "Press ESC to Resume", centerX - 80, centerY);
            font.draw(batch, "Press Q to Menu", centerX - 70, centerY - 40);
        }
        batch.end();
    }

    private void checkGameState() {
        GameState gameState = gameController.getGameState();
        if (gameState.isVictory()) {
            String nextMap = null;
            if (mapFile.equals("level-1.properties")) nextMap = "level-2.properties";
            else if (mapFile.equals("level-2.properties")) nextMap = "level-3.properties";
            else if (mapFile.equals("level-3.properties")) nextMap = "level-4.properties";
            else if (mapFile.equals("level-4.properties")) nextMap = "level-5.properties";
            if (nextMap != null) {
                mapFile = nextMap;
                gameController.loadMap(mapFile);
                if (gameController.getMaze() != null) {
                    cameraController.setMazeSize(gameController.getMaze().getWidth(), gameController.getMaze().getHeight());
                }
            } else {
                game.goToVictoryScreen(gameState.getScore(), gameState.getTimeElapsed());
            }
        } else if (gameState.isGameOver()) {
            game.goToGameOverScreen(gameState.getScore());
        }
    }

    @Override
    public void resize(int w, int h) {
        // Determine how many units wide you want the screen to be
        float worldWidth = 20f * gameController.getPixelsPerUnit();
        float worldHeight = worldWidth * ((float)h / w);

        cameraController.setScreenSize(worldWidth, worldHeight);

        // HUD usually stays 1:1 with pixels for sharp text
        hudCamera.setToOrtho(false, w, h);
        hudStage.getViewport().update(w, h, true);

    }

    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() {
        gameController.reset();
        hudStage.dispose(); // 记得销毁 Stage
    }
}