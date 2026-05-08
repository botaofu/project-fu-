package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import java.util.ArrayList;
import java.util.List;

public class AchievementManager {
    private static AchievementManager instance;
    private List<Achievement> achievements;
    private Preferences prefs; // 用于存档
    private AchievementListener listener; // 用于通知弹窗

    // 定义成就 ID 常量，防止写错字符串
    public static final String ID_BABY_STEPS = "BABY_STEPS";
    public static final String ID_PACIFIST = "PACIFIST";
    public static final String ID_GREEDY = "GREEDY";
    public static final String ID_TRAP_MASTER = "TRAP_MASTER";
    public static final String ID_SPEEDRUNNER = "SPEEDRUNNER";
    public static final String ID_LOST = "LOST";

    // 内部类：成就定义
    public static class Achievement {
        public String id;
        public String name;
        public String description;
        public boolean unlocked;
        public boolean isSecret; // 新增：是否是隐藏成就

        public Achievement(String id, String name, String description, boolean isSecret) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.isSecret = isSecret;
            this.unlocked = false;
        }
    }

    // 监听器接口 (用于通知 HUD)
    public interface AchievementListener {
        void onUnlock(Achievement achievement);
    }

    private AchievementManager() {
        achievements = new ArrayList<>();
        // 获取存档文件
        prefs = Gdx.app.getPreferences("MazeGame_Achievements");
        loadAchievements();
    }

    public static AchievementManager getInstance() {
        if (instance == null) instance = new AchievementManager();
        return instance;
    }

    public void setListener(AchievementListener listener) {
        this.listener = listener;
    }

    private void loadAchievements() {
        // 1. 定义所有成就 (在这里加入你的创意列表！)
        achievements.add(new Achievement(ID_BABY_STEPS, "Baby Steps", "Move for the first time or pick up an item.", false));
        achievements.add(new Achievement(ID_GREEDY, "Greedy Explorer", "Collect all items in a level.", false));
        achievements.add(new Achievement(ID_SPEEDRUNNER, "Speedrunner", "Finish a level in under 30 seconds.", false));

        // 隐藏成就示例
        achievements.add(new Achievement(ID_TRAP_MASTER, "Trap Master", "Lure an enemy into a trap.", true));
        achievements.add(new Achievement(ID_PACIFIST, "Pacifist", "Finish a level without killing anyone.", true));
        achievements.add(new Achievement(ID_LOST, "Are you lost?", "Stay in the same level for 5 minutes.", true));

        // 2. 从存档中读取状态
        for (Achievement a : achievements) {
            // 从 prefs 读取 boolean，默认为 false
            a.unlocked = prefs.getBoolean(a.id, false);
        }
    }

    public void unlock(String id) {
        for (Achievement a : achievements) {
            if (a.id.equals(id)) {
                if (!a.unlocked) {
                    // 首次解锁
                    a.unlocked = true;

                    // 1. 保存到硬盘
                    prefs.putBoolean(a.id, true);
                    prefs.flush(); // 必须调用 flush 才能写入文件！

                    // 2. 播放音效 (如果 AudioManager 有的话)
                    // AudioManager.playAchievementSound();

                    // 3. 通知 UI 弹窗
                    if (listener != null) {
                        listener.onUnlock(a);
                    }

                    Gdx.app.log("Achievement", "Unlocked: " + a.name);
                }
                return;
            }
        }
    }

    // 用于重置所有成就（开发测试用）
    public void resetAll() {
        for (Achievement a : achievements) {
            a.unlocked = false;
        }
        prefs.clear();
        prefs.flush();
    }

    public List<Achievement> getAchievements() { return achievements; }
}
