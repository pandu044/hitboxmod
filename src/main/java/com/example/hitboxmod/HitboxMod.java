package com.example.hitboxmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.Optional;
import java.util.UUID;

public class HitboxMod implements ClientModInitializer {
    public static KeyBinding openMenu;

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

            // ========== AUTO TOTEM ==========
            if (HitboxConfig.autoTotem) {
                handleAutoTotem(client);
            }

            // ========== HITBOX / REACH ==========
            double reach = HitboxConfig.enabled ? HitboxConfig.reach : 3.0;

            EntityAttributeInstance inst = client.player.getAttributeInstance(EntityAttributes.ENTITY_INTERACTION_RANGE);
            if (inst != null && inst.getBaseValue() != reach) {
                inst.setBaseValue(reach);
            }

            MinecraftServer server = client.getServer();
            if (server != null) {
                UUID id = client.player.getUuid();
                double serverReach = HitboxConfig.enabled
                        ? HitboxConfig.reach + HitboxConfig.extra + 1.0
                        : 3.0;

                server.execute(() -> {
                    ServerPlayerEntity sp = server.getPlayerManager().getPlayer(id);
                    if (sp == null) return;
                    EntityAttributeInstance si = sp.getAttributeInstance(EntityAttributes.ENTITY_INTERACTION_RANGE);
                    if (si != null && si.getBaseValue() != serverReach) {
                        si.setBaseValue(serverReach);
                    }
                });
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

    // ==================== AUTO TOTEM LOGIC ====================
    private void handleAutoTotem(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null) return;

        ItemStack offhand = client.player.getOffHandStack();

        // Kalau sudah ada totem di offhand, tidak perlu ganti
        if (offhand.isOf(Items.TOTEM_OF_UNDYING)) return;

        PlayerInventory inv = client.player.getInventory();

        // Cari totem di inventory (termasuk hotbar)
        int totemSlot = -1;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isOf(Items.TOTEM_OF_UNDYING)) {
                totemSlot = i;
                break;
            }
        }

        if (totemSlot == -1) return; // tidak ada totem

        // Convert inventory slot ke container slot
        int containerSlot = totemSlot < 9 ? totemSlot + 36 : totemSlot;

        // Swap totem ke offhand (slot 40 = offhand)
        client.interactionManager.clickSlot(
                client.player.currentScreenHandler.syncId,
                containerSlot,
                40,
                SlotActionType.SWAP,
                client.player
        );
    }
}
