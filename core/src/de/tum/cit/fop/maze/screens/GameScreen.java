package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.Framework.*;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.ui.AchievementToast;
import de.tum.cit.fop.maze.utils.*;
import de.tum.cit.fop.maze.game.GameController;
import de.tum.cit.fop.maze.game.GameState;
import de.tum.cit.fop.maze.effects.ParticleSystem;
import de.tum.cit.fop.maze.effects.ScreenEffects;
import de.tum.cit.fop.maze.ui.AdvancedHUD;
import de.tum.cit.fop.maze.ui.TutorialOverlay;
import de.tum.cit.fop.maze.ui.ItemPickupNotification;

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
    private float stateTime = 0f;

    // --- UI Variables ---
    private Stage hudStage;
    private DevConsole devConsole;
    private AdvancedHUD advancedHUD;
    private TutorialOverlay tutorialOverlay;

    private Texture pixelTexture;

    // ✅ 物品栏专用变量
    private Window inventoryWindow;
    private boolean isInventoryOpen = false;

    private int lastMazeWidth = 0;
    private int lastMazeHeight = 0;

    private com.badlogic.gdx.graphics.glutils.ShapeRenderer debugRenderer;

    public GameScreen(MazeRunnerGame game, String mapFile) {
        this.game = game;
        this.mapFile = mapFile;
        this.batch = game.getSpriteBatch();
        this.font = game.getSkin().getFont("default");
        this.textureManager = game.getTextureManager();

        camera = new OrthographicCamera();
        hudCamera = new OrthographicCamera();
        hudCamera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.setToOrtho(false,  Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        gameController = new GameController(game.getInputHandler());
        debugRenderer = new com.badlogic.gdx.graphics.glutils.ShapeRenderer();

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

        // --- Init UI ---
        hudStage = new Stage(new ScreenViewport(), batch);
        devConsole = new DevConsole(game.getSkin(), gameController);
        hudStage.addActor(devConsole);

        advancedHUD = new AdvancedHUD(font);
        tutorialOverlay = new TutorialOverlay();

        // Texture for UI Backgrounds
        com.badlogic.gdx.graphics.Pixmap pixmap = new com.badlogic.gdx.graphics.Pixmap(1, 1, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
        pixmap.setColor(com.badlogic.gdx.graphics.Color.WHITE);
        pixmap.fill();
        pixelTexture = new Texture(pixmap);
        pixmap.dispose();

        // Listener for Achievements
        AchievementManager.getInstance().setListener(new AchievementManager.AchievementListener() {
            @Override
            public void onUnlock(AchievementManager.Achievement achievement) {
                AchievementToast toast = new AchievementToast(game.getSkin(), achievement, pixelTexture);
                toast.show(hudStage);
            }
        });

        // ✅ 初始化物品栏 UI
        setupInventoryUI();

        // Input Setup
        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(hudStage);
        multiplexer.addProcessor(new InputAdapter() {
            @Override
            public boolean scrolled(float amountX, float amountY) {
                if (devConsole.isConsoleOpen()) return false;
                if (amountY > 0) { cameraController.zoomOut(); return true; }
                else if (amountY < 0) { cameraController.zoomIn(); return true; }
                return false;
            }
        });
        Gdx.input.setInputProcessor(multiplexer);
    }

    // ✅ 物品栏 UI 初始化方法
    private void setupInventoryUI() {
        inventoryWindow = new Window("INVENTORY", game.getSkin());
        inventoryWindow.setMovable(false);
        inventoryWindow.setModal(true);
        inventoryWindow.setVisible(false);

        // 设置半透明背景
        TextureRegionDrawable bg = new TextureRegionDrawable(new TextureRegion(pixelTexture));
        inventoryWindow.setBackground(bg.tint(new Color(0,0,0,0.85f)));

        refreshInventoryWindow();
        hudStage.addActor(inventoryWindow);
    }

    // ✅ 优化后的刷新物品栏方法 (带图标和美化布局)
    private void refreshInventoryWindow() {
        inventoryWindow.clearChildren();
        Skin skin = game.getSkin();

        // 1. 标题栏
        Table titleTable = new Table();
        Label titleLabel = new Label("INVENTORY", skin);
        titleLabel.setColor(Color.GOLD);
        titleLabel.setFontScale(1.5f);

        Label hintLabel = new Label("(TAB to Close)", skin);
        hintLabel.setColor(Color.GRAY);
        hintLabel.setFontScale(0.8f);

        titleTable.add(titleLabel).padRight(10);
        titleTable.add(hintLabel).bottom().padBottom(5);

        inventoryWindow.add(titleTable).pad(15).expandX().fillX().row();

        // 分隔线
        Image line = new Image(pixelTexture);
        line.setColor(Color.DARK_GRAY);
        inventoryWindow.add(line).height(2).growX().padBottom(10).row();

        // 2. 物品列表内容
        InventoryManager im = InventoryManager.getInstance();
        boolean isEmpty = true;

        Table listTable = new Table(); // 内部容器

        for (InventoryManager.ItemType type : InventoryManager.ItemType.values()) {
            int count = im.getItemCount(type);
            if (count > 0) {
                isEmpty = false;

                // --- 构建单行物品 ---
                Table row = new Table();
                row.setBackground(new TextureRegionDrawable(new TextureRegion(pixelTexture)).tint(new Color(1, 1, 1, 0.05f)));

                // A. 图标
                TextureRegion iconRegion = getIconForType(type);
                if (iconRegion != null) {
                    Image icon = new Image(iconRegion);
                    row.add(icon).size(40, 40).pad(5).padRight(15);
                } else {
                    // 兜底占位
                    row.add().size(40, 40).pad(5).padRight(15);
                }

                // B. 名称与描述
                Table info = new Table();
                Label nameLabel = new Label(type.name(), skin);
                nameLabel.setColor(Color.CYAN);
                info.add(nameLabel).left().row();

                String descText = "Consumable"; // 简单描述
                if (type == InventoryManager.ItemType.HEALTH_POTION) descText = "Recover HP";
                else if (type == InventoryManager.ItemType.STAMINA_POTION) descText = "Recover Stamina";
                else if (type == InventoryManager.ItemType.BERSERK_POTION) descText = "Boost Damage";

                Label descLabel = new Label(descText, skin);
                descLabel.setFontScale(0.7f);
                descLabel.setColor(Color.GRAY);
                info.add(descLabel).left();

                row.add(info).expandX().left();

                // C. 数量
                Label countLabel = new Label("x" + count, skin);
                countLabel.setFontScale(1.2f);
                countLabel.setColor(Color.YELLOW);
                row.add(countLabel).padRight(20);

                // D. 使用按钮
                TextButton useBtn = new TextButton("USE", skin);
                useBtn.setColor(Color.GREEN);
                useBtn.addListener(new ChangeListener() {
                    @Override
                    public void changed(ChangeEvent event, Actor actor) {
                        useItemInGame(type);
                    }
                });
                row.add(useBtn).width(80).height(40).padRight(5);

                // 添加行到列表
                listTable.add(row).growX().padBottom(5).row();
            }
        }

        // 3. 处理空背包
        if (isEmpty) {
            Label emptyLabel = new Label("Your bag is empty...", skin);
            emptyLabel.setColor(Color.GRAY);
            inventoryWindow.add(emptyLabel).pad(40).row();

            TextButton shopHintBtn = new TextButton("Go to Shop in Menu!", skin);
            shopHintBtn.setDisabled(true); // 只是提示，不可点
            shopHintBtn.setColor(Color.DARK_GRAY);
            inventoryWindow.add(shopHintBtn).padBottom(20).row();
        } else {
            // 将列表加入窗口
            inventoryWindow.add(listTable).growX().pad(10).row();
        }

        inventoryWindow.pack();

        // 限制最大高度，防止撑爆屏幕
        if (inventoryWindow.getHeight() > 400) {
            inventoryWindow.setHeight(400);
        }
        // 限制最小宽度
        if (inventoryWindow.getWidth() < 500) {
            inventoryWindow.setWidth(500);
        }

        // 居中显示
        inventoryWindow.setPosition(
            (hudStage.getWidth() - inventoryWindow.getWidth()) / 2,
            (hudStage.getHeight() - inventoryWindow.getHeight()) / 2
        );
    }

    // ✅ 新增辅助方法：获取对应的图标
    private TextureRegion getIconForType(InventoryManager.ItemType type) {
        if (textureManager == null) return null;

        switch (type) {
            case HEALTH_POTION:
                if (textureManager.getHeart() != null) return textureManager.getHeart()[0];
                break;
            case STAMINA_POTION:
                if (textureManager.getShield() != null) return textureManager.getShield()[0];
                break;
            case BERSERK_POTION:
                if (textureManager.getBerserkPotion() != null) return textureManager.getBerserkPotion()[0];
                break;
        }
        return null;
    }


    // ✅ 使用道具的逻辑
    private void useItemInGame(InventoryManager.ItemType type) {
        if (gameController.getPlayer() == null) return;
        InventoryManager im = InventoryManager.getInstance();

        if (im.useItem(type)) {
            AudioManager.playButtonClick();
            Player player = gameController.getPlayer();

            switch (type) {
                case HEALTH_POTION:
                    player.heal(50);
                    Gdx.app.log("Game", "Used HP Potion.");
                    break;
                case STAMINA_POTION:
                    player.restoreStamina(50f);
                    Gdx.app.log("Game", "Used Stamina Potion.");
                    break;
                case BERSERK_POTION:
                    player.activateBerserk(10f); // 10秒狂暴
                    Gdx.app.log("Game", "Player is BERSERK!");
                    break;
            }
            refreshInventoryWindow();
        }
    }

    // ✅ 切换物品栏开关
    private void toggleInventory() {
        isInventoryOpen = !isInventoryOpen;
        inventoryWindow.setVisible(isInventoryOpen);

        if (isInventoryOpen) {
            refreshInventoryWindow();
            gameController.getGameState().setPaused(true); // 打开时暂停游戏
        } else {
            gameController.getGameState().setPaused(false); // 关闭时恢复
        }
    }

    @Override
    public void render(float delta) {
        handleInput();

        // --- Update logic ---
        // 只有在控制台关 和 物品栏关 的时候才更新游戏逻辑
        if (!devConsole.isConsoleOpen() && !isInventoryOpen) {
            gameController.update(delta);
            ParticleSystem.getInstance().update(delta);

            if (stateTime > 300) {
                AchievementManager.getInstance().unlock(AchievementManager.ID_LOST);
            }
        }

        ItemPickupNotification.getInstance().update(delta);
        ScreenEffects.getInstance().update(delta);

        // --- Camera update ---
        if (gameController.getPlayer() != null && gameController.getMaze() != null) {
            int currentWidth = gameController.getMaze().getWidth();
            int currentHeight = gameController.getMaze().getHeight();
            if (currentWidth != lastMazeWidth || currentHeight != lastMazeHeight) {
                lastMazeWidth = currentWidth;
                lastMazeHeight = currentHeight;
                cameraController.setMazeSize(currentWidth, currentHeight);
            }
            cameraController.update(delta, gameController.getPlayer().getVisualPosition());
            camera.position.x += ScreenEffects.getInstance().getShakeOffsetX();
            camera.position.y += ScreenEffects.getInstance().getShakeOffsetY();
            camera.update();
        }

        // --- Draw World ---
        ScreenUtils.clear(0.1f, 0.1f, 0.1f, 1);
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        renderMaze();
        renderGameObjects();
        ParticleSystem.getInstance().render(batch);
        batch.end();

        // --- Draw Debug ---
        /*Player player = gameController.getPlayer(); // ✅ 关键：在这里定义局部变量 player
        if (gameController.getPlayer() != null) {
            debugRenderer.setProjectionMatrix(camera.combined);
            debugRenderer.begin(ShapeRenderer.ShapeType.Line);
            float ppu = gameController.getPixelsPerUnit();
            com.badlogic.gdx.math.Vector3 mPos = camera.unproject(new com.badlogic.gdx.math.Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));
            float startX = (gameController.getPlayer().getVisualPosition().x + 0f) * ppu;
            float startY = (gameController.getPlayer().getVisualPosition().y + 0.3f) * ppu;
            // 1. 画近身圆 (红色)
            debugRenderer.setColor(Color.RED);
            debugRenderer.circle(startX, startY, 0.8f * ppu);

            // 2. 画远程扇形 (黄色)
            debugRenderer.setColor(Color.YELLOW);
            float startAngle = 0;
            switch (player.getFacingDirection()) {
                case 0: startAngle = 90 - 60; break;  // 上
                case 1: startAngle = 270 - 60; break; // 下
                case 2,4,6: startAngle = 180 - 60; break; // 左
                case 3,5,7: startAngle = 0 - 60; break;   // 右
            }
            // 参数：中心x, y, 半径, 起始角度, 扇形角度
            debugRenderer.arc(startX, startY, 1.7f * ppu, startAngle, 120f);

            debugRenderer.end();
        }*/

        // --- UI Updates ---
        advancedHUD.update(delta, gameController.getPlayer(), gameController.getGameState());
        advancedHUD.updateExitArrow(delta);
        advancedHUD.setSurvivalMode(gameController.isSurvivalMode(), gameController.getSurvivalLevel());
        if (gameController.getPlayer() != null && gameController.getExit() != null) {
            advancedHUD.setExitDirection(
                gameController.getPlayer().getGridPosition().x,
                gameController.getPlayer().getGridPosition().y,
                gameController.getExit().getGridPosition().x,
                gameController.getExit().getGridPosition().y
            );
        }

        // --- Draw UI ---
        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();
        advancedHUD.render(batch, gameController.getPlayer(), gameController.getGameState());
        boolean hasKey = gameController.getPlayer() != null && gameController.getPlayer().hasKey();
        boolean exitOpen = gameController.getExit() != null && gameController.getExit().isOpen();
        tutorialOverlay.update(delta, hasKey, exitOpen);
        tutorialOverlay.render(batch, font);
        ItemPickupNotification.getInstance().render(batch, font);
        batch.end();

        renderHUD();
        renderPauseOverlay();
        ScreenEffects.getInstance().render();

        hudStage.act(delta);
        hudStage.draw(); // 这里会绘制物品栏窗口

        checkGameState();
    }

    private void renderGameObjects() {
        float ppu = gameController.getPixelsPerUnit();
        renderLaserBeams(ppu);

        // 渲染敌人
        for (Enemy e : gameController.getEnemies()) {
            int enemyType = e.getEnemyType().getTextureRow();
            int dirIndex = 0;
            switch (e.getDirection()) {
                case DOWN: dirIndex = 0; break;
                case LEFT: dirIndex = 1; break;
                case RIGHT: dirIndex = 2; break;
                case UP: dirIndex = 3; break;
            }
            int animFrame = e.getAnimationFrame();
            TextureRegion t = textureManager.getEnemyByType(enemyType, animFrame, dirIndex);
            if (t != null) {
                com.badlogic.gdx.math.Vector2 visualPos = e.getVisualPosition();
                batch.draw(t, visualPos.x * ppu, visualPos.y * ppu, ppu, ppu);
            }
        }

        // 渲染玩家
        if (gameController.getPlayer() != null) {
            renderPlayer(gameController.getPlayer());
        }
    }

    private void renderLaserBeams(float ppu) {
        TextureRegion[] frames = textureManager.getLightningAnimation();
        if (frames == null || frames.length == 0) return;
        float frameDuration = 0.08f;
        int frameIndex = (int)(stateTime / frameDuration) % frames.length;
        TextureRegion currentFrame = frames[frameIndex];
        float regionRatio = (float)currentFrame.getRegionHeight() / currentFrame.getRegionWidth();

        batch.setBlendFunction(Gdx.gl.GL_SRC_ALPHA, Gdx.gl.GL_ONE);
        batch.setColor(0.8f, 0.9f, 1.0f, 1.0f);

        for (de.tum.cit.fop.maze.Framework.LaserBeam laser : gameController.getLaserBeams()) {
            if (!laser.isActive()) continue;
            int startX = (int)laser.getStartPos().x;
            int startY = (int)laser.getStartPos().y;
            int endX = (int)laser.getEndPos().x;
            int endY = (int)laser.getEndPos().y;

            if (laser.isHorizontal()) {
                int minX = Math.min(startX, endX);
                int maxX = Math.max(startX, endX);
                float drawHeight = ppu * regionRatio;
                float yOffset = (ppu - drawHeight) / 2f;
                for (int x = minX; x <= maxX; x++) {
                    batch.draw(currentFrame, x * ppu, startY * ppu + yOffset, ppu, drawHeight);
                }
            } else {
                int minY = Math.min(startY, endY);
                int maxY = Math.max(startY, endY);
                float drawWidth = ppu * regionRatio;
                float xOffset = (ppu - drawWidth) / 2f;
                for (int y = minY; y <= maxY; y++) {
                    batch.draw(currentFrame, startX * ppu + xOffset, y * ppu, drawWidth / 2f, ppu / 2f, drawWidth, ppu, 1, 1, 90);
                }
            }
        }
        batch.setBlendFunction(Gdx.gl.GL_SRC_ALPHA, Gdx.gl.GL_ONE_MINUS_SRC_ALPHA);
        batch.setColor(1, 1, 1, 1);
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.Y)) {
            AudioManager.playButtonClick();
            devConsole.toggle();
        }
        if (devConsole.isConsoleOpen()) return;

        // ✅ TAB 键开关物品栏
        if (Gdx.input.isKeyJustPressed(Input.Keys.TAB)) {
            toggleInventory();
        }
        // 如果物品栏打开，不再处理其他输入
        if (isInventoryOpen) return;

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            AudioManager.playButtonClick();
            gameController.togglePause();
        }

        if (gameController.getGameState().isPaused()) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
                AudioManager.playButtonClick();
                gameController.saveGame();
                game.goToMenu();
            }
        } else {
            if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.A) ||
                Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.D)) {
                AchievementManager.getInstance().unlock(AchievementManager.ID_BABY_STEPS);
            }

            if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
                Player player = gameController.getPlayer();
                if (player != null) {
                    com.badlogic.gdx.math.Vector3 worldPos = camera.unproject(new com.badlogic.gdx.math.Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));
                    float ppu = gameController.getPixelsPerUnit();
                    float centerX = player.getVisualPosition().x + 0f;
                    float centerY = player.getVisualPosition().y + 0.3f;
                    float dx = (worldPos.x / ppu) - centerX;
                    float dy = (worldPos.y / ppu) - centerY;

                    if (Math.abs(dx) > Math.abs(dy)) {
                        player.setFacingDirection(dx > 0 ? 3 : 2);
                    } else {
                        player.setFacingDirection(dy > 0 ? 0 : 1);
                    }
                    gameController.handlePlayerAttack();
                }
            }
            if (Gdx.input.isKeyPressed(Input.Keys.I)) cameraController.zoomIn();
            if (Gdx.input.isKeyPressed(Input.Keys.O)) cameraController.zoomOut();
        }
    }

    private void renderPlayer(Player player) {
        float ppu = gameController.getPixelsPerUnit();
        String animName = "player_walk_down";
        boolean loop = true;
        int dir = player.getFacingDirection();

        if (player.isAttacking()) {
            loop = false;
            switch (dir) {
                case 0: animName = "player_attack_up"; break;
                case 1: animName = "player_attack_down"; break;
                case 2,4,6: animName = "player_attack_left"; break;
                case 3,5,7: animName = "player_attack_right"; break;
            }
        } else if (player.isDamaged()) {
            loop = true;
            switch (dir) {
                case 0: animName = "player_hurt_up"; break;
                case 1: animName = "player_hurt_down"; break;
                case 2,4,6: animName = "player_hurt_left"; break;
                case 3,5,7: animName = "player_hurt_right"; break;
            }
        } else if (player.isMoving()) {
            loop = true;
            switch (dir) {
                case 0: animName = "player_walk_up"; break;
                case 1: animName = "player_walk_down"; break;
                case 2, 4, 6: animName = "player_walk_left"; break;
                case 3, 5, 7: animName = "player_walk_right"; break;
            }
        } else {
            loop = false;
            switch (dir) {
                case 0: animName = "player_walk_up"; break;
                case 1: animName = "player_walk_down"; break;
                case 2,4,6: animName = "player_walk_left"; break;
                case 3,5,7: animName = "player_walk_right"; break;
            }
        }

        TextureRegion[] frames = textureManager.getAnimation(animName);
        TextureRegion currentFrame = null;
        if (frames != null && frames.length > 0) {
            if (player.isAttacking()) {
                int index = (int)(player.getStateTime() / 0.1f);
                if (index >= frames.length) index = frames.length - 1;
                currentFrame = frames[index];
            } else if (player.isMoving()) {
                float frameInterval = player.isRunning() ? 0.1f : 0.3f;
                int index = (int)(player.getStateTime() / frameInterval) % frames.length;
                currentFrame = frames[index];
            } else {
                currentFrame = frames[0];
            }
        } else {
            currentFrame = textureManager.getPlayer(0, 0);
        }

        if (currentFrame != null) {
            float x = player.getVisualPosition().x * ppu;
            float y = player.getVisualPosition().y * ppu;
            if (player.isAttacking()) {
                x -= (ppu / 2);
            }
            if (player.isDamaged() && player.canTakeDamage()) {
                batch.setColor(1, 0.5f, 0.5f, 1);
                player.setCanTakeDamage(false);
            }
            else if (player.isBerserk()) batch.setColor(1, 0.2f, 0.2f, 1);
            else if (player.hasShield()) batch.setColor(0.5f, 0.5f, 1, 1);
            else batch.setColor(1, 1, 1, 1);

            float width = player.isAttacking() ? ppu * 2 : ppu;
            batch.draw(currentFrame, x-8, y-8, width, ppu * 2);
            batch.setColor(1, 1, 1, 1);
        }
    }

    private void renderMaze() {
        stateTime += Gdx.graphics.getDeltaTime();
        int[][] floorTiles = {
            {1, 0},{1, 0},{1, 0},{1, 0},
            {1, 2},{1, 2}, {1, 2}, {1, 2}, {1, 2}, {1, 2}, {1, 2},{1, 2}, {1, 2}, {1, 2}, {1, 2},{1, 2},
            {3, 3},{4, 3},{5, 3},{6, 3},
            {2, 0},{2, 0},{2, 0},
            {7, 3}
        };
        if (gameController.getMaze() == null) return;
        float ppu = gameController.getPixelsPerUnit();
        for (Floor f : gameController.getFloors()) {
            int xGrid = (int) f.getGridPosition().x;
            int yGrid = (int) f.getGridPosition().y;
            long seed = (long) xGrid * 73856093L ^ (long) yGrid * 19349663L;
            java.util.Random rand = new java.util.Random(seed);
            int index = rand.nextInt(floorTiles.length);
            renderObj(f, floorTiles[index][0], floorTiles[index][1], ppu, "TinyTown");
        }
        for (Wall w : gameController.getWalls()) {
            Maze maze = gameController.getMaze();
            if(maze.getTile((int)w.getGridPosition().x,(int)w.getGridPosition().y-1) != 0 || (int)w.getGridPosition().y-1 < 0) {
                TextureRegion[] frames = textureManager.getBlockTex("cherry_side_waving");
                if (frames != null) {
                    int frame = (int) (stateTime * 8) % frames.length;
                    batch.draw(frames[frame], w.getGridPosition().x*ppu, w.getGridPosition().y*ppu, ppu, ppu);
                }
                if(!((int)w.getGridPosition().y-1 < 0)){
                    batch.setColor(0f, 0f, 0f, 0.4f);
                    float shadowHeight = ppu * (6f / 16f);
                    batch.draw(textureManager.getShadow(), w.getGridPosition().x * ppu, w.getGridPosition().y * ppu - shadowHeight, ppu, shadowHeight);
                    batch.setColor(1f, 1f, 1f, 1f);
                }
            } else {
                TextureRegion[] frames = textureManager.getBlockTex("cherry_top_waving");
                if (frames != null) {
                    int frame = (int) (stateTime * 8) % frames.length;
                    batch.draw(frames[frame], w.getGridPosition().x*ppu, w.getGridPosition().y*ppu, ppu, ppu);
                }
            }
        }
        if (gameController.getEntrance() != null) {
            TextureRegion[] frames = textureManager.getBlockTex("entrance_moving");
            if (frames != null) {
                int frame = (int) (stateTime * 4) % frames.length;
                batch.draw(frames[frame],gameController.getEntrance().getGridPosition().x*ppu,gameController.getEntrance().getGridPosition().y*ppu,ppu,ppu);
            }
        }
        for (Trap t : gameController.getTraps()) {
            int x = (int) t.getGridPosition().x;
            int y = (int) t.getGridPosition().y;
            TextureRegion[] frames = textureManager.getFire(x,y);
            batch.draw(textureManager.getFireShadow(), t.getGridPosition().x * ppu, t.getGridPosition().y * ppu , ppu, 7);
            if (frames != null) {
                int frame = (int) (stateTime * 8) % frames.length;
                batch.draw(frames[frame], t.getGridPosition().x * ppu-2, t.getGridPosition().y * ppu +3, ppu+4, ppu+4);
            }
        }
        for (ShadowTrap st : gameController.getShadowTraps()) {
            TextureRegion[] frames = textureManager.getSandwormAnimation();
            if (frames == null || !st.isActive()) continue;
            float trapTime = st.getStateTime();
            int frameIndex = (int)(trapTime / 0.1f);
            int peakFrameIndex = frames.length / 2;
            if (frameIndex >= peakFrameIndex) {
                frameIndex = peakFrameIndex;
                frameIndex = peakFrameIndex + (int)(System.currentTimeMillis() / 200 % 2);
            }
            if (frameIndex < 0) frameIndex = 0;
            if (frameIndex >= frames.length) frameIndex = frames.length - 1;
            TextureRegion currentFrame = frames[frameIndex];
            float regionRatio = (float)currentFrame.getRegionHeight() / currentFrame.getRegionWidth();
            float drawWidth = ppu;
            float drawHeight = ppu * regionRatio;
            float xOffset = (ppu - drawWidth) / 2;
            batch.draw(currentFrame, st.getGridPosition().x * ppu + xOffset, st.getGridPosition().y * ppu, drawWidth, drawHeight);
        }
        if (gameController.getExit() != null) {
            TextureRegion exitTex = textureManager.getExit();
            if (exitTex != null) {
                batch.draw(exitTex, gameController.getExit().getGridPosition().x * ppu, gameController.getExit().getGridPosition().y * ppu, ppu, ppu);
            } else renderObj(gameController.getExit(), 2, 0, ppu);
        }
        for (Key k : gameController.getKeys()) {
            if (!k.isCollected()) {
                TextureRegion keyTex = textureManager.getKey();
                if (keyTex != null) batch.draw(keyTex, k.getGridPosition().x * ppu, k.getGridPosition().y * ppu, ppu, ppu);
                else renderObj(k, 4, 1, ppu, true, null);
            }
        }
        for (Collectible c : gameController.getCollectibles()) {
            if (!c.isCollected()) {
                TextureRegion[] frames = null;
                switch (c.getType()) {
                    case HEART:
                        frames = textureManager.getHeart();
                        if (frames != null) {
                            int frame = (int) (stateTime * 8) % frames.length;
                            batch.draw(frames[frame], c.getGridPosition().x * ppu + 4.5f, c.getGridPosition().y * ppu+1, 7, 12);
                        }
                        break;
                    case SHIELD:
                        frames = textureManager.getShield();
                        if (frames != null) {
                            int frame = (int) (stateTime * 5) % frames.length;
                            batch.draw(frames[frame], c.getGridPosition().x * ppu , c.getGridPosition().y * ppu+1, ppu, ppu);
                        }
                        break;
                    case BERSERK_POTION:
                        frames = textureManager.getBerserkPotion();
                        if (frames != null) {
                            int frame = (int) (stateTime * 8) % frames.length;
                            batch.draw(frames[frame], c.getGridPosition().x * ppu + 5f, c.getGridPosition().y * ppu+1, 6, 13);
                        }
                        break;
                }
            }
        }
    }

    private void renderObj(de.tum.cit.fop.maze.Framework.Object obj, int tx, int ty, float ppu) {
        renderObj(obj, tx, ty, ppu, false,null);
    }
    private void renderObj(de.tum.cit.fop.maze.Framework.Object obj, int tx, int ty, float ppu, boolean isObj, String pics) {
        float x = obj.getGridPosition().x;
        float y = obj.getGridPosition().y;
        TextureRegion t;
        if (obj instanceof Collectible) return;
        if (pics != null) t =  textureManager.getTile(tx, ty, pics);
        else t = isObj ? textureManager.getObject(tx, ty) : textureManager.getTile(tx, ty);
        if(t != null) batch.draw(t, x * ppu, y * ppu, ppu, ppu);
    }
    private void renderObj(de.tum.cit.fop.maze.Framework.Object obj, int tx, int ty, float ppu, String pics) {
        renderObj(obj, tx, ty, ppu, false,pics);
    }

    private void renderHUD() {
        hudCamera.update();
        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();
        if (gameController.getPlayer() != null) {
            font.setColor(1, 1, 0, 1);
            float px = gameController.getPlayer().getGridPosition().x;
            float py = gameController.getPlayer().getGridPosition().y;
            com.badlogic.gdx.math.Vector3 mPos = camera.unproject(new com.badlogic.gdx.math.Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));
            float ppu = gameController.getPixelsPerUnit();
            float mx = mPos.x / ppu;
            float my = mPos.y / ppu;
            float startY = 20f;
            font.draw(batch, "FACING: " + gameController.getPlayer().getFacingDirection(), 20, startY);
            font.draw(batch, String.format("MOUSE Grid: %.2f, %.2f", mx, my), 20, startY + 30);
            font.draw(batch, String.format("PLAYER Grid: %.2f, %.2f", px, py), 20, startY + 60);
        }
        batch.end();
    }

    private void checkGameState() {
        GameState gameState = gameController.getGameState();
        if (gameState.isVictory()) {
            if (stateTime < 30f) {
                AchievementManager.getInstance().unlock(AchievementManager.ID_SPEEDRUNNER);
            }

            // ✅ 胜利后奖励 100 金币 (简单起见，每次胜利都加)
            InventoryManager.getInstance().addGold(100);

            String nextMap = null;
            for (int i = 1; i < 20; i++) {
                if (mapFile.equals("level-" + i + ".properties")) {
                    nextMap = "level-" + (i + 1) + ".properties";
                    break;
                }
            }
            if (nextMap != null) {
                mapFile = nextMap;
                game.goToDialogue(mapFile);
            } else {
                game.goToVictoryScreen(gameState.getScore(), gameState.getTimeElapsed());
            }
        } else if (gameState.isGameOver()) {
            if (gameController.isSurvivalMode()) {
                gameController.saveHighScoreIfNeeded();
            }
            game.goToGameOverScreen(gameState.getScore());
        }
    }

    @Override
    public void resize(int w, int h) {
        cameraController.setScreenSize(0.1f*w, 0.1f*h);
        hudCamera.setToOrtho(false, w, h);
        hudStage.getViewport().update(w, h, true);
    }
    @Override public void show() {
        int levelNum = gameController.getCurrentLevelNumber();
        if (gameController.isSurvivalMode()) {
            levelNum = gameController.getSurvivalLevel();
        }
        de.tum.cit.fop.maze.utils.AudioManager.getInstance().playLevelMusic(levelNum);
    }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() {
        gameController.reset();
        hudStage.dispose();
        if (advancedHUD != null) advancedHUD.dispose();
        if (tutorialOverlay != null) tutorialOverlay.dispose();
        if (pixelTexture != null) pixelTexture.dispose();
        ParticleSystem.getInstance().clear();
        ScreenEffects.getInstance().reset();
    }
    private void renderPauseOverlay() {
        if (!gameController.getGameState().isPaused()) return;
        batch.begin();
        batch.setColor(0, 0, 0, 0.6f);
        batch.draw(game.getDefaultTexture(), 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.setColor(1, 1, 1, 1);
        font.setColor(1, 1, 1, 1);
        float centerX = Gdx.graphics.getWidth() / 2f;
        float centerY = Gdx.graphics.getHeight() / 2f;
        font.getData().setScale(2f);
        font.draw(batch, "PAUSED", centerX - 60, centerY + 60);
        font.getData().setScale(1f);
        font.setColor(0.8f, 0.8f, 0.8f, 1f);
        font.draw(batch, "Press ESC to Resume", centerX - 80, centerY);
        font.draw(batch, "Press Q to Save & Menu", centerX - 90, centerY - 30);
        batch.end();
    }
}
