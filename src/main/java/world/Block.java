package world;

import render.math.Vector3f;

public class Block {
    public static final byte AIR = 0;
    public static final byte GRASS = 1;
    public static final byte DIRT = 2;
    public static final byte STONE = 3;

    private byte id;
    // --- 更加自然的调色板 (Minecraft 风格) ---
    // 1. 草顶绿色：稍微暗淡一点的森林绿，不要太荧光
    private static final int COLOR_GRASS_TOP = 0xFF5D9438;
    // 2. 泥土褐色：带一点灰度的棕色
    private static final int COLOR_DIRT = 0xFF866043;
    // 3. 石头灰色：标准的灰
    private static final int COLOR_STONE = 0xFF7D7D7D;

    public Block(byte id) {
        this.id = id;
    }

    public static int getColor(byte id, int dir) {
        switch (id) {
            case GRASS:
                // 只有顶面是绿色，底面和侧面都是泥土色
                if (dir == 4) return COLOR_GRASS_TOP;
                return COLOR_DIRT;

            case DIRT:
                return COLOR_DIRT;

            case STONE:
                return COLOR_STONE;

            default:
                return 0xFFFFFFFF; // 白色作为缺省错误色
        }
    }

    public boolean isActive() {
        return id != AIR;
    }

    public byte getId() {
        return id;
    }
    /**
     * 获取面的顶点。
     * 关键修正：统一所有面的绕序（Winding Order），确保所有朝外的面都被算作“正面”。
     */
    public static Vector3f[] getFaceVertices(int faceDir, float x, float y, float z) {
        // [核心修复]
        // 之前：float size = 0.5f; 使用 x-size 到 x+size (居中模式)
        // 现在：删除 size，直接使用 0.0 到 1.0 (角点模式)
        // 这让 视觉几何体 与 DDA整数网格 完美对齐

        float minX = x;
        float maxX = x + 1.0f;
        float minY = y;
        float maxY = y + 1.0f;
        float minZ = z;
        float maxZ = z + 1.0f;

        switch (faceDir) {
            case 0: // Front (Z+)
                return new Vector3f[]{
                        new Vector3f(minX, maxY, maxZ),
                        new Vector3f(maxX, maxY, maxZ),
                        new Vector3f(maxX, minY, maxZ),
                        new Vector3f(minX, minY, maxZ)
                };

            case 1: // Back (Z-)
                return new Vector3f[]{
                        new Vector3f(maxX, maxY, minZ),
                        new Vector3f(minX, maxY, minZ),
                        new Vector3f(minX, minY, minZ),
                        new Vector3f(maxX, minY, minZ)
                };

            case 2: // Left (X-)
                return new Vector3f[]{
                        new Vector3f(minX, maxY, minZ),
                        new Vector3f(minX, maxY, maxZ),
                        new Vector3f(minX, minY, maxZ),
                        new Vector3f(minX, minY, minZ)
                };

            case 3: // Right (X+)
                return new Vector3f[]{
                        new Vector3f(maxX, maxY, maxZ),
                        new Vector3f(maxX, maxY, minZ),
                        new Vector3f(maxX, minY, minZ),
                        new Vector3f(maxX, minY, maxZ)
                };

            case 4: // Top (Y+)
                return new Vector3f[]{
                        new Vector3f(minX, maxY, maxZ),
                        new Vector3f(minX, maxY, minZ),
                        new Vector3f(maxX, maxY, minZ),
                        new Vector3f(maxX, maxY, maxZ)
                };

            case 5: // Bottom (Y-)
                return new Vector3f[]{
                        new Vector3f(minX, minY, minZ),
                        new Vector3f(minX, minY, maxZ),
                        new Vector3f(maxX, minY, maxZ),
                        new Vector3f(maxX, minY, minZ)
                };

            default:
                return null;
        }
    }

}