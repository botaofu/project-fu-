package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.*;

public class TextureManager {
    private Map<String, Texture> textures;
    private Map<String, TextureRegion[]> animations;
    private List<TextureRegion[]> fireTex;
    private Map<String, TextureRegion[]> blocks;
    private TextureRegion[] lightningFrames;
    private TextureRegion[] sandwormFrames;

    private static final int WALK_WIDTH = 16;
    private static final int ATTACK_WIDTH = 32;
    private static final int CHAR_HEIGHT = 32;

    // 受伤素材.png: 66x132, 4列4行
    private static final int HURT_WIDTH = 16;
    private static final int HURT_HEIGHT = 33;

    // 攻击素材.png: 135x129, 4列4行
    private static final int NEW_ATTACK_WIDTH = 34;
    private static final int NEW_ATTACK_HEIGHT = 32;

    public TextureManager() {
        textures = new HashMap<>();
        animations = new HashMap<>();
        fireTex = new ArrayList<>();
        blocks = new HashMap<>();
        loadTextures();
    }

    private void loadTextures() {
        try {
            loadTexture("character", "character.png");
            loadTexture("character_hurt", "injured.png");
            loadTexture("character_attack", "attacking.png");
            loadTexture("mobs", "mobs.png");
            loadTexture("TinyTown", "TinyTown.png");
            loadTexture("shadow", "shadow.png");
            loadTexture("fireShadow", "fire_shadow.png");
            // 确保你的 assets 文件夹里真的有 objects.png
            if (Gdx.files.internal("objects.png").exists()) {
                loadTexture("objects", "objects.png");
            }
            // 加载道具图片（使用新的素材）
            loadTexture("item_heart", "heart.png");
            loadTexture("item_shield", "shield.png");
            loadTexture("item_potion", "potion.png");
            loadTexture("item_fire_blue", "fire_blue.png");
            loadTexture("item_fire_orange", "fire_orange.png");
            loadTexture("item_fire_purple", "fire_purple.png");
            loadTexture("item_key", "key.png");
            loadTexture("item_exit", "bamboo_trapdoor.png");

            loadTexture("lightning_sheet", "lightning_trap.png");
            loadTexture("sandworm_sheet", "sandworm.png");

            loadTexture("block_cherry_side", "blocks/cherry_side.png");
            loadTexture("block_cherry_top", "blocks/cherry_top.png");
            loadTexture("block_entrance", "blocks/entrance.png");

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

    public TextureRegion[] getLightningAnimation() {
        // 如果已经切割过，直接返回缓存的结果
        if (lightningFrames != null) {
            return lightningFrames;
        }

        Texture t = textures.get("lightning_sheet");
        if (t == null) return null;

        // ==========================================
        // 【重要配置】请根据实际图片属性调整这里
        // 假设每个单帧的宽度和高度。
        // 如果素材是Foozle标准的，可能是 宽32 x 高64 (或其他比例，需尝试)
        int FRAME_WIDTH = t.getWidth() / 10; // 图片总宽除以10帧，自动计算单帧宽
        int FRAME_HEIGHT = t.getHeight();    // 单帧高就是图片总高

        // 我们只取中间闪电活跃的那几帧，跳过开头和结尾静止的柱子
        int startFrameIndex = 2; // 从第3帧开始 (索引为2)
        int frameCount = 6;      // 截取中间活跃的6帧
        // ==========================================

        lightningFrames = new TextureRegion[frameCount];
        for (int i = 0; i < frameCount; i++) {
            // 计算每一帧在原图中的 X 坐标
            int x = (startFrameIndex + i) * FRAME_WIDTH;
            lightningFrames[i] = new TextureRegion(t, x, 0, FRAME_WIDTH, FRAME_HEIGHT);
        }

        return lightningFrames;
    }

    public TextureRegion[] getSandwormAnimation() {
        if (sandwormFrames != null) {
            return sandwormFrames;
        }

        Texture t = textures.get("sandworm_sheet");
        if (t == null) {
            // 如果没找到，尝试重新加载（防止因之前的报错导致没加载）
            if (Gdx.files.internal("sandworm.png").exists()) {
                t = new Texture(Gdx.files.internal("sandworm.png"));
                textures.put("sandworm_sheet", t);
            } else {
                return null;
            }
        }

        // ==========================================
        // 🔧 自动修复逻辑：假设单帧是正方形
        // ==========================================
        int frameHeight = t.getHeight(); // 获取图片高度 (例如 32 或 46)
        int frameWidth = frameHeight;    // 假设宽度等于高度 (大多数素材都是这样)

        // 自动计算帧数 = 总宽度 / 单帧宽度
        int frameCount = t.getWidth() / frameWidth;

        // 安全检查：如果算出来只有0帧，说明假设不对，回退到手动设置
        if (frameCount == 0) {
            frameCount = 8; // 备用方案：通常是 8 帧或 16 帧
            frameWidth = t.getWidth() / frameCount;
        }
        // ==========================================

        sandwormFrames = new TextureRegion[frameCount];
        for (int i = 0; i < frameCount; i++) {
            sandwormFrames[i] = new TextureRegion(t, i * frameWidth, 0, frameWidth, frameHeight);
        }

        return sandwormFrames;
    }

    private void loadAnimations() {
        // character.png布局: 4列x4行，每帧16x32像素
        // 行0: 向下走(4帧), 行1: 向右走(4帧), 行2: 向上走(4帧), 行3: 向左走(4帧)
        // 行4-7: 攻击动画
        Texture charTex = textures.get("character");
        if (charTex != null) {
            // 行走动画：每个方向4帧
            animations.put("player_walk_down",  splitFramesInternal(charTex, 0, 0, 4, WALK_WIDTH, CHAR_HEIGHT));
            animations.put("player_walk_right", splitFramesInternal(charTex, 1, 0, 4, WALK_WIDTH, CHAR_HEIGHT));
            animations.put("player_walk_up",    splitFramesInternal(charTex, 2, 0, 4, WALK_WIDTH, CHAR_HEIGHT));
            animations.put("player_walk_left",  splitFramesInternal(charTex, 3, 0, 4, WALK_WIDTH, CHAR_HEIGHT));
        }
        // 攻击素材.png: 135x129, 4列4行，每帧34x32像素
        // 行0: 向下(4帧), 行1: 向右(4帧), 行2: 向上(4帧), 行3: 向左(4帧)
        Texture attackTex = textures.get("character_attack");
        if (attackTex != null) {
            animations.put("player_attack_down",  splitFramesInternal(attackTex, 0, 0, 4, NEW_ATTACK_WIDTH, NEW_ATTACK_HEIGHT));
            animations.put("player_attack_up",    splitFramesInternal(attackTex, 1, 0, 4, NEW_ATTACK_WIDTH, NEW_ATTACK_HEIGHT));
            animations.put("player_attack_right", splitFramesInternal(attackTex, 2, 0, 4, NEW_ATTACK_WIDTH, NEW_ATTACK_HEIGHT));
            animations.put("player_attack_left",  splitFramesInternal(attackTex, 3, 0, 4, NEW_ATTACK_WIDTH, NEW_ATTACK_HEIGHT));
        }
        // 受伤素材.png: 66x132, 4列4行，每帧16x33像素
        // 行0: 向下(4帧), 行1: 向右(4帧), 行2: 向上(4帧), 行3: 向左(4帧)
        Texture hurtTex = textures.get("character_hurt");
        if (hurtTex != null) {
            animations.put("player_hurt_down",  splitFramesInternal(hurtTex, 0, 0, 4, HURT_WIDTH, HURT_HEIGHT));
            animations.put("player_hurt_right", splitFramesInternal(hurtTex, 1, 0, 4, HURT_WIDTH, HURT_HEIGHT));
            animations.put("player_hurt_up",    splitFramesInternal(hurtTex, 2, 0, 4, HURT_WIDTH, HURT_HEIGHT));
            animations.put("player_hurt_left",  splitFramesInternal(hurtTex, 3, 0, 4, HURT_WIDTH, HURT_HEIGHT));
        }
        Texture mobs = textures.get("mobs");
        if (mobs != null) {
            animations.put("enemy_walk", splitFramesInternal(mobs, 0, 0, 4, 16, 16));
        }

        Texture heartTex = textures.get("item_heart");
        if (heartTex != null) {
            animations.put(
                    "heart_flowing",
                    splitFramesInternal(heartTex, 0, 0, 9, 14, 31)
            );
        }

        Texture potionTex = textures.get("item_potion");
        if (potionTex != null) {
            animations.put(
                    "potion_flowing",
                    splitFramesInternal(potionTex, 0, 0, 22, 18, 43)
            );
        }

        Texture shieldTex = textures.get("item_shield");
        if (shieldTex != null) {
            animations.put(
                    "shield_floating",
                    splitFramesInternal(shieldTex, 0, 0, 8, 28, 28)
            );
        }

        Texture fireBlueTex = textures.get("item_fire_blue");
        if (fireBlueTex != null) {
            fireTex.add(splitFramesInternal(fireBlueTex, 0, 0, 8, 24, 24));
        }

        Texture fireOrangeTex = textures.get("item_fire_orange");
        if (fireOrangeTex != null) {
            fireTex.add(splitFramesInternal(fireOrangeTex, 0, 0, 8, 20, 24));
        }

        Texture firePurpleTex = textures.get("item_fire_purple");
        if (fireOrangeTex != null) {
            fireTex.add(splitFramesInternal(firePurpleTex, 0, 0, 9, 24, 32));
        }

        Texture cherryTop = textures.get("block_cherry_top");
        if (cherryTop != null) {
            blocks.put(
                    "cherry_top_waving",
                    splitFramesInternal(cherryTop, 0, 0, 9, 16, 16)
            );
        }

        Texture cherrySide = textures.get("block_cherry_side");
        if (cherrySide != null) {
            blocks.put(
                    "cherry_side_waving",
                    splitFramesInternal(cherrySide, 0, 0, 9, 16, 16)
            );
        }

        Texture entrance = textures.get("block_entrance");
        if (entrance != null) {
            blocks.put(
                    "entrance_moving",
                    splitFramesInternal(entrance, 0, 0, 16, 32, 32)
            );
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

    public TextureRegion getTile(int x, int y, String pics) {
        Texture TinyTown = textures.get("TinyTown");
        if (pics.equals("TinyTown")){
            return TinyTown != null ? new TextureRegion(TinyTown, x*16, y*16, 16, 16) : null;
        }

        return null;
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


    /**
     * 获取不同类型的敌人贴图（8种敌人，全部支持完整四向移动）
     * @param enemyType 敌人类型 (0-7，8种敌人)
     * @param frame 动画帧 (0-2)
     * @param direction 方向 (0=下, 1=左, 2=右, 3=上)
     *
     * mobs.png 布局 (每格16x16, 每种敌人3列4行):
     * 上半部分(行0-3):
     *   - 列0-2: 橙色角色 (类型0)
     *   - 列3-5: 蓝衣角色 (类型1)
     *   - 列6-8: 红发角色 (类型2)
     *   - 列9-11: 骷髅 (类型3)
     * 下半部分(行4-7):
     *   - 列0-2: 黄色史莱姆 (类型4)
     *   - 列3-5: 棕色生物 (类型5)
     *   - 列6-8: 幽灵 (类型6)
     *   - 列9-11: 蜘蛛 (类型7)
     * 每种敌人占3列(3帧动画)，行0/4=下, 行1/5=左, 行2/6=右, 行3/7=上
     */
    public TextureRegion getEnemyByType(int enemyType, int frame, int direction) {
        Texture t = textures.get("mobs");
        if (t == null) return null;

        // 确保direction在0-3范围内: 0=下, 1=左, 2=右, 3=上
        int dir = Math.max(0, Math.min(3, direction));
        int type = Math.abs(enemyType) % 8;

        int col, row;
        if (type < 4) {
            // 上半部分: 类型0-3 (橙色角色、蓝衣角色、红发角色、骷髅)
            col = type * 3 + (frame % 3);
            row = dir;  // 行0-3对应四个方向
        } else {
            // 下半部分: 类型4-7 (黄色史莱姆、棕色生物、幽灵、蜘蛛)
            col = (type - 4) * 3 + (frame % 3);
            row = 4 + dir;  // 行4-7对应四个方向
        }

        return new TextureRegion(t, col * 16, row * 16, 16, 16);
    }

    /**
     * 获取激光射线贴图 - 使用激光.jpg图片
     */
    public TextureRegion getLaserBeam() {
        Texture t = textures.get("laser");
        return t != null ? new TextureRegion(t) : null;
    }

    /**
     * 获取障碍物贴图 (栅栏等)
     */
    public TextureRegion getObstacle(int type) {
        Texture t = textures.get("objects");
        if (t == null) return null;
        // 使用objects.png中的障碍物素材
        switch (type) {
            case 0: return new TextureRegion(t, 0, 0, 16, 16); // 箱子
            case 1: return new TextureRegion(t, 16, 0, 16, 16); // 桶
            case 2: return new TextureRegion(t, 32, 0, 16, 16); // 罐子
            default: return new TextureRegion(t, 0, 0, 16, 16);
        }
    }

    public TextureRegion getKey() {
        Texture t = textures.get("item_key");
        return t != null ? new TextureRegion(t) : null;
    }

    public TextureRegion getExit() {
        Texture t = textures.get("item_exit");
        return t != null ? new TextureRegion(t) : null;
    }

    // --- 【修正】使用用户下载的道具图片 ---
    public TextureRegion[] getFire(int x, int y) {
        long seed = (x * 73428767L + y * 91267321L) & 0x7FFFFFFF;
        int index = (int)(seed % 3);
        return  fireTex.get(index);
    }

    // 红色爱心
    public TextureRegion[] getHeart() {
        return animations.get("heart_flowing");
    }

    // 蓝色护盾
    public TextureRegion[] getShield() {
        return animations.get("shield_floating");
    }

    // 狂暴药水
    public TextureRegion[] getBerserkPotion() {
        return animations.get("potion_flowing");
    }

    public Texture getShadow()
    {
        return textures.get("shadow");
    }

    public Texture getFireShadow()
    {
        return textures.get("fireShadow");
    }


    // 假设箭头在 basictiles 的第3格 (32,0)
    public TextureRegion getArrow() {
        Texture t = textures.get("basictiles");
        if (t != null) return new TextureRegion(t, 32, 0, 16, 16);
        return null;
    }

    public TextureRegion[] getBlockTex(String name)
    {
        return blocks.get(name);
    }

    public void dispose() {
        for(Texture t : textures.values()) t.dispose();
        textures.clear();
        animations.clear();
    }
}
