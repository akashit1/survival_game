package com.survival.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.survival.SurvivalGame;

public class GameOverScreen implements Screen {

    private final SurvivalGame game;
    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final BitmapFont titleFont;
    private final BitmapFont menuFont;
    private final GlyphLayout layout = new GlyphLayout();

    private final int waveReached;
    private final int kills;

    private float pulseTimer = 0;

    public GameOverScreen(SurvivalGame game, int waveReached, int kills) {
        this.game = game;
        this.waveReached = waveReached;
        this.kills = kills;

        camera = new OrthographicCamera();
        viewport = new FitViewport(SurvivalGame.VIRTUAL_WIDTH, SurvivalGame.VIRTUAL_HEIGHT, camera);
        camera.setToOrtho(false, SurvivalGame.VIRTUAL_WIDTH, SurvivalGame.VIRTUAL_HEIGHT);

        titleFont = new BitmapFont();
        titleFont.getData().setScale(5f);
        menuFont = new BitmapFont();
        menuFont.getData().setScale(2f);
    }

    @Override public void show() {}

    @Override
    public void render(float delta) {
        pulseTimer += delta;

        Gdx.gl.glClearColor(0.08f, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        float cx = SurvivalGame.VIRTUAL_WIDTH / 2f;
        float cy = SurvivalGame.VIRTUAL_HEIGHT / 2f;

        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();

        // Title
        titleFont.setColor(Color.RED);
        layout.setText(titleFont, "YOU DIED");
        titleFont.draw(game.batch, "YOU DIED", cx - layout.width / 2, cy + 200);

        // Stats
        menuFont.setColor(Color.WHITE);
        String waveText = "Wave Reached: " + waveReached;
        layout.setText(menuFont, waveText);
        menuFont.draw(game.batch, waveText, cx - layout.width / 2, cy + 80);

        String killsText = "Kills: " + kills;
        layout.setText(menuFont, killsText);
        menuFont.draw(game.batch, killsText, cx - layout.width / 2, cy + 40);

        // Pulsing prompt
        float alpha = 0.6f + 0.4f * (float) Math.sin(pulseTimer * 3);
        menuFont.setColor(1, 1, 0, alpha);
        layout.setText(menuFont, "Press ENTER to Retry");
        menuFont.draw(game.batch, "Press ENTER to Retry", cx - layout.width / 2, cy - 40);

        menuFont.setColor(0.6f, 0.6f, 0.6f, 1);
        layout.setText(menuFont, "Press ESC for Menu");
        menuFont.draw(game.batch, "Press ESC for Menu", cx - layout.width / 2, cy - 80);

        game.batch.end();

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            game.setScreen(new GameScreen(game));
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MenuScreen(game));
        }
    }

    @Override public void resize(int w, int h) { viewport.update(w, h); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() {
        titleFont.dispose();
        menuFont.dispose();
    }
}