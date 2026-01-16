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
import de.tum.cit.fop.maze.utils.HighScoreManager;
import java.util.List;

public class HighScoreScreen implements Screen {
    private final MazeRunnerGame game;
    private final Stage stage;

    public HighScoreScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport(), game.getSpriteBatch());

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Skin skin = game.getSkin();

        // 标题
        Label title = new Label("SURVIVAL LEADERBOARD", skin);
        title.setFontScale(1.5f);
        title.setColor(1, 0.8f, 0, 1); // 金色
        table.add(title).pad(20).row();

        // 列表容器
        Table listTable = new Table();
        List<HighScoreManager.ScoreEntry> scores = HighScoreManager.getHighScores();

        if (scores.isEmpty()) {
            listTable.add(new Label("No records yet. Go play Survival Mode!", skin)).row();
        } else {
            // 表头
            listTable.add(new Label("RANK", skin)).width(100).pad(10);
            listTable.add(new Label("SCORE", skin)).width(150).pad(10);
            listTable.add(new Label("WAVE", skin)).width(100).pad(10);
            listTable.row();

            // 数据行
            for (int i = 0; i < scores.size(); i++) {
                HighScoreManager.ScoreEntry entry = scores.get(i);

                Label rankLabel = new Label("#" + (i + 1), skin);
                Label scoreLabel = new Label(String.valueOf(entry.score), skin);
                Label waveLabel = new Label("Wave " + entry.wave, skin);

                // 前三名给特殊颜色
                if (i == 0) rankLabel.setColor(1, 0.84f, 0, 1); // 金
                else if (i == 1) rankLabel.setColor(0.75f, 0.75f, 0.75f, 1); // 银
                else if (i == 2) rankLabel.setColor(0.8f, 0.5f, 0.2f, 1); // 铜

                listTable.add(rankLabel).center();
                listTable.add(scoreLabel).center();
                listTable.add(waveLabel).center();
                listTable.row();
            }
        }

        ScrollPane scrollPane = new ScrollPane(listTable, skin);
        table.add(scrollPane).width(500).height(400).row();

        // 返回按钮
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