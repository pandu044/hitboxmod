package com.example.hitboxmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1713;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3675;
import net.minecraft.class_5134;
import net.minecraft.class_746;
import org.lwjgl.glfw.GLFW;

import java.util.Optional;

public class HitboxMod implements ClientModInitializer {
    public static class_304 openMenu;

    private static int previousSlot = -1;

    @Override
    public void onInitializeClient() {
        openMenu = KeyBindingHelper.registerKeyBinding(new class_304(
                "key.hitboxmod.menu",
                class_3675.class_307.field_1668,
                GLFW.GLFW_KEY_M,
                class_304.class_11900.method_74698(class_2960.method_60655("hitboxmod", "main"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.method_1436()) {
                if (client.field_1755 == null) {
                    client.method_1507(new HitboxScreen());
                }
            }

            if (client.field_1724 == null) return;

            try {
                if (HitboxConfig.autoTotem) {
                    handleAutoTotem(client);
                }
            } catch (Exception ignored) {}

            try {
                double reach = HitboxConfig.enabled ? HitboxConfig.reach : 3.0;
                var inst = client.field_1724.method_5996(class_5134.field_47759);
                if (inst != null && inst.method_6194() != reach) {
                    inst.method_6192(reach);
                }
            } catch (Exception ignored) {}

            try {
                if (HitboxConfig.killAura && HitboxConfig.enabled) {
                    handleKillAura(client);
                }
            } catch (Exception ignored) {}

            try {
                if (HitboxConfig.autoMace) {
                    handleAutoMace(client);
                }
            } catch (Exception ignored) {}

            try {
                if (HitboxConfig.spearBoost) {
                    handleSpearBoost(client);
                }
            } catch (Exception ignored) {}
        });

        ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> {
            try {
                if (!HitboxConfig.enabled) return false;
                if (clickCount == 0) return false;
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
                    if (!(e instanceof class_1309) || e == player || !e.method_5805() || e.method_31481()) continue;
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

                client.field_1761.method_2918(player, best);
                player.method_6104(class_1268.field_5808);
                client.field_1771 = 10;

                return true;
            } catch (Exception e) {
                return false;
            }
        });
    }

    // ==================== SPEAR BOOST ====================
    private void handleSpearBoost(class_310 client) {
        if (client.field_1724 == null) return;

        class_1799 main = client.field_1724.method_6047();
        if (!isSpear(main)) return;

        client.field_1771 = 0;

        try {
            client.field_1724.method_75203();
        } catch (Throwable ignored) {}
    }

    private boolean isSpear(class_1799 stack) {
        return stack.method_31574(class_1802.field_63384)
                || stack.method_31574(class_1802.field_63385)
                || stack.method_31574(class_1802.field_63386)
                || stack.method_31574(class_1802.field_63387)
                || stack.method_31574(class_1802.field_63388)
                || stack.method_31574(class_1802.field_63389)
                || stack.method_31574(class_1802.field_63390);
    }

    // ==================== AUTO MACE ====================
    private void handleAutoMace(class_310 client) {
        if (client.field_1724 == null || client.field_1687 == null || client.field_1761 == null) return;

        class_746 player = client.field_1724;
        if (player.method_24828()) return;

        int maceSlot = -1;
        class_1661 inv = player.method_31548();
        for (int i = 0; i < 9; i++) {
            class_1799 stack = inv.method_5438(i);
            if (stack.method_31574(class_1802.field_49814)) {
                maceSlot = i;
                break;
            }
        }

        if (maceSlot == -1) return;

        class_1297 nearestPlayer = null;
        double nearestDist = Double.MAX_VALUE;
        class_243 myPos = player.method_73189();

        for (class_1297 e : client.field_1687.method_18112()) {
            if (!(e instanceof class_1657 other)) continue;
            if (other == player || !other.method_5805() || other.method_31481()) continue;
            if (other.method_7325()) continue;

            double dist = myPos.method_1022(other.method_73189());
            if (dist < nearestDist) {
                nearestDist = dist;
                nearestPlayer = other;
            }
        }

        if (nearestPlayer == null) return;

        if (nearestDist <= HitboxConfig.maceSwitchDistance) {
            if (inv.method_67532() != maceSlot) {
                previousSlot = inv.method_67532();
                inv.method_61496(maceSlot);
            }
        }

        double attackReach = HitboxConfig.enabled ? HitboxConfig.reach : 3.0;
        if (nearestDist <= attackReach + 1.0) {
            if (inv.method_67532() != maceSlot) {
                inv.method_61496(maceSlot);
            }

            if (player.method_7261(0.5f) < 1.0f) return;
            if (client.field_1771 > 0) return;

            client.field_1761.method_2918(player, nearestPlayer);
            player.method_6104(class_1268.field_5808);
            client.field_1771 = 10;
        }
    }

    // ==================== KILL AURA ====================
    private void handleKillAura(class_310 client) {
        if (client.field_1724 == null || client.field_1761 == null || client.field_1687 == null) return;
        if (client.field_1724.method_7261(0.5f) < 1.0f) return;
        if (client.field_1771 > 0) return;

        class_746 player = client.field_1724;
        double reach = HitboxConfig.reach;
        double reachSq = reach * reach;

        class_1297 best = null;
        double bestDistSq = Double.MAX_VALUE;

        for (class_1297 e : client.field_1687.method_18112()) {
            if (!(e instanceof class_1309)) continue;
            if (e == player || !e.method_5805() || e.method_31481()) continue;
            if (e == player.method_5854()) continue;

            if (HitboxConfig.killAuraPlayersOnly && !(e instanceof class_1657)) continue;
            if (e instanceof class_1657 other && other.method_7325()) continue;

            double distSq = player.method_5858(e);
            if (distSq <= reachSq && distSq < bestDistSq) {
                bestDistSq = distSq;
                best = e;
            }
        }

        if (best == null) return;

        client.field_1761.method_2918(player, best);
        player.method_6104(class_1268.field_5808);
        client.field_1771 = 10;
    }

    // ==================== AUTO TOTEM ====================
    private void handleAutoTotem(class_310 client) {
        if (client.field_1724 == null || client.field_1761 == null) return;

        class_1799 offhand = client.field_1724.method_6079();
        if (offhand.method_31574(class_1802.field_8288)) return;

        class_1661 inv = client.field_1724.method_31548();

        int totemSlot = -1;
        for (int i = 0; i < 36; i++) {
            class_1799 stack = inv.method_5438(i);
            if (stack.method_31574(class_1802.field_8288)) {
                totemSlot = i;
                break;
            }
        }

        if (totemSlot == -1) return;

        int containerSlot = totemSlot < 9 ? totemSlot + 36 : totemSlot;

        client.field_1761.method_2906(
                client.field_1724.field_7498.field_7763,
                containerSlot,
                40,
                class_1713.field_7791,
                client.field_1724
        );
    }
} client.interactionManager.clickSlot(
                client.player.playerScreenHandler.syncId,
                containerSlot,
                40,
                SlotActionType.SWAP,
                client.player
        );
    }
}
