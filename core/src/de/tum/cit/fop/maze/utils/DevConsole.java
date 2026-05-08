package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import de.tum.cit.fop.maze.game.GameController;

public class DevConsole extends Window {
    private TextField inputField;
    private Label historyLabel;
    private ScrollPane scrollPane;
    private ConsoleCommandExecutor executor;
    private boolean isVisible = false;
    private StringBuilder logContent = new StringBuilder();

    public DevConsole(Skin skin, GameController gameController) {
        super("", skin); // 移除标题避免重叠

        this.executor = new ConsoleCommandExecutor(gameController, this);

        // 1. 设置窗口属性
        this.setSize(650, 320);
        this.setModal(false);
        this.setMovable(true);
        this.setResizable(true);
        this.setVisible(false); // 默认隐藏
        this.padTop(10); // 顶部留白

        // 2. 布局
        // 上半部分：日志显示区域
        historyLabel = new Label("", skin);
        historyLabel.setWrap(true);
        historyLabel.setAlignment(com.badlogic.gdx.utils.Align.topLeft);
        
        // 启用颜色标记支持 (libGDX markup)
        Label.LabelStyle style = new Label.LabelStyle(historyLabel.getStyle());
        historyLabel.setStyle(style);
        
        // 关键：启用markup颜色解析
        historyLabel.getStyle().font.getData().markupEnabled = true;

        scrollPane = new ScrollPane(historyLabel, skin);
        scrollPane.setFadeScrollBars(false);

        // 下半部分：输入框
        inputField = new TextField("", skin);
        inputField.setMessageText("Enter command (type 'help')...");

        // 监听回车键
        inputField.addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (keycode == Input.Keys.ENTER) {
                    submitCommand();
                    return true;
                }
                return false;
            }
        });

        // 监听 ` (反引号) 键关闭控制台 (可选)
        this.addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (keycode == Input.Keys.GRAVE) { // 键盘左上角那个键
                    toggle();
                    return true;
                }
                return false;
            }
        });

        // 添加到 Window 表格布局
        this.add(scrollPane).expand().fill().row();
        this.add(inputField).fillX().padTop(5).height(30);
    }

    private void submitCommand() {
        String text = inputField.getText();
        if (text.isEmpty()) return;

        log("> " + text);
        executor.execute(text);
        inputField.setText("");

        // 滚动到底部
        scrollPane.layout();
        scrollPane.setScrollPercentY(1f);
    }

    public void log(String message) {
        // 解析颜色标记 [COLOR] 转换为 libGDX 颜色标记
        String coloredMsg = message
            .replace("[CYAN]", "[#00FFFF]")
            .replace("[GREEN]", "[#66FF66]")
            .replace("[WHITE]", "[#FFFFFF]")
            .replace("[RED]", "[#FF6666]")
            .replace("[YELLOW]", "[#FFFF66]")
            .replace("[OK]", "[#66FF66][OK][#FFFFFF]")
            .replace("[ERR]", "[#FF6666][ERR][#FFFFFF]")
            .replace("[INFO]", "[#66FFFF][INFO][#FFFFFF]");
        
        logContent.append(coloredMsg).append("\n");
        historyLabel.setText(logContent.toString());
        // 自动滚动到底部
        scrollPane.layout();
        scrollPane.setScrollPercentY(1f);
    }

    public void toggle() {
        isVisible = !isVisible;
        this.setVisible(isVisible);

        Stage stage = this.getStage();
        if (stage != null) {
            if (isVisible) {
                stage.setKeyboardFocus(inputField); // 打开时聚焦输入框
                // 居中显示
                this.setPosition(stage.getWidth() / 2 - this.getWidth() / 2, stage.getHeight() / 2 - this.getHeight() / 2);
            } else {
                stage.setKeyboardFocus(null); // 关闭时取消聚焦
                stage.unfocus(inputField);
            }
        }
    }

    public boolean isConsoleOpen() {
        return isVisible;
    }
}