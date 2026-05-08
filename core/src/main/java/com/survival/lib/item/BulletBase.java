package com.survival.lib.item;

import com.badlogic.gdx.math.Rectangle;
import com.survival.lib.base.Actor;
import com.survival.lib.base.Message;

public abstract class BulletBase extends Item {

    protected float velocity;
    protected float lifetime;
    protected float damage;
    protected float damageMultiplier = 1.0f;
    protected float velocityX, velocityY;
    protected float prevX, prevY;
    protected float actualSpeed;
    protected float stuckTime = 0;
    protected boolean hasMoved = false;
    protected Actor creator;
    protected boolean dead;

    public BulletBase() {
        setParameters();
    }

    protected abstract void setParameters();

    public void setDamageMultiplier(float multiplier) {
        this.damageMultiplier = multiplier;
    }

    @Override
    public void onSpawned(float x, float y) {
        super.onSpawned(x, y);
        this.prevX = x;
        this.prevY = y;
        this.stuckTime = 0;
        this.hasMoved = false;
    }

    @Override
    public void update(float delta) {
        if (dead) return;

        lifetime -= delta;
        if (lifetime <= 0) {
            dead = true;
            wantToDie();
            return;
        }

        // Calculate actual speed from last frame
        float dx = x - prevX;
        float dy = y - prevY;
        actualSpeed = (float) Math.sqrt(dx * dx + dy * dy);

        if (actualSpeed > 1f) {
            hasMoved = true;
        }

        // Only check stuck after bullet has moved at least once
        if (hasMoved && (velocityX != 0 || velocityY != 0)) {
            if (actualSpeed < 5f) {
                stuckTime += delta;
                if (stuckTime > 0.2f) {
                    dead = true;
                    wantToDie();
                    return;
                }
            } else {
                stuckTime = 0;
            }
        }

        // Store position before moving
        prevX = x;
        prevY = y;

        float moveX = velocityX * delta;
        float moveY = velocityY * delta;
        wantToMove(moveX, moveY);
    }

    @Override
    public void handleMessage(Message message) {
        switch (message.type) {
            case "set_direction":
                if (message.data instanceof float[]) {
                    float[] dir = (float[]) message.data;
                    this.velocityX = dir[0] * velocity;
                    this.velocityY = dir[1] * velocity;
                }
                break;
            case "set_creator":
                this.creator = message.sender;
                break;
            case "set_damage_multiplier":
                if (message.data instanceof Float) {
                    this.damageMultiplier = (Float) message.data;
                }
                break;
            case "collision_start":
                if (message.sender != creator) {
                    Message damageMsg = new Message("damage", this);
                    damageMsg.data = getDamage();
                    message.sender.handleMessage(damageMsg);
                    dead = true;
                    wantToDie();
                }
                break;
        }
    }

    @Override
    public Rectangle getCollisionShape() {
        return new Rectangle(x - 4, y - 4, 8, 8);
    }

    public float getDamage() {
        return damage * damageMultiplier;
    }

    public boolean isDead() {
        return dead;
    }
}