package com.survival;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.survival.screens.MenuScreen;
import com.survival.screens.GameScreen;

public class SurvivalGame extends Game {

    public SpriteBatch batch;
    public ShapeRenderer shapeRenderer;

    public static final int VIRTUAL_WIDTH  = 1280;
    public static final int VIRTUAL_HEIGHT = 720;

    @Override
    public void create() {
        batch         = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        setScreen(new MenuScreen(this));
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        super.dispose();
    }
}
