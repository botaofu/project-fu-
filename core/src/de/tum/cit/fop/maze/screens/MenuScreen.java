package de.tum.cit.fop.maze.screens;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.game.GameController;
import de.tum.cit.fop.maze.utils.AudioManager;
import de.tum.cit.fop.maze.utils.SaveManager;

public class MenuScreen implements Screen {
    private final MazeRunnerGame game;
    private final Stage stage;
    private Table table;
    private Texture backgroundTexture;

    public MenuScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport(), game.getSpriteBatch());
        try {
            this.backgroundTexture = new Texture(Gdx.files.internal("menu_bg.png"));
        } catch (Exception e) {
            Gdx.app.error("MenuScreen", "Could not load menu_bg.png.");
        }
        rebuildStageMain();
    }

    private void rebuildStageMain() {
        stage.clear();
        table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        // 标题
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.getSkin().getFont("default"), com.badlogic.gdx.graphics.Color.GOLD);
        Label titleLabel = new Label("MAZE RUNNER", titleStyle);
        titleLabel.setFontScale(2.5f);
        table.add(titleLabel).padBottom(60).row();

        // 中间按钮
        addButton("NEW GAME", () -> rebuildStageLevelSelect());
        addButton("CONTINUE", () -> {
            SaveManager.SaveData data = SaveManager.loadGame();
            if (data != null) {
                GameController.pendingSaveData = data;
                game.goToGame(data.mapFile);
            }
        });
        addButton("SURVIVAL MODE", () -> game.goToGame("SURVIVAL"));
        addButton("SETTINGS", () -> game.setScreen(new SettingsScreen(game)));
        addButton("EXIT GAME", () -> Gdx.app.exit());

        // 左下角
        Table bottomLeftTable = new Table();
        bottomLeftTable.setFillParent(true);
        bottomLeftTable.bottom().left();
        stage.addActor(bottomLeftTable);
        addSideButton(bottomLeftTable, "HIGHSCORES", () -> game.setScreen(new HighScoreScreen(game)));
        addSideButton(bottomLeftTable, "ACHIEVEMENTS", () -> game.setScreen(new AchievementsScreen(game)));

        // --- 右下角 (包含商店) ---
        Table bottomRightTable = new Table();
        bottomRightTable.setFillParent(true);
        bottomRightTable.bottom().right();
        stage.addActor(bottomRightTable);

        // ✅ 新增：商店按钮 (在技能树上面)
        TextButton shopBtn = new TextButton("ITEM SHOP", game.getSkin());
        shopBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                AudioManager.playButtonClick();
                game.setScreen(new ShopScreen(game));
            }
        });
        bottomRightTable.add(shopBtn).padRight(20).padBottom(10).row();

        TextButton skillBtn = new TextButton("SKILLS", game.getSkin());
        skillBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                AudioManager.playButtonClick();
                game.setScreen(new SkillTreeScreen(game));
            }
        });
        bottomRightTable.add(skillBtn).padRight(20).padBottom(20);
    }

    private void addButton(String text, Runnable action) {
        TextButton btn = new TextButton(text, game.getSkin());
        btn.getLabel().setFontScale(1.2f);
        btn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                AudioManager.playButtonClick();
                action.run();
            }
        });
        table.add(btn).width(300).height(60).padBottom(20).row();
    }

    private void addSideButton(Table t, String text, Runnable action) {
        TextButton btn = new TextButton(text, game.getSkin());
        btn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                AudioManager.playButtonClick();
                action.run();
            }
        });
        t.add(btn).align(com.badlogic.gdx.utils.Align.left).padLeft(20).padBottom(10).row();
    }

    private void rebuildStageLevelSelect() {
        // (保持你的选关逻辑不变，为节省篇幅略去，请直接用你原有的代码或复制之前的选关逻辑)
        // ... (此处省略，如果你需要完整的请告诉我，但上面的修改只涉及 rebuildStageMain)
        stage.clear();
        table = new Table();
        table.setFillParent(true);
        stage.addActor(table);
        Label title = new Label("SELECT LEVEL", game.getSkin());
        title.setFontScale(2f);
        table.add(title).padBottom(50).row();
        Table levelTable = new Table();
        for (int row = 0; row < 4; row++) {
            for (int col = 1; col <= 5; col++) {
                final int level = row * 5 + col;
                TextButton levelBtn = new TextButton(String.valueOf(level), game.getSkin());
                levelBtn.addListener(new ChangeListener() {
                    @Override
                    public void changed(ChangeEvent event, Actor actor) {
                        AudioManager.playButtonClick();
                        GameController.pendingSaveData = null;
                        game.goToDialogue("level-" + level + ".properties");
                    }
                });
                levelTable.add(levelBtn).width(50).height(50).pad(5);
            }
            levelTable.row();
        }
        table.add(levelTable).padBottom(30).row();
        TextButton backBtn = new TextButton("BACK", game.getSkin());
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                AudioManager.playButtonClick();
                rebuildStageMain();
            }
        });
        table.add(backBtn).width(200).height(50);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        if (backgroundTexture != null) {
            game.getSpriteBatch().begin();
            game.getSpriteBatch().draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            game.getSpriteBatch().end();
        }
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void show() { Gdx.input.setInputProcessor(stage); }
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void dispose() { stage.dispose(); if (backgroundTexture != null) backgroundTexture.dispose(); }
}
