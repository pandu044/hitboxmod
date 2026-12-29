package com.example.hitboxmod;

public class HitboxConfig {
    // ===== Hitbox / Range =====
    public static boolean enabled = false;
    public static double reach = 6.0;
    public static final double MIN_REACH = 3.0;
    public static final double MAX_REACH = 10.0;
    public static double extra = 0.0;
    public static final double MAX_EXTRA = 3.0;

    // ===== Kill Aura =====
    public static boolean killAura = false;
    public static boolean killAuraPlayersOnly = true;

    // ===== Combat =====
    public static boolean triggerBot = false;
    public static boolean criticals = false;

    // ===== Movement =====
    public static boolean autoSprint = false;

    // ===== Render =====
    public static boolean fullbright = false;
    public static boolean playerEsp = false;

    // ===== Player =====
    public static boolean autoTotem = false;
    public static boolean autoMace = false;
    public static double maceDistance = 10.0;
    public static boolean spearBoost = false;
    public static boolean autoEat = false;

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
