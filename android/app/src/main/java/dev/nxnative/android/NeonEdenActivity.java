package dev.nxnative.android;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.Window;
import android.view.WindowManager;

/**
 * NEON EDEN is a separate native Android game surface.
 * It deliberately does not reuse GameActivity or the Switch native renderer.
 */
public final class NeonEdenActivity extends Activity {
    private NeonEdenCanvas game;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        game = new NeonEdenCanvas(this);
        setContentView(game);
    }

    @Override protected void onResume() {
        super.onResume();
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (game != null) game.resumeGame();
    }

    @Override protected void onPause() {
        if (game != null) game.pauseGame();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        super.onPause();
    }

    @Override protected void onDestroy() {
        if (game != null) game.dispose();
        super.onDestroy();
    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        if (game != null && game.handleGameKey(event)) return true;
        return super.dispatchKeyEvent(event);
    }
}
