package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.utils.AchievementManager;
import de.tum.cit.fop.maze.utils.AudioManager;

public class AchievementsScreen implements Screen {
    private final MazeRunnerGame game;
    private final Stage stage;
    private final Texture pixelTexture; // 用于制作半透明背景

    public AchievementsScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport(), game.getSpriteBatch());

        // 创建一个 1x1 的白色纹理，用于制作半透明背景框
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        pixelTexture = new Texture(pixmap);
        pixmap.dispose();

        setupUI();
    }

    private void setupUI() {
        Skin skin = game.getSkin();

        Table mainTable = new Table();
        mainTable.setFillParent(true);
        // 让内容稍微离屏幕边缘远一点
        mainTable.pad(20);
        stage.addActor(mainTable);

        // --- 1. 标题 ---
        Label title = new Label("ACHIEVEMENTS", skin, "title"); // 假设skin里有title字体，如果没有就去掉"title"
        title.setFontScale(1.5f);
        title.setColor(Color.GOLD);
        mainTable.add(title).padBottom(30).row();

        // --- 2. 创建成就列表容器 ---
        Table listTable = new Table();
        listTable.top(); // 内容从顶部开始排列

        for (AchievementManager.Achievement a : AchievementManager.getInstance().getAchievements()) {
            // 创建单个成就的“卡片”
            Table card = new Table();

            // 设置卡片背景：黑色，透明度 0.6
            card.setBackground(new TextureRegionDrawable(new TextureRegion(pixelTexture)).tint(new Color(0, 0, 0, 0.6f)));

            // A. 左侧图标
            // 这里我们暂时用游戏里的 KEY 图片代表成就图标，你可以换成专门的奖杯图
            TextureRegion iconRegion = game.getTextureManager().getKey();
            Image icon = new Image(iconRegion);

            if (a.unlocked) {
                icon.setColor(Color.GOLD); // 已解锁：金色
            } else {
                icon.setColor(Color.DARK_GRAY); // 未解锁：深灰色
            }

            // B. 中间文字信息
            Table textInfo = new Table();
            Label nameLabel = new Label(a.name, skin);
            nameLabel.setFontScale(1.1f);
            if(a.unlocked) nameLabel.setColor(Color.YELLOW);
            else nameLabel.setColor(Color.GRAY);

            Label descLabel = new Label(a.description, skin);
            descLabel.setFontScale(0.8f);
            descLabel.setColor(Color.LIGHT_GRAY);
            descLabel.setWrap(true); // 允许文字换行
            descLabel.setAlignment(Align.left);

            textInfo.add(nameLabel).left().growX().row();
            textInfo.add(descLabel).left().growX().width(350).padTop(5).row(); // 限制宽度以触发换行

            // C. 右侧状态指示器
            Label statusLabel = new Label(a.unlocked ? "✔" : "🔒", skin);
            statusLabel.setFontScale(1.5f);
            statusLabel.setColor(a.unlocked ? Color.GREEN : Color.RED);

            // D. 组装卡片
            card.add(icon).size(48).pad(15);         // 添加图标
            card.add(textInfo).growX().pad(10);      // 添加文字（自动填充中间空间）
            card.add(statusLabel).padRight(20);      // 添加右侧状态

            // 将卡片添加到列表中
            listTable.add(card).growX().height(90).padBottom(10).row();
        }

        // --- 3. 滚动面板 ---
        ScrollPane scrollPane = new ScrollPane(listTable, skin);
        scrollPane.setFadeScrollBars(false); // 滚动条常驻，或者设为 true 自动隐藏
        scrollPane.setScrollingDisabled(true, false); // 禁止横向滚动，只允许纵向

        // 给滚动区域也加一个淡淡的背景框
        Table scrollContainer = new Table();
        scrollContainer.setBackground(new TextureRegionDrawable(new TextureRegion(pixelTexture)).tint(new Color(0, 0, 0, 0.3f)));
        scrollContainer.add(scrollPane).grow().pad(10);

        mainTable.add(scrollContainer).width(600).growY().row();

        // --- 4. 返回按钮 ---
        TextButton backBtn = new TextButton("BACK TO MENU", skin);
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                AudioManager.playButtonClick();
                game.goToMenu();
            }
        });
        mainTable.add(backBtn).padTop(20).width(200).height(50);
    }

    @Override
    public void render(float delta) {
        // 1. 清屏
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // 2. 绘制游戏主背景图 (让界面不再是全黑)
        game.getSpriteBatch().begin();
        // 绘制背景图铺满屏幕，并调暗一点以便看清文字
        game.getSpriteBatch().setColor(0.5f, 0.5f, 0.5f, 1f);
        game.getSpriteBatch().draw(game.getDefaultTexture(), 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        game.getSpriteBatch().setColor(1f, 1f, 1f, 1f); // 恢复颜色
        game.getSpriteBatch().end();

        // 3. 绘制 UI
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void show() { Gdx.input.setInputProcessor(stage); }
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void dispose() {
        stage.dispose();
        pixelTexture.dispose();
    }
}
