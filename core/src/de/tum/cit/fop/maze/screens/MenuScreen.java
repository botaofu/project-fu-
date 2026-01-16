package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.game.GameController;
import de.tum.cit.fop.maze.utils.SaveManager;

public class MenuScreen implements Screen {
    private final MazeRunnerGame game;
    private final Stage stage;
    private Table table; // 主表格容器

    public MenuScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport(), game.getSpriteBatch());
        rebuildStageMain(); // 默认显示主菜单
    }

    // --- 界面 1: 主菜单 ---
    private void rebuildStageMain() {
        stage.clear();

        // ---------------------------------------------------------
        // 1. 中间的主菜单 (New / Continue / Survival / Settings / Exit)
        // ---------------------------------------------------------
        table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        // Title
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.getSkin().getFont("default"), com.badlogic.gdx.graphics.Color.GOLD);
        Label titleLabel = new Label("MAZE RUNNER", titleStyle);
        titleLabel.setFontScale(2.5f);
        table.add(titleLabel).padBottom(60).row();

        // New Game Button
        TextButton newGameBtn = new TextButton("NEW GAME", game.getSkin());
        newGameBtn.getLabel().setFontScale(1.2f);
        newGameBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                rebuildStageLevelSelect();
            }
        });
        table.add(newGameBtn).width(300).height(60).padBottom(20).row();

        // Continue Button
        TextButton continueBtn = new TextButton("CONTINUE", game.getSkin());
        continueBtn.getLabel().setFontScale(1.2f);
        continueBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                SaveManager.SaveData data = SaveManager.loadGame();
                if (data != null) {
                    GameController.pendingSaveData = data;
                    game.goToGame(data.mapFile);
                } else {
                    Gdx.app.log("Menu", "No save file found.");
                }
            }
        });
        if (!SaveManager.hasSave()) {
            continueBtn.setColor(0.5f, 0.5f, 0.5f, 1f);
        }
        table.add(continueBtn).width(300).height(60).padBottom(20).row();

        // Survival Mode Button
        TextButton survivalBtn = new TextButton("SURVIVAL MODE", game.getSkin());
        survivalBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToGame("SURVIVAL");
            }
        });
        table.add(survivalBtn).width(300).height(60).padBottom(20).row();

        // Settings Button
        TextButton settingsBtn = new TextButton("SETTINGS", game.getSkin());
        settingsBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new de.tum.cit.fop.maze.screens.SettingsScreen(game));
            }
        });
        table.add(settingsBtn).width(300).height(60).padBottom(20).row();

        // Exit Button
        TextButton exitBtn = new TextButton("EXIT GAME", game.getSkin());
        exitBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.exit();
            }
        });
        table.add(exitBtn).width(300).height(60);

        // ---------------------------------------------------------
        // 2. 左下角菜单 (Highscores & Achievements)
        // ---------------------------------------------------------
        Table bottomLeftTable = new Table();
        bottomLeftTable.setFillParent(true);
        bottomLeftTable.bottom().left(); // 对齐到左下角
        stage.addActor(bottomLeftTable);

        // 排行榜按钮
        TextButton highScoreBtn = new TextButton("HIGHSCORES", game.getSkin());
        highScoreBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new de.tum.cit.fop.maze.screens.HighScoreScreen(game));
            }
        });
        bottomLeftTable.add(highScoreBtn).align(com.badlogic.gdx.utils.Align.left).padLeft(20).padBottom(10).row();

        // 成就按钮
        TextButton achievementBtn = new TextButton("ACHIEVEMENTS", game.getSkin());
        achievementBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new de.tum.cit.fop.maze.screens.AchievementsScreen(game));
            }
        });
        bottomLeftTable.add(achievementBtn).align(com.badlogic.gdx.utils.Align.left).padLeft(20).padBottom(20);

        // ---------------------------------------------------------
        // 3. 右下角菜单 (Skills) - 【修改点】
        // ---------------------------------------------------------
        Table bottomRightTable = new Table();
        bottomRightTable.setFillParent(true);
        bottomRightTable.bottom().right(); // 核心：对齐到右下角
        stage.addActor(bottomRightTable);

        // 技能树按钮
        TextButton skillBtn = new TextButton("SKILLS", game.getSkin());
        skillBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new de.tum.cit.fop.maze.screens.SkillTreeScreen(game));
            }
        });
        // 使用 padRight 让它离右边有点距离
        bottomRightTable.add(skillBtn).padRight(20).padBottom(20);
    }

    // --- 界面 2: 选关卡 ---
    private void rebuildStageLevelSelect() {
        stage.clear();
        table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label title = new Label("SELECT LEVEL", game.getSkin());
        title.setFontScale(2f);
        table.add(title).padBottom(50).row();

        Table levelTable = new Table();
        for (int i = 1; i <= 5; i++) {
            final int level = i;
            TextButton levelBtn = new TextButton(String.valueOf(level), game.getSkin());
            levelBtn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    GameController.pendingSaveData = null;
                    game.goToGame("level-" + level + ".properties");
                }
            });
            levelTable.add(levelBtn).width(60).height(60).pad(15);
        }
        table.add(levelTable).padBottom(50).row();

        TextButton backBtn = new TextButton("BACK", game.getSkin());
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                rebuildStageMain();
            }
        });
        table.add(backBtn).width(200).height(50);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void show() { Gdx.input.setInputProcessor(stage); }
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void dispose() { stage.dispose(); }
}