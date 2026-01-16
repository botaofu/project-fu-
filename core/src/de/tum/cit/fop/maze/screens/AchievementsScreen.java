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
import de.tum.cit.fop.maze.utils.AchievementManager;

public class AchievementsScreen implements Screen {
    private final MazeRunnerGame game;
    private final Stage stage;

    public AchievementsScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport(), game.getSpriteBatch());

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Skin skin = game.getSkin();

        Label title = new Label("ACHIEVEMENTS", skin);
        title.setFontScale(1.5f);
        table.add(title).pad(20).row();

        // 滚动面板内容
        Table listTable = new Table();
        for (AchievementManager.Achievement a : AchievementManager.getInstance().getAchievements()) {
            String status = a.unlocked ? "[UNLOCKED]" : "[LOCKED]";
            Label nameLabel = new Label(a.name + " " + status, skin);
            if (a.unlocked) nameLabel.setColor(0, 1, 0, 1); // 绿色
            else nameLabel.setColor(0.5f, 0.5f, 0.5f, 1);   // 灰色

            Label descLabel = new Label(a.description, skin);
            descLabel.setFontScale(0.8f);

            listTable.add(nameLabel).left().padTop(10).row();
            listTable.add(descLabel).left().padBottom(10).row();
        }

        ScrollPane scrollPane = new ScrollPane(listTable, skin);
        table.add(scrollPane).width(500).height(400).row();

        TextButton backBtn = new TextButton("BACK", skin);
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
        table.add(backBtn).pad(20);
    }

    @Override public void render(float delta) {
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