package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import java.util.ArrayList;
import java.util.List;

public class AchievementManager implements EventManager.Listener {
    private static AchievementManager instance;
    private List<Achievement> achievements;
    private Preferences prefs;

    // 运行时统计
    private int sessionKills = 0;

    // 成就数据结构
    public static class Achievement {
        public String id;
        public String name;
        public String description;
        public String conditionType; // 对应 EventType 的字符串
        public int targetValue;
        public boolean unlocked;
    }

    private AchievementManager() {
        achievements = new ArrayList<>();
        prefs = Gdx.app.getPreferences("maze_achievements");
        loadAchievements();
        EventManager.addListener(this); // 注册监听器
    }

    public static AchievementManager getInstance() {
        if (instance == null) {
            instance = new AchievementManager();
        }
        return instance;
    }

    // --- 【修复重点】修改了加载逻辑，避免 StackOverflow ---
    @SuppressWarnings("unchecked")
    private void loadAchievements() {
        Json json = new Json();
        FileHandle file = Gdx.files.internal("achievements.json");

        if (file.exists()) {
            try {
                // 直接告诉 Json：我要读一个 ArrayList，里面的元素类型是 Achievement.class
                // 这样 LibGDX 会自动把 JSON 数据填充到 Achievement 对象里，不需要我们手动转换
                achievements = json.fromJson(ArrayList.class, Achievement.class, file);

                // 读取完毕后，同步保存的解锁状态
                if (achievements != null) {
                    for (Achievement a : achievements) {
                        // 如果 Preferences 里有记录，就覆盖 unlocked 状态
                        if (prefs.contains(a.id)) {
                            a.unlocked = prefs.getBoolean(a.id);
                        }
                    }
                } else {
                    achievements = new ArrayList<>();
                }
            } catch (Exception e) {
                Gdx.app.error("AchievementManager", "Error parsing achievements.json: " + e.getMessage());
                achievements = new ArrayList<>();
            }
        } else {
            Gdx.app.error("AchievementManager", "achievements.json not found!");
        }
    }

    @Override
    public void onEvent(EventManager.EventType type, Object data) {
        if (type == EventManager.EventType.ENEMY_KILLED) {
            sessionKills++;
            checkAchievements(type, sessionKills);
        } else if (type == EventManager.EventType.SCORE_CHANGED) {
            checkAchievements(type, (int) data);
        } else if (type == EventManager.EventType.LEVEL_CHANGED) {
            checkAchievements(type, (int) data);
        }
    }

    private void checkAchievements(EventManager.EventType type, int currentValue) {
        if (achievements == null) return;

        for (Achievement a : achievements) {
            // 只检查未解锁，且条件类型匹配的
            if (!a.unlocked && a.conditionType != null && a.conditionType.equals(type.name())) {
                if (currentValue >= a.targetValue) {
                    unlock(a);
                }
            }
        }
    }

    private void unlock(Achievement a) {
        a.unlocked = true;
        prefs.putBoolean(a.id, true);
        prefs.flush();
        Gdx.app.log("ACHIEVEMENT", "Unlocked: " + a.name);
    }

    public List<Achievement> getAchievements() {
        return achievements;
    }
}