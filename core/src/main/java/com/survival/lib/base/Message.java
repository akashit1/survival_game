package com.survival.lib.base;

public class Message {

    public final String type;
    public final Actor sender;
    public Object data;

    public Message(String type, Actor sender) {
        this.type = type;
        this.sender = sender;
    }

    public Message(String type, Actor sender, Object data) {
        this.type = type;
        this.sender = sender;
        this.data = data;
    }
}