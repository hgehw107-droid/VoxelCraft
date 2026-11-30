package com.example.voxel;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Arrays;

public class Chunk {
    private static final float[][] QUAD = {
        {0,1,0, 0,1,1, 1,1,1, 1,1,0},
        {0,0,0, 1,0,0, 1,0,1, 0,0,1},
        {1,0,0, 1,1,0, 1,1,1, 1,0,1},
        {0,0,0, 0,0,1, 0,1,1, 0,1,0},
        {0,0,1, 1,0,1, 1,1,1, 0,1,1},
        {0,0,0, 0,1,0, 1,1,0, 1,0,0}
    };
    private static final int[][] DIR = {
        {0,1,0},{0,-1,0},{1,0,0},{-1,0,0},{0,0,1},{0,0,-1}
    };
    private static final float[] SHADE = {1f, 0.5f, 0.8f, 0.8f, 0.7f, 0.7f};
    public static final int[][] COLOR = {
        {0,0,0}, {90,170,60}, {130,90,50}, {125,125,125}, {220,205,140}, {120,80,40}, {40,130,40}
    };
    private static final int[] TRI = {0, 1, 2, 0, 2, 3};

    public final int cx, cz;
    public FloatBuffer vb;
    public ByteBuffer cb;
    public int count;

    public Chunk(int cx, int cz) { this.cx = cx; this.cz = cz; }

    public void rebuild(World w) {
        float[] v = new float[3 * 6 * 2048];
        byte[] c = new byte[4 * 6 * 2048];
        int n = 0;
        int x0 = cx * World.CS, z0 = cz * World.CS;
        for (int x = x0; x < x0 + World.CS; x++) {
            for (int y = 0; y < World.SY; y++) {
                for (int z = z0; z < z0 + World.CS; z++) {
                    int t = w.get(x, y, z);
                    if (t == World.AIR) continue;
                    for (int f = 0; f < 6; f++) {
                        if (w.get(x + DIR[f][0], y + DIR[f][1], z + DIR[f][2]) != World.AIR) continue;
                        if ((n + 6) * 3 > v.length) {
                            v = Arrays.copyOf(v, v.length * 2);
                            c = Arrays.copyOf(c, c.length * 2);
                        }
                        float s = SHADE[f];
                        byte r = (byte) (COLOR[t][0] * s);
                        byte g = (byte) (COLOR[t][1] * s);
                        byte bl = (byte) (COLOR[t][2] * s);
                        for (int k = 0; k < 6; k++) {
                            int q = TRI[k] * 3;
                            v[n * 3] = x + QUAD[f][q];
                            v[n * 3 + 1] = y + QUAD[f][q + 1];
                            v[n * 3 + 2] = z + QUAD[f][q + 2];
                            c[n * 4] = r; c[n * 4 + 1] = g; c[n * 4 + 2] = bl; c[n * 4 + 3] = (byte) 255;
                            n++;
                        }
                    }
                }
            }
        }
        count = n;
        vb = ByteBuffer.allocateDirect(Math.max(n, 1) * 12).order(ByteOrder.nativeOrder()).asFloatBuffer();
        vb.put(v, 0, n * 3);
        vb.position(0);
        cb = ByteBuffer.allocateDirect(Math.max(n, 1) * 4).order(ByteOrder.nativeOrder());
        cb.put(c, 0, n * 4);
        cb.position(0);
    }
}
