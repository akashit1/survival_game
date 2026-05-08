package com.survival.lib.item;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.survival.lib.base.Actor;
import com.survival.lib.base.Message;

public abstract class Item extends Actor {

    protected String name;
    protected boolean collected = false;
    protected boolean canBePickedUp = true;
    protected String pickupType;
    protected float value;

    public String getName() { return name; }

    @Override
    public void update(float delta) {
        // Override in subclasses
    }

    @Override
    public void handleMessage(Message message) {
        switch (message.type) {
            case "collision_start":
                if (!collected && canBePickedUp && message.sender != null && message.sender.isControlled()) {
                    Message canPickupMsg = new Message("can_pickup", this);
                    canPickupMsg.data = pickupType;
                    message.sender.handleMessage(canPickupMsg);
                }
                break;
            case "collision_end":
                if (!collected && canBePickedUp && message.sender != null && message.sender.isControlled()) {
                    message.sender.handleMessage(new Message("cannot_pickup", this));
                }
                break;
            case "pickup_request":
                if (!collected && canBePickedUp) {
                    collect(message.sender);
                }
                break;
        }
    }

    protected void collect(Actor collector) {
        collected = true;
        canBePickedUp = false;

        Message typeMsg = new Message("pickup", this);
        typeMsg.data = pickupType;
        collector.handleMessage(typeMsg);

        Message valueMsg = new Message("pickup_value", this);
        valueMsg.data = value;
        collector.handleMessage(valueMsg);
    }

    public void drop(float x, float y) {
        collected = false;
        canBePickedUp = true;
        onMoved(x, y);
    }

    public void equip() {
        collected = true;
        canBePickedUp = false;
    }

    public boolean isCollected() { return collected; }
    public boolean canBePickedUp() { return canBePickedUp; }

    @Override
    public void render(ShapeRenderer renderer) {
        // Override in subclasses
    }

    @Override
    public Rectangle getCollisionShape() {
        if (canBePickedUp) {
            return new Rectangle(x - 8, y - 8, 16, 16);
        }
        return null;
    }
}