package com.example.brickbreaker;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class GameActivity extends Activity implements GameRenderer.Listener {
    private static final String PREFS = "brick_breaker_progress";
    private static final String UNLOCKED_LEVEL = "highest_unlocked_level";

    private FrameLayout root;
    private GameSurfaceView gameView;
    private MediaPlayer backgroundMusic;
    private int highestUnlockedLevel = 1;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        highestUnlockedLevel = getSharedPreferences(PREFS, MODE_PRIVATE).getInt(UNLOCKED_LEVEL, 1);
        highestUnlockedLevel = Math.max(1, Math.min(highestUnlockedLevel, GameWorld.LEVEL_COUNT));
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(15, 18, 30));
        setContentView(root);

        backgroundMusic = MediaPlayer.create(this, R.raw.arcade_loop);
        if (backgroundMusic != null) {
            backgroundMusic.setLooping(true);
            backgroundMusic.setVolume(0.32f, 0.32f);
        }
        showLevelMenu(null);
    }

    private void showLevelMenu(String message) {
        if (gameView != null) {
            gameView.onPause();
            root.removeView(gameView);
            gameView = null;
        }
        root.removeAllViews();
        root.setBackgroundColor(Color.rgb(15, 18, 30));

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(28), dp(38), dp(28), dp(28));
        scroll.addView(content, new ScrollView.LayoutParams(
            ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        TextView title = new TextView(this);
        title.setText("BRICK BREAKER");
        title.setTextColor(Color.rgb(255, 207, 74));
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        content.addView(title, fullWidth(dp(54)));

        TextView subtitle = new TextView(this);
        subtitle.setText("Completa cada nivel para desbloquear el siguiente.\nTu progreso queda guardado en este dispositivo.");
        subtitle.setTextColor(Color.rgb(211, 217, 231));
        subtitle.setTextSize(15);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(8), 0, dp(18));
        content.addView(subtitle, fullWidth(LinearLayout.LayoutParams.WRAP_CONTENT));

        if (message != null) {
            TextView notice = new TextView(this);
            notice.setText(message);
            notice.setTextColor(Color.rgb(118, 235, 166));
            notice.setTextSize(16);
            notice.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            notice.setGravity(Gravity.CENTER);
            notice.setPadding(0, 0, 0, dp(12));
            content.addView(notice, fullWidth(LinearLayout.LayoutParams.WRAP_CONTENT));
        }

        String[] descriptions = {
            "Clásico · 5 filas · velocidad normal",
            "Retador · 6 filas · 2 filas resistentes · más rápido",
            "Experto · 7 filas · 3 filas resistentes · más rápido",
            "Maestro · 8 filas · 4 filas resistentes · rápido",
            "Extremo · 9 filas · 5 filas resistentes · velocidad máxima"
        };
        for (int level = 1; level <= GameWorld.LEVEL_COUNT; level++) {
            final int selectedLevel = level;
            boolean unlocked = level <= highestUnlockedLevel;
            String state = !unlocked ? "[BLOQUEADO]" :
                (level == highestUnlockedLevel ? "[DISPONIBLE]" : "[DESBLOQUEADO]");

            Button button = new Button(this);
            button.setAllCaps(false);
            button.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            button.setText("Nivel " + level + "   " + state + "\n" + descriptions[level - 1]);
            button.setTextSize(14);
            button.setTextColor(unlocked ? Color.WHITE : Color.rgb(137, 143, 157));
            button.setPadding(dp(18), dp(8), dp(18), dp(8));
            button.setMinHeight(dp(78));
            button.setEnabled(unlocked);
            button.setBackground(cardBackground(unlocked));
            LinearLayout.LayoutParams buttonParams = fullWidth(dp(82));
            buttonParams.bottomMargin = dp(11);
            content.addView(button, buttonParams);
            if (unlocked) button.setOnClickListener(v -> startLevel(selectedLevel));
        }

        TextView progress = new TextView(this);
        progress.setText("Niveles disponibles: " + highestUnlockedLevel + " de " + GameWorld.LEVEL_COUNT);
        progress.setTextColor(Color.rgb(168, 179, 203));
        progress.setTextSize(13);
        progress.setGravity(Gravity.CENTER);
        progress.setPadding(0, dp(8), 0, dp(12));
        content.addView(progress, fullWidth(LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    private void startLevel(int level) {
        if (level > highestUnlockedLevel) return;
        root.removeAllViews();
        gameView = new GameSurfaceView(this, level, this);
        root.addView(gameView, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
    }

    @Override public void onLevelCompleted(int level) {
        runOnUiThread(() -> {
            if (isFinishing()) return;
            String message;
            if (level < GameWorld.LEVEL_COUNT) {
                highestUnlockedLevel = Math.max(highestUnlockedLevel, level + 1);
                SharedPreferences preferences = getSharedPreferences(PREFS, MODE_PRIVATE);
                preferences.edit().putInt(UNLOCKED_LEVEL, highestUnlockedLevel).apply();
                message = "¡Nivel " + (level + 1) + " desbloqueado!";
            } else {
                message = "¡Completaste todos los niveles!";
            }
            showLevelMenu(message);
        });
    }

    @Override public void onBackPressed() {
        if (gameView != null) showLevelMenu(null);
        else super.onBackPressed();
    }

    @Override protected void onPause() {
        super.onPause();
        if (gameView != null) gameView.onPause();
        if (backgroundMusic != null && backgroundMusic.isPlaying()) backgroundMusic.pause();
    }

    @Override protected void onResume() {
        super.onResume();
        if (gameView != null) gameView.onResume();
        if (backgroundMusic != null && !backgroundMusic.isPlaying()) backgroundMusic.start();
    }

    @Override protected void onDestroy() {
        if (backgroundMusic != null) {
            backgroundMusic.release();
            backgroundMusic = null;
        }
        super.onDestroy();
    }

    private LinearLayout.LayoutParams fullWidth(int height) {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, height);
    }

    private GradientDrawable cardBackground(boolean enabled) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(enabled ? Color.rgb(43, 57, 83) : Color.rgb(30, 34, 45));
        drawable.setCornerRadius(dp(16));
        drawable.setStroke(dp(1), enabled ? Color.rgb(82, 112, 163) : Color.rgb(53, 58, 70));
        return drawable;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
