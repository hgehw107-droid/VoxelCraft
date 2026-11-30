package com.example.voxel;

import android.content.Context;
import android.graphics.Rect;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.View;

import java.util.Arrays;

/**
 * Game surface. All touch handling is done here (Android 2.3 can't split
 * multi-touch between different views), the on-screen buttons are only
 * drawn by Hud.
 *
 * Buttons: 0 forward, 1 back, 2 left, 3 right, 4 jump, 5 hit, 6 place, 7 block.
 * Any touch outside the buttons rotates the camera; a tap breaks a block,
 * a long press places one.
 */
public class GameView extends GLSurfaceView {
    public final GameRenderer renderer;
    public View hud;
    public final Rect[] rects = new Rect[8];
    public final boolean[] pressed = new boolean[8];

    private final int[] role = new int[32];   // -1 none, 0..7 button, 100 look
    private final float density;
    private final Handler handler = new Handler();
    private int lookId = -1;
    private float lookX, lookY, lookTotal;
    private long lookDown;

    private final Runnable repeatHit = new Runnable() {
        public void run() {
            if (pressed[5]) {
                renderer.queueBreak();
                handler.postDelayed(this, 280);
            }
        }
    };

    public GameView(Context ctx) {
        super(ctx);
        density = ctx.getResources().getDisplayMetrics().density;
        Arrays.fill(role, -1);
        for (int i = 0; i < rects.length; i++) rects[i] = new Rect();
        renderer = new GameRenderer();
        setRenderer(renderer);
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        int m = (int) (4 * density);
        int s = Math.min((int) (44 * density), h / 6);
        place(0, m + s, h - m - 3 * s, s);
        place(2, m, h - m - 2 * s, s);
        place(3, m + 2 * s, h - m - 2 * s, s);
        place(1, m + s, h - m - s, s);
        place(4, w - m - s, h - m - 2 * s, s);
        place(5, w - m - s, h - m - s, s);
        place(6, w - m - 2 * s, h - m - s, s);
        place(7, w - m - 2 * s, h - m - 2 * s, s);
        redraw();
    }

    private void place(int i, int x, int y, int s) { rects[i].set(x, y, x + s, y + s); }

    private void redraw() { if (hud != null) hud.postInvalidate(); }

    private int hit(float x, float y) {
        for (int i = 0; i < rects.length; i++) if (rects[i].contains((int) x, (int) y)) return i;
        return -1;
    }

    private void press(int b, boolean down) {
        pressed[b] = down;
        Player p = renderer.player();
        if (b <= 3) {
            p.moveZ = (pressed[0] ? 1 : 0) - (pressed[1] ? 1 : 0);
            p.moveX = (pressed[3] ? 1 : 0) - (pressed[2] ? 1 : 0);
        } else if (down) {
            if (b == 4) p.jump = true;
            else if (b == 5) {
                renderer.queueBreak();
                handler.removeCallbacks(repeatHit);
                handler.postDelayed(repeatHit, 280);
            }
            else if (b == 6) renderer.queuePlace();
            else if (b == 7) renderer.nextBlock(1);
        }
        redraw();
    }

    private void releaseAll() {
        Arrays.fill(role, -1);
        lookId = -1;
        for (int i = 0; i < pressed.length; i++) if (pressed[i]) press(i, false);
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
                if (id >= role.length) break;
                float x = e.getX(idx), y = e.getY(idx);
                int b = hit(x, y);
                if (b >= 0) {
                    role[id] = b;
                    press(b, true);
                } else if (lookId == -1) {
                    role[id] = 100;
                    lookId = id; lookX = x; lookY = y; lookTotal = 0;
                    lookDown = System.currentTimeMillis();
                }
                break;
            }
            case MotionEvent.ACTION_MOVE: {
                for (int i = 0; i < e.getPointerCount(); i++) {
                    if (e.getPointerId(i) != lookId) continue;
                    float x = e.getX(i), y = e.getY(i);
                    float dx = x - lookX, dy = y - lookY;
                    lookTotal += Math.abs(dx) + Math.abs(dy);
                    p.yaw += dx * 0.25f;
                    float np = p.pitch + dy * 0.25f;
                    p.pitch = Math.max(-89f, Math.min(89f, np));
                    lookX = x; lookY = y;
                }
                break;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP: {
                int id = e.getPointerId(idx);
                if (id >= role.length) break;
                int r = role[id];
                if (r >= 0 && r < 8) {
                    press(r, false);
                } else if (r == 100) {
                    long dur = System.currentTimeMillis() - lookDown;
                    if (lookTotal < 25) {
                        if (dur < 350) renderer.queueBreak(); else renderer.queuePlace();
                    }
                    lookId = -1;
                }
                role[id] = -1;
                break;
            }
            case MotionEvent.ACTION_CANCEL:
                releaseAll();
                break;
        }
        return true;
    }
}
