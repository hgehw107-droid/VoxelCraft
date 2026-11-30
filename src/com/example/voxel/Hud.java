package com.example.voxel;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.View;

/** Draws on-screen buttons and the crosshair. Does not handle touches. */
public class Hud extends View {
    private static final String[] LABEL = {"^", "v", "<", ">", "J", "HIT", "SET", ""};
    private final GameView gv;
    private final Paint fill = new Paint();
    private final Paint line = new Paint();
    private final Paint text = new Paint();

    public Hud(Context ctx, GameView gv) {
        super(ctx);
        this.gv = gv;
        line.setStyle(Paint.Style.STROKE);
        line.setColor(Color.WHITE);
        line.setStrokeWidth(2);
        text.setColor(Color.WHITE);
        text.setAntiAlias(true);
        text.setTextAlign(Paint.Align.CENTER);
        text.setTextSize(14 * ctx.getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDraw(Canvas c) {
        int cx = getWidth() / 2, cy = getHeight() / 2;
        line.setColor(Color.WHITE);
        c.drawLine(cx - 8, cy, cx + 8, cy, line);
        c.drawLine(cx, cy - 8, cx, cy + 8, line);
        for (int i = 0; i < 8; i++) {
            Rect r = gv.rects[i];
            if (r.isEmpty()) continue;
            if (i == 7) {
                int[] col = Chunk.COLOR[gv.renderer.selected()];
                fill.setColor(Color.rgb(col[0], col[1], col[2]));
            } else {
                fill.setColor(gv.pressed[i] ? 0xAAFFFFFF : 0x66000000);
            }
            c.drawRect(r, fill);
            c.drawRect(r, line);
            c.drawText(LABEL[i], r.centerX(), r.centerY() + text.getTextSize() / 3, text);
        }
    }
}
