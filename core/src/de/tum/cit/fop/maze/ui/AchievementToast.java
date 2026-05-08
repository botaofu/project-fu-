package de.tum.cit.fop.maze.ui; // 确保在 ui 包下

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import de.tum.cit.fop.maze.utils.AchievementManager;

public class AchievementToast extends Table {

    public AchievementToast(Skin skin, AchievementManager.Achievement achievement, Texture pixelTexture) {
        // 1. 设置背景 (半透明黑) - 增加防崩溃检查
        if (pixelTexture != null) {
            this.setBackground(new TextureRegionDrawable(new TextureRegion(pixelTexture)).tint(new Color(0, 0, 0, 0.8f)));
        } else {
            // 如果纹理没传进来，默认设为黑色（防止报错）
            this.setColor(0, 0, 0, 0.8f);
        }

        // 2. 文字部分
        Table textTable = new Table();
        Label title = new Label("ACHIEVEMENT UNLOCKED!", skin);
        title.setColor(Color.GOLD); // 金色标题
        title.setFontScale(0.8f);
        title.setAlignment(Align.center); // 居中

        Label name = new Label(achievement.name, skin);
        name.setFontScale(1.1f);
        name.setColor(Color.WHITE); // 白色名称
        name.setAlignment(Align.center); // 居中

        // 添加到内部表格
        textTable.add(title).center().row();
        textTable.add(name).center().padTop(5).row();

        // 添加到主表格
        this.add(textTable).grow().pad(10);

        // 3. 初始大小设定
        float width = 350; // 稍微宽一点
        float height = 70;
        this.setSize(width, height);

        // 4. 确保不做响应 (点击穿透)
        this.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.disabled);
    }

    /**
     * 显示动画：滑入 -> 停留 -> 滑出 -> 移除
     */
    public void show(com.badlogic.gdx.scenes.scene2d.Stage stage) {
        // 初始位置：屏幕顶部正中间，但在屏幕外
        float startX = (stage.getWidth() - getWidth()) / 2;
        float startY = stage.getHeight(); // 屏幕外

        // 目标位置：屏幕内顶部，留一点空隙(20px)
        float endY = stage.getHeight() - getHeight() - 20;

        this.setPosition(startX, startY);

        stage.addActor(this);
        this.toFront(); // ⚡️ 关键：确保在所有其他 UI 之上！

        // 动作序列
        this.addAction(Actions.sequence(
            // 0.5秒滑下来 (弹跳效果)
            Actions.moveTo(startX, endY, 0.5f, com.badlogic.gdx.math.Interpolation.swingOut),
            // 停留 3 秒
            Actions.delay(3f),
            // 0.5秒滑回去
            Actions.moveTo(startX, startY, 0.5f, com.badlogic.gdx.math.Interpolation.swingIn),
            // 销毁自己
            Actions.removeActor()
        ));
    }
}
