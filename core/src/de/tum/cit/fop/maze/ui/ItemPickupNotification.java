package de.tum.cit.fop.maze.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 道具拾取提示系统 - 显示捡到道具时的效果说明
 */
public class ItemPickupNotification {
    private static ItemPickupNotification instance;
    
    private List<Notification> notifications = new ArrayList<>();
    private GlyphLayout layout = new GlyphLayout();
    
    private static class Notification {
        String text;
        Color color;
        float timer;
        float duration;
        float y;
        
        Notification(String text, Color color, float duration) {
            this.text = text;
            this.color = new Color(color);
            this.duration = duration;
            this.timer = duration;
            this.y = Gdx.graphics.getHeight() / 2f + 50;
        }
    }
    
    private ItemPickupNotification() {}
    
    public static ItemPickupNotification getInstance() {
        if (instance == null) {
            instance = new ItemPickupNotification();
        }
        return instance;
    }
    
    public void show(String text, Color color) {
        // 将新通知添加到列表，旧通知会上移
        for (Notification n : notifications) {
            n.y += 30;
        }
        notifications.add(new Notification(text, color, 2.5f));
    }
    
    // 预定义的道具提示
    public void showHeartPickup() {
        show("❤ 生命恢复 +50", new Color(1f, 0.3f, 0.3f, 1f));
    }
    
    public void showShieldPickup() {
        show("🛡 护盾激活 - 抵挡一次伤害", new Color(0.3f, 0.7f, 1f, 1f));
    }
    
    public void showBerserkPickup() {
        show("🔥 狂暴药水 - 30秒速度提升", new Color(1f, 0.5f, 0.1f, 1f));
    }
    
    public void showKeyPickup() {
        show("🔑 钥匙已获得 - 出口已开启", new Color(1f, 0.85f, 0.2f, 1f));
    }
    
    public void showShadowTrapHit() {
        show("👁 暗影陷阱 - 受到30点伤害", new Color(0.6f, 0.2f, 0.8f, 1f));
    }
    
    public void update(float delta) {
        Iterator<Notification> it = notifications.iterator();
        while (it.hasNext()) {
            Notification n = it.next();
            n.timer -= delta;
            n.y += delta * 20; // 缓慢上移
            
            // 淡出效果
            if (n.timer < 0.5f) {
                n.color.a = n.timer / 0.5f;
            }
            
            if (n.timer <= 0) {
                it.remove();
            }
        }
    }
    
    public void render(SpriteBatch batch, BitmapFont font) {
        for (Notification n : notifications) {
            font.setColor(n.color);
            layout.setText(font, n.text);
            float x = (Gdx.graphics.getWidth() - layout.width) / 2f;
            font.draw(batch, n.text, x, n.y);
        }
        font.setColor(1, 1, 1, 1);
    }
    
    public void clear() {
        notifications.clear();
    }
}
