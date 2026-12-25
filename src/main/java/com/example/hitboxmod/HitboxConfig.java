package com.example.hitboxmod;

public class HitboxConfig {
    // ===== Hitbox / Range =====
    public static boolean enabled = false;
    public static double reach = 6.0;
    public static final double MIN_REACH = 3.0;
    public static final double MAX_REACH = 10.0;

    // Extra hitbox size (expand bounding box)
    public static double extra = 0.0;
    public static final double MAX_EXTRA = 3.0;

    // ===== Kill Aura =====
    public static boolean killAura = false;
    public static boolean killAuraPlayersOnly = true;

    // ===== Player =====
    public static boolean autoTotem = false;
    public static boolean autoMace = false;
    public static double maceDistance = 10.0;
    public static boolean spearBoost = false;

    // ===== ESP Block =====
    public static boolean espBlock = false;
    public static double espRange = 32.0;
    public static boolean espChest = true;
    public static boolean espEnderChest = true;
    public static boolean espSpawner = true;
    public static boolean espShulker = true;
    public static boolean espHopper = false;
    public static boolean espFurnace = false;
}
