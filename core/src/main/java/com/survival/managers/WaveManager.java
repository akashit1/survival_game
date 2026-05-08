package com.survival.managers;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.survival.Constants;
import com.survival.lib.base.Actor;
import com.survival.lib.base.Intent;
import com.survival.lib.base.Message;
import com.survival.map.GameMap;

import java.util.List;
import java.util.Random;

public class WaveManager extends Actor {

    private static final int MAX_WAVES = 20;
    private static final int SPAWN_ATTEMPTS = 30;
    private static final float MIN_SPAWN_DISTANCE = 250f;
    private static final float MIN_SPAWN_INTERVAL = 0.4f;
    private static final float BASE_SPAWN_INTERVAL = 1.8f;
    private static final float SPAWN_INTERVAL_DECREASE = 0.06f;

    private final Random rng = new Random();

    private GameMap map;
    private List<Actor> actors;
    private Actor controlledActor;

    private int currentWave = 0;
    private int enemiesSpawned = 0;
    private int enemiesKilled = 0;
    private int zombiesLeftToSpawn = 0;

    private float spawnTimer = 0f;
    private float waveTimer = 0f;

    private boolean waveActive = false;
    private boolean victory = false;
    private boolean gameOver = false;
    private boolean playerSpawned = false;
    private boolean bossSpawned = false;

    private float spawnInterval;

    public WaveManager() {
        setControlled(false);
    }

    public void setMap(GameMap map) {
        this.map = map;
    }

    public void setActors(List<Actor> actors) {
        this.actors = actors;
    }

    @Override
    protected void setup() {
        startWaveCountdown();
    }

    @Override
    public void update(float delta) {
        if (gameOver || victory) return;
        if (map == null) return;

        // Broadcast player position to all actors
        broadcastPlayerPosition();

        if (!playerSpawned) {
            spawnPlayer();
            return;
        }

        if (!waveActive) {
            updateCountdown(delta);
            return;
        }

        if (hasZombiesLeftToSpawn()) {
            updateSpawning(delta);
        }

        if (waveComplete()) {
            completeWave();
        }
    }

    private void broadcastPlayerPosition() {
        if (controlledActor != null && actors != null) {
            for (Actor actor : actors) {
                actor.handleMessage(new Message("player_position", controlledActor));
            }
        }
    }

    // ─────────────────────────────
    // MESSAGES
    // ─────────────────────────────

    @Override
    public void handleMessage(Message message) {
        switch (message.type) {
            case "actor_died":
                handleActorDeath(message.sender);
                break;
            case "controlled_actor":
                controlledActor = message.sender;
                break;
        }
    }

    private void handleActorDeath(Actor actor) {
        if (actor.isControlled()) {
            gameOver = true;
            return;
        }

        String name = actor.getClass().getSimpleName();
        if (name.equals("Zombie") || name.equals("Boss")) {
            enemiesKilled++;
            spawnLoot(actor.getX(), actor.getY(), name.equals("Boss"));
        }
    }
    private void spawnLoot(float x, float y, boolean isBoss) {
        if (isBoss) {
            // Boss drops guaranteed items
            sendIntent(new Intent.Spawn(x, y, "com.survival.items.Medkit"));
            sendIntent(new Intent.Spawn(x + 30, y, "com.survival.items.AmmoBox"));
            sendIntent(new Intent.Spawn(x - 30, y, "com.survival.items.AmmoBox"));
        } else if (Math.random() < 0.35f) {
            // 35% chance zombie drops something
            if (Math.random() < 0.5f) {
                sendIntent(new Intent.Spawn(x, y, "com.survival.items.Medkit"));
            } else {
                sendIntent(new Intent.Spawn(x, y, "com.survival.items.AmmoBox"));
            }
        }
    }

    // ─────────────────────────────
    // RENDERING
    // ─────────────────────────────

    @Override
    public void render(ShapeRenderer renderer) {
    }

    @Override
    public Rectangle getCollisionShape() {
        return null;
    }

    // ─────────────────────────────
    // SPAWNING
    // ─────────────────────────────

    private void spawnPlayer() {
        if (map == null) return;
        sendIntent(new Intent.Spawn(map.getSpawnX(), map.getSpawnY(), "com.survival.entities.Player"));
        playerSpawned = true;
    }

    private void requestZombieSpawn() {
        float[] pos = findSpawnPosition();
        if (pos == null) return;
        sendIntent(new Intent.Spawn(pos[0], pos[1], "com.survival.entities.Zombie"));
        enemiesSpawned++;
    }

    private void requestBossSpawn() {
        float[] pos = findSpawnPosition();
        if (pos == null) return;
        sendIntent(new Intent.Spawn(pos[0], pos[1], "com.survival.entities.Boss"));
        enemiesSpawned++;
        bossSpawned = true;
    }

    // ─────────────────────────────
    // SPAWN POSITION
    // ─────────────────────────────

