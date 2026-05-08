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

public class MenuScreen implements Screen {

    private final SurvivalGame game;
    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final BitmapFont  titleFont;
    private final BitmapFont  menuFont;
    private final GlyphLayout layout = new GlyphLayout();

    private float pulseTimer = 0;

    public MenuScreen(SurvivalGame game) {
        this.game = game;
        camera = new OrthographicCamera();
        viewport = new FitViewport(SurvivalGame.VIRTUAL_WIDTH, SurvivalGame.VIRTUAL_HEIGHT, camera);
        camera.setToOrtho(false, SurvivalGame.VIRTUAL_WIDTH, SurvivalGame.VIRTUAL_HEIGHT);

        titleFont = new BitmapFont();
        titleFont.getData().setScale(5f);
        menuFont  = new BitmapFont();
        menuFont.getData().setScale(2f);
    }

    @Override public void show() {}

    @Override
    public void render(float delta) {
        pulseTimer += delta;

        Gdx.gl.glClearColor(0.05f, 0.05f, 0.08f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Animated background dots
        game.shapeRenderer.setProjectionMatrix(camera.combined);
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        game.shapeRenderer.setColor(0.15f, 0.05f, 0.05f, 1);
        for (int i = 0; i < 40; i++) {
            float bx = (i * 137.5f) % SurvivalGame.VIRTUAL_WIDTH;
            float by = (i * 97.3f)  % SurvivalGame.VIRTUAL_HEIGHT;
            float r  = 4 + 3 * (float) Math.sin(pulseTimer + i);
            game.shapeRenderer.circle(bx, by, r);
        }
        game.shapeRenderer.end();

        float cx = SurvivalGame.VIRTUAL_WIDTH  / 2f;
        float cy = SurvivalGame.VIRTUAL_HEIGHT / 2f;

        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();

        // Title
        titleFont.setColor(Color.RED);
        layout.setText(titleFont, "DEAD WAVE");
        titleFont.draw(game.batch, "DEAD WAVE", cx - layout.width / 2, cy + 200);

        // Subtitle
        menuFont.setColor(0.8f, 0.8f, 0.8f, 1);
        layout.setText(menuFont, "A Wave-Based Survival Game");
        menuFont.draw(game.batch, "A Wave-Based Survival Game", cx - layout.width / 2, cy + 130);

        // Pulsing prompt
        float alpha = 0.6f + 0.4f * (float) Math.sin(pulseTimer * 3);
        menuFont.setColor(1, 1, 0, alpha);
        layout.setText(menuFont, "Press ENTER to Play");
        menuFont.draw(game.batch, "Press ENTER to Play", cx - layout.width / 2, cy + 20);

        // Controls
        menuFont.getData().setScale(1.3f);
        menuFont.setColor(0.6f, 0.6f, 0.6f, 1);
        String controls = "WASD / Arrow Keys: Move    |    LMB: Shoot    |    ESC: Pause";
        layout.setText(menuFont, controls);
        menuFont.draw(game.batch, controls, cx - layout.width / 2, cy - 50);

        String tips = "Survive waves of zombies!  Every 5th wave spawns a BOSS!";
        layout.setText(menuFont, tips);
        menuFont.draw(game.batch, tips, cx - layout.width / 2, cy - 90);
        menuFont.getData().setScale(2f);
        menuFont.setColor(Color.WHITE);

        game.batch.end();

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) ||
            Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            game.setScreen(new GameScreen(game));
        }
    }

    @Override public void resize(int w, int h) { viewport.update(w, h); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}
    @Override public void dispose() {
        titleFont.dispose();
        menuFont.dispose();
    }
}
