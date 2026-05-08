package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Json;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HighScoreManager {
    private static final String PREF_NAME = "maze_highscores";
    private static final String KEY_SCORES = "scores";
    private static final int MAX_SCORES = 10;

    // 分数条目数据结构
    public static class ScoreEntry implements Comparable<ScoreEntry> {
        public int score;
        public int wave; // 生存模式到了第几波
        public String date; // 记录日期 (可选，这里为了简化先不存日期，只存分数和波次)

        public ScoreEntry() {} // Json 需要无参构造

        public ScoreEntry(int score, int wave) {
            this.score = score;
            this.wave = wave;
        }

        @Override
        public int compareTo(ScoreEntry other) {
            // 降序排列 (分数高的在前)
            return Integer.compare(other.score, this.score);
        }
    }

    // 添加分数
    public static void addScore(int score, int wave) {
        Gdx.app.log("HighScoreManager", "Adding score: " + score + ", wave: " + wave);
        List<ScoreEntry> scores = getHighScores();
        scores.add(new ScoreEntry(score, wave));

        // 排序并保留前 10
        Collections.sort(scores);
        if (scores.size() > MAX_SCORES) {
            scores = new ArrayList<>(scores.subList(0, MAX_SCORES));
        }

        saveScores(scores);
        Gdx.app.log("HighScoreManager", "Scores saved, total: " + scores.size());
    }

    // 获取分数列表
    public static List<ScoreEntry> getHighScores() {
        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        String jsonStr = prefs.getString(KEY_SCORES, "[]");

        Json json = new Json();
        try {
            // 直接读取 ArrayList
            return json.fromJson(ArrayList.class, ScoreEntry.class, jsonStr);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private static void saveScores(List<ScoreEntry> scores) {
        Json json = new Json();
        String jsonStr = json.toJson(scores);

        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        prefs.putString(KEY_SCORES, jsonStr);
        prefs.flush();
    }
}