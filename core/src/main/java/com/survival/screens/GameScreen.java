package com.survival.screens;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.utils.viewport.*;
import com.survival.SurvivalGame;
import com.survival.entities.Player;
import com.survival.lib.base.Actor;
import com.survival.lib.base.Intent;
import com.survival.lib.base.Message;
import com.survival.managers.WaveManager;
import com.survival.map.GameMap;
import com.survival.ui.HUD;

import java.util.*;

public class GameScreen implements Screen {

    private final SurvivalGame game;
    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final GameMap map;
    private final WaveManager waveManager;
    private final HUD hud;

    private final List<Actor> actors = new ArrayList<>();
    private final List<Actor> pendingAdds = new ArrayList<>();
    private final List<Actor> pendingRemoves = new ArrayList<>();

    private final Map<Actor, Rectangle> collisionShapes = new HashMap<>();
    private final Set<ActorPair> activeCollisions = new HashSet<>();

    private boolean paused = false;

    public GameScreen(SurvivalGame game) {
        this.game = game;

        camera = new OrthographicCamera();
        viewport = new FitViewport(
                SurvivalGame.VIRTUAL_WIDTH,
                SurvivalGame.VIRTUAL_HEIGHT,
                camera
        );

        map = new GameMap();

        waveManager = new WaveManager();
        waveManager.setMap(map);
        waveManager.setActors(actors);
        pendingAdds.add(waveManager);
        waveManager.onSpawned(0, 0);

        hud = new HUD(game.batch, waveManager);
    }

    @Override
    public void show() {
        paused = false;
    }

