package com.survival.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.survival.SurvivalGame;

public class DesktopLauncher {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration cfg = new Lwjgl3ApplicationConfiguration();
        cfg.setTitle("Dead Wave – Survival");
        cfg.setWindowedMode(1280, 720);
        cfg.setResizable(true);
        cfg.setForegroundFPS(60);
        cfg.useVsync(true);
        new Lwjgl3Application(new SurvivalGame(), cfg);
    }
}
