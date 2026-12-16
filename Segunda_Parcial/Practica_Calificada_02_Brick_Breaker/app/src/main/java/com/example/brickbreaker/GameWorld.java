package com.example.brickbreaker;

import java.util.ArrayList;
import java.util.List;

/** Logica del juego y fisica. Sin dependencias de OpenGL (facil de probar y de explicar en el informe). */
public class GameWorld {
    public static final float W = 9f, H = 16f;          // mundo virtual
    private static final float PADDLE_SPEED = 28f;
    public static final int LEVEL_COUNT = 5;

    public final Paddle paddle = new Paddle();
    public final Ball ball = new Ball();
    public final List<Brick> bricks = new ArrayList<>();
    public int score = 0, lives = 3;
    private final int level;

    private volatile float targetX = W / 2f;            // escrito por hilo UI, leido por hilo GL
    private volatile boolean launchRequested = false;
    private boolean stuck = true;
    private boolean levelCompleted = false;
    private boolean completionNotified = false;

    public GameWorld(int level) {
        this.level = Math.max(1, Math.min(level, LEVEL_COUNT));
        buildLevel();
        resetBall();
    }

    public int getLevel() { return level; }

    public boolean consumeLevelCompleted() {
        if (!levelCompleted || completionNotified) return false;
        completionNotified = true;
        return true;
    }

    public void setTargetX(float x) { targetX = x; }
    public void requestLaunch()     { launchRequested = true; }

    public void buildLevel() {
        bricks.clear();
        int rows = 4 + level, cols = 8;
        float margin = 0.3f, gap = 0.08f;
        float bw = (W - 2 * margin) / cols, bh = 0.5f;
        float[][] colors = {
            {0.90f, 0.25f, 0.25f}, {0.95f, 0.60f, 0.20f}, {0.95f, 0.85f, 0.25f},
            {0.30f, 0.80f, 0.35f}, {0.30f, 0.55f, 0.95f}};
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                float cx = margin + bw * (c + 0.5f);
                float cy = H - 2.5f - r * (bh + gap * 2);
                int hits = r < level ? 2 : 1;
                bricks.add(new Brick(cx, cy, bw / 2f - gap, bh / 2f, hits, colors[r % colors.length]));
            }
    }

    private void resetBall() {
        stuck = true; launchRequested = false;
        ball.vx = ball.vy = 0;
        ball.x = paddle.x; ball.y = paddle.y + paddle.hh + ball.r;
    }

    public void update(float dt) {
        if (levelCompleted) return;
        dt = Math.min(dt, 0.033f);
        // Paleta: se mueve horizontalmente hacia el objetivo
        float tx = clamp(targetX, paddle.hw, W - paddle.hw);
        float step = PADDLE_SPEED * dt;
        paddle.x += clamp(tx - paddle.x, -step, step);

        if (stuck) {
            ball.x = paddle.x; ball.y = paddle.y + paddle.hh + ball.r;
            if (launchRequested) {
                stuck = false; launchRequested = false;
                double a = Math.toRadians(25);           // ligera diagonal
                ball.vx = (float) (ballSpeed() * Math.sin(a));
                ball.vy = (float) (ballSpeed() * Math.cos(a));
            }
            return;
        }
        // subpasos para evitar atravesar objetos
        int n = (int) Math.ceil(dt / 0.008f);
        float h = dt / n;
        for (int i = 0; i < n; i++) step(h);
    }

    private void step(float dt) {
        ball.x += ball.vx * dt; ball.y += ball.vy * dt;

        // paredes (izquierda, derecha, arriba; abajo no hay)
        if (ball.x < ball.r)     { ball.x = ball.r;     ball.vx =  Math.abs(ball.vx); }
        if (ball.x > W - ball.r) { ball.x = W - ball.r; ball.vx = -Math.abs(ball.vx); }
        if (ball.y > H - ball.r) { ball.y = H - ball.r; ball.vy = -Math.abs(ball.vy); }

        // paleta: el angulo de rebote depende de donde pega
        if (ball.vy < 0 && overlaps(paddle.x, paddle.y, paddle.hw, paddle.hh) && ball.y > paddle.y) {
            float off = clamp((ball.x - paddle.x) / paddle.hw, -1f, 1f);
            double a = Math.toRadians(off * 60);
            ball.vx = (float) (ballSpeed() * Math.sin(a));
            ball.vy = (float) (ballSpeed() * Math.cos(a));
            ball.y = paddle.y + paddle.hh + ball.r;
        }

        // ladrillos
        boolean anyAlive = false;
        boolean hit = false;
        for (Brick b : bricks) {
            if (!b.alive()) continue;
            anyAlive = true;
            if (!hit && collideBrick(b)) { hit = true; b.hits--; score += 10; }
        }
        if (!anyAlive) {
            levelCompleted = true;
            resetBall();
            return;
        }

        // perder pelota
        if (ball.y < -ball.r) {
            if (--lives <= 0) { lives = 3; score = 0; buildLevel(); }
            resetBall();
        }
    }

    private boolean overlaps(float cx, float cy, float hw, float hh) {
        float px = clamp(ball.x, cx - hw, cx + hw), py = clamp(ball.y, cy - hh, cy + hh);
        float dx = ball.x - px, dy = ball.y - py;
        return dx * dx + dy * dy < ball.r * ball.r;
    }

    private boolean collideBrick(Brick b) {
        float px = clamp(ball.x, b.x - b.hw, b.x + b.hw), py = clamp(ball.y, b.y - b.hh, b.y + b.hh);
        float dx = ball.x - px, dy = ball.y - py, d2 = dx * dx + dy * dy;
        if (d2 >= ball.r * ball.r) return false;
        if (d2 > 1e-6f) {
            float d = (float) Math.sqrt(d2), nx = dx / d, ny = dy / d;
            ball.x += nx * (ball.r - d); ball.y += ny * (ball.r - d);
            float dot = ball.vx * nx + ball.vy * ny;
            if (dot < 0) { ball.vx -= 2 * dot * nx; ball.vy -= 2 * dot * ny; }
        } else {
            ball.vy = -ball.vy;                           // centro dentro del ladrillo
        }
        return true;
    }

    private static float clamp(float v, float lo, float hi) { return Math.max(lo, Math.min(hi, v)); }
    private float ballSpeed() { return 9f + (level - 1) * 0.8f; }
}
