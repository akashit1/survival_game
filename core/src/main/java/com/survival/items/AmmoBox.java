package com.survival.items;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.survival.lib.item.Item;

public class AmmoBox extends Item {

    public AmmoBox() {
        this.pickupType = "ammo";
        this.value = 30f;
        this.name = "Ammo Box";
    }

    @Override
    public void render(ShapeRenderer sr) {
        if (collected) return;

        // Brown box with bullets
        sr.setColor(0.6f, 0.4f, 0.2f, 1);
        sr.rect(x - 6, y - 8, 12, 16);

        // Bullets
        sr.setColor(Color.GOLD);
        sr.rect(x - 3, y - 4, 6, 8);
        sr.setColor(0.8f, 0.6f, 0.2f, 1);
        sr.rect(x - 2, y - 2, 4, 4);
    }
}