package com.example.brickbreaker;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** Dibuja el mundo con un unico shader: quads de color; la pelota es un quad con fragmentos descartados fuera del circulo. */
public class GameRenderer implements GLSurfaceView.Renderer {
    public interface Listener {
        void onLevelCompleted(int level);
    }

    public final GameWorld world;
    private final Listener listener;
    private static final float[] HEART_VERTICES = {
        0f, 0.15f,
        -1f, 0.10f, -0.95f, 0.48f, -0.72f, 0.82f, -0.40f, 0.90f,
         0f, 0.55f, 0.40f, 0.90f, 0.72f, 0.82f, 0.95f, 0.48f,
         1f, 0.10f, 0f, -1f, -1f, 0.10f
    };

    private static final String VS =
        "uniform mat4 uProj; uniform vec2 uCenter; uniform vec2 uHalf;" +
        "attribute vec2 aPos; varying vec2 vLocal;" +
        "void main(){ vLocal = aPos; gl_Position = uProj * vec4(uCenter + aPos * uHalf, 0.0, 1.0); }";
    private static final String FS =
        "precision mediump float; uniform vec4 uColor; uniform float uCircle; varying vec2 vLocal;" +
        "void main(){ if (uCircle > 0.5 && length(vLocal) > 1.0) discard; gl_FragColor = uColor; }";

    private final float[] proj = new float[16];
    private FloatBuffer quad, heart;
    private int program, locProj, locCenter, locHalf, locColor, locCircle, locPos;
    private volatile float vpX, vpW = 1f;           // viewport (para convertir toques)
    private long lastNs = 0;

    public GameRenderer(int level, Listener listener) {
        this.world = new GameWorld(level);
        this.listener = listener;
    }

    @Override public void onSurfaceCreated(GL10 gl, EGLConfig cfg) {
        GLES20.glClearColor(0.07f, 0.07f, 0.10f, 1f);
        float[] v = {-1, -1, 1, -1, -1, 1, 1, 1};
        quad = ByteBuffer.allocateDirect(v.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        quad.put(v).position(0);
        heart = ByteBuffer.allocateDirect(HEART_VERTICES.length * 4)
            .order(ByteOrder.nativeOrder()).asFloatBuffer();
        heart.put(HEART_VERTICES).position(0);
        program = link(compile(GLES20.GL_VERTEX_SHADER, VS), compile(GLES20.GL_FRAGMENT_SHADER, FS));
        locProj = GLES20.glGetUniformLocation(program, "uProj");
        locCenter = GLES20.glGetUniformLocation(program, "uCenter");
        locHalf = GLES20.glGetUniformLocation(program, "uHalf");
        locColor = GLES20.glGetUniformLocation(program, "uColor");
        locCircle = GLES20.glGetUniformLocation(program, "uCircle");
        locPos = GLES20.glGetAttribLocation(program, "aPos");
        Matrix.orthoM(proj, 0, 0, GameWorld.W, 0, GameWorld.H, -1, 1);
    }

    @Override public void onSurfaceChanged(GL10 gl, int w, int h) {
        // mundo 9x16 con barras laterales/verticales si la proporcion no coincide
        float s = Math.min(w / GameWorld.W, h / GameWorld.H);
        float vw = GameWorld.W * s, vh = GameWorld.H * s;
        vpX = (w - vw) / 2f; vpW = vw;
        GLES20.glViewport((int) vpX, (int) ((h - vh) / 2f), (int) vw, (int) vh);
    }

    @Override public void onDrawFrame(GL10 gl) {
        long now = System.nanoTime();
        float dt = lastNs == 0 ? 0.016f : (now - lastNs) / 1e9f;
        lastNs = now;
        world.update(dt);
        if (world.consumeLevelCompleted() && listener != null) {
            listener.onLevelCompleted(world.getLevel());
        }

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
        GLES20.glUseProgram(program);
        GLES20.glUniformMatrix4fv(locProj, 1, false, proj, 0);
        GLES20.glEnableVertexAttribArray(locPos);
        GLES20.glVertexAttribPointer(locPos, 2, GLES20.GL_FLOAT, false, 0, quad);

        for (Brick b : world.bricks) {
            if (!b.alive()) continue;
            float k = b.hits > 1 ? 0.6f : 1f;           // ladrillo duro se ve mas oscuro
            draw(b.x, b.y, b.hw, b.hh, b.color[0] * k, b.color[1] * k, b.color[2] * k, false);
        }
        Paddle p = world.paddle;
        draw(p.x, p.y, p.hw, p.hh, 0.85f, 0.85f, 0.95f, false);
        Ball ba = world.ball;
        draw(ba.x, ba.y, ba.r, ba.r, 1f, 1f, 1f, true);

        // Una vida activa por cada corazon visible, en la parte superior izquierda.
        for (int i = 0; i < world.lives; i++) {
            drawHeart(0.62f + i * 0.78f, GameWorld.H - 0.62f, 0.25f, 0.27f);
        }
    }

    private void drawHeart(float cx, float cy, float hw, float hh) {
        GLES20.glUniform2f(locCenter, cx, cy);
        GLES20.glUniform2f(locHalf, hw, hh);
        GLES20.glUniform4f(locColor, 0.98f, 0.12f, 0.22f, 1f);
        GLES20.glUniform1f(locCircle, 0f);
        GLES20.glVertexAttribPointer(locPos, 2, GLES20.GL_FLOAT, false, 0, heart);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_FAN, 0, HEART_VERTICES.length / 2);
    }

    private void draw(float cx, float cy, float hw, float hh, float r, float g, float b, boolean circle) {
        GLES20.glUniform2f(locCenter, cx, cy);
        GLES20.glUniform2f(locHalf, hw, hh);
        GLES20.glUniform4f(locColor, r, g, b, 1f);
        GLES20.glUniform1f(locCircle, circle ? 1f : 0f);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
    }

    /** Convierte la X de pantalla (px) a la X del mundo virtual. */
    public float screenToWorldX(float sx) { return (sx - vpX) / vpW * GameWorld.W; }

    private static int compile(int type, String src) {
        int s = GLES20.glCreateShader(type);
        GLES20.glShaderSource(s, src);
        GLES20.glCompileShader(s);
        return s;
    }
    private static int link(int vs, int fs) {
        int p = GLES20.glCreateProgram();
        GLES20.glAttachShader(p, vs); GLES20.glAttachShader(p, fs);
        GLES20.glLinkProgram(p);
        return p;
    }
}