    private float[] findSpawnPosition() {
        if (controlledActor == null) return null;

        float playerX = controlledActor.getX();
        float playerY = controlledActor.getY();
        float mapWidth = map.getPixelWidth();
        float mapHeight = map.getPixelHeight();

        for (int attempt = 0; attempt < SPAWN_ATTEMPTS; attempt++) {
            float[] candidate = generateEdgePosition(mapWidth, mapHeight);
            if (isValidSpawnPosition(candidate, playerX, playerY)) {
                return candidate;
            }
        }

        return findFallbackPosition(mapWidth, mapHeight, playerX, playerY);
    }

    private float[] generateEdgePosition(float mapWidth, float mapHeight) {
        int edge = rng.nextInt(4);
        float x = 0, y = 0;

        switch (edge) {
            case 0:
                x = rng.nextFloat() * mapWidth;
                y = 32;
                break;
            case 1:
                x = rng.nextFloat() * mapWidth;
                y = mapHeight - 32;
                break;
            case 2:
                x = 32;
                y = rng.nextFloat() * mapHeight;
                break;
            case 3:
                x = mapWidth - 32;
                y = rng.nextFloat() * mapHeight;
                break;
        }

        return new float[]{x, y};
    }

    private boolean isValidSpawnPosition(float[] position, float playerX, float playerY) {
        float dx = position[0] - playerX;
        float dy = position[1] - playerY;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        return distance >= MIN_SPAWN_DISTANCE;
    }

    private float[] findFallbackPosition(float mapWidth, float mapHeight, float playerX, float playerY) {
        float[][] fallbacks = {
                {64, 64},
                {mapWidth - 64, 64},
                {64, mapHeight - 64},
                {mapWidth - 64, mapHeight - 64},
                {mapWidth / 2, 64},
                {mapWidth / 2, mapHeight - 64}
        };

        for (float[] pos : fallbacks) {
            float dx = pos[0] - playerX;
            float dy = pos[1] - playerY;
            if ((dx * dx + dy * dy) >= MIN_SPAWN_DISTANCE * MIN_SPAWN_DISTANCE) {
                return pos;
            }
        }

        return new float[]{64, 64};
    }

    // ─────────────────────────────
    // WAVE STATE MACHINE
    // ─────────────────────────────

    private void startWaveCountdown() {
        waveTimer = Constants.WAVE_DELAY;
        waveActive = false;
    }

    private void beginWave() {
        currentWave++;
        waveActive = true;
        bossSpawned = false;

        zombiesLeftToSpawn = calculateZombiesForWave(currentWave);
        spawnInterval = calculateSpawnInterval(currentWave);
        spawnTimer = 0f;

        if (isBossWave()) {
            requestBossSpawn();
        }
    }

    private void completeWave() {
        waveActive = false;
        enemiesSpawned = 0;
        enemiesKilled = 0;

        if (hasReachedMaxWaves()) {
            victory = true;
        } else {
            startWaveCountdown();
        }
    }

    private void updateCountdown(float delta) {
        waveTimer -= delta;
        if (waveTimer <= 0 && !hasReachedMaxWaves()) {
            beginWave();
        }
    }

    private void updateSpawning(float delta) {
        spawnTimer -= delta;
        if (spawnTimer <= 0) {
            requestZombieSpawn();
            zombiesLeftToSpawn--;
            spawnTimer = spawnInterval;
        }
    }

    // ─────────────────────────────
    // WAVE CALCULATIONS
    // ─────────────────────────────

    private int calculateZombiesForWave(int wave) {
        return Math.min(60, 8 + wave * 3);
    }

    private float calculateSpawnInterval(int wave) {
        return Math.max(MIN_SPAWN_INTERVAL, BASE_SPAWN_INTERVAL - wave * SPAWN_INTERVAL_DECREASE);
    }

    private boolean isBossWave() {
        return currentWave % Constants.BOSS_WAVE_INTERVAL == 0;
    }

    // ─────────────────────────────
    // STATE CHECKS
    // ─────────────────────────────

    private boolean hasReachedMaxWaves() {
        return currentWave >= MAX_WAVES;
    }

    private boolean hasZombiesLeftToSpawn() {
        return zombiesLeftToSpawn > 0;
    }

    private boolean waveComplete() {
        return zombiesLeftToSpawn <= 0 && enemiesSpawned == enemiesKilled;
    }

    // ─────────────────────────────
    // GETTERS
    // ─────────────────────────────

    public int getCurrentWave() { return currentWave; }
    public int getMaxWaves() { return MAX_WAVES; }
    public boolean isWaveActive() { return waveActive; }
    public float getWaveTimer() { return waveTimer; }
    public int getZombiesLeft() { return zombiesLeftToSpawn; }
    public boolean isVictory() { return victory; }
    public boolean isGameOver() { return gameOver; }
}