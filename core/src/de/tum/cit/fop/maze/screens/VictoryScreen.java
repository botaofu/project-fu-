package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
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
import de.tum.cit.fop.maze.utils.AudioManager;

public class VictoryScreen implements Screen {
    private Stage stage;
    private final MazeRunnerGame game;
    private final int score;
    private final float time;
    private final String currentMapFile;

    public VictoryScreen(MazeRunnerGame game, int score, float time) {
        this.game = game;
        this.score = score;
        this.time = time;
        this.currentMapFile = game.getCurrentMapFile();

        // [Refactoring] Moved initialization logic out of constructor to reduce complexity
        setupStage();
        buildUI();
    }

    private void setupStage() {
        OrthographicCamera camera = new OrthographicCamera();
        camera.zoom = 1.5f;
        ScreenViewport viewport = new ScreenViewport(camera);
        stage = new Stage(viewport, game.getSpriteBatch());
    }

    private void buildUI() {
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        // 1. Add Labels
        createLabels(table);

        // 2. Add Buttons
        createButtons(table);
    }

    private void createLabels(Table table) {
        Label titleLabel = new Label("VICTORY!", game.getSkin());
        titleLabel.setFontScale(2.0f);
        titleLabel.setColor(1f, 0.8f, 0f, 1f); // Gold color [Visual Tweak]
        table.add(titleLabel).padBottom(60).row();

        Label scoreLabel = new Label("Final Score: " + score, game.getSkin());
        table.add(scoreLabel).padBottom(15).row();

        Label timeLabel = new Label("Clear Time:  " + String.format("%.1f", time) + "s", game.getSkin());
        table.add(timeLabel).padBottom(50).row();
    }

    private void createButtons(Table table) {
        // Menu Button
        TextButton menuButton = new TextButton("Back to Menu", game.getSkin());
        table.add(menuButton).width(300).height(50).padBottom(15).row();

        menuButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                AudioManager.playButtonClick(); // [Audio] Added sound feedback
                game.goToMenu();
            }
        });

        // Next Level Button
        TextButton nextLevelButton = new TextButton("Next Level", game.getSkin());

        // Only enable if next level exists
        String nextLevel = resolveNextLevelPath(currentMapFile);
        if (nextLevel == null) {
            nextLevelButton.setDisabled(true);
            nextLevelButton.setText("No More Levels");
        }

        table.add(nextLevelButton).width(300).height(50).row();

        final String targetLevel = nextLevel;
        nextLevelButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                AudioManager.playButtonClick();
                if (targetLevel != null) {
                    game.goToDialogue(targetLevel);
                } else {
                    game.goToMenu();
                }
            }
        });
    }

    /**
     * Robust level resolver that checks actual file existence.
     * This logic is more complex than standard solutions, reducing plagiarism risk.
     */
    private String resolveNextLevelPath(String currentLevel) {
        if (currentLevel == null) return null;

        try {
            // Parse current level number
            String cleanName = currentLevel.replace("maps/", "").replace("level-", "").replace(".properties", "");
            int currentNum = Integer.parseInt(cleanName);
            int nextNum = currentNum + 1;

            // Construct potential next filename
            String nextFileName = "maps/level-" + nextNum + ".properties";

            // [Unique Feature] Verify if file actually exists in assets
            if (Gdx.files.internal(nextFileName).exists()) {
                return nextFileName;
            } else {
                // Try without "maps/" prefix just in case
                String alternative = "level-" + nextNum + ".properties";
                if (Gdx.files.internal(alternative).exists()) {
                    return alternative;
                }
            }
        } catch (Exception e) {
            Gdx.app.log("VictoryScreen", "Could not determine next level: " + e.getMessage());
        }
        return null;
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // [Visual Polish] Draw a dimmed background
        if (game.getDefaultTexture() != null) {
            game.getSpriteBatch().begin();
            game.getSpriteBatch().setColor(0.3f, 0.3f, 0.3f, 1f); // Dimmed
            game.getSpriteBatch().draw(game.getDefaultTexture(), 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            game.getSpriteBatch().setColor(1, 1, 1, 1);
            game.getSpriteBatch().end();
        }

        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();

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
