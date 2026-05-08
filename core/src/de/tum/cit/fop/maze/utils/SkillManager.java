package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

public class SkillManager {
    private static final String PREF_NAME = "maze_skills";
    private static SkillManager instance;
    private Preferences prefs;

    // 常量配置
    public static final int XP_PER_POINT = 100; // 每获得100经验 = 1个技能点

    // 属性定义
    public enum SkillType {
        HEALTH,     // 增加初始生命
        STAMINA,    // 增加最大耐力
        ATTACK      // 增加攻击力
    }

    private SkillManager() {
        prefs = Gdx.app.getPreferences(PREF_NAME);
    }

    public static SkillManager getInstance() {
        if (instance == null) instance = new SkillManager();
        return instance;
    }

    // --- 经验值与技能点管理 ---

    public void addXP(int amount) {
        int currentXP = prefs.getInteger("current_xp", 0);
        int currentPoints = prefs.getInteger("skill_points", 0);

        currentXP += amount;

        // 升级逻辑：每满 100 XP 转换 1 点数
        while (currentXP >= XP_PER_POINT) {
            currentXP -= XP_PER_POINT;
            currentPoints++;
        }

        prefs.putInteger("current_xp", currentXP);
        prefs.putInteger("skill_points", currentPoints);
        prefs.flush();
    }

    public int getSkillPoints() {
        return prefs.getInteger("skill_points", 0);
    }

    public int getCurrentXP() {
        return prefs.getInteger("current_xp", 0);
    }

    // --- 技能升级逻辑 ---

    public int getSkillLevel(SkillType type) {
        return prefs.getInteger("lvl_" + type.name(), 0);
    }

    public boolean upgradeSkill(SkillType type) {
        int points = getSkillPoints();
        if (points > 0) {
            // 扣除点数
            prefs.putInteger("skill_points", points - 1);
            // 增加等级
            int currentLvl = getSkillLevel(type);
            prefs.putInteger("lvl_" + type.name(), currentLvl + 1);
            prefs.flush();
            return true;
        }
        return false;
    }

    /**
     * 【新增】重置所有技能
     * 将所有技能等级归零，并将消耗的点数全部返还
     */
    public void resetSkills() {
        int totalInvestedPoints = 0;

        // 遍历所有技能类型
        for (SkillType type : SkillType.values()) {
            int lvl = getSkillLevel(type);
            if (lvl > 0) {
                totalInvestedPoints += lvl; // 假设每级消耗1点
                prefs.putInteger("lvl_" + type.name(), 0); // 重置等级
            }
        }

        // 返还点数
        int currentPoints = getSkillPoints();
        prefs.putInteger("skill_points", currentPoints + totalInvestedPoints);
        prefs.flush();
    }

    // --- 获取实际加成数值 ---

    public int getHealthBonus() {
        // 每级增加 20 点生命上限
        return getSkillLevel(SkillType.HEALTH) * 20;
    }

    public float getStaminaBonus() {
        // 每级增加 10 点耐力上限
        return getSkillLevel(SkillType.STAMINA) * 10f;
    }

    public int getAttackBonus() {
        // 每级增加 5 点攻击力
        return getSkillLevel(SkillType.ATTACK) * 5;
    }
}
