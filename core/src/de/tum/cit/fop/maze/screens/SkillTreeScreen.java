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
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.utils.AudioManager;
import de.tum.cit.fop.maze.utils.SkillManager;

public class SkillTreeScreen implements Screen {
    private final MazeRunnerGame game;
    private final Stage stage;
    private final Texture pixelTexture; // 用于制作纯色背景和进度条

    // UI引用，方便刷新
    private ProgressBar xpBar;
    private Label pointsLabel;

    public SkillTreeScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport(), game.getSpriteBatch());

        // 1. 生成 1x1 白色纹理，用于UI绘制
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        pixelTexture = new Texture(pixmap);
        pixmap.dispose();

        rebuildUI();
    }

    private void rebuildUI() {
        stage.clear();
        Skin skin = game.getSkin();
        SkillManager sm = SkillManager.getInstance();

        Table mainTable = new Table();
        mainTable.setFillParent(true);
        mainTable.pad(20);
        stage.addActor(mainTable);

        // --- 1. 标题 ---
        Label title = new Label("CHARACTER UPGRADES", skin);
        title.setFontScale(1.8f);
        title.setColor(Color.CYAN);
        mainTable.add(title).padBottom(20).row();

        // --- 2. 状态面板 (点数 & XP条) ---
        Table statusTable = new Table();
        statusTable.setBackground(new TextureRegionDrawable(new TextureRegion(pixelTexture)).tint(new Color(0, 0, 0, 0.6f)));

        // 技能点数
        pointsLabel = new Label("Available Points: " + sm.getSkillPoints(), skin);
        pointsLabel.setFontScale(1.2f);
        pointsLabel.setColor(Color.GOLD);
        statusTable.add(pointsLabel).pad(10).row();

        // XP 进度条
        Table xpContainer = new Table();
        // 样式定义
        ProgressBar.ProgressBarStyle barStyle = new ProgressBar.ProgressBarStyle();
        barStyle.background = new TextureRegionDrawable(new TextureRegion(pixelTexture)).tint(new Color(0.2f, 0.2f, 0.2f, 1));
        barStyle.knobBefore = new TextureRegionDrawable(new TextureRegion(pixelTexture)).tint(new Color(0, 0.8f, 0, 1));

        xpBar = new ProgressBar(0, SkillManager.XP_PER_POINT, 1, false, barStyle);
        xpBar.setValue(sm.getCurrentXP());

        xpContainer.add(new Label("XP: ", skin)).padRight(5);
        xpContainer.add(xpBar).width(300).height(15);
        xpContainer.add(new Label(" " + sm.getCurrentXP() + "/" + SkillManager.XP_PER_POINT, skin)).padLeft(5);

        statusTable.add(xpContainer).padBottom(15);
        mainTable.add(statusTable).width(600).padBottom(30).row();

        // --- 3. 技能列表 ---
        Table skillsList = new Table();
        skillsList.setBackground(new TextureRegionDrawable(new TextureRegion(pixelTexture)).tint(new Color(0, 0, 0, 0.3f)));

        createUpgradeRow(skillsList, skin, "Max Health", "Increases HP by 20", SkillManager.SkillType.HEALTH);
        createUpgradeRow(skillsList, skin, "Max Stamina", "Increases Stamina by 10", SkillManager.SkillType.STAMINA);
        createUpgradeRow(skillsList, skin, "Attack Power", "Increases Damage by 5", SkillManager.SkillType.ATTACK);

        mainTable.add(skillsList).width(600).padBottom(30).row();

        // --- 4. 底部按钮 (Reset & Back) ---
        Table btnTable = new Table();

        // 重置按钮 (红色)
        TextButton resetBtn = new TextButton("RESET SKILLS", skin);
        resetBtn.setColor(1f, 0.3f, 0.3f, 1f);
        resetBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                AudioManager.playButtonClick();
                sm.resetSkills(); // 调用重置逻辑
                rebuildUI();      // 刷新界面
            }
        });

        // 返回按钮
        TextButton backBtn = new TextButton("BACK TO MENU", skin);
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                AudioManager.playButtonClick();
                game.goToMenu();
            }
        });

        btnTable.add(resetBtn).width(180).height(50).padRight(20);
        btnTable.add(backBtn).width(180).height(50);

        mainTable.add(btnTable);
    }

    private void createUpgradeRow(Table table, Skin skin, String name, String desc, SkillManager.SkillType type) {
        SkillManager sm = SkillManager.getInstance();
        int currentLvl = sm.getSkillLevel(type);

        Table row = new Table();
        row.setBackground(new TextureRegionDrawable(new TextureRegion(pixelTexture)).tint(new Color(1, 1, 1, 0.05f)));

        // 左侧文本信息
        Table infoTable = new Table();
        Label nameLabel = new Label(name, skin);
        nameLabel.setColor(Color.WHITE);
        Label descLabel = new Label(desc, skin);
        descLabel.setFontScale(0.8f);
        descLabel.setColor(Color.GRAY);

        infoTable.add(nameLabel).left().row();
        infoTable.add(descLabel).left();

        // 中间等级
        Label lvlLabel = new Label("Lvl " + currentLvl, skin);
        lvlLabel.setColor(Color.YELLOW);

        // 右侧升级按钮
        TextButton upgradeBtn = new TextButton("+", skin);
        // 如果没有点数，按钮变灰且禁用
        if (sm.getSkillPoints() <= 0) {
            upgradeBtn.setColor(0.3f, 0.3f, 0.3f, 1);
            upgradeBtn.setDisabled(true);
        } else {
            upgradeBtn.setColor(0, 1, 0, 1); // 绿色高亮
        }

        upgradeBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (sm.getSkillPoints() > 0) {
                    AudioManager.playButtonClick();
                    if (sm.upgradeSkill(type)) {
                        rebuildUI();
                    }
                }
            }
        });

        row.add(infoTable).expandX().left().pad(10);
        row.add(lvlLabel).padRight(20);
        row.add(upgradeBtn).width(50).height(50).padRight(10);

        table.add(row).growX().padBottom(5).row();
    }

    @Override public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // 绘制背景 (使用游戏默认背景图，稍微压暗一点)
        if (game.getDefaultTexture() != null) {
            game.getSpriteBatch().begin();
            game.getSpriteBatch().setColor(0.3f, 0.3f, 0.3f, 1); // 压暗
            game.getSpriteBatch().draw(game.getDefaultTexture(), 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            game.getSpriteBatch().setColor(1, 1, 1, 1);
            game.getSpriteBatch().end();
        } else {
            // 如果没有背景图，用深灰色填充
            Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1);
        }

        stage.act();
        stage.draw();
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void show() { Gdx.input.setInputProcessor(stage); }
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void dispose() {
        stage.dispose();
        if (pixelTexture != null) pixelTexture.dispose();
    }
}
