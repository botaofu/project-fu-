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
import de.tum.cit.fop.maze.utils.SkillManager;

public class SkillTreeScreen implements Screen {
    private final MazeRunnerGame game;
    private final Stage stage;
    private Label pointsLabel;
    private Label xpLabel;

    public SkillTreeScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport(), game.getSpriteBatch());
        rebuildUI();
    }

    private void rebuildUI() {
        stage.clear();
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);
        Skin skin = game.getSkin();
        SkillManager sm = SkillManager.getInstance();

        // 标题
        Label title = new Label("CHARACTER UPGRADES", skin);
        title.setFontScale(1.5f);
        title.setColor(0, 1, 1, 1);
        table.add(title).colspan(3).pad(20).row();

        // 显示当前点数
        pointsLabel = new Label("Available Points: " + sm.getSkillPoints(), skin);
        xpLabel = new Label("Current XP: " + sm.getCurrentXP() + " / " + SkillManager.XP_PER_POINT, skin);
        table.add(pointsLabel).colspan(3).padBottom(5);
        table.row();
        table.add(xpLabel).colspan(3).padBottom(30).row();

        // --- 创建三个升级项 ---
        createUpgradeRow(table, skin, "Max Health (+20)", SkillManager.SkillType.HEALTH);
        createUpgradeRow(table, skin, "Max Stamina (+10)", SkillManager.SkillType.STAMINA);
        createUpgradeRow(table, skin, "Attack Power (+5)", SkillManager.SkillType.ATTACK);

        // 返回按钮
        TextButton backBtn = new TextButton("BACK", skin);
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
        table.add(backBtn).colspan(3).padTop(50).width(200).height(50);
    }

    private void createUpgradeRow(Table table, Skin skin, String name, SkillManager.SkillType type) {
        SkillManager sm = SkillManager.getInstance();
        int currentLvl = sm.getSkillLevel(type);

        Label nameLabel = new Label(name, skin);
        Label lvlLabel = new Label("Lvl: " + currentLvl, skin);

        TextButton upgradeBtn = new TextButton("+", skin);

        // 如果没有点数，按钮变灰
        if (sm.getSkillPoints() <= 0) {
            upgradeBtn.setColor(0.5f, 0.5f, 0.5f, 1);
        }

        upgradeBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (sm.upgradeSkill(type)) {
                    // 升级成功，刷新界面
                    rebuildUI();
                }
            }
        });

        table.add(nameLabel).left().pad(10);
        table.add(lvlLabel).pad(10);
        table.add(upgradeBtn).width(50).height(50).pad(10);
        table.row();
    }

    @Override public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act();
        stage.draw();
    }
    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void show() { Gdx.input.setInputProcessor(stage); }
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void dispose() { stage.dispose(); }
}