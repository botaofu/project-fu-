package de.tum.cit.fop.maze;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import de.tum.cit.fop.maze.game.InputHandler;
import de.tum.cit.fop.maze.screens.DialogueScreen;
import de.tum.cit.fop.maze.screens.GameOverScreen;
import de.tum.cit.fop.maze.screens.GameScreen;
import de.tum.cit.fop.maze.screens.MenuScreen;
import de.tum.cit.fop.maze.screens.VictoryScreen;
import de.tum.cit.fop.maze.utils.AudioManager;
import de.tum.cit.fop.maze.utils.TextureManager;
import games.spooky.gdx.nativefilechooser.NativeFileChooser;

/**
 * The MazeRunnerGame class represents the core of the Maze Runner game.
 * It manages the screens and global resources like SpriteBatch, Skin, and TextureManager.
 */
public class MazeRunnerGame extends Game {
    // Screens
    private MenuScreen menuScreen;
    private GameScreen gameScreen;
    private GameOverScreen gameOverScreen;
    private VictoryScreen victoryScreen;

    // Sprite Batch for rendering
    private SpriteBatch spriteBatch;

    // UI Skin
    private Skin skin;

    // Input Handler
    private InputHandler inputHandler;

    // Texture Manager for managing all game textures
    private TextureManager textureManager;

    // Default texture for fallback rendering
    private Texture defaultTexture;

    // Current map file
    private String currentMapFile = "level-1.properties";

    /**
     * Constructor for MazeRunnerGame.
     *
     * @param fileChooser The file chooser for the game, typically used in desktop environment.
     */
    public MazeRunnerGame(NativeFileChooser fileChooser) {
        super();
    }

    /**
     * Called when the game is created. Initializes the SpriteBatch, Skin, and TextureManager.
     */
    @Override
    public void create() {
        spriteBatch = new SpriteBatch();

        // Try to load the external skin
        skin = createDefaultSkin();

        // Load key bindings
        de.tum.cit.fop.maze.utils.KeyBindings.load();

        inputHandler = new InputHandler();
        textureManager = new TextureManager();
        de.tum.cit.fop.maze.utils.AchievementManager.getInstance();

        // Initialize audio manager and play menu music
        AudioManager.getInstance().playMenuMusic();

        defaultTexture = createSimpleTexture();

        goToMenu();
    }

