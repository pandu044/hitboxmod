package com.example.hitboxmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1324;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_3222;
import net.minecraft.class_3675;
import net.minecraft.class_5134;
import net.minecraft.server.MinecraftServer;
import org.lwjgl.glfw.GLFW;

import java.util.Optional;
import java.util.UUID;

public class HitboxMod implements ClientModInitializer {
    public static class_304 openMenu;

    @Override
    public void onInitializeClient() {
        class_304.class_11900 cat = class_304.class_11900.method_74698(class_2960.method_60655("hitboxmod", "main"));
        openMenu = KeyBindingHelper.registerKeyBinding(
            new class_304("key.hitboxmod.menu", class_3675.class_307.field_1668, GLFW.GLFW_KEY_M, cat));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.method_1436()) {
                if (client.field_1755 == null) {
                    client.method_1507(new HitboxScreen());
                }
            }

            if (client.field_1724 == null) return;

            double reach = HitboxConfig.enabled ? HitboxConfig.reach : 3.0;

            class_1324 inst = client.field_1724.method_5996(class_5134.field_47759);
            if (inst != null && inst.method_6201() != reach) {
                inst.method_6192(reach);
            }

            MinecraftServer server = client.method_1576();
            if (server != null) {
                UUID id = client.field_1724.method_5667();
                double serverReach = HitboxConfig.enabled 
                    ? HitboxConfig.reach + HitboxConfig.extra + 0.6 
                    : 3.0;
                server.execute(() -> {
                    class_3222 sp = server.method_3760().method_14602(id);
                    if (sp == null) return;
                    class_1324 si = sp.method_5996(class_5134.field_47759);
                    if (si != null && si.method_6201() != serverReach) {
                        si.method_6192(serverReach);
                    }
                });
            }
        });

        ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> {
            if (!HitboxConfig.enabled) return false;
            if (clickCount == 0) return false;

            // attackCooldown
            if (client.field_1771 > 0) return false;

            if (client.field_1687 == null || client.field_1761 == null) return false;

            class_239 cross = client.field_1765;
            if (cross != null && cross.method_17783() == class_239.class_240.field_1331) {
                return false;
            }

            class_243 eye = player.method_33571();
            class_243 look = player.method_5828(1.0f);
            double reach = HitboxConfig.reach;
            class_243 end = eye.method_1019(look.method_1021(reach));

            double blockDist = Double.MAX_VALUE;
            if (cross != null && cross.method_17783() == class_239.class_240.field_1332) {
                blockDist = cross.method_17784().method_1022(eye);
            }

            class_1297 best = null;
            double bestDist = Double.MAX_VALUE;

            for (class_1297 e : client.field_1687.method_18112()) {
                if (!(e instanceof class_1309) || e == player || !e.method_5805() || e.method_7325()) continue;
                if (e == player.method_5854()) continue;

                Optional<class_243> hit = e.method_5829().method_992(eye, end);
                if (hit.isEmpty()) continue;

                double d = hit.get().method_1022(eye);
                if (d < bestDist && d <= reach) {
                    bestDist = d;
                    best = e;
                }
            }

            if (best == null || bestDist >= blockDist) return false;

            // Force attack
            client.field_1761.method_2918(player, best);
            player.method_6104(class_1268.field_5808);

            // Set attack cooldown
            client.field_1771 = 10;

            return true;
        });
    }
}
