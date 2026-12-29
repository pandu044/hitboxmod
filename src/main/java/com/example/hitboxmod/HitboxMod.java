package com.example.hitboxmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class HitboxMod implements ClientModInitializer {

    public static KeyBinding openMenu;
    private static boolean wasOnGround = true;
    private static double savedGamma = -1;

    @Override
    public void onInitializeClient() {
        EspBlockRenderer.register();

        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hitboxmod.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_M,
                KeyBinding.Category.create(Identifier.of("hitboxmod", "main"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new HitboxScreen());
            }
            if (client.player == null) return;

            try { applyReach(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoTotem) handleAutoTotem(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.killAura) handleKillAura(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoMace) handleAutoMace(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.spearBoost) handleSpearBoost(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoSprint) handleAutoSprint(client); } catch (Exception ignored) {}
            try { handleFullbright(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.triggerBot) handleTriggerBot(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoEat) handleAutoEat(client); } catch (Exception ignored) {}
        });

        HudRenderCallback.EVENT.register((context, tick) -> {
            try { if (HitboxConfig.playerEsp) renderPlayerEsp(context); } catch (Exception ignored) {}
        });
    }

    private void applyReach(MinecraftClient client) {
        double reach = HitboxConfig.enabled ? HitboxConfig.reach : 3.0;
        var inst = client.player.getAttributeInstance(EntityAttributes.ENTITY_INTERACTION_RANGE);
        if (inst != null && inst.getBaseValue() != reach) inst.setBaseValue(reach);
    }

    private void handleAutoSprint(MinecraftClient client) {
        if (client.player.forwardSpeed > 0.01f) client.player.setSprinting(true);
    }

    private void handleFullbright(MinecraftClient client) {
        try {
            if (HitboxConfig.fullbright) {
                if (savedGamma < 0) savedGamma = client.options.getGamma().getValue();
                client.options.getGamma().setValue(16.0);
            } else if (savedGamma >= 0) {
                client.options.getGamma().setValue(savedGamma);
                savedGamma = -1;
            }
        } catch (Throwable ignored) {}
    }

    private void handleTriggerBot(MinecraftClient client) {
        if (client.interactionManager == null || client.crosshairTarget == null) return;
        if (client.crosshairTarget.getType() != HitResult.Type.ENTITY) return;
        Entity e = ((EntityHitResult) client.crosshairTarget).getEntity();
        if (!(e instanceof LivingEntity) || e == client.player) return;
        try {
            if (client.player.getAttackCooldownProgress(0.5f) < 0.9f) return;
        } catch (Throwable ignored) {}
        client.interactionManager.attackEntity(client.player, e);
        client.player.swingHand(Hand.MAIN_HAND);
    }

    private void handleAutoEat(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p.getHungerManager().getFoodLevel() > 14 || p.isUsingItem()) return;
        for (int i = 0; i < 9; i++) {
            ItemStack st = p.getInventory().getStack(i);
            if (st.isEmpty()) continue;
            String n = st.getItem().toString().toLowerCase();
            boolean food = n.contains("apple") || n.contains("bread") || n.contains("cooked")
                    || n.contains("beef") || n.contains("pork") || n.contains("chicken")
                    || n.contains("carrot") || n.contains("potato") || n.contains("cookie")
                    || n.contains("melon") || n.contains("stew") || n.contains("chorus");
            if (!food) continue;
            p.getInventory().setSelectedSlot(i);
            if (client.interactionManager != null) client.interactionManager.interactItem(p, Hand.MAIN_HAND);
            return;
        }
    }

    private void renderPlayerEsp(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null) return;
        List<String> lines = new ArrayList<>();
        Vec3d me = client.player.getEntityPos();
        for (PlayerEntity p : client.world.getPlayers()) {
            if (p == client.player) continue;
            double d = me.distanceTo(p.getEntityPos());
            if (d <= 64) lines.add(p.getName().getString() + " " + (int) d + "m");
        }
        int y = 140;
        context.fill(2, y - 4, 110, y + 14 + Math.min(lines.size(), 8) * 11, 0xAA000000);
        context.drawText(client.textRenderer, "PLAYER ESP", 4, y - 2, 0xFF55FFFF, true);
        for (int i = 0; i < Math.min(lines.size(), 8); i++) {
            context.drawText(client.textRenderer, lines.get(i), 4, y + 12 + i * 11, 0xFFFFFFFF, true);
        }
    }

    private void handleSpearBoost(MinecraftClient client) {
        ItemStack main = client.player.getMainHandStack();
        if (main.isEmpty()) return;
        if (!main.getItem().toString().toLowerCase().contains("spear")) return;
        if (client.options.attackKey.isPressed()) client.attackCooldown = 0;
    }

    private void handleAutoMace(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (client.world == null || client.interactionManager == null) return;
        boolean onGround = player.isOnGround();
        boolean jumped = wasOnGround && !onGround;
        wasOnGround = onGround;
        if (!jumped) return;

        PlayerEntity nearest = null;
        double best = HitboxConfig.maceDistance;
        Vec3d myPos = player.getEntityPos();
        for (PlayerEntity other : client.world.getPlayers()) {
            if (other == player) continue;
            double dist = myPos.distanceTo(other.getEntityPos());
            if (dist < best) {
                best = dist;
                nearest = other;
            }
        }
        if (nearest == null) return;

        int maceSlot = -1;
        PlayerInventory inv = player.getInventory();
        for (int i = 0; i < 9; i++) {
            ItemStack st = inv.getStack(i);
            if (!st.isEmpty() && st.isOf(Items.MACE)) {
                maceSlot = i;
                break;
            }
        }
        if (maceSlot < 0) return;
        inv.setSelectedSlot(maceSlot);
        if (best <= 6.0) {
            client.interactionManager.attackEntity(player, nearest);
            player.swingHand(Hand.MAIN_HAND);
        }
    }

    private void handleKillAura(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (client.world == null || client.interactionManager == null) return;
        try {
            if (player.getAttackCooldownProgress(0.5f) < 0.9f) return;
        } catch (Throwable ignored) {}

        double range = HitboxConfig.enabled ? HitboxConfig.reach : 3.0;
        Vec3d eye = player.getEyePos();
        Entity best = null;
        double bestDist = range;
        Box box = player.getBoundingBox().expand(range);

        for (Entity e : client.world.getOtherEntities(player, box)) {
            if (!(e instanceof LivingEntity living)) continue;
            if (!living.isAlive()) continue;
            if (e == player) continue;
            if (HitboxConfig.killAuraPlayersOnly && !(e instanceof PlayerEntity)) continue;
            if (HitboxConfig.criticals && (player.isOnGround() || player.getVelocity().y >= -0.08)) continue;
            double dist = eye.distanceTo(e.getEntityPos());
            if (dist < bestDist) {
                bestDist = dist;
                best = e;
            }
        }
        if (best == null) return;
        client.interactionManager.attackEntity(player, best);
        player.swingHand(Hand.MAIN_HAND);
    }

    private void handleAutoTotem(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (client.interactionManager == null) return;
        if (player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;

        PlayerInventory inv = player.getInventory();
        int totemSlot = -1;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack st = inv.getStack(i);
            if (!st.isEmpty() && st.isOf(Items.TOTEM_OF_UNDYING)) {
                totemSlot = i;
                break;
            }
        }
        if (totemSlot < 0) return;

        int syncId = player.playerScreenHandler.syncId;
        int slotId = totemSlot < 9 ? totemSlot + 36 : totemSlot;
        try {
            client.interactionManager.clickSlot(syncId, slotId, 40, SlotActionType.SWAP, player);
        } catch (Throwable ignored) {}
    }
}itboxConfig.enabled ? HitboxConfig.reach : 3.0;
        Vec3d eye = player.getEyePos();
        Entity best = null;
        double bestDist = range;

        Box box = player.getBoundingBox().expand(range);
        for (Entity e : client.world.getOtherEntities(player, box)) {
            if (!(e instanceof LivingEntity living)) continue;
            if (!living.isAlive()) continue;
            if (HitboxConfig.killAuraPlayersOnly && !(e instanceof PlayerEntity)) continue;
            if (e == player) continue;

            if (HitboxConfig.criticals) {
                if (player.isOnGround() || player.getVelocity().y >= -0.08) continue;
            }

            double dist = eye.distanceTo(e.getEntityPos());
            if (dist < bestDist) {
                bestDist = dist;
                best = e;
            }
        }
        if (best == null) return;

        client.interactionManager.attackEntity(player, best);
        player.swingHand(Hand.MAIN_HAND);
    }

    private void handleAutoTotem(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.interactionManager == null) return;

        ItemStack off = player.getOffHandStack();
        if (off.isOf(Items.TOTEM_OF_UNDYING)) return;

        PlayerInventory inv = player.getInventory();
        int totemSlot = -1;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack st = inv.getStack(i);
            if (!st.isEmpty() && st.isOf(Items.TOTEM_OF_UNDYING)) {
                totemSlot = i;
                break;
            }
        }
        if (totemSlot < 0) return;

        int syncId = player.playerScreenHandler.syncId;
        int slotId = totemSlot < 9 ? totemSlot + 36 : totemSlot;
        try {
            client.interactionManager.clickSlot(syncId, slotId, 40, SlotActionType.SWAP, player);
        } catch (Throwable ignored) {
        }
    }
}itboxConfig.enabled ? HitboxConfig.reach : 3.0;
        Vec3d eye = player.getEyePos();
        Entity best = null;
        double bestDist = range;

        Box box = player.getBoundingBox().expand(range);
        for (Entity e : client.world.getOtherEntities(player, box)) {
            if (!(e instanceof LivingEntity living)) continue;
            if (!living.isAlive()) continue;
            if (HitboxConfig.killAuraPlayersOnly && !(e instanceof PlayerEntity)) continue;
            if (e == player) continue;

            if (HitboxConfig.criticals) {
                if (player.isOnGround() || player.getVelocity().y >= -0.08) continue;
            }

            double dist = eye.distanceTo(e.getEntityPos());
            if (dist < bestDist) {
                bestDist = dist;
                best = e;
            }
        }
        if (best == null) return;

        client.interactionManager.attackEntity(player, best);
        player.swingHand(Hand.MAIN_HAND);
    }

    private void handleAutoTotem(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.interactionManager == null) return;

        ItemStack off = player.getOffHandStack();
        if (off.isOf(Items.TOTEM_OF_UNDYING)) return;

        PlayerInventory inv = player.getInventory();
        int totemSlot = -1;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack st = inv.getStack(i);
            if (!st.isEmpty() && st.isOf(Items.TOTEM_OF_UNDYING)) {
                totemSlot = i;
                break;
            }
        }
        if (totemSlot < 0) return;

        int syncId = player.playerScreenHandler.syncId;
        int slotId = totemSlot < 9 ? totemSlot + 36 : totemSlot;
        try {
            client.interactionManager.clickSlot(syncId, slotId, 40, SlotActionType.SWAP, player);
        } catch (Throwable ignored) {
        }
    }
}ue;
            if (HitboxConfig.killAuraPlayersOnly && !(e instanceof PlayerEntity)) continue;
            if (e == player) continue;

            if (HitboxConfig.criticals) {
                if (player.isOnGround() || player.getVelocity().y >= -0.08) continue;
            }

            double dist = eye.distanceTo(e.getEntityPos());
            if (dist < bestDist) {
                bestDist = dist;
                best = e;
            }
        }
        if (best == null) return;

        client.interactionManager.attackEntity(player, best);
        player.swingHand(Hand.MAIN_HAND);
    }

    private void handleAutoTotem(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.interactionManager == null) return;

        ItemStack off = player.getOffHandStack();
        if (off.isOf(Items.TOTEM_OF_UNDYING)) return;

        PlayerInventory inv = player.getInventory();
        int totemSlot = -1;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack st = inv.getStack(i);
            if (!st.isEmpty() && st.isOf(Items.TOTEM_OF_UNDYING)) {
                totemSlot = i;
                break;
            }
        }
        if (totemSlot < 0) return;

        int syncId = player.playerScreenHandler.syncId;
        int slotId = totemSlot < 9 ? totemSlot + 36 : totemSlot;
        try {
            client.interactionManager.clickSlot(syncId, slotId, 40, SlotActionType.SWAP, player);
        } catch (Throwable ignored) {}
    }
}id handleKillAura(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || client.interactionManager == null) return;

        try {
            if (player.getAttackCooldownProgress(0.5f) < 0.9f) return;
        } catch (Throwable ignored) {}

        double range = HitboxConfig.enabled ? HitboxConfig.reach : 3.0;
        Vec3d eye = player.getEyePos();
        Entity best = null;
        double bestDist = range;

        Box box = player.getBoundingBox().expand(range);
        for (Entity e : client.world.getOtherEntities(player, box)) {
            if (!(e instanceof LivingEntity living)) continue;
            if (!living.isAlive()) continue;
            if (HitboxConfig.killAuraPlayersOnly && !(e instanceof PlayerEntity)) continue;
            if (e instanceof PlayerEntity && e == player) continue;

            double dist = eye.distanceTo(e.getEntityPos());
            if (HitboxConfig.criticals && player.isOnGround()) {
                // crit sederhana: hanya serang saat jatuh
                if (player.getVelocity().y >= -0.1) continue;
            }
            if (dist < bestDist) {
                bestDist = dist;
                best = e;
            }
        }
        if (best == null) return;
        client.interactionManager.attackEntity(player, best);
        player.swingHand(Hand.MAIN_HAND);
    }

    private void handleAutoTotem(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.interactionManager == null) return;

        ItemStack off = player.getOffHandStack();
        if (off.isOf(Items.TOTEM_OF_UNDYING)) return;

        PlayerInventory inv = player.getInventory();
        int totemSlot = -1;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack st = inv.getStack(i);
            if (!st.isEmpty() && st.isOf(Items.TOTEM_OF_UNDYING)) {
                totemSlot = i;
                break;
            }
        }
        if (totemSlot < 0) return;

        int syncId = player.playerScreenHandler.syncId;
        // slot index inventory -> clickSlot mapping kasar
        int slotId = totemSlot < 9 ? totemSlot + 36 : totemSlot;
        try {
            client.interactionManager.clickSlot(syncId, slotId, 40, SlotActionType.SWAP, player);
        } catch (Throwable ignored) {}
    }
}