    /**
     * Creates a simple white texture for fallback rendering.
     *
     * @return A 16x16 white texture
     */
    private Texture createSimpleTexture() {
        Pixmap pixmap = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        pixmap.setColor(1, 1, 1, 1);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    /**
     * Creates a default skin with all necessary styles if external skin fails to load.
     */
    private Skin createDefaultSkin() {
        Skin skin = null;
        try {
            // Try to load craft skin
            if (Gdx.files.internal("craft/craftacular-ui.json").exists()) {
                skin = new Skin(Gdx.files.internal("craft/craftacular-ui.json"));
            }
            // Try uiskin
            else if (Gdx.files.internal("uiskin.json").exists()) {
                skin = new Skin(Gdx.files.internal("uiskin.json"));
            }
        } catch (Exception e) {
            Gdx.app.error("MazeRunnerGame", "Failed to load skin: " + e.getMessage());
        }

        // Fallback to default skin if loading failed
        if (skin == null) {
            return createFallbackSkin();
        }

        // 【关键修复】确保皮肤里有名为 "default" 的字体，防止 crash
        if (!skin.has("default", BitmapFont.class)) {
            // 如果没有 "default"，尝试找其他常用名字并建立别名
            if (skin.has("font", BitmapFont.class)) {
                skin.add("default", skin.getFont("font"), BitmapFont.class);
            } else if (skin.has("default-font", BitmapFont.class)) {
                skin.add("default", skin.getFont("default-font"), BitmapFont.class);
            } else {
                // 实在找不到，就创建一个默认的 Arial 15px 字体作为 "default"
                skin.add("default", new BitmapFont());
            }
        }

        return skin;
    }

    private Skin createFallbackSkin() {
        Skin skin = new Skin();
        BitmapFont font = new BitmapFont();
        skin.add("default", font);

        // Button style with gray color
        Pixmap buttonPixmap = new Pixmap(100, 40, Pixmap.Format.RGBA8888);
        buttonPixmap.setColor(0.6f, 0.6f, 0.6f, 1f);
        buttonPixmap.fill();
        buttonPixmap.setColor(0.8f, 0.8f, 0.8f, 1f);
        for (int i = 0; i < 100; i++) {
            buttonPixmap.drawPixel(i, 0);
            buttonPixmap.drawPixel(i, 39);
        }
        for (int i = 0; i < 40; i++) {
            buttonPixmap.drawPixel(0, i);
            buttonPixmap.drawPixel(99, i);
        }
        Texture buttonTexture = new Texture(buttonPixmap);
        buttonPixmap.dispose();

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.fontColor = com.badlogic.gdx.graphics.Color.WHITE;
        buttonStyle.up = new TextureRegionDrawable(new TextureRegion(buttonTexture));
        buttonStyle.over = buttonStyle.up;
        buttonStyle.down = buttonStyle.up;
        skin.add("default", buttonStyle);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = font;
        labelStyle.fontColor = com.badlogic.gdx.graphics.Color.WHITE;
        skin.add("default", labelStyle);

        ScrollPane.ScrollPaneStyle scrollPaneStyle = new ScrollPane.ScrollPaneStyle();
        skin.add("default", scrollPaneStyle);

        return skin;
    }

    /**
     * Switches to the menu screen.
     */
    public void goToMenu() {
        if (gameScreen != null) {
            gameScreen.dispose();
            gameScreen = null;
        }
        if (gameOverScreen != null) {
            gameOverScreen.dispose();
            gameOverScreen = null;
        }
        if (victoryScreen != null) {
            victoryScreen.dispose();
            victoryScreen = null;
        }

        menuScreen = new MenuScreen(this);
        this.setScreen(menuScreen);
    }

    /**
     * Switches to the dialogue screen before starting the game.
     *
     * @param mapFile The map file to load after dialogue
     */
    public void goToDialogue(String mapFile) {
        currentMapFile = mapFile;
        if (menuScreen != null) {
            menuScreen.dispose();
            menuScreen = null;
        }

        DialogueScreen dialogueScreen = new DialogueScreen(this, mapFile);
        this.setScreen(dialogueScreen);
    }

    /**
     * Switches to the game screen.
     *
     * @param mapFile The map file to load
     */
    public void goToGame(String mapFile) {
        currentMapFile = mapFile;
        if (menuScreen != null) {
            menuScreen.dispose();
            menuScreen = null;
        }

        // Switch to game music
        AudioManager.getInstance().playGameMusic();

        gameScreen = new GameScreen(this, mapFile);
        this.setScreen(gameScreen);
    }

    /**
     * Switches to the game over screen.
     *
     * @param score The final score
     */
    public void goToGameOverScreen(int score) {
        if (gameScreen != null) {
            gameScreen.dispose();
            gameScreen = null;
        }

        // Play game over sound and switch to menu music
        AudioManager.getInstance().playGameOver();
        AudioManager.getInstance().playMenuMusic();

        gameOverScreen = new GameOverScreen(this, score);
        this.setScreen(gameOverScreen);
    }

    /**
     * Switches to the victory screen.
     *
     * @param score The final score
     * @param time The time elapsed
     */
    public void goToVictoryScreen(int score, float time) {
        if (gameScreen != null) {
            gameScreen.dispose();
            gameScreen = null;
        }

        // Play victory sound and switch to menu music
        AudioManager.getInstance().playVictory();
        AudioManager.getInstance().playMenuMusic();

        victoryScreen = new VictoryScreen(this, score, time);
        this.setScreen(victoryScreen);
    }

    @Override
    public void dispose() {
        if (getScreen() != null) {
            getScreen().dispose();
        }
        spriteBatch.dispose();
        if (skin != null) {
            skin.dispose();
        }
        if (textureManager != null) {
            textureManager.dispose();
        }
        if (defaultTexture != null) {
            defaultTexture.dispose();
        }

        // Dispose audio resources
        AudioManager.getInstance().dispose();
    }

    // Getter methods
    public Skin getSkin() { return skin; }
    public SpriteBatch getSpriteBatch() { return spriteBatch; }
    public InputHandler getInputHandler() { return inputHandler; }
    public TextureManager getTextureManager() { return textureManager; }
    public Texture getDefaultTexture() { return defaultTexture; }
    public String getCurrentMapFile() { return currentMapFile; }
}