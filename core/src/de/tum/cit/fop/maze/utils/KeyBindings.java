package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;

public class KeyBindings {
    private static final String PREF_NAME = "maze_keybindings";
    private static Preferences prefs;

    // 动作名称常量
    public static final String UP = "UP";
    public static final String DOWN = "DOWN";
    public static final String LEFT = "LEFT";
    public static final String RIGHT = "RIGHT";
    public static final String RUN = "RUN";
    public static final String ATTACK = "ATTACK"; // 如果有攻击键
    public static final String PAUSE = "PAUSE";   // 暂停键

    // 初始化（在游戏启动时调用）
    public static void load() {
        prefs = Gdx.app.getPreferences(PREF_NAME);

        // 如果是第一次运行（没有存过），设置默认值
        if (!prefs.contains(UP)) {
            resetToDefaults();
        }
    }

    public static void resetToDefaults() {
        setKey(UP, Input.Keys.W);
        setKey(DOWN, Input.Keys.S);
        setKey(LEFT, Input.Keys.A);
        setKey(RIGHT, Input.Keys.D);
        setKey(RUN, Input.Keys.SHIFT_LEFT);
        setKey(PAUSE, Input.Keys.ESCAPE);
        // 如果你的游戏用鼠标点击攻击，这里就不需要攻击键绑定
        // 如果用键盘攻击（比如空格），则: setKey(ATTACK, Input.Keys.SPACE);
        prefs.flush(); // 强制保存到文件
    }

    // 获取某个动作对应的 KeyCode
    public static int get(String action) {
        if (prefs == null) load();
        return prefs.getInteger(action, Input.Keys.UNKNOWN);
    }

    // 设置新的按键绑定并保存
    public static void setKey(String action, int keycode) {
        if (prefs == null) load();
        prefs.putInteger(action, keycode);
        prefs.flush(); // 立即写入文件
    }

    // 辅助方法：把 KeyCode 转换成人类可读的字符串 (例如 51 -> "W")
    public static String getKeyString(String action) {
        return Input.Keys.toString(get(action));
    }
}