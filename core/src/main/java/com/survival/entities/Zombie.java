package com.survival.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.survival.Constants;
import com.survival.lib.base.Actor;
import com.survival.lib.base.Message;
import com.survival.lib.entity.Entity;

public class Zombie extends Entity {

    public enum Type {
        NORMAL,
        FAST,
        TANK
    }

    protected float damage;
    protected float attackCooldown;
    protected boolean attacking = false;
    protected Actor attackTarget;

    protected Type type;

    private float targetX, targetY;
    private float jitterTimer;
    private float jitterX, jitterY;

    public Zombie() {
        super(
                Constants.ZOMBIE_SIZE,
                Constants.ZOMBIE_SPEED,
                Constants.ZOMBIE_HEALTH
        );

        this.type = Type.NORMAL;
        this.damage = Constants.ZOMBIE_DAMAGE;
        this.jitterTimer = MathUtils.random(0f, 2f);
    }

    @Override
    protected void setup() {
    }

    private void configureType(Type newType) {
        this.type = newType;

        switch (newType) {
            case FAST:
                this.size = Constants.ZOMBIE_SIZE - 4;
                this.speed = Constants.FAST_ZOMBIE_SPEED;
                this.maxHealth = Constants.FAST_ZOMBIE_HEALTH;
                this.health = Constants.FAST_ZOMBIE_HEALTH;
                this.damage = Constants.ZOMBIE_DAMAGE;
                break;
            case TANK:
                this.size = Constants.ZOMBIE_SIZE + 12;
                this.speed = Constants.TANK_ZOMBIE_SPEED;
                this.maxHealth = Constants.TANK_ZOMBIE_HEALTH;
                this.health = Constants.TANK_ZOMBIE_HEALTH;
                this.damage = Constants.TANK_ZOMBIE_DAMAGE;
                break;
            default:
                break;
        }
        updateBounds();
    }

    @Override
    public void update(float delta) {
        if (dead) return;

        jitterTimer -= delta;
        if (jitterTimer <= 0) {
            jitterX = MathUtils.random(-10f, 10f);
            jitterY = MathUtils.random(-10f, 10f);
            jitterTimer = MathUtils.random(0.5f, 1.0f);
        }

        // Move only if not attacking
        if (!attacking) {
            float dx = targetX + jitterX - x;
            float dy = targetY + jitterY - y;
            float dist = (float) Math.sqrt(dx * dx + dy * dy);

            if (dist > Constants.ZOMBIE_ATTACK_RANGE) {
                float moveX = dx / dist;
                float moveY = dy / dist;
                wantToMoveDirection(moveX, moveY, delta);
            }
        }

        // Attack repeatedly while colliding
        if (attacking && attackTarget != null) {
            attackCooldown -= delta;
            if (attackCooldown <= 0) {
                attackCooldown = Constants.ZOMBIE_ATTACK_CD;
                attackTarget.handleMessage(new Message("damage", this));
            }
        }
    }

    @Override
    public void handleMessage(Message message) {
        switch (message.type) {
            case "player_position":
                targetX = message.sender.getX();
                targetY = message.sender.getY();
                break;
            case "set_type":
                if (message.data instanceof String) {
                    configureType(Type.valueOf((String) message.data));
                }
                break;
            case "collision_start":
                startAttacking(message.sender);
                break;
            case "collision_end":
                stopAttacking();
                break;
            case "damage":
                if (message.data instanceof Float) {
                    takeDamage((Float) message.data);
                }
                break;
            default:
                super.handleMessage(message);
        }
    }

    private void startAttacking(Actor other) {
        attacking = true;
        attackTarget = other;
        attackCooldown = 0; // Attack immediately
    }

    private void stopAttacking() {
        attacking = false;
        attackTarget = null;
    }

    @Override
    public void render(ShapeRenderer sr) {
        if (dead) return;

        switch (type) {
            case FAST:
                sr.setColor(0.9f, 0.5f, 0.1f, 1f);
                break;
            case TANK:
                sr.setColor(0.5f, 0.2f, 0.8f, 1f);
                break;
            default:
                sr.setColor(0.2f, 0.7f, 0.2f, 1f);
                break;
        }

        sr.circle(x, y, size / 2f);
        sr.setColor(Color.RED);
        sr.circle(x + 3, y + 2, 3);
        renderHealthBar(sr);
    }

    public void renderHealthBar(ShapeRenderer sr) {
        if (dead) return;

        float barW = size + 6;
        float barH = 4;
        float bx = x - barW / 2f;
        float by = y + size / 2f + 3;

        sr.setColor(0.3f, 0f, 0f, 1f);
        sr.rect(bx, by, barW, barH);
        sr.setColor(0.8f, 0.2f, 0.2f, 1f);
        sr.rect(bx, by, barW * (health / maxHealth), barH);
    }

    public Type getType() { return type; }

    @Override
    public float getDamage() {
        return damage;
    }
}