package de.tum.cit.fop.maze.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import de.tum.cit.fop.maze.utils.KeyBindings; // 导入

public class InputHandler extends InputAdapter {

    // 这里的 inputHandler 主要被 GameController 用来查询状态
    // 我们修改 isKeyPressed 方法，让它支持动态绑定

    public boolean isKeyPressed(String action) {
        // 从 KeyBindings 获取当前绑定的键值
        int keycode = KeyBindings.get(action);

        // 检查该键是否被按下
        return Gdx.input.isKeyPressed(keycode);
    }

    // 你的 InputHandler 可能还有其他逻辑，保留即可
    // 关键是把所有原来的 Input.Keys.W 改成 KeyBindings.get(KeyBindings.UP) 等等
}