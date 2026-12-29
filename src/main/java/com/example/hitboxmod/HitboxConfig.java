package com.example.hitboxmod;

public class HitboxConfig {
    // core
    public static boolean enabled = false;
    public static double reach = 6.0;
    public static final double MIN_REACH = 3.0;
    public static final double MAX_REACH = 10.0;
    public static double extra = 0.0;
    public static final double MAX_EXTRA = 3.0;

    // combat
    public static boolean killAura = false;
    public static boolean killAuraPlayersOnly = true;
    public static boolean triggerBot = false;
    public static boolean criticals = false;
    public static boolean velocity = false;
    public static boolean aimAssist = false;
    public static boolean autoWTap = false;
    public static boolean autoShield = false;
    public static boolean shieldBreaker = false;
    public static boolean reachHud = false;
    public static int attackDelayMs = 0;
    public static int targetPriority = 0; // 0=nearest 1=lowest hp 2=lowest armor

    // movement
    public static boolean autoSprint = false;
    public static boolean step = false;
    public static boolean speed = false;
    public static boolean noFall = false;
    public static boolean jesus = false;
    public static boolean safeWalk = false;
    public static boolean sprintReset = false;
    public static boolean bunnyHop = false;

    // render
    public static boolean playerEsp = false;
    public static boolean mobEsp = false;
    public static boolean tracer = false;
    public static boolean nametag = false;
    public static boolean espBlock = false;
    public static double espRange = 32.0;
    public static boolean espChest = true;
    public static boolean espEnderChest = true;
    public static boolean espSpawner = true;
    public static boolean espShulker = true;
    public static boolean espHopper = false;
    public static boolean espFurnace = false;

    // player / utility
    public static boolean autoTotem = false;
    public static boolean autoMace = false;
    public static double maceDistance = 10.0;
    public static boolean spearBoost = false;
    public static boolean autoEat = false;
    public static boolean autoArmor = false;
    public static boolean middlePearl = false;
    public static boolean autoTool = false;
    public static boolean autoPotion = false;
    public static boolean invCleaner = false;
}
