package com.survival.lib.base;

import com.badlogic.gdx.math.Rectangle;

public class Intent {

    // ─────────────────────────────
    // INTENT TYPES
    // ─────────────────────────────


    public static class Die extends Intent {
        public Die() {}
    }

    public static class Move extends Intent {
        public final float deltaX, deltaY;

        public Move(float deltaX, float deltaY) {
            this.deltaX = deltaX;
            this.deltaY = deltaY;
        }
    }

    public static class RegisterCollision extends Intent {
        public final Rectangle shape;

        public RegisterCollision(Rectangle shape) {
            this.shape = shape;
        }
    }
    // In Intent.java
    public static class Spawn extends Intent {
        public final float x, y;
        public final String type;
        public final Object data;

        public Spawn(float x, float y, String type) {
            this(x, y, type, null);
        }

        public Spawn(float x, float y, String type, Object data) {
            this.x = x;
            this.y = y;
            this.type = type;
            this.data = data;
        }
    }
}