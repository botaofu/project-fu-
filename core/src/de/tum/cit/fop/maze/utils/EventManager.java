package de.tum.cit.fop.maze.utils;

import java.util.ArrayList;
import java.util.List;

public class EventManager {
    // 定义所有可能的事件类型
    public enum EventType {
        ENEMY_KILLED,   // 杀敌 (数据: 击杀数量，通常是1)
        SCORE_CHANGED,  // 分数改变 (数据: 当前总分)
        LEVEL_CHANGED,  // 关卡改变 (数据: 当前关卡号)
        GAME_OVER       // 游戏结束
    }

    public interface Listener {
        void onEvent(EventType type, Object data);
    }

    private static final List<Listener> listeners = new ArrayList<>();

    public static void addListener(Listener listener) {
        listeners.add(listener);
    }

    public static void trigger(EventType type, Object data) {
        for (Listener listener : listeners) {
            listener.onEvent(type, data);
        }
    }
}