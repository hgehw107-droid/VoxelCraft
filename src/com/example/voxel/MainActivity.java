package com.example.voxel;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.ViewGroup;
import android.widget.FrameLayout;

public class MainActivity extends Activity {
    private GameView view;
    private Hud hud;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        view = new GameView(this);
        hud = new Hud(this, view);
        view.hud = hud;
        FrameLayout root = new FrameLayout(this);
        root.addView(view, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(hud, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);
    }

    @Override
    protected void onPause() { super.onPause(); view.onPause(); }

    @Override
    protected void onResume() { super.onResume(); view.onResume(); }

    @Override
    public boolean onKeyDown(int code, KeyEvent e) {
        if (code == KeyEvent.KEYCODE_VOLUME_UP) { view.renderer.nextBlock(1); hud.postInvalidate(); return true; }
        if (code == KeyEvent.KEYCODE_VOLUME_DOWN) { view.renderer.nextBlock(-1); hud.postInvalidate(); return true; }
        return super.onKeyDown(code, e);
    }
}
