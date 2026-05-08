package com.survival;

public class Constants {
    // World
    public static final int TILE_SIZE    = 32;
    public static final int MAP_WIDTH    = 60;   // tiles
    public static final int MAP_HEIGHT   = 40;   // tiles

    // Player
    public static final float PLAYER_SPEED        = 150f;
    public static final float PLAYER_MAX_HEALTH   = 100f;
    public static final float PLAYER_SIZE         = 28f;
    public static final float SHOOT_COOLDOWN      = 0.25f;
    public static final float PLAYER_DAMAGE       = 25f;

    // Bullet
    public static final float BULLET_SPEED        = 400f;
    public static final float BULLET_RANGE        = 450f;
    public static final float BULLET_SIZE         = 8f;
    public static final float PLAYER_BULLET_DAMAGE = 25f;
    public static final float ENEMY_BULLET_DAMAGE  = 15f;

    // Zombie
    public static final float ZOMBIE_SPEED        = 60f;
    public static final float ZOMBIE_HEALTH       = 50f;
    public static final float ZOMBIE_DAMAGE       = 10f;
    public static final float ZOMBIE_ATTACK_RANGE = 22f;
    public static final float ZOMBIE_ATTACK_CD    = 1f;
    public static final float ZOMBIE_SIZE         = 24f;

    // Fast Zombie
    public static final float FAST_ZOMBIE_SPEED   = 110f;
    public static final float FAST_ZOMBIE_HEALTH  = 30f;

    // Tank Zombie
    public static final float TANK_ZOMBIE_SPEED   = 35f;
    public static final float TANK_ZOMBIE_HEALTH  = 200f;
    public static final float TANK_ZOMBIE_DAMAGE  = 20f;

    // Boss
    public static final float BOSS_HEALTH         = 1000f;
    public static final float BOSS_SPEED          = 50f;
    public static final float BOSS_DAMAGE         = 30f;
    public static final float BOSS_ATTACK_RANGE   = 35f;
    public static final float BOSS_ATTACK_CD      = 0.8f;
    public static final float BOSS_SIZE           = 56f;
    public static final float BOSS_BULLET_SPEED   = 220f;
    public static final float BOSS_SHOOT_CD       = 2f;

    // Waves
    public static final float WAVE_DELAY          = 5f;   // seconds between waves
    public static final int   BOSS_WAVE_INTERVAL  = 5;    // boss every N waves

    // Items
    public static final float HEALTH_PACK_HEAL    = 30f;
    public static final float AMMO_BOX_AMOUNT     = 30f;
    public static final float ITEM_MAGNET_RANGE   = 60f;
}