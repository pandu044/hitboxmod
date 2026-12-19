package com.example.hitboxmod;

public class HitboxConfig {
    public static final float MAX_EXTRA = 3.0f;
    public static final float MIN_REACH = 3.0f;
    public static final float MAX_REACH = 10.0f;

    public static boolean enabled = true;
    public static float extra = 0.5f;
    public static float reach = 6.0f;

    // Fitur baru
    public static boolean autoTotem = true;

    // Kill Aura
    public static boolean killAura = false;
    public static boolean killAuraPlayersOnly = true; // true = hanya player, false = semua living entity
}
