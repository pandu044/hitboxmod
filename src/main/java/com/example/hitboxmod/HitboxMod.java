package com.example.hitboxmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.class_1268;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1713;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3675;
import net.minecraft.class_3966;
import net.minecraft.class_5134;
import net.minecraft.class_746;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class HitboxMod implements ClientModInitializer {

    public static class_304 openMenu;
    private static boolean wasOnGround = true;
    private static double savedGamma = -1;
    private static boolean pearlClick = false;

    @Override
    public void onInitializeClient() {
        EspBlockRenderer.register();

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
            if (client.field_1724 == null) {
                return;
            }

            try {
                applyReach(client);
            } catch (Exception ignored) {
            }
            try {
                if (HitboxConfig.autoTotem) {
                    handleAutoTotem(client);
                }
            } catch (Exception ignored) {
            }
            try {
                if (HitboxConfig.killAura) {
                    handleKillAura(client);
                }
            } catch (Exception ignored) {
            }
            try {
                if (HitboxConfig.autoMace) {
                    handleAutoMace(client);
                }
            } catch (Exception ignored) {
            }
            try {
                if (HitboxConfig.spearBoost) {
                    handleSpearBoost(client);
                }
            } catch (Exception ignored) {
            }
            try {
                if (HitboxConfig.autoSprint) {
                    handleAutoSprint(client);
                }
            } catch (Exception ignored) {
            }
            try {
                handleFullbright(client);
            } catch (Exception ignored) {
            }
            try {
                if (HitboxConfig.triggerBot) {
                    handleTriggerBot(client);
                }
            } catch (Exception ignored) {
            }
            try {
                if (HitboxConfig.autoEat) {
                    handleAutoEat(client);
                }
            } catch (Exception ignored) {
            }
            try {
                if (HitboxConfig.velocity) {
                    handleVelocity(client);
                }
            } catch (Exception ignored) {
            }
            try {
                if (HitboxConfig.middlePearl) {
                    handleMiddlePearl(client);
                }
            } catch (Exception ignored) {
            }
        });

        HudRenderCallback.EVENT.register((context, tick) -> {
            try {
                if (HitboxConfig.playerEsp) {
                    renderPlayerEsp(context);
                }
            } catch (Exception ignored) {
            }
        });
    }

    private void applyReach(class_310 client) {
        double reach = HitboxConfig.enabled ? HitboxConfig.reach : 3.0;
        var inst = client.field_1724.method_5996(class_5134.field_47759);
        if (inst != null && inst.method_6201() != reach) {
            inst.method_6192(reach);
        }
    }

    private void handleAutoSprint(class_310 client) {
        if (client.field_1724.field_6250 > 0.01f) {
            client.field_1724.method_5728(true);
        }
    }

    private void handleFullbright(class_310 client) {
        class_746 p = client.field_1724;
        if (p == null) {
            return;
        }
        try {
            if (HitboxConfig.fullbright) {
                p.method_6092(new class_1293(class_1294.field_5925, 400, 0, false, false, true));
                if (savedGamma < 0) {
                    savedGamma = client.field_1690.method_42473().method_41753();
                }
                client.field_1690.method_42473().method_41748(16.0);
            } else {
                p.method_6016(class_1294.field_5925);
                if (savedGamma >= 0) {
                    client.field_1690.method_42473().method_41748(savedGamma);
                    savedGamma = -1;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private void handleTriggerBot(class_310 client) {
        if (client.field_1761 == null || client.field_1765 == null) {
            return;
        }
        if (client.field_1765.method_17783() != class_239.class_240.field_1331) {
            return;
        }
        class_1297 e = ((class_3966) client.field_1765).method_17782();
        if (!(e instanceof class_1309) || e == client.field_1724) {
            return;
        }
        try {
            if (client.field_1724.method_7261(0.5f) < 0.9f) {
                return;
            }
        } catch (Throwable ignored) {
        }
        client.field_1761.method_2918(client.field_1724, e);
        client.field_1724.method_6104(class_1268.field_5808);
    }

    private void handleAutoEat(class_310 client) {
        class_746 p = client.field_1724;
        if (p.method_7344().method_7586() > 14 || p.method_6115()) {
            return;
        }
        for (int i = 0; i < 9; i++) {
            class_1799 st = p.method_31548().method_5438(i);
            if (st.method_7960()) {
                continue;
            }
            String n = st.method_7909().toString().toLowerCase();
            boolean food = n.contains("apple") || n.contains("bread") || n.contains("cooked")
                    || n.contains("beef") || n.contains("pork") || n.contains("chicken")
                    || n.contains("carrot") || n.contains("potato") || n.contains("cookie")
                    || n.contains("melon") || n.contains("stew") || n.contains("chorus");
            if (!food) {
                continue;
            }
            p.method_31548().method_61496(i);
            if (client.field_1761 != null) {
                client.field_1761.method_2919(p, class_1268.field_5808);
            }
            return;
        }
    }

    private void renderPlayerEsp(class_332 context) {
        class_310 client = class_310.method_1551();
        if (client.field_1724 == null || client.field_1687 == null || client.field_1755 != null) {
            return;
        }
        List<String> lines = new ArrayList<>();
        class_243 me = client.field_1724.method_73189();
        for (class_1657 p : client.field_1687.method_18456()) {
            if (p == client.field_1724) {
                continue;
            }
            double d = me.method_1022(p.method_73189());
            if (d <= 64) {
                lines.add(p.method_5477().getString() + " " + (int) d + "m");
            }
        }
        int y = 140;
        context.method_25294(2, y - 4, 110, y + 14 + Math.min(lines.size(), 8) * 11, 0xAA000000);
        context.method_51433(client.field_1772, "PLAYER ESP", 4, y - 2, 0xFF55FFFF, true);
        for (int i = 0; i < Math.min(lines.size(), 8); i++) {
            context.method_51433(client.field_1772, lines.get(i), 4, y + 12 + i * 11, 0xFFFFFFFF, true);
        }
    }

    private void handleSpearBoost(class_310 client) {
        if (client.field_1724 == null) {
            return;
        }
        class_1799 main = client.field_1724.method_6047();
        if (main.method_7960()) {
            return;
        }
        if (!main.method_7909().toString().toLowerCase().contains("spear")) {
            return;
        }
        client.field_1771 = 0;
        try {
            client.field_1724.method_7357().method_7906(main.method_7909(), 0);
        } catch (Throwable t) {
            try {
                client.field_1724.method_7357().method_7906(main, 0);
            } catch (Throwable ignored) {
            }
        }
    }

    private void handleVelocity(class_310 client) {
        class_746 p = client.field_1724;
        if (p == null) {
            return;
        }
        class_243 v = p.method_18798();
        if (Math.abs(v.field_1352) < 0.01 && Math.abs(v.field_1350) < 0.01) {
            return;
        }
        p.method_18799(new class_243(v.field_1352 * 0.25, v.field_1351, v.field_1350 * 0.25));
    }

    private void handleMiddlePearl(class_310 client) {
        if (client.field_1724 == null || client.field_1761 == null) {
            return;
        }
        long window = client.method_22683().method_4490();
        boolean down = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_MIDDLE) == GLFW.GLFW_PRESS;
        if (!down) {
            pearlClick = false;
            return;
        }
        if (pearlClick) {
            return;
        }
        pearlClick = true;

        class_746 p = client.field_1724;
        class_1661 inv = p.method_31548();
        for (int i = 0; i < 9; i++) {
            class_1799 st = inv.method_5438(i);
            if (st.method_7960()) {
                continue;
            }
            if (!st.method_7909().toString().toLowerCase().contains("pearl")) {
                continue;
            }
            inv.method_61496(i);
            client.field_1761.method_2919(p, class_1268.field_5808);
            return;
        }
    }

    private void handleAutoMace(class_310 client) {
        class_746 player = client.field_1724;
        if (client.field_1687 == null || client.field_1761 == null) {
            return;
        }
        boolean onGround = player.method_24828();
        boolean jumped = wasOnGround && !onGround;
        wasOnGround = onGround;
        if (!jumped) {
            return;
        }

        class_1657 nearest = null;
        double best = HitboxConfig.maceDistance;
        class_243 myPos = player.method_73189();
        for (class_1657 other : client.field_1687.method_18456()) {
            if (other == player) {
                continue;
            }
            double dist = myPos.method_1022(other.method_73189());
            if (dist < best) {
                best = dist;
                nearest = other;
            }
        }
        if (nearest == null) {
            return;
        }

        int maceSlot = -1;
        class_1661 inv = player.method_31548();
        for (int i = 0; i < 9; i++) {
            class_1799 st = inv.method_5438(i);
            if (!st.method_7960() && st.method_31574(class_1802.field_49814)) {
                maceSlot = i;
                break;
            }
        }
        if (maceSlot < 0) {
            return;
        }
        inv.method_61496(maceSlot);
        if (best <= 6.0) {
            client.field_1761.method_2918(player, nearest);
            player.method_6104(class_1268.field_5808);
        }
    }

    private void handleKillAura(class_310 client) {
        class_746 player = client.field_1724;
        if (client.field_1687 == null || client.field_1761 == null) {
            return;
        }
        try {
            if (player.method_7261(0.5f) < 0.9f) {
                return;
            }
        } catch (Throwable ignored) {
        }

        double range = HitboxConfig.enabled ? HitboxConfig.reach : 3.0;
        class_243 eye = player.method_33571();
        class_1297 best = null;
        double bestDist = range;
        class_238 box = player.method_5829().method_1014(range);

        for (class_1297 e : client.field_1687.method_8335(player, box)) {
            if (!(e instanceof class_1309 living)) {
                continue;
            }
            if (!living.method_5805()) {
                continue;
            }
            if (e == player) {
                continue;
            }
            if (HitboxConfig.killAuraPlayersOnly && !(e instanceof class_1657)) {
                continue;
            }
            if (HitboxConfig.criticals && (player.method_24828() || player.method_18798().field_1351 >= -0.08)) {
                continue;
            }
            double dist = eye.method_1022(e.method_73189());
            if (dist < bestDist) {
                bestDist = dist;
                best = e;
            }
        }
        if (best == null) {
            return;
        }
        client.field_1761.method_2918(player, best);
        player.method_6104(class_1268.field_5808);
    }

    private void handleAutoTotem(class_310 client) {
        class_746 player = client.field_1724;
        if (client.field_1761 == null) {
            return;
        }
        if (player.method_6079().method_31574(class_1802.field_8288)) {
            return;
        }

        class_1661 inv = player.method_31548();
        int totemSlot = -1;
        for (int i = 0; i < inv.method_5439(); i++) {
            class_1799 st = inv.method_5438(i);
            if (!st.method_7960() && st.method_31574(class_1802.field_8288)) {
                totemSlot = i;
                break;
            }
        }
        if (totemSlot < 0) {
            return;
        }

        int syncId = player.field_7498.field_7763;
        int slotId = totemSlot < 9 ? totemSlot + 36 : totemSlot;
        try {
            client.field_1761.method_2906(syncId, slotId, 40, class_1713.field_7791, player);
        } catch (Throwable ignored) {
        }
    }
}ld_1761.method_2918(player, nearest);
            player.method_6104(class_1268.field_5808);
        }
    }

    private void handleKillAura(class_310 client) {
        class_746 player = client.field_1724;
        if (client.field_1687 == null || client.field_1761 == null) return;
        try {
            if (player.method_7261(0.5f) < 0.9f) return;
        } catch (Throwable ignored) {}

        double range = HitboxConfig.enabled ? HitboxConfig.reach : 3.0;
        class_243 eye = player.method_33571();
        class_1297 best = null;
        double bestDist = range;
        class_238 box = player.method_5829().method_1014(range);

        for (class_1297 e : client.field_1687.method_8335(player, box)) {
            if (!(e instanceof class_1309 living)) continue;
            if (!living.method_5805()) continue;
            if (e == player) continue;
            if (HitboxConfig.killAuraPlayersOnly && !(e instanceof class_1657)) continue;
            if (HitboxConfig.criticals && (player.method_24828() || player.method_18798().field_1351 >= -0.08)) continue;
            double dist = eye.method_1022(e.method_73189());
            if (dist < bestDist) {
                bestDist = dist;
                best = e;
            }
        }
        if (best == null) return;
        client.field_1761.method_2918(player, best);
        player.method_6104(class_1268.field_5808);
    }

    private void handleAutoTotem(class_310 client) {
        class_746 player = client.field_1724;
        if (client.field_1761 == null) return;
        if (player.method_6079().method_31574(class_1802.field_8288)) return;

        class_1661 inv = player.method_31548();
        int totemSlot = -1;
        for (int i = 0; i < inv.method_5439(); i++) {
            class_1799 st = inv.method_5438(i);
            if (!st.method_7960() && st.method_31574(class_1802.field_8288)) {
                totemSlot = i;
                break;
            }
        }
        if (totemSlot < 0) return;

        int syncId = player.field_7498.field_7763;
        int slotId = totemSlot < 9 ? totemSlot + 36 : totemSlot;
        try {
            client.field_1761.method_2906(syncId, slotId, 40, class_1713.field_7791, player);
        } catch (Throwable ignored) {}
    }
}     break;
            }
        }
        if (totemSlot < 0) return;

        int syncId = player.playerScreenHandler.syncId;
        int slotId = totemSlot < 9 ? totemSlot + 36 : totemSlot;
        try {
            client.interactionManager.clickSlot(syncId, slotId, 40, SlotActionType.SWAP, player);
        } catch (Throwable ignored) {}
    }
}
