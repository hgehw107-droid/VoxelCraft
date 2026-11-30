package com.example.voxel;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;

public class GameView extends GLSurfaceView {
    public final GameRenderer renderer;
    private int moveId = -1, lookId = -1;
    private float moveX0, moveY0, lookX, lookY, lookTotal;
    private long moveDown, lookDown;
    private boolean moveTapOk;

    public GameView(Context ctx) {
        super(ctx);
        renderer = new GameRenderer();
        setRenderer(renderer);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int action = e.getAction() & MotionEvent.ACTION_MASK;
        int idx = (e.getAction() & MotionEvent.ACTION_POINTER_INDEX_MASK)
                >> MotionEvent.ACTION_POINTER_INDEX_SHIFT;
        Player p = renderer.player();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN: {
                int id = e.getPointerId(idx);
                float x = e.getX(idx), y = e.getY(idx);
                if (x < getWidth() / 2) {
                    if (moveId == -1) {
                        moveId = id; moveX0 = x; moveY0 = y;
                        moveDown = System.currentTimeMillis(); moveTapOk = true;
                    }
                } else if (lookId == -1) {
                    lookId = id; lookX = x; lookY = y; lookTotal = 0;
                    lookDown = System.currentTimeMillis();
                }
                break;
            }
            case MotionEvent.ACTION_MOVE: {
                for (int i = 0; i < e.getPointerCount(); i++) {
                    int id = e.getPointerId(i);
                    float x = e.getX(i), y = e.getY(i);
                    if (id == moveId) {
                        float dx = (x - moveX0) / 90f, dy = (y - moveY0) / 90f;
                        p.moveX = clamp(dx);
                        p.moveZ = clamp(-dy);
                        if (Math.abs(x - moveX0) + Math.abs(y - moveY0) > 20) moveTapOk = false;
                    } else if (id == lookId) {
                        float dx = x - lookX, dy = y - lookY;
                        lookTotal += Math.abs(dx) + Math.abs(dy);
                        p.yaw += dx * 0.25f;
                        float np = p.pitch + dy * 0.25f;
                        p.pitch = Math.max(-89f, Math.min(89f, np));
                        lookX = x; lookY = y;
                    }
                }
                break;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP: {
                int id = e.getPointerId(idx);
                if (id == moveId) {
                    if (moveTapOk && System.currentTimeMillis() - moveDown < 250) p.jump = true;
                    moveId = -1; p.moveX = 0; p.moveZ = 0;
                } else if (id == lookId) {
                    long dur = System.currentTimeMillis() - lookDown;
                    if (lookTotal < 25) {
                        if (dur < 350) renderer.queueBreak(); else renderer.queuePlace();
                    }
                    lookId = -1;
                }
                break;
            }
            case MotionEvent.ACTION_CANCEL:
                moveId = -1; lookId = -1; p.moveX = 0; p.moveZ = 0;
                break;
        }
        return true;
    }

    private static float clamp(float v) { return Math.max(-1f, Math.min(1f, v)); }
}
