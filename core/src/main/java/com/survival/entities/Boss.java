package com.survival.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.survival.Constants;
import com.survival.lib.base.Actor;
import com.survival.lib.base.Message;
import com.survival.lib.entity.Entity;

public class Boss extends Entity {

    private float attackCooldown;
    private float shootCooldown;

    private float pulseTimer;

    private boolean enraged = false;

    private float targetX, targetY;
    private boolean hasTarget = false;

    private final GlyphLayout layout = new GlyphLayout();

    public Boss() {
        super(
                Constants.BOSS_SIZE,
                Constants.BOSS_SPEED,
                Constants.BOSS_HEALTH
        );
    }

    // ─────────────────────────────
    // SETUP
    // ─────────────────────────────

    @Override
    protected void setup() {
        // Boss is ready
    }

    // ─────────────────────────────
    // UPDATE - AI logic only
    // ─────────────────────────────

    @Override
    public void update(float delta) {
        if (dead) return;

        pulseTimer += delta;

        // Enrage check
        if (!enraged && health < maxHealth * 0.5f) {
            enraged = true;
        }

        // Move toward target if we have one
        if (hasTarget) {
            float dx = targetX - x;
            float dy = targetY - y;
            float dist = (float) Math.sqrt(dx * dx + dy * dy);

            if (dist > Constants.BOSS_ATTACK_RANGE) {
                float moveX = dx / dist;
                float moveY = dy / dist;
                wantToMoveDirection(moveX, moveY, delta);
            }
        }

        // Cooldowns
        if (attackCooldown > 0) attackCooldown -= delta;
        if (shootCooldown > 0) shootCooldown -= delta;
    }

    // ─────────────────────────────
    // MESSAGES
    // ─────────────────────────────

    @Override
    public void handleMessage(Message message) {
        switch (message.type) {
            case "player_position":
                if (message.sender != null) {
                    targetX = message.sender.getX();
                    targetY = message.sender.getY();
                    hasTarget = true;
                }
                break;
            case "collision_start":
                startAttacking(message.sender);
                break;
            case "collision_end":
                stopAttacking();
                break;
            default:
                super.handleMessage(message);
        }
    }

    private void startAttacking(Actor other) {
        if (attackCooldown <= 0) {
            attackCooldown = enraged
                    ? Constants.BOSS_ATTACK_CD * 0.6f
                    : Constants.BOSS_ATTACK_CD;
            Message damageMsg = new Message("damage", this);
            other.handleMessage(damageMsg);
        }
    }

    private void stopAttacking() {
        // Boss doesn't need to track attacking state
    }



    // ─────────────────────────────
    // COMBAT
    // ─────────────────────────────

    public Bullet tryShoot() {
        if (dead || shootCooldown > 0 || !hasTarget) return null;

        shootCooldown = enraged
                ? Constants.BOSS_SHOOT_CD * 0.5f
                : Constants.BOSS_SHOOT_CD;

        float dx = targetX - x;
        float dy = targetY - y;
        Vector2 dir = new Vector2(dx, dy).nor();

        Bullet bullet = new Bullet();
        bullet.receiveMessage(new Message("set_direction", null, new float[]{dir.x, dir.y}));
        bullet.receiveMessage(new Message("set_enemy", null));
        return bullet;
    }

    // ─────────────────────────────
    // HEALTH
    // ─────────────────────────────

    @Override
    public void takeDamage(float amount) {
        super.takeDamage(amount);

        if (!enraged && health < maxHealth * 0.5f) {
            enraged = true;
        }
    }

    // ─────────────────────────────
    // RENDERING
    // ─────────────────────────────

    @Override
    public void render(ShapeRenderer sr) {
        if (dead) return;

        float pulse = 1f + 0.08f * (float) Math.sin(pulseTimer * 4);
        float radius = (size / 2f) * pulse;

        // Aura
        sr.setColor(enraged
                ? new Color(1f, 0.3f, 0f, 0.5f)
                : new Color(0.8f, 0f, 0.8f, 0.5f));
        sr.circle(x, y, radius + 8);

        // Body
        sr.setColor(enraged ? Color.RED : new Color(0.7f, 0f, 0.7f, 1f));
        sr.circle(x, y, radius);

        // Horns
        sr.setColor(Color.DARK_GRAY);
        sr.triangle(x - 12, y + radius - 4,
                x - 20, y + radius + 18,
                x - 4, y + radius + 4);
        sr.triangle(x + 12, y + radius - 4,
                x + 20, y + radius + 18,
                x + 4, y + radius + 4);

        // Eyes
        sr.setColor(Color.YELLOW);
        sr.circle(x - 10, y + 6, 6);
        sr.circle(x + 10, y + 6, 6);
        sr.setColor(Color.BLACK);
        sr.circle(x - 10, y + 6, 3);
        sr.circle(x + 10, y + 6, 3);
        renderHealthBar(sr);
    }

    public void renderHealthBar(ShapeRenderer sr) {
        if (dead) return;

        float barW = 120;
        float barH = 10;
        float bx = x - barW / 2;
        float by = y + size / 2 + 6;

        sr.setColor(0.2f, 0f, 0f, 1f);
        sr.rect(bx, by, barW, barH);
        sr.setColor(enraged ? Color.RED : new Color(0.9f, 0.2f, 0.9f, 1f));
        sr.rect(bx, by, barW * (health / maxHealth), barH);
    }

    public void renderLabel(SpriteBatch batch, BitmapFont font) {
        if (dead) return;

        font.getData().setScale(1.2f);
        font.setColor(Color.YELLOW);

        String label = enraged ? "★ BOSS [ENRAGED] ★" : "★ BOSS ★";
        layout.setText(font, label);

        font.draw(batch, label,
                x - layout.width / 2,
                y + size / 2 + 22);

        font.getData().setScale(1.5f);
        font.setColor(Color.WHITE);
    }

    // ─────────────────────────────
    // GETTERS
    // ─────────────────────────────

    public boolean isEnraged() { return enraged; }

    @Override
    public float getDamage() {
        return Constants.BOSS_DAMAGE;
    }
}