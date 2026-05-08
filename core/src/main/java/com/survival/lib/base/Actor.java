package com.survival.lib.base;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.List;

public abstract class Actor {

    protected float x, y;
    protected boolean alive = false;
    protected boolean controlled = false;

    private Intent pendingIntent;
    private final List<Message> pendingMessages = new ArrayList<>();

    // ─────────────────────────────
    // LIFECYCLE - Called by GameScreen
    // ─────────────────────────────

    public void onSpawned(float x, float y) {
        this.x = x;
        this.y = y;
        this.alive = true;
        setup();
    }

    public void onMoved(float newX, float newY) {
        this.x = newX;
        this.y = newY;
    }

    // ─────────────────────────────
    // CONTROL - For input routing
    // ─────────────────────────────

    public void setControlled(boolean controlled) {
        this.controlled = controlled;
    }

    public boolean isControlled() {
        return controlled;
    }

    // ─────────────────────────────
    // INTENTS - Actor expresses what it wants
    // ─────────────────────────────

    public abstract void update(float delta);

    protected void sendIntent(Intent intent) {
        this.pendingIntent = intent;
    }

    public Intent getPendingIntent() {
        Intent intent = pendingIntent;
        pendingIntent = null;
        return intent;
    }

    public void wantToMove(float deltaX, float deltaY) {
        sendIntent(new Intent.Move(deltaX, deltaY));
    }

    public void wantToDie() {
        sendIntent(new Intent.Die());
    }

    public void wantToSpawn(float x, float y, String type) {
        sendIntent(new Intent.Spawn(x, y, type));
    }

    public void registerCollisionShape(Rectangle shape) {
        sendIntent(new Intent.RegisterCollision(shape));
    }

    // ─────────────────────────────
    // MESSAGES - Actor receives messages from others
    // ─────────────────────────────

    public void receiveMessage(Message message) {
        pendingMessages.add(message);
    }

    public List<Message> getPendingMessages() {
        return new ArrayList<>(pendingMessages);
    }

    public void handleMessage(Message message) {
        // Override in subclasses to respond to specific messages
        // Default: ignore messages you don't understand
    }

    // ─────────────────────────────
    // RENDERING - Actor draws itself
    // ─────────────────────────────

    public abstract void render(ShapeRenderer renderer);

    // ─────────────────────────────
    // COLLISION - Actor provides its shape
    // ─────────────────────────────

    public Rectangle getCollisionShape() {
        return null; // Override if actor should collide
    }

    // ─────────────────────────────
    // SETUP - Actor initializes itself after spawn
    // ─────────────────────────────

    protected void setup() {
        // Override in subclasses
    }
    // ─────────────────────────────
    // GETTERS
    // ─────────────────────────────

    public float getX() { return x; }
    public float getY() { return y; }
    public boolean isAlive() { return alive; }
}