package com.example.voxel;

public class Player {
    public volatile float x, y, z;
    public volatile float yaw, pitch;
    public volatile float moveX, moveZ;   // -1..1
    public volatile boolean jump;
    private float vy;
    private boolean onGround;

    public static final float R = 0.3f, H = 1.8f, EYE = 1.62f;

    public Player(World w) { respawn(w); }

    public void respawn(World w) {
        x = World.SX / 2 + 0.5f;
        z = World.SZ / 2 + 0.5f;
        y = w.surface((int) x, (int) z) + 1.01f;
        vy = 0;
    }

    public boolean collides(World w, float px, float py, float pz) {
        float[] hs = {0.01f, 0.9f, H - 0.01f};
        for (int i = 0; i < 4; i++) {
            float cx = px + ((i & 1) == 0 ? -R : R);
            float cz = pz + ((i & 2) == 0 ? -R : R);
            for (int j = 0; j < 3; j++) {
                if (w.isSolid(fl(cx), fl(py + hs[j]), fl(cz))) return true;
            }
        }
        return false;
    }

    private static int fl(float f) { return (int) Math.floor(f); }

    public void update(float dt, World w) {
        float sy = (float) Math.sin(Math.toRadians(yaw));
        float cy = (float) Math.cos(Math.toRadians(yaw));
        float fx = sy, fz = -cy, rx = cy, rz = sy;
        float speed = 4.0f;
        float dx = (fx * moveZ + rx * moveX) * speed * dt;
        float dz = (fz * moveZ + rz * moveX) * speed * dt;

        if (!collides(w, x + dx, y, z)) x += dx;
        if (!collides(w, x, y, z + dz)) z += dz;

        if (jump && onGround) { vy = 8.5f; }
        jump = false;
        vy -= 25f * dt;
        float ny = y + vy * dt;
        if (collides(w, x, ny, z)) {
            if (vy < 0) onGround = true;
            vy = 0;
        } else {
            y = ny;
            onGround = false;
        }
        if (y < -10) respawn(w);
    }

    /** Ray from the eye; returns {hitX,hitY,hitZ,prevX,prevY,prevZ} or null. */
    public int[] raycast(World w, float reach) {
        float p = (float) Math.toRadians(pitch), q = (float) Math.toRadians(yaw);
        float dx = (float) (Math.sin(q) * Math.cos(p));
        float dy = (float) -Math.sin(p);
        float dz = (float) (-Math.cos(q) * Math.cos(p));
        float ex = x, ey = y + EYE, ez = z;
        int px = fl(ex), py = fl(ey), pz = fl(ez);
        for (float t = 0; t < reach; t += 0.04f) {
            int bx = fl(ex + dx * t), by = fl(ey + dy * t), bz = fl(ez + dz * t);
            if (bx == px && by == py && bz == pz) continue;
            if (w.get(bx, by, bz) != World.AIR) {
                return new int[] {bx, by, bz, px, py, pz};
            }
            px = bx; py = by; pz = bz;
        }
        return null;
    }
}
