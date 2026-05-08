package com.survival.items;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.survival.lib.item.BulletBase;

public class NineMM extends BulletBase {

    @Override
    protected void setParameters() {
        this.velocity = 800f;  // Faster
        this.lifetime = 10f;    // Shorter lifetime since faster
        this.damage = 25f;
        this.name = "9mm";
    }

    @Override
    public void render(ShapeRenderer sr) {
        sr.setColor(Color.YELLOW);
        sr.circle(x, y, 3);
    }
}