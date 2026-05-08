package com.survival.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.survival.SurvivalGame;
import com.survival.lib.base.Actor;
import com.survival.entities.Player;
import com.survival.managers.WaveManager;

public class HUD {

    private final SpriteBatch   batch;
    private final ShapeRenderer sr;
    private final BitmapFont    font;
    private final OrthographicCamera hudCam;
    private final FitViewport   hudVP;

    private final WaveManager waves;
    private Actor controlledActor;

    private float waveAnnounceTimer = 0;
    private int   lastWave = 0;

    public HUD(SpriteBatch batch, WaveManager waves) {
        this.batch  = batch;
        this.waves  = waves;

        sr     = new ShapeRenderer();
        font   = new BitmapFont();

        hudCam = new OrthographicCamera();
        hudVP  = new FitViewport(SurvivalGame.VIRTUAL_WIDTH, SurvivalGame.VIRTUAL_HEIGHT, hudCam);
        hudCam.setToOrtho(false, SurvivalGame.VIRTUAL_WIDTH, SurvivalGame.VIRTUAL_HEIGHT);
    }

    public void setControlledActor(Actor actor) {
        this.controlledActor = actor;
    }

    public void resize(int w, int h) {
        hudVP.update(w, h, false);
    }

    public void render(float delta) {
        if (waves == null) return;

        // Detect new wave
        if (waves.getCurrentWave() != lastWave) {
            lastWave            = waves.getCurrentWave();
            waveAnnounceTimer   = 2.5f;
        }
        if (waveAnnounceTimer > 0) waveAnnounceTimer -= delta;

        float W = SurvivalGame.VIRTUAL_WIDTH;
        float H = SurvivalGame.VIRTUAL_HEIGHT;

        hudVP.apply();
        sr.setProjectionMatrix(hudCam.combined);
        batch.setProjectionMatrix(hudCam.combined);

        sr.begin(ShapeRenderer.ShapeType.Filled);

        // Only draw player-dependent UI if we have a controlled actor
        if (controlledActor instanceof Player) {
            Player player = (Player) controlledActor;
            drawHealthBar(sr, player, W, H);
            drawAmmoBar(sr, player, W, H);
        }

        // Wave countdown bar
        drawWaveCountdown(sr, W, H);

        sr.end();

        batch.begin();

        if (controlledActor instanceof Player) {
            Player player = (Player) controlledActor;
            drawPlayerText(player, W, H);
        }

        drawWaveText(W, H);
        drawControls(W, H);

        font.getData().setScale(1.5f);
        font.setColor(Color.WHITE);
        batch.end();
    }

    private void drawHealthBar(ShapeRenderer sr, Player player, float W, float H) {
        float barW = 220, barH = 18;
        float bx = 16, by = H - 40;

        sr.setColor(0.1f, 0.05f, 0.05f, 0.85f);
        sr.rect(bx - 2, by - 2, barW + 4, barH + 4);
        sr.setColor(0.1f, 0.7f, 0.1f, 1);
        sr.rect(bx, by, barW * (player.getHealth() / player.getMaxHealth()), barH);
    }

    private void drawAmmoBar(ShapeRenderer sr, Player player, float W, float H) {
        float barW = 220, barH = 18;
        float ax = 16, ay = H - 68;

        sr.setColor(0.05f, 0.05f, 0.15f, 0.85f);
        sr.rect(ax - 2, ay - 2, barW + 4, barH + 4);
        sr.setColor(0.9f, 0.8f, 0.1f, 1);
        sr.rect(ax, ay, barW * ((float) player.getAmmo() / player.getMaxAmmo()), barH);
    }

    private void drawWaveCountdown(ShapeRenderer sr, float W, float H) {
        if (waves != null && !waves.isWaveActive() && waves.getWaveTimer() > 0) {
            float cw = 300, ch = 12;
            float cx = W / 2 - cw / 2, cy = 20;
            sr.setColor(0.1f, 0.1f, 0.1f, 0.8f);
            sr.rect(cx - 2, cy - 2, cw + 4, ch + 4);
            sr.setColor(0.5f, 0.8f, 1f, 1);
            float frac = waves.getWaveTimer() / 5f;
            sr.rect(cx, cy, cw * (1f - frac), ch);
        }
    }

    private void drawPlayerText(Player player, float W, float H) {
        float barW = 220, barH = 18;
        float bx = 16, by = H - 40;

        font.getData().setScale(1.3f);
        font.setColor(Color.WHITE);
        font.draw(batch, "HP", bx + 4, by + barH - 1);
        font.draw(batch, (int) player.getHealth() + " / " + (int) player.getMaxHealth(),
                bx + barW + 8, by + barH - 1);

        float ax = 16, ay = H - 68;
        font.setColor(Color.YELLOW);
        font.draw(batch, "AMMO", ax + 4, ay + barH - 1);
        font.setColor(Color.WHITE);
        font.draw(batch, player.getAmmo() + " / " + player.getMaxAmmo(),
                ax + barW + 8, ay + barH - 1);

        font.getData().setScale(1.3f);
        font.setColor(0.8f, 0.8f, 0.8f, 1);
        font.draw(batch, "Kills: " + player.getKills(), W - 220, H - 44);
    }

    private void drawWaveText(float W, float H) {
        if (waves == null) return;

        font.getData().setScale(1.6f);
        font.setColor(Color.WHITE);
        String waveText = "Wave  " + waves.getCurrentWave() + " / " + waves.getMaxWaves();
        font.draw(batch, waveText, W - 220, H - 16);

        if (!waves.isWaveActive() && waves.getWaveTimer() > 0) {
            font.getData().setScale(1.4f);
            font.setColor(0.5f, 0.9f, 1f, 1);
            font.draw(batch, "Next wave in " + (int) Math.ceil(waves.getWaveTimer()) + "s",
                    W / 2 - 90, 55);
        }

        if (waveAnnounceTimer > 0) {
            float alpha = Math.min(1f, waveAnnounceTimer / 0.5f);
            boolean boss = (waves.getCurrentWave() % 5 == 0);
            font.getData().setScale(boss ? 3.5f : 2.8f);
            font.setColor(boss ? Color.RED : Color.ORANGE);
            String ann = boss
                    ? "⚠  BOSS WAVE  " + waves.getCurrentWave() + "  ⚠"
                    : "Wave " + waves.getCurrentWave() + " Incoming!";
            font.draw(batch, ann, W / 2 - 200, H / 2 + 60);
        }
    }

    private void drawControls(float W, float H) {
        font.getData().setScale(0.9f);
        font.setColor(0.45f, 0.45f, 0.45f, 1);
        font.draw(batch, "WASD: Move   LMB: Shoot   ESC: Pause", 16, 18);
    }

    public void dispose() {
        sr.dispose();
        font.dispose();
    }
}