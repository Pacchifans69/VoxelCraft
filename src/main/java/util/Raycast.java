package util;

import render.Camera;
import render.math.Vector3f;
import world.World;

public class Raycast {
    private static final float MAX_DIST = 6.0f; // 增加一点交互距离

    public static RayResult cast(Camera camera, World world) {
        // 1. 直接获取同步好的方向向量 (Solving Source of Truth issue)
        // ---------------------------------------------------------
        Vector3f dir = camera.getDirection();
        float dirX = dir.x;
        float dirY = dir.y;
        float dirZ = dir.z;
        // ---------------------------------------------------------

        Vector3f pos = camera.getPosition();

        // --- 2. DDA 算法初始化 (精度保护) ---
        // (保持之前的逻辑，但添加防 NaN 保护)

        int mapX = (int) Math.floor(pos.x);
        int mapY = (int) Math.floor(pos.y);
        int mapZ = (int) Math.floor(pos.z);

        // 防止除以 0 导致 Infinity
        // 如果 dir 无限接近 0， deltaDist 会变得极大，符合逻辑
        float deltaDistX = (dirX == 0) ? 1e30f : Math.abs(1.0f / dirX);
        float deltaDistY = (dirY == 0) ? 1e30f : Math.abs(1.0f / dirY);
        float deltaDistZ = (dirZ == 0) ? 1e30f : Math.abs(1.0f / dirZ);

        int stepX, stepY, stepZ;
        float sideDistX, sideDistY, sideDistZ;

        // DDA 初始步进计算 (Critical for precision)
        // 这里必须严格处理浮点数边界
        if (dirX < 0) {
            stepX = -1;
            sideDistX = (pos.x - mapX) * deltaDistX;
        } else {
            stepX = 1;
            sideDistX = (mapX + 1.0f - pos.x) * deltaDistX;
        }

        if (dirY < 0) {
            stepY = -1;
            sideDistY = (pos.y - mapY) * deltaDistY;
        } else {
            stepY = 1;
            sideDistY = (mapY + 1.0f - pos.y) * deltaDistY;
        }

        if (dirZ < 0) {
            stepZ = -1;
            sideDistZ = (pos.z - mapZ) * deltaDistZ;
        } else {
            stepZ = 1;
            sideDistZ = (mapZ + 1.0f - pos.z) * deltaDistZ;
        }

        // --- 3. DDA 循环 (不变) ---
        int preX = mapX;
        int preY = mapY;
        int preZ = mapZ;

        // 使用距离限制循环次数更安全，防止死循环
        int maxSteps = (int) (MAX_DIST * 20); // 100+ steps safety break

        for (int i = 0; i < maxSteps; i++) {
            // 选择最短的 sideDist 迈步
            if (sideDistX < sideDistY && sideDistX < sideDistZ) {
                sideDistX += deltaDistX;
                preX = mapX;
                preY = mapY;
                preZ = mapZ; // 记录前一个
                mapX += stepX;
            } else if (sideDistY < sideDistZ) {
                sideDistY += deltaDistY;
                preX = mapX;
                preY = mapY;
                preZ = mapZ;
                mapY += stepY;
            } else {
                sideDistZ += deltaDistZ;
                preX = mapX;
                preY = mapY;
                preZ = mapZ;
                mapZ += stepZ;
            }

            // 检查欧几里得距离是否超出
            // 优化：只有当迈出了几步后才检查，或者简单检查 map 坐标差异
            float distSq = (mapX - pos.x) * (mapX - pos.x) +
                    (mapY - pos.y) * (mapY - pos.y) +
                    (mapZ - pos.z) * (mapZ - pos.z);

            if (distSq > MAX_DIST * MAX_DIST) {
                return new RayResult(false, 0, 0, 0, 0, 0, 0);
            }

            if (world.isSolid(mapX, mapY, mapZ)) {
                return new RayResult(true, mapX, mapY, mapZ, preX, preY, preZ);
            }
        }

        return new RayResult(false, 0, 0, 0, 0, 0, 0);
    }

    public static class RayResult {
        public int x, y, z;          // 击中的实体方块坐标 (Target)
        public int preX, preY, preZ; // 击中前的空位坐标 (Placement Position)
        public boolean hasHit;       // 是否击中

        // 也可以加一个 sideHit 来记录击中了哪个面(0-5)，方便做选中高亮
        public RayResult(boolean hit, int x, int y, int z, int px, int py, int pz) {
            this.hasHit = hit;
            this.x = x;
            this.y = y;
            this.z = z;
            this.preX = px;
            this.preY = py;
            this.preZ = pz;
        }
    }
}