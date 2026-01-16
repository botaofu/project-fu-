package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import java.util.HashMap;
import java.util.Map;

public class TextureManager {
    private Map<String, Texture> textures;
    private Map<String, TextureRegion[]> animations;

    private static final int WALK_WIDTH = 16;
    private static final int ATTACK_WIDTH = 32;
    private static final int CHAR_HEIGHT = 32;

    public TextureManager() {
        textures = new HashMap<>();
        animations = new HashMap<>();
        loadTextures();
    }

    private void loadTextures() {
        try {
            loadTexture("basictiles", "basictiles.png");
            loadTexture("character", "character.png");
            loadTexture("mobs", "mobs.png");
            // 确保你的 assets 文件夹里真的有 objects.png
            if (Gdx.files.internal("objects.png").exists()) {
                loadTexture("objects", "objects.png");
            }
            loadAnimations();
        } catch (Exception e) {
            Gdx.app.error("TextureManager", "Error loading textures: " + e.getMessage());
        }
    }

    private void loadTexture(String name, String path) {
        if (!textures.containsKey(name)) {
            textures.put(name, new Texture(Gdx.files.internal(path)));
        }
    }

    private void loadAnimations() {
        // ... (动画加载代码保持不变，省略以节省空间) ...
        Texture charTex = textures.get("character");
        if (charTex != null) {
            animations.put("player_walk_down",  splitFramesInternal(charTex, 0, 0, 4, WALK_WIDTH, CHAR_HEIGHT));
            animations.put("player_walk_right", splitFramesInternal(charTex, 1, 0, 4, WALK_WIDTH, CHAR_HEIGHT));
            animations.put("player_walk_up",    splitFramesInternal(charTex, 2, 0, 4, WALK_WIDTH, CHAR_HEIGHT));
            animations.put("player_walk_left",  splitFramesInternal(charTex, 3, 0, 4, WALK_WIDTH, CHAR_HEIGHT));
            animations.put("player_attack_down",  splitFramesInternal(charTex, 4, 0, 3, ATTACK_WIDTH, CHAR_HEIGHT));
            animations.put("player_attack_right", splitFramesInternal(charTex, 6, 0, 3, ATTACK_WIDTH, CHAR_HEIGHT));
            animations.put("player_attack_up",    splitFramesInternal(charTex, 5, 0, 3, ATTACK_WIDTH, CHAR_HEIGHT));
            animations.put("player_attack_left",  splitFramesInternal(charTex, 7, 0, 3, ATTACK_WIDTH, CHAR_HEIGHT));
        }
        Texture mobs = textures.get("mobs");
        if (mobs != null) {
            animations.put("enemy_walk", splitFramesInternal(mobs, 0, 0, 4, 16, 16));
        }
    }

    private TextureRegion[] splitFramesInternal(Texture texture, int row, int startCol, int frameCount, int width, int height) {
        TextureRegion[] frames = new TextureRegion[frameCount];
        for (int i = 0; i < frameCount; i++) {
            frames[i] = new TextureRegion(texture, (startCol + i) * width, row * height, width, height);
        }
        return frames;
    }

    // --- Getters ---
    public TextureRegion[] getAnimation(String name) { return animations.get(name); }

    public TextureRegion getPlayer(int x, int y) {
        Texture t = textures.get("character");
        return t != null ? new TextureRegion(t, 0, 0, WALK_WIDTH, CHAR_HEIGHT) : null;
    }

    public TextureRegion getTile(int x, int y) {
        Texture t = textures.get("basictiles");
        return t != null ? new TextureRegion(t, x*16, y*16, 16, 16) : null;
    }

    public TextureRegion getObject(int x, int y) {
        Texture t = textures.get("objects");
        if (t == null) t = textures.get("basictiles");
        return t != null ? new TextureRegion(t, x*16, y*16, 16, 16) : null;
    }

    public TextureRegion getEnemy(int x, int y) {
        Texture t = textures.get("mobs");
        return t != null ? new TextureRegion(t, x*16, y*16, 16, 16) : null;
    }

    public TextureRegion getKey() {
        Texture t = textures.get("basictiles");
        return t != null ? new TextureRegion(t, 80, 0, 16, 16) : null;
    }

    // --- 【修正】真正区分道具图片 ---

    // 假设爱心在 objects.png 的第1格 (0,0)
    public TextureRegion getHeart() {
        Texture t = textures.get("objects");
        if (t != null) return new TextureRegion(t, 0, 0, 16, 16);
        return null;
    }

    // 假设护盾在 objects.png 的第2格 (16,0)
    public TextureRegion getShield() {
        Texture t = textures.get("objects");
        if (t != null) return new TextureRegion(t, 16, 0, 16, 16);
        return null;
    }

    // 假设药水在 objects.png 的第3格 (32,0)
    public TextureRegion getBerserkPotion() {
        Texture t = textures.get("objects");
        if (t != null) return new TextureRegion(t, 32, 0, 16, 16);
        return null;
    }

    // 假设箭头在 basictiles 的第3格 (32,0)
    public TextureRegion getArrow() {
        Texture t = textures.get("basictiles");
        if (t != null) return new TextureRegion(t, 32, 0, 16, 16);
        return null;
    }

    public void dispose() {
        for(Texture t : textures.values()) t.dispose();
        textures.clear();
        animations.clear();
    }
}