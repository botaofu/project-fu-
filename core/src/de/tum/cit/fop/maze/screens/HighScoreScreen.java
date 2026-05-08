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
import de.tum.cit.fop.maze.utils.AudioManager;
import de.tum.cit.fop.maze.utils.HighScoreManager;

import java.util.List;

public class HighScoreScreen implements Screen {
    private final MazeRunnerGame game;
    private final Stage stage;
    private final Texture pixelTexture; // 用于制作背景框

    // 定义金银铜颜色常量
    private static final Color COLOR_GOLD = new Color(1f, 0.84f, 0f, 0.5f);
    private static final Color COLOR_SILVER = new Color(0.75f, 0.75f, 0.75f, 0.5f);
    private static final Color COLOR_BRONZE = new Color(0.8f, 0.5f, 0.2f, 0.5f);
    private static final Color COLOR_ROW_ODD = new Color(0.2f, 0.2f, 0.2f, 0.6f);  // 奇数行深色
    private static final Color COLOR_ROW_EVEN = new Color(0.3f, 0.3f, 0.3f, 0.6f); // 偶数行稍亮

    public HighScoreScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport(), game.getSpriteBatch());

        // 1. 生成 1x1 白色纹理用于背景绘制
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
        mainTable.pad(20);
        stage.addActor(mainTable);

        // --- 标题 ---
        Label title = new Label("SURVIVAL LEADERBOARD", skin);
        title.setFontScale(1.8f);
        title.setColor(Color.GOLD);
        mainTable.add(title).padBottom(30).row();

        // --- 构建列表容器 ---
        Table listTable = new Table();
        listTable.top();

        List<HighScoreManager.ScoreEntry> scores = HighScoreManager.getHighScores();

        if (scores.isEmpty()) {
            Label noRecordLabel = new Label("No records yet.\nGo play Survival Mode!", skin);
            noRecordLabel.setAlignment(Align.center);
            noRecordLabel.setColor(Color.LIGHT_GRAY);
            listTable.add(noRecordLabel).padTop(50);
        } else {
            // --- 1. 表头 (Header) ---
            Table headerRow = new Table();
            headerRow.setBackground(new TextureRegionDrawable(new TextureRegion(pixelTexture)).tint(new Color(0, 0, 0, 0.8f)));

            Label hRank = new Label("RANK", skin); hRank.setColor(Color.GRAY);
            Label hScore = new Label("SCORE", skin); hScore.setColor(Color.GRAY);
            Label hWave = new Label("WAVE", skin); hWave.setColor(Color.GRAY);

            headerRow.add(hRank).width(80).center();
            headerRow.add(hScore).expandX().center(); // 分数占宽一点
            headerRow.add(hWave).width(100).center();

            listTable.add(headerRow).growX().height(40).padBottom(5).row();

            // --- 2. 数据行 (Data Rows) ---
            for (int i = 0; i < scores.size(); i++) {
                HighScoreManager.ScoreEntry entry = scores.get(i);
                int rank = i + 1;

                Table row = new Table();

                // 设置行背景色 (前三名特殊色，后面斑马纹)
                Color rowColor;
                if (rank == 1) rowColor = COLOR_GOLD;
                else if (rank == 2) rowColor = COLOR_SILVER;
                else if (rank == 3) rowColor = COLOR_BRONZE;
                else rowColor = (rank % 2 == 0) ? COLOR_ROW_EVEN : COLOR_ROW_ODD;

                row.setBackground(new TextureRegionDrawable(new TextureRegion(pixelTexture)).tint(rowColor));

                // 创建 Label
                Label rankLabel = new Label("#" + rank, skin);
                Label scoreLabel = new Label(String.valueOf(entry.score), skin);
                Label waveLabel = new Label("Wave " + entry.wave, skin);

                // 前三名文字加大
                if (rank <= 3) {
                    rankLabel.setFontScale(1.2f);
                    scoreLabel.setFontScale(1.2f);
                    waveLabel.setFontScale(1.2f);
                    // 前三名文字设为白色以在亮背景上突出 (或者黑色，看你皮肤字体效果)
                    rankLabel.setColor(Color.WHITE);
                }

                row.add(rankLabel).width(80).center();
                row.add(scoreLabel).expandX().center();
                row.add(waveLabel).width(100).center();

                listTable.add(row).growX().height(50).padBottom(2).row();
            }
        }

        // --- 滚动面板 ---
        ScrollPane scrollPane = new ScrollPane(listTable, skin);
        scrollPane.setFadeScrollBars(false);
        // 给滚动区域加一个整体的深色半透明背景
        Table scrollContainer = new Table();
        scrollContainer.setBackground(new TextureRegionDrawable(new TextureRegion(pixelTexture)).tint(new Color(0, 0, 0, 0.3f)));
        scrollContainer.add(scrollPane).grow().pad(10);

        mainTable.add(scrollContainer).width(600).height(450).row();

        // --- 返回按钮 ---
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
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // 1. 绘制游戏背景 (变暗)
        game.getSpriteBatch().begin();
        game.getSpriteBatch().setColor(0.5f, 0.5f, 0.5f, 1f);
        game.getSpriteBatch().draw(game.getDefaultTexture(), 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        game.getSpriteBatch().setColor(1f, 1f, 1f, 1f);
        game.getSpriteBatch().end();

        // 2. 绘制 UI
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
        pixelTexture.dispose(); // 记得清理纹理
    }
}
