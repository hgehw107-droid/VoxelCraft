package com.example.voxel;

public class World {
    public static final int SX = 64, SY = 32, SZ = 64, CS = 16;
    public static final int CX = SX / CS, CZ = SZ / CS;
    public static final int AIR = 0, GRASS = 1, DIRT = 2, STONE = 3, SAND = 4, WOOD = 5, LEAVES = 6;
    public static final int TYPES = 6;
    /** Hits needed to break each block type. */
    public static final int[] HARD = {0, 1, 1, 2, 1, 3, 1};

    private final byte[] b = new byte[SX * SY * SZ];
    public final boolean[] dirty = new boolean[CX * CZ];

    public World() {
        generate();
        for (int i = 0; i < dirty.length; i++) dirty[i] = true;
    }

    private void generate() {
        for (int x = 0; x < SX; x++) {
            for (int z = 0; z < SZ; z++) {
                int h = (int) (12 + 4 * Math.sin(x * 0.15) + 4 * Math.cos(z * 0.12)
                        + 2 * Math.sin((x + z) * 0.3));
                for (int y = 0; y <= h; y++) {
                    int t;
                    if (y == h) t = (h <= 11) ? SAND : GRASS;
                    else if (y > h - 3) t = DIRT;
                    else t = STONE;
                    b[idx(x, y, z)] = (byte) t;
                }
            }
        }
        generateTrees();
    }

    private void generateTrees() {
        java.util.Random r = new java.util.Random(12345);
        for (int x = 3; x < SX - 3; x++) {
            for (int z = 3; z < SZ - 3; z++) {
                if (r.nextInt(35) != 0) continue;
                if (Math.abs(x - SX / 2) < 4 && Math.abs(z - SZ / 2) < 4) continue;
                int h = surface(x, z);
                if (b[idx(x, h, z)] != GRASS) continue;
                int th = 4 + r.nextInt(2);
                for (int i = 1; i <= th; i++) b[idx(x, h + i, z)] = (byte) WOOD;
                for (int dy = th - 1; dy <= th + 1; dy++) {
                    int rad = (dy == th + 1) ? 1 : 2;
                    for (int dx = -rad; dx <= rad; dx++) {
                        for (int dz = -rad; dz <= rad; dz++) {
                            if (rad == 2 && Math.abs(dx) == 2 && Math.abs(dz) == 2) continue;
                            int xx = x + dx, yy = h + dy, zz = z + dz;
                            if (!inside(xx, yy, zz)) continue;
                            if (b[idx(xx, yy, zz)] == AIR) b[idx(xx, yy, zz)] = (byte) LEAVES;
                        }
                    }
                }
            }
        }
    }

    private static int idx(int x, int y, int z) { return (y * SZ + z) * SX + x; }

    private static boolean inside(int x, int y, int z) {
        return x >= 0 && x < SX && y >= 0 && y < SY && z >= 0 && z < SZ;
    }

    public int get(int x, int y, int z) {
        return inside(x, y, z) ? b[idx(x, y, z)] : AIR;
    }

    /** Solid for collision: world sides and floor are walls. */
    public boolean isSolid(int x, int y, int z) {
        if (x < 0 || x >= SX || z < 0 || z >= SZ || y < 0) return true;
        if (y >= SY) return false;
        return b[idx(x, y, z)] != AIR;
    }

    public void set(int x, int y, int z, int t) {
        if (!inside(x, y, z)) return;
        b[idx(x, y, z)] = (byte) t;
        mark(x, z);
        if (x % CS == 0) mark(x - 1, z);
        if (x % CS == CS - 1) mark(x + 1, z);
        if (z % CS == 0) mark(x, z - 1);
        if (z % CS == CS - 1) mark(x, z + 1);
    }

    private void mark(int x, int z) {
        if (x < 0 || x >= SX || z < 0 || z >= SZ) return;
        dirty[(z / CS) * CX + (x / CS)] = true;
    }

    public int surface(int x, int z) {
        for (int y = SY - 1; y >= 0; y--) if (b[idx(x, y, z)] != AIR) return y;
        return 0;
    }
}
