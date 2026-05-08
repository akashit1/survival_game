package com.survival.items;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.survival.lib.item.GunBase;

public class Pistol extends GunBase {

    @Override
    protected void setParameters() {
        this.name = "Pistol";
        this.maxMagazine = 12;
        this.magazineAmmo = 12;
        this.fireRate = 0.25f;
        this.damageMultiplier = 1.0f;
        this.bulletClassName = "com.survival.items.NineMM";
    }

    @Override
    public void render(ShapeRenderer sr) {
        sr.setColor(Color.DARK_GRAY);
        sr.rect(x - 4, y - 2, 12, 6);
        sr.setColor(Color.GRAY);
        sr.rect(x + 8, y - 1, 6, 4);
    }
}