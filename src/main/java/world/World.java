package world;

import java.util.ArrayList;
import java.util.List;

public class World {
    // 改用二维数组存储，方便根据坐标快速查找 (假设 World Size 是 8x8)
    private static final int WORLD_SIZE = 8;
    private Chunk[][] chunkMap;
    private List<Chunk> chunkList; // 仅用于 Render 遍历

    public World() {
        chunkMap = new Chunk[WORLD_SIZE][WORLD_SIZE];
        chunkList = new ArrayList<>();

        // 第一步：只生成 Chunk 数据 (Blocks)，不生成 Mesh
        for (int x = 0; x < WORLD_SIZE; x++) {
            for (int z = 0; z < WORLD_SIZE; z++) {
                Chunk c = new Chunk(x, z);
                chunkMap[x][z] = c;
                chunkList.add(c);
            }
        }

        // 第二步：所有 Chunk 数据就绪后，通知它们构建 Mesh (此时可以查找邻居了)
        for (Chunk c : chunkList) {
            c.rebuildMesh(this); // 把自己传进去
        }
    }

    public List<Chunk> getChunks() {
        return chunkList;
    }

    // --- 新增：碰撞检测核心查询接口 ---

    /**
     * 查询世界坐标 (x,y,z) 处是否是实体方块
     * 碰撞箱判定会大量调用此方法
     */
    public boolean isSolid(float x, float y, float z) {
        // 1. 边界检查 (World bounds)
        int blockX = (int) Math.floor(x);
        int blockY = (int) Math.floor(y);
        int blockZ = (int) Math.floor(z);

        // 如果超出世界高度，不算碰撞（允许跳出地图上方）
        if (blockY < 0 || blockY >= Chunk.HEIGHT) return false;

        // 计算所在的 Chunk 索引
        int chunkX = blockX / Chunk.SIZE;
        int chunkZ = blockZ / Chunk.SIZE;

        // 计算在 Chunk 内的局部坐标
        int localX = blockX % Chunk.SIZE;
        int localZ = blockZ % Chunk.SIZE;

        // 处理负坐标 (Java % 负数会有问题，这里简单处理：如果是负数认为没有方块)
        if (blockX < 0 || blockZ < 0) return false;

        // 检查 Chunk 是否存在
        if (chunkX >= WORLD_SIZE || chunkZ >= WORLD_SIZE) return false;

        Chunk chunk = chunkMap[chunkX][chunkZ];
        if (chunk == null) return false;

        // 获取方块 (需要在 Chunk 类加一个 getBlock 方法)
        Block block = chunk.getBlock(localX, blockY, localZ);

        // 只有非空气方块才算 Solid
        return block != null && block.getId() != Block.AIR;
    }

    public void setBlock(int x, int y, int z, byte id) {
        // 边界检查
        if (y < 0 || y >= Chunk.HEIGHT) return;

        // 计算 Chunk 索引
        int chunkX = x / Chunk.SIZE;
        int chunkZ = z / Chunk.SIZE;

        // 获取 Chunk (加入越界保护)
        if (chunkX < 0 || chunkX >= 8 || chunkZ < 0 || chunkZ >= 8) return;
        Chunk c = chunkMap[chunkX][chunkZ];
        if (c == null) return;

        // 计算 Chunk 内相对坐标
        int localX = x % Chunk.SIZE;
        int localZ = z % Chunk.SIZE;
        // Java 负数取模需要特殊处理，但这里我们假设都在正数范围内

        // 更新方块数据
        c.setBlock(localX, y, localZ, id);

        // --- 触发网格重建 (重点) ---
        // 1. 重建当前 Chunk
        c.rebuildMesh(this);

        // 2. 高级特性：如果方块在边缘，还得重建邻居 Chunk，否则会看到透明窟窿
        // 为了代码简单，暂时只重建自己，如果看到边界有透视缝隙，说明需要重建邻居
        if (localX == 0 && chunkX > 0) chunkMap[chunkX - 1][chunkZ].rebuildMesh(this);
        if (localX == Chunk.SIZE - 1 && chunkX < 7) chunkMap[chunkX + 1][chunkZ].rebuildMesh(this);
        if (localZ == 0 && chunkZ > 0) chunkMap[chunkX][chunkZ - 1].rebuildMesh(this);
        if (localZ == Chunk.SIZE - 1 && chunkZ < 7) chunkMap[chunkX][chunkZ + 1].rebuildMesh(this);
    }

    public void update() {
        // TODO: 暂时留空
    }
}