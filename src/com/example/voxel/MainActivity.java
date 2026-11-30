package com.example.voxel;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;

public class MainActivity extends Activity {
    private GameView view;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        view = new GameView(this);
        setContentView(view);
    }

    @Override
    protected void onPause() { super.onPause(); view.onPause(); }

    @Override
    protected void onResume() { super.onResume(); view.onResume(); }

    @Override
    public boolean onKeyDown(int code, KeyEvent e) {
        if (code == KeyEvent.KEYCODE_VOLUME_UP) { view.renderer.nextBlock(1); return true; }
        if (code == KeyEvent.KEYCODE_VOLUME_DOWN) { view.renderer.nextBlock(-1); return true; }
        return super.onKeyDown(code, e);
    }
}
