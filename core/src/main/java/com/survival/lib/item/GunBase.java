package com.survival.lib.item;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.survival.lib.base.Intent;
import com.survival.lib.base.Message;

public abstract class GunBase extends Item {

    protected int magazineAmmo;
    protected int maxMagazine;
    protected float fireRate;
    protected float damageMultiplier;
    protected float fireCooldown;
    protected String bulletClassName;

    public GunBase() {
        setParameters();
        this.magazineAmmo = maxMagazine;
    }

    protected abstract void setParameters();

    @Override
    public void update(float delta) {
        if (fireCooldown > 0) {
            fireCooldown -= delta;
        }
    }

    @Override
    public void handleMessage(Message message) {
        switch (message.type) {
            case "fire":
                fire(message);
                break;
            case "reload":
                reload(message);
                break;
            default:
                super.handleMessage(message); // Pass to Item for pickup handling
        }
    }

    private void fire(Message message) {
        if (fireCooldown > 0 || magazineAmmo <= 0) return;

        magazineAmmo--;
        fireCooldown = fireRate;

        float[] dir = (message.data instanceof float[])
                ? (float[]) message.data
                : new float[]{1, 0};

        // Gun sends spawn intent for bullet
        sendIntent(new Intent.Spawn(x, y, bulletClassName, new float[]{dir[0], dir[1]}));
    }

    private void reload(Message message) {
        if (message.data instanceof Integer) {
            int available = (Integer) message.data;
            int needed = maxMagazine - magazineAmmo;
            int toLoad = Math.min(available, needed);
            magazineAmmo += toLoad;

            Message response = new Message("ammo_used", this, toLoad);
            message.sender.handleMessage(response);
        }
    }

    public int getMagazineAmmo() { return magazineAmmo; }
    public int getMaxMagazine() { return maxMagazine; }

    @Override
    public void render(ShapeRenderer renderer) {}

    @Override
    public Rectangle getCollisionShape() {
        return null;
    }
}