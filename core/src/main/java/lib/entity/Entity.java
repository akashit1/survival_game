package com.survival.lib.entity;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.survival.lib.base.Actor;
import com.survival.lib.base.Message;

public abstract class Entity extends Actor {

    protected float size;
    protected float speed;

    protected float health;
    protected float maxHealth;

    protected boolean dead;

    protected final Rectangle bounds;

    public Entity(float size, float speed, float maxHealth) {
        this.size = size;
        this.speed = speed;
        this.health = maxHealth;
        this.maxHealth = maxHealth;

        this.bounds = new Rectangle(0, 0, size, size);
    }

    // ─────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────

    @Override
    public void onSpawned(float x, float y) {
        super.onSpawned(x, y);
        updateBounds();
    }

    @Override
    public void onMoved(float newX, float newY) {
        super.onMoved(newX, newY);
        updateBounds();
    }

    // ─────────────────────────────
    // MOVEMENT INTENTS
    // ─────────────────────────────

    public void wantToMoveDirection(float dx, float dy, float delta) {
        float moveX = dx * speed * delta;
        float moveY = dy * speed * delta;
        wantToMove(moveX, moveY);
    }

    // ─────────────────────────────
    // HEALTH
    // ─────────────────────────────

    public void takeDamage(float amount) {
        if (dead) return;

        health -= amount;

        if (health <= 0) {
            health = 0;
            dead = true;
            wantToDie();
        }
    }

    // ─────────────────────────────
    // MESSAGES
    // ─────────────────────────────

    @Override
    public void handleMessage(Message message) {
        if (message.type.equals("damage")) {
            if (message.sender instanceof Entity) {
                Entity attacker = (Entity) message.sender;
                takeDamage(attacker.getDamage());
            }
        }
    }

    // ─────────────────────────────
    // COLLISION
    // ─────────────────────────────

    @Override
    public Rectangle getCollisionShape() {
        return bounds;
    }

    protected void updateBounds() {
        bounds.setPosition(x - size / 2f, y - size / 2f);
    }

    // ─────────────────────────────
    // RENDERING
    // ─────────────────────────────

    @Override
    public abstract void render(ShapeRenderer renderer);

    // ─────────────────────────────
    // DAMAGE
    // ─────────────────────────────

    public float getDamage() {
        return 0f;
    }

    // ─────────────────────────────
    // GETTERS
    // ─────────────────────────────

    public float getHealth() { return health; }
    public float getMaxHealth() { return maxHealth; }
    public boolean isDead() { return dead; }
    public Rectangle getBounds() { return bounds; }
    public float getSize() { return size; }
    public float getSpeed() { return speed; }
}