    @Override
    public void render(float delta) {
        clearScreen();
        handlePauseInput();

        if (!paused) {
            processPendingActors();

            // Check game over before continuing
            if (waveManager.isGameOver()) {
                Actor controlled = findControlledActor();
                int kills = controlled instanceof Player ? ((Player) controlled).getKills() : 0;
                game.setScreen(new GameOverScreen(game, waveManager.getCurrentWave(), kills));
                return;
            }

            collectAllIntents(delta);
            processCollisions();
        }

        updateCamera();
        draw();

        Actor controlled = findControlledActor();
        if (controlled != null) {
            hud.setControlledActor(controlled);
        }
        hud.render(delta);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
        hud.resize(width, height);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() {
        hud.dispose();
    }

    // ─────────────────────────────────────────────
    // INPUT
    // ─────────────────────────────────────────────

    private void handlePauseInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            paused = !paused;
        }
    }

    // ─────────────────────────────────────────────
    // INTENT PROCESSING
    // ─────────────────────────────────────────────

    private void collectAllIntents(float delta) {
        for (Actor actor : actors) {
            actor.update(delta);
            Intent intent = actor.getPendingIntent();

            if (intent != null) {
                processIntent(actor, intent);
            }

            Rectangle shape = actor.getCollisionShape();
            if (shape != null) {
                collisionShapes.put(actor, shape);
            } else {
                collisionShapes.remove(actor);
            }
        }
    }

    private void processIntent(Actor requester, Intent intent) {
        if (intent instanceof Intent.Spawn) {
            Intent.Spawn spawn = (Intent.Spawn) intent;
            try {
                Class<?> clazz = Class.forName(spawn.type);
                Actor actor = (Actor) clazz.getDeclaredConstructor().newInstance();
                handleSpawnIntent(actor, spawn, requester);
            } catch (Exception e) {
                System.err.println("Failed to create: " + spawn.type);
                e.printStackTrace();
            }
        } else if (intent instanceof Intent.Die) {
            handleDieIntent(requester);
        } else if (intent instanceof Intent.Move) {
            handleMoveIntent(requester, (Intent.Move) intent);
        } else if (intent instanceof Intent.RegisterCollision) {
            handleCollisionRegistration(requester, (Intent.RegisterCollision) intent);
        }
    }

    private void handleSpawnIntent(Actor actor, Intent.Spawn intent, Actor requester) {
        float x = intent.x;
        float y = intent.y;

        if (!map.isBlocked(x, y)) {
            addActor(actor, x, y);
        } else {
            float[] validPos = findValidSpawnPosition(x, y);
            if (validPos != null) {
                addActor(actor, validPos[0], validPos[1]);
            }
        }

        if (actor instanceof Player) {
            ((Player) actor).setCamera(camera);
        }

        if (intent.data != null && intent.data instanceof float[]) {
            actor.handleMessage(new Message("set_direction", null, intent.data));
            actor.handleMessage(new Message("set_creator", requester));
        }
        if (requester != null) {
            requester.handleMessage(new Message("item_spawned", actor));
        }
    }

    private void addActor(Actor actor, float x, float y) {
        pendingAdds.add(actor);
        actor.onSpawned(x, y);

        if (actor.isControlled()) {
            waveManager.handleMessage(new Message("controlled_actor", actor));
        }
    }

    private float[] findValidSpawnPosition(float preferredX, float preferredY) {
        for (int radius = 32; radius <= 256; radius += 32) {
            for (int angle = 0; angle < 360; angle += 45) {
                float rad = (float) Math.toRadians(angle);
                float tryX = preferredX + (float) Math.cos(rad) * radius;
                float tryY = preferredY + (float) Math.sin(rad) * radius;

                tryX = Math.max(32, Math.min(tryX, map.getPixelWidth() - 32));
                tryY = Math.max(32, Math.min(tryY, map.getPixelHeight() - 32));

                if (!map.isBlocked(tryX, tryY)) {
                    return new float[]{tryX, tryY};
                }
            }
        }
        return null;
    }

    private void handleDieIntent(Actor actor) {
        if (actors.contains(actor) && !pendingRemoves.contains(actor)) {
            pendingRemoves.add(actor);
            collisionShapes.remove(actor);

            // Notify wave manager
            waveManager.handleMessage(new Message("actor_died", actor));

            // Update player kills
            Actor controlled = findControlledActor();
            if (controlled instanceof Player && actor != controlled) {
                String name = actor.getClass().getSimpleName();
                if (name.equals("Zombie") || name.equals("Boss")) {
                    ((Player) controlled).addKill();
                }
            }
        }
    }

    private void handleMoveIntent(Actor actor, Intent.Move intent) {
        float newX = actor.getX() + intent.deltaX;
        float newY = actor.getY() + intent.deltaY;

        if (!map.isBlocked(newX, newY)) {
            actor.onMoved(newX, newY);
        }
    }

    private void handleCollisionRegistration(Actor actor, Intent.RegisterCollision intent) {
        collisionShapes.put(actor, intent.shape);
    }

    private void processPendingActors() {
        actors.addAll(pendingAdds);
        pendingAdds.clear();
        actors.removeAll(pendingRemoves);
        pendingRemoves.clear();
    }

    // ─────────────────────────────────────────────
    // COLLISION DETECTION
    // ─────────────────────────────────────────────

    private void processCollisions() {
        List<Actor> actorList = new ArrayList<>(actors);
        Set<ActorPair> currentCollisions = new HashSet<>();

        for (int i = 0; i < actorList.size(); i++) {
            for (int j = i + 1; j < actorList.size(); j++) {
                Actor a = actorList.get(i);
                Actor b = actorList.get(j);

                Rectangle shapeA = collisionShapes.get(a);
                Rectangle shapeB = collisionShapes.get(b);

                if (shapeA != null && shapeB != null && shapeA.overlaps(shapeB)) {
                    ActorPair pair = new ActorPair(a, b);
                    currentCollisions.add(pair);

                    if (!activeCollisions.contains(pair)) {
                        a.handleMessage(new Message("collision_start", b));
                        b.handleMessage(new Message("collision_start", a));
                    }
                }
            }
        }

        for (ActorPair pair : activeCollisions) {
            if (!currentCollisions.contains(pair)) {
                pair.a.handleMessage(new Message("collision_end", pair.b));
                pair.b.handleMessage(new Message("collision_end", pair.a));
            }
        }

        activeCollisions.clear();
        activeCollisions.addAll(currentCollisions);
    }

    // ─────────────────────────────────────────────
    // CAMERA
    // ─────────────────────────────────────────────

    private void updateCamera() {
        Actor controlled = findControlledActor();
        if (controlled == null) return;

        float cameraX = clamp(
                controlled.getX(),
                SurvivalGame.VIRTUAL_WIDTH / 2f,
                map.getPixelWidth() - SurvivalGame.VIRTUAL_WIDTH / 2f
        );
        float cameraY = clamp(
                controlled.getY(),
                SurvivalGame.VIRTUAL_HEIGHT / 2f,
                map.getPixelHeight() - SurvivalGame.VIRTUAL_HEIGHT / 2f
        );

        camera.position.set(cameraX, cameraY, 0);
        camera.update();
    }

    private Actor findControlledActor() {
        for (Actor actor : actors) {
            if (actor.isControlled()) return actor;
        }
        return null;
    }

    private float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(value, max));
    }

    // ─────────────────────────────────────────────
    // RENDERING
    // ─────────────────────────────────────────────

    private void clearScreen() {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    }

    private void draw() {
        game.shapeRenderer.setProjectionMatrix(camera.combined);
        game.batch.setProjectionMatrix(camera.combined);

        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        map.render(game.shapeRenderer, camera);
        for (Actor actor : actors) {
            actor.render(game.shapeRenderer);
        }

        game.shapeRenderer.end();
    }

    // ─────────────────────────────────────────────
    // HELPER CLASS
    // ─────────────────────────────────────────────

    private static class ActorPair {
        final Actor a, b;

        ActorPair(Actor a, Actor b) {
            if (a.hashCode() < b.hashCode()) {
                this.a = a;
                this.b = b;
            } else {
                this.a = b;
                this.b = a;
            }
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof ActorPair)) return false;
            ActorPair other = (ActorPair) o;
            return a == other.a && b == other.b;
        }

        @Override
        public int hashCode() {
            return Objects.hash(a, b);
        }
    }

    // ─────────────────────────────────────────────
    // PUBLIC
    // ─────────────────────────────────────────────

    public List<Actor> getActors() {
        return actors;
    }

    public GameMap getMap() {
        return map;
    }
}