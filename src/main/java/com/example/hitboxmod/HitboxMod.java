package com.example.hitboxmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.client.MinecraftClient;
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
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.Optional;

public class HitboxMod implements ClientModInitializer {
    public static KeyBinding openMenu;

    // Simpan slot sebelumnya sebelum switch ke mace
    private static int previousSlot = -1;

    @Override
    public void onInitializeClient() {
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hitboxmod.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_M,
                KeyBinding.Category.create(Identifier.of("hitboxmod", "main"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new HitboxScreen());
                }
            }

            if (client.player == null) return;

            // Auto Totem
            if (HitboxConfig.autoTotem) {
                handleAutoTotem(client);
            }

            // Reach
            double reach = HitboxConfig.enabled ? HitboxConfig.reach : 3.0;
            var inst = client.player.getAttributeInstance(EntityAttributes.ENTITY_INTERACTION_RANGE);
            if (inst != null && inst.getValue() != reach) {
                inst.setBaseValue(reach);
            }

            // Kill Aura
            if (HitboxConfig.killAura && HitboxConfig.enabled) {
                handleKillAura(client);
            }

            // Auto Mace
            if (HitboxConfig.autoMace) {
                handleAutoMace(client);
            }
        });

        ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> {
            if (!HitboxConfig.enabled) return false;
            if (clickCount == 0) return false;
            if (client.attackCooldown > 0) return false;
            if (client.world == null || client.interactionManager == null) return false;

            HitResult cross = client.crosshairTarget;
            if (cross != null && cross.getType() == HitResult.Type.ENTITY) {
                return false;
            }

            Vec3d eye = player.getEyePos();
            Vec3d look = player.getRotationVec(1.0f);
            double reach = HitboxConfig.reach;
            Vec3d end = eye.add(look.multiply(reach));

            double blockDist = Double.MAX_VALUE;
            if (cross != null && cross.getType() == HitResult.Type.BLOCK) {
                blockDist = cross.getPos().distanceTo(eye);
            }

            Entity best = null;
            double bestDist = Double.MAX_VALUE;

            for (Entity e : client.world.getEntities()) {
                if (!(e instanceof LivingEntity) || e == player || !e.isAlive() || e.isRemoved()) continue;
                if (e == player.getVehicle()) continue;

                Optional<Vec3d> hit = e.getBoundingBox().raycast(eye, end);
                if (hit.isEmpty()) continue;

                double d = hit.get().distanceTo(eye);
                if (d < bestDist && d <= reach) {
                    bestDist = d;
                    best = e;
                }
            }

            if (best == null || bestDist >= blockDist) return false;

            client.interactionManager.attackEntity(player, best);
            player.swingHand(Hand.MAIN_HAND);
            client.attackCooldown = 10;

            return true;
        });
    }

    // ==================== AUTO MACE ====================
    private void handleAutoMace(MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null) return;

        ClientPlayerEntity player = client.player;

        // Harus di udara (tidak di tanah)
        if (player.isOnGround()) {
            // Kalau sudah di tanah, kembalikan ke slot sebelumnya (opsional)
            return;
        }

        // Cari mace di hotbar (slot 0-8)
        int maceSlot = -1;
        PlayerInventory inv = player.getInventory();
        for (int i = 0; i < 9; i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isOf(Items.MACE)) {
                maceSlot = i;
                break;
            }
        }

        if (maceSlot == -1) return; // tidak ada mace di hotbar

        // Cari player terdekat
        Entity nearestPlayer = null;
        double nearestDist = Double.MAX_VALUE;
        Vec3d myPos = player.getPos();

        for (Entity e : client.world.getEntities()) {
            if (!(e instanceof PlayerEntity other)) continue;
            if (other == player || !other.isAlive() || other.isRemoved()) continue;
            if (other.isSpectator()) continue;

            double dist = myPos.distanceTo(other.getPos());
            if (dist < nearestDist) {
                nearestDist = dist;
                nearestPlayer = other;
            }
        }

        if (nearestPlayer == null) return;

        // Kalau jarak <= maceSwitchDistance → switch ke mace
        if (nearestDist <= HitboxConfig.maceSwitchDistance) {
            if (inv.selectedSlot != maceSlot) {
                previousSlot = inv.selectedSlot;
                inv.selectedSlot = maceSlot;
            }
        }

        // Kalau sudah dekat (dalam reach) → otomatis serang
        double attackReach = HitboxConfig.enabled ? HitboxConfig.reach : 3.0;
        if (nearestDist <= attackReach + 1.0) {
            // Pastikan lagi lagi pakai mace
            if (inv.selectedSlot != maceSlot) {
                inv.selectedSlot = maceSlot;
            }

            // Cek cooldown
            if (player.getAttackCooldownProgress(0.5f) < 1.0f) return;
            if (client.attackCooldown > 0) return;

            client.interactionManager.attackEntity(player, nearestPlayer);
            player.swingHand(Hand.MAIN_HAND);
            client.attackCooldown = 10;
        }
    }

    private void handleKillAura(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null || client.world == null) return;
        if (client.player.getAttackCooldownProgress(0.5f) < 1.0f) return;
        if (client.attackCooldown > 0) return;

        ClientPlayerEntity player = client.player;
        Vec3d eye = player.getEyePos();
        double reach = HitboxConfig.reach;

        Entity best = null;
        double bestDist = Double.MAX_VALUE;

        for (Entity e : client.world.getEntities()) {
            if (!(e instanceof LivingEntity)) continue;
            if (e == player || !e.isAlive() || e.isRemoved()) continue;
            if (e == player.getVehicle()) continue;

            if (HitboxConfig.killAuraPlayersOnly && !(e instanceof PlayerEntity)) continue;

            if (e instanceof PlayerEntity other && other.isSpectator()) continue;

            double boxDist = Math.sqrt(e.getBoundingBox().squaredMagnitude(eye));

            if (boxDist <= reach && boxDist < bestDist) {
                bestDist = boxDist;
                best = e;
            }
        }

        if (best == null) return;

        client.interactionManager.attackEntity(player, best);
        player.swingHand(Hand.MAIN_HAND);
        client.attackCooldown = 10;
    }

    private void handleAutoTotem(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null) return;

        ItemStack offhand = client.player.getOffHandStack();
        if (offhand.isOf(Items.TOTEM_OF_UNDYING)) return;

        PlayerInventory inv = client.player.getInventory();

        int totemSlot = -1;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isOf(Items.TOTEM_OF_UNDYING)) {
                totemSlot = i;
                break;
            }
        }

        if (totemSlot == -1) return;

        int containerSlot = totemSlot < 9 ? totemSlot + 36 : totemSlot;

        client.interactionManager.clickSlot(
                client.player.playerScreenHandler.syncId,
                containerSlot,
                40,
                SlotActionType.SWAP,
                client.player
        );
    }
}
