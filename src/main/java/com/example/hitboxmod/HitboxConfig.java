package com.example.hitboxmod;

public class HitboxConfig {
    public static boolean enabled = false;
    public static double reach = 3.0;
    public static double extra = 0.0;
    public static final double MIN_REACH = 3.0;
    public static final double MAX_REACH = 10.0;
    public static final double MAX_EXTRA = 3.0;

    public static boolean killAura = false;
    public static boolean killAuraPlayersOnly = true;

    public static boolean autoTotem = false;
    public static boolean autoMace = false;
    public static double maceSwitchDistance = 20.0;

    public static boolean spearBoost = false;

    // ===== ESP BLOCK =====
    public static boolean espBlock = false;
    public static boolean espChest = true;
    public static boolean espEnderChest = true;
    public static boolean espSpawner = true;
    public static boolean espShulker = true;
    public static boolean espHopper = false;
    public static boolean espFurnace = false;
    public static double espRange = 64.0;
}
