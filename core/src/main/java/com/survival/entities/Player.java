package com.survival.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.survival.Constants;
import com.survival.lib.base.Actor;
import com.survival.lib.base.Intent;
import com.survival.lib.base.Message;
import com.survival.lib.entity.Entity;
import com.survival.lib.item.GunBase;
import com.survival.lib.item.Item;

public class Player extends Entity {

    private OrthographicCamera camera;

    private int ammo;
    private int maxAmmo;
    private int kills;

    private float invincibleTimer;

    private float aimX, aimY;

    private GunBase equippedGun;
    private Item nearbyItem;
    private String lastPickupType;

    public Player() {
        super(
                Constants.PLAYER_SIZE,
                Constants.PLAYER_SPEED,
                Constants.PLAYER_MAX_HEALTH
        );

        this.ammo = 100;
        this.maxAmmo = 200;
    }

    @Override
    protected void setup() {
        setControlled(true);
        sendIntent(new Intent.Spawn(x, y, "com.survival.items.Pistol"));
    }

    public void setCamera(OrthographicCamera camera) {
        this.camera = camera;
    }

    public void equipGun(GunBase gun) {
        this.equippedGun = gun;
        gun.equip();
    }

    public GunBase getEquippedGun() {
        return equippedGun;
    }

    @Override
    public void update(float delta) {
        if (dead) return;

        if (invincibleTimer > 0) invincibleTimer -= delta;

        // Movement
        float moveX = 0, moveY = 0;
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) moveY = 1;
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) moveY = -1;
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) moveX = -1;
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) moveX = 1;

        if (moveX != 0 || moveY != 0) {
            float len = (float) Math.sqrt(moveX * moveX + moveY * moveY);
            moveX /= len;
            moveY /= len;
            wantToMoveDirection(moveX, moveY, delta);
        }

        // Reload
        if (Gdx.input.isKeyJustPressed(Input.Keys.R) && equippedGun != null) {
            Message reloadMsg = new Message("reload", this);
            reloadMsg.data = ammo;
            equippedGun.handleMessage(reloadMsg);
        }

        // Pickup nearby item
        if (Gdx.input.isKeyJustPressed(Input.Keys.F) && nearbyItem != null) {
            nearbyItem.handleMessage(new Message("pickup_request", this));
            nearbyItem = null;
        }

        // Aim
        if (camera != null) {
            Vector3 mouse = camera.unproject(
                    new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0)
            );
            aimX = mouse.x;
            aimY = mouse.y;
        }

        // Update gun position
        if (equippedGun != null) {
            equippedGun.update(delta);

            float dx = aimX - x;
            float dy = aimY - y;
            float len = (float) Math.sqrt(dx * dx + dy * dy);
            if (len > 0) {
                dx /= len;
                dy /= len;
            }

            float gunOffset = size / 2 + 6;
            equippedGun.onMoved(x + dx * gunOffset, y + dy * gunOffset);
        }

        // Shoot
        if (Gdx.input.isButtonPressed(Input.Buttons.LEFT) && equippedGun != null) {
            float dx = aimX - x;
            float dy = aimY - y;
            float len = (float) Math.sqrt(dx * dx + dy * dy);
            if (len > 0) {
                dx /= len;
                dy /= len;
            }

            Message fireMsg = new Message("fire", this);
            fireMsg.data = new float[]{dx, dy};
            equippedGun.handleMessage(fireMsg);
        }
    }

    @Override
    public void handleMessage(Message message) {
        switch (message.type) {
            case "damage":
                if (message.data instanceof Float) {
                    takeDamage((Float) message.data);
                }
                break;
            case "item_spawned":
                if (message.sender instanceof GunBase && equippedGun == null) {
                    equipGun((GunBase) message.sender);
                }
                break;
            case "ammo_used":
                if (message.data instanceof Integer) {
                    ammo -= (Integer) message.data;
                }
                break;
            case "can_pickup":
                if (message.sender instanceof Item) {
                    nearbyItem = (Item) message.sender;
                }
                break;
            case "cannot_pickup":
                nearbyItem = null;
                break;
            case "pickup":
                if (message.data instanceof String) {
                    lastPickupType = (String) message.data;
                }
                break;
            case "pickup_value":
                if (message.data instanceof Float) {
                    applyPickup(lastPickupType, (Float) message.data);
                }
                break;
            default:
                super.handleMessage(message);
        }
    }

    private void applyPickup(String type, float value) {
        switch (type) {
            case "health":
                heal(value);
                break;
            case "ammo":
                addAmmo((int) value);
                break;
        }
    }

    @Override
    public void takeDamage(float amount) {
        if (invincibleTimer > 0 || dead) return;
        super.takeDamage(amount);
        invincibleTimer = 0.3f;
    }

    public void heal(float amount) {
        health = Math.min(maxHealth, health + amount);
    }

    public void addAmmo(int amount) {
        ammo = Math.min(maxAmmo, ammo + amount);
    }

    public void addKill() {
        kills++;
    }

    @Override
    public void render(ShapeRenderer sr) {
        if (dead) return;

        float blink = (invincibleTimer > 0 && ((int) (invincibleTimer * 8) % 2 == 0))
                ? 0.4f : 1f;

        sr.setColor(0.2f, 0.6f, 1f, blink);
        sr.circle(x, y, size / 2f);

        sr.setColor(Color.WHITE);
        sr.circle(x + 5, y + 4, 4);
        sr.setColor(Color.BLACK);
        sr.circle(x + 6, y + 4, 2);

        float barW = 40;
        float barH = 6;
        float bx = x - barW / 2f;
        float by = y + size / 2f + 4;

        sr.setColor(0.3f, 0f, 0f, 1);
        sr.rect(bx, by, barW, barH);
        sr.setColor(0.1f, 0.9f, 0.1f, 1);
        sr.rect(bx, by, barW * (health / maxHealth), barH);
    }

    public int getAmmo() { return ammo; }
    public int getMaxAmmo() { return maxAmmo; }
    public int getKills() { return kills; }

    @Override
    public float getDamage() {
        return Constants.PLAYER_DAMAGE;
    }
}