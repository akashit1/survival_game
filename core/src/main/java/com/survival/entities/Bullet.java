package com.survival.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.survival.Constants;
import com.survival.lib.base.Actor;
import com.survival.lib.base.Message;
import com.survival.lib.entity.Entity;

public class Bullet extends Entity {

    private float dx, dy;
    private boolean enemyBullet;
    private float lifetime;
    private float damage;
    private Actor creator;

    public Bullet() {
        super(
                Constants.BULLET_SIZE,
                Constants.BULLET_SPEED,
                1
        );

        this.dx = 0;
        this.dy = 0;
        this.enemyBullet = false;
        this.lifetime = 3f;
        this.damage = Constants.PLAYER_BULLET_DAMAGE;
    }

    @Override
    protected void setup() {
    }

    @Override
    public void update(float delta) {
        if (dead) return;

        lifetime -= delta;
        if (lifetime <= 0) {
            wantToDie();
            return;
        }

        wantToMoveDirection(dx, dy, delta);
    }

    @Override
    public void handleMessage(Message message) {
        switch (message.type) {
            case "collision_start":
                // Don't hit the creator
                if (message.sender == creator) return;

                // Send damage to what we hit
                message.sender.handleMessage(new Message("damage", this));
                // Die on hit
                takeDamage(1);
                break;
            case "set_direction":
                if (message.data instanceof float[]) {
                    float[] dir = (float[]) message.data;
                    this.dx = dir[0];
                    this.dy = dir[1];
                }
                break;
            case "set_creator":
                this.creator = message.sender;
                break;
            case "set_enemy":
                this.enemyBullet = true;
                this.damage = Constants.ENEMY_BULLET_DAMAGE;
                break;
            default:
                super.handleMessage(message);
        }
    }

    @Override
    public void render(ShapeRenderer sr) {
        if (dead) return;

        Color color = enemyBullet ? Color.RED : Color.YELLOW;
        sr.setColor(color);
        sr.circle(x, y, size / 2f);
    }

    public boolean isEnemyBullet() {
        return enemyBullet;
    }

    @Override
    public float getDamage() {
        return damage;
    }
}