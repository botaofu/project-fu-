package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

public class InventoryManager {
    private static final String PREF_NAME = "maze_inventory";
    private static InventoryManager instance;
    private Preferences prefs;

    // 道具类型
    public enum ItemType {
        HEALTH_POTION,
        STAMINA_POTION,
        BERSERK_POTION
    }

    private InventoryManager() {
        prefs = Gdx.app.getPreferences(PREF_NAME);
    }

    public static InventoryManager getInstance() {
        if (instance == null) instance = new InventoryManager();
        return instance;
    }

    // --- 金币 ---
    public int getGold() { return prefs.getInteger("gold", 0); }

    public void addGold(int amount) {
        prefs.putInteger("gold", getGold() + amount);
        prefs.flush();
    }

    public boolean spendGold(int amount) {
        int current = getGold();
        if (current >= amount) {
            prefs.putInteger("gold", current - amount);
            prefs.flush();
            return true;
        }
        return false;
    }

    // --- 道具 ---
    public int getItemCount(ItemType type) {
        return prefs.getInteger("item_" + type.name(), 0);
    }

    public void addItem(ItemType type, int amount) {
        int current = getItemCount(type);
        prefs.putInteger("item_" + type.name(), current + amount);
        prefs.flush();
    }

    public boolean useItem(ItemType type) {
        int current = getItemCount(type);
        if (current > 0) {
            prefs.putInteger("item_" + type.name(), current - 1);
            prefs.flush();
            return true;
        }
        return false;
    }
}
