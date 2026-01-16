package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx. Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.MazeRunnerGame;

public class GameOverScreen implements Screen {
    private Stage stage;
    private MazeRunnerGame game;
    private int score;

    public GameOverScreen(MazeRunnerGame game, int score) {
        this.game = game;
        this.score = score;

        OrthographicCamera camera = new OrthographicCamera();
        camera.zoom = 1.5f;

        ScreenViewport viewport = new ScreenViewport(camera);
        stage = new Stage(viewport, game. getSpriteBatch());

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label titleLabel = new Label("Game Over", game.getSkin());
        titleLabel.setFontScale(2.0f);
        table.add(titleLabel).padBottom(80).row();

        Label scoreLabel = new Label("Final Score: " + score, game. getSkin());
        table.add(scoreLabel).padBottom(60).row();

        TextButton retryButton = new TextButton("Try Again", game.getSkin());
        table.add(retryButton).width(300).padBottom(20).row();
        retryButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToGame(game.getCurrentMapFile());
            }
        });

        TextButton menuButton = new TextButton("Back to Menu", game.getSkin());
        table.add(menuButton).width(300).row();
        menuButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(Math.min(Gdx. graphics.getDeltaTime(), 1 / 30f));
        stage.draw();

        if (Gdx.input.isKeyJustPressed(Input.Keys.  ESCAPE)) {
            game. goToMenu();
        }
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}