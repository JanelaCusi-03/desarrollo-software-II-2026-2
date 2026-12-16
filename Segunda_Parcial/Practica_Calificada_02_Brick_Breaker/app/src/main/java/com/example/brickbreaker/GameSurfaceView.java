package com.example.brickbreaker;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;

/** Vista OpenGL + entrada tactil (touch and hold / drag / final touch: todas fijan un objetivo X). */
public class GameSurfaceView extends GLSurfaceView {
    private final GameRenderer renderer;

    public GameSurfaceView(Context ctx, int level, GameRenderer.Listener listener) {
        super(ctx);
        setEGLContextClientVersion(2);
        renderer = new GameRenderer(level, listener);
        setRenderer(renderer);
        setRenderMode(RENDERMODE_CONTINUOUSLY);
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        float wx = renderer.screenToWorldX(e.getX());
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                renderer.world.setTargetX(wx);
                renderer.world.requestLaunch();   // primer toque lanza la pelota
                break;
            case MotionEvent.ACTION_MOVE:
                renderer.world.setTargetX(wx);
                break;
        }
        return true;
    }
}
