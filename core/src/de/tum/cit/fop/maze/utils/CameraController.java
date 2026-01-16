package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;

public class CameraController {
    private final OrthographicCamera camera;

    // 地图尺寸 (像素)
    private float worldWidthPixels;
    private float worldHeightPixels;
    private final float pixelsPerUnit;

    // 平滑移动参数
    private float smoothSpeed = 5f;

    // 缩放参数
    private float targetZoom = 1.0f; // 目标缩放值 (用于平滑过渡)
    private float minZoom = 0.5f;
    private float maxZoom = 2.5f;
    private float zoomSpeed = 5.0f;  // 缩放的平滑速度

    public CameraController(OrthographicCamera camera, float screenWidth, float screenHeight, float pixelsPerUnit) {
        this.camera = camera;
        this.pixelsPerUnit = pixelsPerUnit;
        this.camera.setToOrtho(false, screenWidth, screenHeight);
        this.targetZoom = camera.zoom;
    }

    public void update(float delta, Vector2 playerGridPosition) {
        // 1. 平滑处理缩放 (让滚轮操作更顺滑)
        if (Math.abs(camera.zoom - targetZoom) > 0.001f) {
            camera.zoom = MathUtils.lerp(camera.zoom, targetZoom, delta * zoomSpeed);
        } else {
            camera.zoom = targetZoom;
        }

        // 2. 计算目标位置 (玩家中心)
        if (playerGridPosition != null) {
            float targetX = playerGridPosition.x * pixelsPerUnit + pixelsPerUnit / 2;
            float targetY = playerGridPosition.y * pixelsPerUnit + pixelsPerUnit / 2;

            // 使用 lerp 进行平滑跟随，而不是硬移动
            Vector3 position = camera.position;
            position.x = MathUtils.lerp(position.x, targetX, delta * smoothSpeed);
            position.y = MathUtils.lerp(position.y, targetY, delta * smoothSpeed);
        }

        // 3. 边界限制 (Clamping) - 防止看到地图外的黑边
        clampCameraPosition();

        camera.update();
    }

    private void clampCameraPosition() {
        // 计算当前视野的宽高 (考虑缩放)
        float visibleWidth = camera.viewportWidth * camera.zoom;
        float visibleHeight = camera.viewportHeight * camera.zoom;

        // 限制 X 轴
        if (worldWidthPixels < visibleWidth) {
            // 如果地图比视野还窄，就居中显示
            camera.position.x = worldWidthPixels / 2;
        } else {
            // 否则，限制在地图边缘内
            float halfWidth = visibleWidth / 2;
            camera.position.x = MathUtils.clamp(camera.position.x, halfWidth, worldWidthPixels - halfWidth);
        }

        // 限制 Y 轴
        if (worldHeightPixels < visibleHeight) {
            // 如果地图比视野还矮，就居中显示
            camera.position.y = worldHeightPixels / 2;
        } else {
            // 否则，限制在地图边缘内
            float halfHeight = visibleHeight / 2;
            camera.position.y = MathUtils.clamp(camera.position.y, halfHeight, worldHeightPixels - halfHeight);
        }
    }

    // --- 缩放控制 ---

    public void zoomIn() {
        setTargetZoom(targetZoom - 0.2f);
    }

    public void zoomOut() {
        setTargetZoom(targetZoom + 0.2f);
    }

    // 设置目标缩放值 (会自动限制范围)
    private void setTargetZoom(float zoom) {
        this.targetZoom = MathUtils.clamp(zoom, minZoom, maxZoom);
    }

    // --- 设置与重置 ---

    public void setMazeSize(int widthTiles, int heightTiles) {
        this.worldWidthPixels = widthTiles * pixelsPerUnit;
        this.worldHeightPixels = heightTiles * pixelsPerUnit;
    }

    public void setScreenSize(float width, float height) {
        // 当窗口大小改变时，更新相机的视口
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
        // 重新计算一次边界，防止拉伸导致瞬间露馅
        clampCameraPosition();
    }

    // --- Getters & Setters ---

    public float getSmoothSpeed() { return smoothSpeed; }
    public void setSmoothSpeed(float smoothSpeed) { this.smoothSpeed = smoothSpeed; }
    public OrthographicCamera getCamera() { return camera; }
}