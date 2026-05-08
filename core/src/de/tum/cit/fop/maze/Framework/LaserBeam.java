package de.tum.cit.fop.maze.Framework;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

/**
 * 激光射线障碍 - 在两个墙之间发射激光，定时闪烁，可随机移动
 */
public class LaserBeam {
    private Vector2 startPos;
    private Vector2 endPos;
    private boolean isHorizontal;
    private float timer = 0f;
    private float onDuration = 2f;    // 激光开启持续时间
    private float offDuration = 3f;   // 激光关闭持续时间
    private boolean isActive = false;
    private float warningTime = 0.5f; // 激光开启前的警告时间
    private boolean isWarning = false;
    private int damage = 25;
    
    // 随机移动相关
    private boolean canMove = false;  // 默认禁用移动，由GameController设置
    private float moveTimer = 0f;
    private float moveInterval = 4f;  // 每4秒移动一次
    private int moveDirection = 1;    // 移动方向 1或-1
    private int originalPos;          // 原始位置（用于限制移动范围）
    private int minMoveBound = -1;    // 移动下界
    private int maxMoveBound = -1;    // 移动上界
    
    public LaserBeam(int startX, int startY, int endX, int endY) {
        this.startPos = new Vector2(startX, startY);
        this.endPos = new Vector2(endX, endY);
        this.isHorizontal = (startY == endY);
        // 随机初始相位，避免所有激光同时开启
        this.timer = (float)(Math.random() * (onDuration + offDuration));
        // 随机移动间隔
        this.moveInterval = 3f + (float)(Math.random() * 3f);
        this.moveDirection = Math.random() > 0.5 ? 1 : -1;
        
        // 记录原始位置
        if (isHorizontal) {
            originalPos = startY;
        } else {
            originalPos = startX;
        }
    }
    
    /**
     * 启用移动并设置安全边界（确保不会移动到墙体）
     */
    public void enableMovement(int minBound, int maxBound) {
        this.canMove = true;
        this.minMoveBound = minBound;
        this.maxMoveBound = maxBound;
    }
    
    /**
     * 设置移动边界（由GameController在生成时调用）
     */
    public void setMoveBounds(int min, int max) {
        // 激光移动范围限制在原始位置±2格内
        if (isHorizontal) {
            // 水平激光上下移动，但不能超出边界
        } else {
            // 垂直激光左右移动，但不能超出边界
        }
    }
    
    /**
     * 禁用移动（当空间不足时）
     */
    public void disableMovement() {
        this.canMove = false;
    }
    
    public void update(float delta) {
        timer += delta;
        float cycleTime = onDuration + offDuration;
        float phase = timer % cycleTime;
        
        if (phase < offDuration - warningTime) {
            // 关闭状态
            isActive = false;
            isWarning = false;
        } else if (phase < offDuration) {
            // 警告状态（即将开启）
            isActive = false;
            isWarning = true;
        } else {
            // 开启状态
            isActive = true;
            isWarning = false;
        }
        
        // 随机移动逻辑（只在关闭状态时移动）
        if (canMove && !isActive && !isWarning) {
            moveTimer += delta;
            if (moveTimer >= moveInterval) {
                moveTimer = 0f;
                moveLaser();
            }
        }
    }
    
    /**
     * 移动激光位置（在安全边界内来回移动，不会进入墙体）
     */
    private void moveLaser() {
        if (isHorizontal) {
            // 水平激光垂直移动
            int currentY = (int) startPos.y;
            int newY = currentY + moveDirection;
            
            // 使用安全边界限制移动范围
            if (minMoveBound >= 0 && maxMoveBound >= 0) {
                if (newY < minMoveBound || newY > maxMoveBound) {
                    moveDirection = -moveDirection;
                    newY = currentY + moveDirection;
                }
            } else {
                // 如果没有设置边界，限制在原始位置±1格范围内
                if (Math.abs(newY - originalPos) > 1) {
                    moveDirection = -moveDirection;
                    newY = currentY + moveDirection;
                }
            }
            
            startPos.y = newY;
            endPos.y = newY;
        } else {
            // 垂直激光水平移动
            int currentX = (int) startPos.x;
            int newX = currentX + moveDirection;
            
            // 使用安全边界限制移动范围
            if (minMoveBound >= 0 && maxMoveBound >= 0) {
                if (newX < minMoveBound || newX > maxMoveBound) {
                    moveDirection = -moveDirection;
                    newX = currentX + moveDirection;
                }
            } else {
                // 如果没有设置边界，限制在原始位置±1格范围内
                if (Math.abs(newX - originalPos) > 1) {
                    moveDirection = -moveDirection;
                    newX = currentX + moveDirection;
                }
            }
            
            startPos.x = newX;
            endPos.x = newX;
        }
    }
    
    /**
     * 检查激光移动后是否会与墙体重叠（由GameController调用）
     */
    public boolean wouldOverlapWall(int newPos, WalkableChecker checker) {
        if (isHorizontal) {
            // 检查新Y位置的所有X坐标是否可行走
            int minX = (int) Math.min(startPos.x, endPos.x);
            int maxX = (int) Math.max(startPos.x, endPos.x);
            for (int x = minX; x <= maxX; x++) {
                if (!checker.isWalkable(x, newPos)) return true;
            }
        } else {
            // 检查新X位置的所有Y坐标是否可行走
            int minY = (int) Math.min(startPos.y, endPos.y);
            int maxY = (int) Math.max(startPos.y, endPos.y);
            for (int y = minY; y <= maxY; y++) {
                if (!checker.isWalkable(newPos, y)) return true;
            }
        }
        return false;
    }
    
    public interface WalkableChecker {
        boolean isWalkable(int x, int y);
    }
    
    /**
     * 检查玩家是否被激光击中
     */
    public boolean checkCollision(Vector2 playerPos) {
        if (!isActive) return false;
        
        int px = (int) playerPos.x;
        int py = (int) playerPos.y;
        
        if (isHorizontal) {
            // 水平激光
            int minX = (int) Math.min(startPos.x, endPos.x);
            int maxX = (int) Math.max(startPos.x, endPos.x);
            return py == (int) startPos.y && px >= minX && px <= maxX;
        } else {
            // 垂直激光
            int minY = (int) Math.min(startPos.y, endPos.y);
            int maxY = (int) Math.max(startPos.y, endPos.y);
            return px == (int) startPos.x && py >= minY && py <= maxY;
        }
    }
    
    public Vector2 getStartPos() { return startPos; }
    public Vector2 getEndPos() { return endPos; }
    public boolean isHorizontal() { return isHorizontal; }
    public boolean isActive() { return isActive; }
    public boolean isWarning() { return isWarning; }
    public int getDamage() { return damage; }
    
    public int getLength() {
        if (isHorizontal) {
            return (int) Math.abs(endPos.x - startPos.x) + 1;
        } else {
            return (int) Math.abs(endPos.y - startPos.y) + 1;
        }
    }
}
