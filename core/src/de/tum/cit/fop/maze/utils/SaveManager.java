package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import de.tum.cit.fop.maze.Framework.Player;

public class SaveManager {
    private static final String SAVE_FILE = "savegame.json";
    private static final Json json = new Json();

    static {
        // 设置 JSON 输出格式为紧凑型
        json.setOutputType(JsonWriter.OutputType.json);
    }

    // --- 1. 定义存档数据结构 (Data Transfer Object) ---
    // 这个类里面的所有 public 字段都会被自动写入 JSON 文件
    public static class SaveData {
        // 关卡信息
        public String mapFile;

        // 玩家位置
        public float playerX;
        public float playerY;

        // 基础属性
        public int lives;
        public int health;
        public float stamina;
        public int score;
        public int experience;
        public int level;

        // 物品与状态
        public boolean hasKey;
        public boolean hasShield;
        public float berserkTimer;
    }

    // --- 2. 保存游戏 ---
    public static void saveGame(Player player, String currentMapFile) {
        SaveData data = new SaveData();

        // 填充数据
        data.mapFile = currentMapFile;
        data.playerX = player.getGridPosition().x;
        data.playerY = player.getGridPosition().y;

        data.lives = player.getLives();
        data.health = player.getHealth();
        data.stamina = player.stamina;
        data.score = player.getScore();
        data.experience = player.getExperience();
        data.level = player.getLevel();

        data.hasKey = player.hasKey();
        data.hasShield = player.hasShield();
        data.berserkTimer = player.getBerserkTimer(); // 需要在 Player 中添加 getter

        // 写入文件 (local 路径通常在项目根目录或 user home)
        FileHandle file = Gdx.files.local(SAVE_FILE);
        file.writeString(json.prettyPrint(data), false);

        Gdx.app.log("SaveManager", "Game saved to " + file.path());
    }

    // --- 3. 读取游戏 ---
    public static SaveData loadGame() {
        FileHandle file = Gdx.files.local(SAVE_FILE);
        if (!file.exists()) {
            return null;
        }

        try {
            return json.fromJson(SaveData.class, file.readString());
        } catch (Exception e) {
            Gdx.app.error("SaveManager", "Failed to load save", e);
            return null;
        }
    }

    // 检查是否存在存档
    public static boolean hasSave() {
        return Gdx.files.local(SAVE_FILE).exists();
    }
}