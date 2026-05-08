package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.utils.AudioManager;
import de.tum.cit.fop.maze.utils.InventoryManager;
import de.tum.cit.fop.maze.utils.TextureManager;

public class ShopScreen implements Screen {
    private final MazeRunnerGame game;
    private final Stage stage;
    private final Texture pixelTexture;

    // UI 引用，用于动态更新而不需要重建整个 Stage
    private Label goldLabel;
    private Skin skin;

    public ShopScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport(), game.getSpriteBatch());
        this.skin = game.getSkin();

        // 创建用于半透明背景的纹理
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        pixelTexture = new Texture(pixmap);
        pixmap.dispose();

        setupUI();
    }

    private void setupUI() {
        stage.clear();
        InventoryManager im = InventoryManager.getInstance();
        TextureManager tm = game.getTextureManager();

        Table mainTable = new Table();
        mainTable.setFillParent(true);
        mainTable.pad(20);
        stage.addActor(mainTable);

        // --- 1. 标题区域 ---
        Label title = new Label("MERCHANT", skin);
        title.setFontScale(2.5f);
        title.setColor(Color.GOLD);
        mainTable.add(title).padBottom(10).row();

        Label subtitle = new Label("Spend your gold wisely...", skin);
        subtitle.setColor(Color.GRAY);
        mainTable.add(subtitle).padBottom(30).row();

        // --- 2. 金币显示栏 ---
        Table statusTable = new Table();
        statusTable.setBackground(new TextureRegionDrawable(new TextureRegion(pixelTexture)).tint(new Color(0, 0, 0, 0.6f)));

        // 金币图标 (如果没有专门的金币图，暂时用文字代替，或者找个素材)
        Label goldText = new Label("Your Gold: ", skin);
        goldText.setColor(Color.YELLOW);

        goldLabel = new Label(String.valueOf(im.getGold()), skin);
        goldLabel.setColor(Color.WHITE);
        goldLabel.setFontScale(1.5f);

        statusTable.add(goldText).padRight(10);
        statusTable.add(goldLabel);

        mainTable.add(statusTable).width(400).padBottom(20).row();

        // --- 3. 商品列表容器 ---
        Table itemsTable = new Table();
        // 给商品区加个深色底
        itemsTable.setBackground(new TextureRegionDrawable(new TextureRegion(pixelTexture)).tint(new Color(0.1f, 0.1f, 0.1f, 0.8f)));

        // 表头
        itemsTable.add(new Label("ITEM", skin)).pad(10).left();
        itemsTable.add(new Label("PRICE", skin)).pad(10);
        itemsTable.add(new Label("OWNED", skin)).pad(10);
        itemsTable.add(new Label("ACTION", skin)).pad(10).right();
        itemsTable.row();

        // 分隔线
        Image sep = new Image(pixelTexture);
        sep.setColor(Color.DARK_GRAY);
        itemsTable.add(sep).growX().height(2).colspan(4).row();

        // --- 添加商品 ---

        // 获取游戏内的图片素材 (取动画的第一帧作为图标)
        TextureRegion heartIcon = (tm.getHeart() != null) ? tm.getHeart()[0] : null;
        TextureRegion shieldIcon = (tm.getShield() != null) ? tm.getShield()[0] : null;
        TextureRegion potionIcon = (tm.getBerserkPotion() != null) ? tm.getBerserkPotion()[0] : null;

        addShopRow(itemsTable, heartIcon, "Health Potion", "Restores 50 HP instantly.", 50, InventoryManager.ItemType.HEALTH_POTION);
        addShopRow(itemsTable, shieldIcon, "Stamina Potion", "Refills your stamina bar.", 30, InventoryManager.ItemType.STAMINA_POTION);
        addShopRow(itemsTable, potionIcon, "Berserk Potion", "Double Damage for 10s!", 100, InventoryManager.ItemType.BERSERK_POTION);

        mainTable.add(itemsTable).width(800).padBottom(30).row();

        // --- 4. 返回按钮 ---
        TextButton backBtn = new TextButton("LEAVE SHOP", skin);
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                AudioManager.playButtonClick();
                game.goToMenu(); // 或者 game.setScreen(new SkillTreeScreen(game)); 取决于你想回哪里
            }
        });
        mainTable.add(backBtn).width(250).height(60);
    }

    /**
     * 添加单行商品
     */
    private void addShopRow(Table parent, TextureRegion iconRegion, String name, String desc, int price, InventoryManager.ItemType type) {
        InventoryManager im = InventoryManager.getInstance();

        // --- 1. 商品信息区 (图标 + 名字 + 描述) ---
        Table infoTable = new Table();

        // 图标
        if (iconRegion != null) {
            Image icon = new Image(iconRegion);
            infoTable.add(icon).size(48, 48).padRight(15);
        } else {
            // 兜底方块
            Image icon = new Image(pixelTexture);
            icon.setColor(Color.RED);
            infoTable.add(icon).size(32, 32).padRight(15);
        }

        // 名字和 Tooltip
        Table textTable = new Table();
        Label nameLabel = new Label(name, skin);
        nameLabel.setFontScale(1.1f);
        nameLabel.setColor(Color.CYAN);
        textTable.add(nameLabel).left().row();

        // 简单的悬停提示
        TextTooltip tooltip = new TextTooltip(desc, skin);
        tooltip.setInstant(true);
        infoTable.addListener(tooltip);

        infoTable.add(textTable).left();

        // --- 2. 价格 ---
        Label priceLabel = new Label(price + " G", skin);
        priceLabel.setColor(Color.GOLD);

        // --- 3. 拥有数量 (需要动态更新) ---
        Label ownedLabel = new Label("x " + im.getItemCount(type), skin);
        ownedLabel.setColor(Color.LIGHT_GRAY);

        // --- 4. 购买按钮 ---
        TextButton buyBtn = new TextButton("BUY", skin);

        // 初始状态检查
        checkAffordability(buyBtn, price);

        buyBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (im.spendGold(price)) {
                    AudioManager.playButtonClick();
                    im.addItem(type, 1);

                    // 1. 更新全局金币标签
                    updateGoldLabel();

                    // 2. 更新这一行的持有数量
                    ownedLabel.setText("x " + im.getItemCount(type));

                    // 3. 播放购买特效 (数字 +1 上浮)
                    showFloatingText("+1", buyBtn);

                    // 4. 按钮反馈动画
                    buyBtn.addAction(Actions.sequence(
                        Actions.color(Color.GREEN, 0.1f),
                        Actions.color(Color.WHITE, 0.1f)
                    ));
                } else {
                    // 买不起的反馈
                    goldLabel.addAction(Actions.sequence(
                        Actions.color(Color.RED, 0.1f),
                        Actions.color(Color.WHITE, 0.1f)
                    ));
                }
            }
        });

        // 这里的逻辑是：每帧检查一下钱够不够，更新按钮状态 (简单粗暴但有效)
        buyBtn.addAction(Actions.forever(Actions.run(() -> checkAffordability(buyBtn, price))));

        // 添加到表格行
        parent.add(infoTable).left().pad(15).expandX();
        parent.add(priceLabel).pad(15);
        parent.add(ownedLabel).pad(15);
        parent.add(buyBtn).width(100).pad(15);
        parent.row();

        // 分隔线
        Image line = new Image(pixelTexture);
        line.setColor(new Color(1,1,1,0.1f));
        parent.add(line).growX().height(1).colspan(4).row();
    }

    private void checkAffordability(TextButton btn, int price) {
        if (InventoryManager.getInstance().getGold() < price) {
            btn.setDisabled(true);
            btn.setColor(Color.DARK_GRAY);
        } else {
            btn.setDisabled(false);
            btn.setColor(Color.WHITE); // 恢复默认颜色
        }
    }

    private void updateGoldLabel() {
        if (goldLabel != null) {
            goldLabel.setText(String.valueOf(InventoryManager.getInstance().getGold()));
            // 金币变化闪烁
            goldLabel.addAction(Actions.sequence(
                Actions.color(Color.YELLOW, 0.1f),
                Actions.color(Color.WHITE, 0.2f)
            ));
        }
    }

    /**
     * 购买成功的漂浮文字效果
     */
    private void showFloatingText(String text, Actor target) {
        Label floatingLabel = new Label(text, skin);
        floatingLabel.setColor(Color.GREEN);
        floatingLabel.setFontScale(1.2f);

        // 初始位置在按钮上方
        Vector2 pos = (Vector2) target.localToStageCoordinates(new Vector2(target.getWidth()/2, target.getHeight()));
        floatingLabel.setPosition(pos.x, pos.y);

        stage.addActor(floatingLabel);

        floatingLabel.addAction(Actions.sequence(
            Actions.moveBy(0, 50, 1f, Interpolation.pow2Out), // 向上飘
            Actions.fadeOut(1f),
            Actions.removeActor()
        ));
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // 绘制背景 (压暗)
        if (game.getDefaultTexture() != null) {
            game.getSpriteBatch().begin();
            game.getSpriteBatch().setColor(0.2f, 0.2f, 0.2f, 1); // 更暗一点，突出商店
            game.getSpriteBatch().draw(game.getDefaultTexture(), 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            game.getSpriteBatch().setColor(1, 1, 1, 1);
            game.getSpriteBatch().end();
        } else {
            Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1);
        }

        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int w, int h) { stage.getViewport().update(w, h, true); }
    @Override public void show() { Gdx.input.setInputProcessor(stage); }
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void dispose() {
        stage.dispose();
        if (pixelTexture != null) pixelTexture.dispose();
    }

    // 辅助类用于坐标转换
    private static class Vector2 extends com.badlogic.gdx.math.Vector2 {
        public Vector2(float x, float y) { super(x, y); }
    }
}
