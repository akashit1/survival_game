package com.survival.items;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.survival.lib.item.Item;

public class Medkit extends Item {

    public Medkit() {
        this.pickupType = "health";
        this.value = 30f;
        this.name = "Medkit";
    }

    @Override
    public void render(ShapeRenderer sr) {
        if (collected) return;

        // White box with red cross
        sr.setColor(Color.WHITE);
        sr.rect(x - 8, y - 8, 16, 16);

        sr.setColor(Color.RED);
        sr.rect(x - 2, y - 6, 4, 12);
        sr.rect(x - 6, y - 2, 12, 4);
    }
}