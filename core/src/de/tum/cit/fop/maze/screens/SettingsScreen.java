package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.utils.AudioManager;
import de.tum.cit.fop.maze.utils.KeyBindings;

public class SettingsScreen implements Screen {
    private final MazeRunnerGame game;
    private final Stage stage;
    private final Skin skin;

    // 记录当前正在等待改键的动作（例如 "UP"）
    private String actionToRemap = null;
    private TextButton activeRemapButton = null;
    private Label statusLabel;

    public SettingsScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport(), game.getSpriteBatch());
        this.skin = game.getSkin();
        rebuildStage();
    }

    private void rebuildStage() {
        stage.clear();
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label title = new Label("CONTROLS SETTINGS", skin);
        title.setFontScale(2f);
        table.add(title).padBottom(40).colspan(2).row();

        // 创建按键行
        createKeyRow(table, "Move Up", KeyBindings.UP);
        createKeyRow(table, "Move Down", KeyBindings.DOWN);
        createKeyRow(table, "Move Left", KeyBindings.LEFT);
        createKeyRow(table, "Move Right", KeyBindings.RIGHT);
        createKeyRow(table, "Run / Sprint", KeyBindings.RUN);
        createKeyRow(table, "Pause Game", KeyBindings.PAUSE);

        // 状态提示文字
        statusLabel = new Label("", skin);
        statusLabel.setColor(1, 1, 0, 1); // 黄色
        table.add(statusLabel).colspan(2).padTop(20).padBottom(20).row();

        // 返回按钮
        TextButton backBtn = new TextButton("BACK TO MENU", skin);
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                AudioManager.playButtonClick();
                game.goToMenu();
            }
        });
        table.add(backBtn).colspan(2).width(300).height(60);

        // 添加一个全局输入监听器，用来捕获改键
        stage.addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (actionToRemap != null) {
                    // 如果按下了 ESC，取消改键 (除非正在改的就是 PAUSE)
                    if (keycode == Input.Keys.ESCAPE && !actionToRemap.equals(KeyBindings.PAUSE)) {
                        AudioManager.playButtonClick();
                        cancelRemap();
                        return true;
                    }

                    // 保存新按键
                    KeyBindings.setKey(actionToRemap, keycode);

                    // 更新按钮文字
                    activeRemapButton.setText(Input.Keys.toString(keycode));
                    activeRemapButton.setColor(1, 1, 1, 1); // 变回白色

                    // 结束改键模式
                    statusLabel.setText("Saved: " + Input.Keys.toString(keycode));
                    actionToRemap = null;
                    activeRemapButton = null;
                    return true;
                }
                return false;
            }
        });
    }

    private void createKeyRow(Table table, String labelText, final String actionName) {
        table.add(new Label(labelText, skin)).align(Align.left).padRight(20);

        String currentKey = KeyBindings.getKeyString(actionName);
        final TextButton keyBtn = new TextButton(currentKey, skin);

        keyBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                AudioManager.playButtonClick();
                if (actionToRemap == null) {
                    actionToRemap = actionName;
                    activeRemapButton = keyBtn;
                    keyBtn.setText("Press Key...");
                    keyBtn.setColor(0, 1, 0, 1); // 变绿提示正在录入
                    statusLabel.setText("Press any key to rebind " + labelText + "...");
                }
            }
        });

        table.add(keyBtn).width(150).height(40).padBottom(10).row();
    }

    private void cancelRemap() {
        if (activeRemapButton != null && actionToRemap != null) {
            activeRemapButton.setText(KeyBindings.getKeyString(actionToRemap));
            activeRemapButton.setColor(1, 1, 1, 1);
        }
        actionToRemap = null;
        activeRemapButton = null;
        statusLabel.setText("Cancelled.");
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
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