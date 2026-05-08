package com.survival.managers;

import com.survival.entities.Player;
import com.survival.map.GameMap;
import java.util.Random;

public class SpawnManager {

    private static final int MAX_ATTEMPTS = 30;
    private static final float MIN_DISTANCE_FROM_PLAYER = 250f;
    private static final float EDGE_OFFSET = 32f;

    private final GameMap map;
    private final Player player;
    private final Random rng = new Random();

    public SpawnManager(GameMap map, Player player) {
        this.map = map;
        this.player = player;
    }

    public float[] findSpawnPosition() {
        float playerX = player.getX();
        float playerY = player.getY();
        float mapWidth = map.getPixelWidth();
        float mapHeight = map.getPixelHeight();

        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            float[] candidate = generateEdgePosition(mapWidth, mapHeight);
            if (isValidPosition(candidate, playerX, playerY)) {
                return candidate;
            }
        }

        return findFallbackPosition(mapWidth, mapHeight);
    }

    private float[] generateEdgePosition(float mapWidth, float mapHeight) {
        int edge = rng.nextInt(4);
        float x, y;

        switch (edge) {
            case 0: // Top
                x = rng.nextFloat() * mapWidth;
                y = EDGE_OFFSET;
                break;
            case 1: // Bottom
                x = rng.nextFloat() * mapWidth;
                y = mapHeight - EDGE_OFFSET;
                break;
            case 2: // Left
                x = EDGE_OFFSET;
                y = rng.nextFloat() * mapHeight;
                break;
            default: // Right
                x = mapWidth - EDGE_OFFSET;
                y = rng.nextFloat() * mapHeight;
                break;
        }

        return new float[]{x, y};
    }

    private boolean isValidPosition(float[] pos, float playerX, float playerY) {
        if (map.isBlocked(pos[0], pos[1])) return false;

        float dx = pos[0] - playerX;
        float dy = pos[1] - playerY;
        return (dx * dx + dy * dy) >= MIN_DISTANCE_FROM_PLAYER * MIN_DISTANCE_FROM_PLAYER;
    }

    private float[] findFallbackPosition(float mapWidth, float mapHeight) {
        float[][] fallbacks = {
                {64, 64},
                {mapWidth - 64, 64},
                {64, mapHeight - 64},
                {mapWidth - 64, mapHeight - 64}
        };

        for (float[] pos : fallbacks) {
            if (!map.isBlocked(pos[0], pos[1])) return pos;
        }

        return new float[]{64, 64};
    }
}