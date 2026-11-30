package com.example.voxel;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import android.opengl.GLU;
import android.opengl.GLSurfaceView;

public class GameRenderer implements GLSurfaceView.Renderer {
    private final World world = new World();
    private final Player player = new Player(world);
    private final Chunk[] chunks = new Chunk[World.CX * World.CZ];
    private long last;
    private volatile boolean doBreak, doPlace;
    private volatile int selected = World.STONE;
    // progress of breaking the block currently being hit
    private int hx = -1, hy, hz, hits;

    public GameRenderer() {
        for (int z = 0; z < World.CZ; z++)
            for (int x = 0; x < World.CX; x++)
                chunks[z * World.CX + x] = new Chunk(x, z);
    }

    public Player player() { return player; }
    public int selected() { return selected; }
    public void queueBreak() { doBreak = true; }
    public void queuePlace() { doPlace = true; }

    public void nextBlock(int d) {
        int s = selected + d;
        if (s > World.TYPES) s = 1;
        if (s < 1) s = World.TYPES;
        selected = s;
    }

    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        gl.glClearColor(0.55f, 0.75f, 1f, 1f);
        gl.glEnable(GL10.GL_DEPTH_TEST);
        gl.glDisable(GL10.GL_DITHER);
        gl.glShadeModel(GL10.GL_FLAT);
        last = System.nanoTime();
        for (int i = 0; i < World.CX * World.CZ; i++) world.dirty[i] = true;
    }

    public void onSurfaceChanged(GL10 gl, int w, int h) {
        gl.glViewport(0, 0, w, h);
        gl.glMatrixMode(GL10.GL_PROJECTION);
        gl.glLoadIdentity();
        GLU.gluPerspective(gl, 70f, (float) w / Math.max(h, 1), 0.1f, 100f);
        gl.glMatrixMode(GL10.GL_MODELVIEW);
    }

    public void onDrawFrame(GL10 gl) {
        long now = System.nanoTime();
        float dt = (now - last) / 1e9f;
        last = now;
        if (dt > 0.05f) dt = 0.05f;

        player.update(dt, world);
        handleActions();

        int rebuilt = 0;
        for (int i = 0; i < chunks.length && rebuilt < 3; i++) {
            if (world.dirty[i]) {
                chunks[i].rebuild(world);
                world.dirty[i] = false;
                rebuilt++;
            }
        }

        gl.glClear(GL10.GL_COLOR_BUFFER_BIT | GL10.GL_DEPTH_BUFFER_BIT);
        gl.glLoadIdentity();
        gl.glRotatef(player.pitch, 1, 0, 0);
        gl.glRotatef(player.yaw, 0, 1, 0);
        gl.glTranslatef(-player.x, -(player.y + Player.EYE), -player.z);

        gl.glEnableClientState(GL10.GL_VERTEX_ARRAY);
        gl.glEnableClientState(GL10.GL_COLOR_ARRAY);
        for (int i = 0; i < chunks.length; i++) {
            Chunk c = chunks[i];
            if (c.vb == null || c.count == 0) continue;
            gl.glVertexPointer(3, GL10.GL_FLOAT, 0, c.vb);
            gl.glColorPointer(4, GL10.GL_UNSIGNED_BYTE, 0, c.cb);
            gl.glDrawArrays(GL10.GL_TRIANGLES, 0, c.count);
        }
        gl.glDisableClientState(GL10.GL_COLOR_ARRAY);
        gl.glDisableClientState(GL10.GL_VERTEX_ARRAY);
    }

    private void handleActions() {
        if (doBreak) {
            doBreak = false;
            int[] h = player.raycast(world, 5f);
            if (h != null) {
                int t = world.get(h[0], h[1], h[2]);
                if (h[0] == hx && h[1] == hy && h[2] == hz) {
                    hits++;
                } else {
                    hx = h[0]; hy = h[1]; hz = h[2]; hits = 1;
                }
                if (hits >= World.HARD[t]) {
                    world.set(h[0], h[1], h[2], World.AIR);
                    hx = -1; hits = 0;
                }
            }
        }
        if (doPlace) {
            doPlace = false;
            int[] h = player.raycast(world, 5f);
            if (h != null) {
                world.set(h[3], h[4], h[5], selected);
                if (player.collides(world, player.x, player.y, player.z)) {
                    world.set(h[3], h[4], h[5], World.AIR);
                }
            }
        }
    }
}
