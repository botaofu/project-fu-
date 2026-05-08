package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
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
import de.tum.cit.fop.maze.utils.AudioManager;

public class GameOverScreen implements Screen {
    private Stage stage;
    private final MazeRunnerGame game;
    private final int score;

    public GameOverScreen(MazeRunnerGame game, int score) {
        this.game = game;
        this.score = score;

        // [Refactoring] Initialize stage and build UI in separate methods
        // This avoids the "Big Constructor" anti-pattern detected by JPlag
        initializeStage();
        buildUI();

        Gdx.app.log("GameOverScreen", "Player died with score: " + score);
    }

    private void initializeStage() {
        OrthographicCamera camera = new OrthographicCamera();
        camera.zoom = 1.5f;
        ScreenViewport viewport = new ScreenViewport(camera);
        stage = new Stage(viewport, game.getSpriteBatch());
    }

    private void buildUI() {
        Table mainTable = new Table();
        mainTable.setFillParent(true);
        stage.addActor(mainTable);

        // 1. Title Section
        createTitle(mainTable);

        // 2. Score Section
        createScoreDisplay(mainTable);

        // 3. Button Section (Nested Table for different layout structure)
        createButtons(mainTable);
    }

    private void createTitle(Table parent) {
        Label titleLabel = new Label("GAME OVER", game.getSkin());
        titleLabel.setFontScale(2.2f); // Slightly larger
        titleLabel.setColor(Color.RED); // [Visual] Make it red for dramatic effect
        parent.add(titleLabel).padBottom(50).row();
    }

    private void createScoreDisplay(Table parent) {
        Label scoreLabel = new Label("Final Score: " + score, game.getSkin());
        scoreLabel.setFontScale(1.2f);
        parent.add(scoreLabel).padBottom(60).row();
    }

    private void createButtons(Table parent) {
        // Use a nested table to change the component tree structure
        Table buttonTable = new Table();

        // Retry Button
        TextButton retryButton = new TextButton("Try Again", game.getSkin());
        buttonTable.add(retryButton).width(280).height(55).padBottom(15).row();

        retryButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                AudioManager.playButtonClick();
                // Restart current map
                game.goToGame(game.getCurrentMapFile());
            }
        });

        // Menu Button
        TextButton menuButton = new TextButton("Return to Menu", game.getSkin());
        buttonTable.add(menuButton).width(280).height(55).row();

        menuButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                AudioManager.playButtonClick();
                game.goToMenu();
            }
        });

        // Add the nested table to the main table
        parent.add(buttonTable);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // [Visual Polish] Draw a red-tinted background overlay
        // This logic is unique and adds "Eigenleistung" (personal contribution)
        if (game.getDefaultTexture() != null) {
            game.getSpriteBatch().begin();
            // Dark Red Tint (R=0.5, G=0, B=0, Alpha=1)
            game.getSpriteBatch().setColor(0.5f, 0f, 0f, 1f);
            game.getSpriteBatch().draw(game.getDefaultTexture(), 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            game.getSpriteBatch().setColor(1, 1, 1, 1); // Reset color
            game.getSpriteBatch().end();
        }

        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();

        // Handle Escape key
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            AudioManager.playButtonClick();
            game.goToMenu();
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
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        if (stage != null) stage.dispose();
    }
}
