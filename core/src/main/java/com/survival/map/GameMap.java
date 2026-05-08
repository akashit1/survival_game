package com.survival.map;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.survival.Constants;

import java.util.Random;

/**
 * Tile map:
 * 0 = floor
 * 1 = wall (blocks movement + bullets)
 * 2 = water (blocks movement only)
 * 3 = grass (cosmetic)
 */
public class GameMap {

    private final int[][] tiles;
    private final int widthTiles;
    private final int heightTiles;

    private final Random rng = new Random(42L);

    private static final Color[] FLOOR_COLORS = {
            new Color(0.22f, 0.20f, 0.18f, 1),
            new Color(0.20f, 0.19f, 0.17f, 1),
            new Color(0.24f, 0.21f, 0.18f, 1),
    };

    private static final Color WALL_COLOR  = new Color(0.40f, 0.35f, 0.28f, 1);
    private static final Color WALL_DARK   = new Color(0.30f, 0.26f, 0.20f, 1);
    private static final Color WATER_COLOR = new Color(0.15f, 0.30f, 0.55f, 1);
    private static final Color GRASS_COLOR = new Color(0.20f, 0.40f, 0.15f, 1);

    public GameMap() {

        widthTiles = Constants.MAP_WIDTH;
        heightTiles = Constants.MAP_HEIGHT;

        tiles = new int[widthTiles][heightTiles];

        generate();
    }

    // ─────────────────────────────────────────────────────────────
    // GENERATION
    // ─────────────────────────────────────────────────────────────

    private void generate() {

        // borders = walls
        for (int x = 0; x < widthTiles; x++) {
            for (int y = 0; y < heightTiles; y++) {

                tiles[x][y] =
                        (x == 0 || y == 0 ||
                                x == widthTiles - 1 ||
                                y == heightTiles - 1)
                                ? 1
                                : 0;
            }
        }

        // wall rooms
        for (int i = 0; i < 30; i++) {

            int rx = rng.nextInt(widthTiles - 14) + 6;
            int ry = rng.nextInt(heightTiles - 10) + 4;

            int rw = rng.nextInt(6) + 2;
            int rh = rng.nextInt(4) + 2;

            int door = rng.nextInt(4);

            for (int x = rx; x < rx + rw && x < widthTiles - 1; x++) {
                for (int y = ry; y < ry + rh && y < heightTiles - 1; y++) {

                    boolean isDoor =
                            (door == 0 && x == rx + rw / 2 && y == ry) ||
                                    (door == 1 && x == rx + rw / 2 && y == ry + rh - 1) ||
                                    (door == 2 && y == ry + rh / 2 && x == rx) ||
                                    (door == 3 && y == ry + rh / 2 && x == rx + rw - 1);

                    if (!isDoor) {
                        tiles[x][y] = 1;
                    }
                }
            }
        }

        // water pools (blocked terrain)
        for (int i = 0; i < 8; i++) {

            int cx = rng.nextInt(widthTiles - 8) + 4;
            int cy = rng.nextInt(heightTiles - 6) + 3;
            int r  = rng.nextInt(3) + 1;

            for (int dx = -r; dx <= r; dx++) {
                for (int dy = -r; dy <= r; dy++) {

                    if (dx * dx + dy * dy <= r * r) {

                        int x = cx + dx;
                        int y = cy + dy;

                        if (inBounds(x, y) && tiles[x][y] == 0) {
                            tiles[x][y] = 2;
                        }
                    }
                }
            }
        }

        // grass
        for (int i = 0; i < 60; i++) {

            int x = rng.nextInt(widthTiles - 2) + 1;
            int y = rng.nextInt(heightTiles - 2) + 1;

            if (tiles[x][y] == 0) {
                tiles[x][y] = 3;
            }
        }

        // clear spawn
        int cx = widthTiles / 2;
        int cy = heightTiles / 2;

        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -3; dy <= 3; dy++) {
                tiles[cx + dx][cy + dy] = 0;
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // RENDER
    // ─────────────────────────────────────────────────────────────

    public void render(ShapeRenderer sr, OrthographicCamera cam) {

        int ts = Constants.TILE_SIZE;

        int x0 = Math.max(0,
                (int)((cam.position.x - cam.viewportWidth / 2) / ts) - 1);

        int y0 = Math.max(0,
                (int)((cam.position.y - cam.viewportHeight / 2) / ts) - 1);

        int x1 = Math.min(widthTiles,
                (int)((cam.position.x + cam.viewportWidth / 2) / ts) + 2);

        int y1 = Math.min(heightTiles,
                (int)((cam.position.y + cam.viewportHeight / 2) / ts) + 2);

        for (int x = x0; x < x1; x++) {
            for (int y = y0; y < y1; y++) {

                float px = x * ts;
                float py = y * ts;

                switch (tiles[x][y]) {

                    case 0:
                        sr.setColor(FLOOR_COLORS[(x + y) % FLOOR_COLORS.length]);
                        sr.rect(px, py, ts, ts);
                        break;

                    case 1:
                        sr.setColor(WALL_COLOR);
                        sr.rect(px, py, ts, ts);

                        sr.setColor(WALL_DARK);
                        sr.rect(px, py, ts, 3);
                        sr.rect(px, py, 3, ts);
                        break;

                    case 2:
                        sr.setColor(WATER_COLOR);
                        sr.rect(px, py, ts, ts);
                        break;

                    case 3:
                        sr.setColor(FLOOR_COLORS[0]);
                        sr.rect(px, py, ts, ts);

                        sr.setColor(GRASS_COLOR);
                        sr.rect(px + 4, py + 4, ts - 8, ts - 8);
                        break;
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // COLLISION
    // ─────────────────────────────────────────────────────────────

    /** Player / zombies: walls + water block movement */
    public boolean isBlocked(float px, float py) {

        int x = (int)(px / Constants.TILE_SIZE);
        int y = (int)(py / Constants.TILE_SIZE);

        if (!inBounds(x, y)) return true;

        int t = tiles[x][y];

        return t == 1 || t == 2;
    }

    /** Bullets: only walls block */
    public boolean blocksBullets(float px, float py) {

        int x = (int)(px / Constants.TILE_SIZE);
        int y = (int)(py / Constants.TILE_SIZE);

        if (!inBounds(x, y)) return true;

        return tiles[x][y] == 1;
    }

    // ─────────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────────

    private boolean inBounds(int x, int y) {

        return x >= 0 &&
                y >= 0 &&
                x < widthTiles &&
                y < heightTiles;
    }

    // ─────────────────────────────────────────────────────────────
    // ACCESSORS
    // ─────────────────────────────────────────────────────────────

    public float getPixelWidth() {
        return widthTiles * Constants.TILE_SIZE;
    }

    public float getPixelHeight() {
        return heightTiles * Constants.TILE_SIZE;
    }

    public float getSpawnX() {
        return getPixelWidth() / 2f;
    }

    public float getSpawnY() {
        return getPixelHeight() / 2f;
    }
}