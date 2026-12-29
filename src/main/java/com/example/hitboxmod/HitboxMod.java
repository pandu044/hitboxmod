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
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class HitboxMod implements ClientModInitializer {

    public static KeyBinding openMenu;
    private static boolean wasOnGround = true;
    private static boolean pearlClick = false;
    private static int wtapTicks = 0;
    private static int sprintResetTicks = 0;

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
                if (client.currentScreen == null) {
                    client.setScreen(new HitboxScreen());
                }
            }
            if (client.player == null) {
                return;
            }

            try { applyReach(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoTotem) handleAutoTotem(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.killAura) handleKillAura(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoMace) handleAutoMace(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.spearBoost) handleSpearBoost(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoSprint) handleAutoSprint(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.step) handleStep(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.triggerBot) handleTriggerBot(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoEat) handleAutoEat(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.velocity) handleVelocity(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.middlePearl) handleMiddlePearl(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.aimAssist) handleAimAssist(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoWTap) handleAutoWTap(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoShield) handleAutoShield(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.shieldBreaker) handleShieldBreaker(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.speed) handleSpeed(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.noFall) handleNoFall(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.jesus) handleJesus(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.bunnyHop) handleBunnyHop(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.sprintReset) handleSprintReset(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.safeWalk) handleSafeWalk(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoArmor) handleAutoArmor(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoTool) handleAutoTool(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.autoPotion) handleAutoPotion(client); } catch (Exception ignored) {}
            try { if (HitboxConfig.invCleaner) handleInvCleaner(client); } catch (Exception ignored) {}
        });

        HudRenderCallback.EVENT.register((context, tick) -> {
            try { if (HitboxConfig.playerEsp) renderPlayerEsp(context); } catch (Exception ignored) {}
            try { if (HitboxConfig.reachHud) renderReachHud(context); } catch (Exception ignored) {}
            try {
                if (HitboxConfig.mobEsp || HitboxConfig.nametag || HitboxConfig.tracer) {
                    renderEntityHud(context);
                }
            } catch (Exception ignored) {}
        });
    }

    private void applyReach(MinecraftClient client) {
        double reach = HitboxConfig.enabled ? HitboxConfig.reach : 3.0;
        var inst = client.player.getAttributeInstance(EntityAttributes.ENTITY_INTERACTION_RANGE);
        if (inst != null && inst.getBaseValue() != reach) {
            inst.setBaseValue(reach);
        }
    }

    private void handleAutoSprint(MinecraftClient client) {
        if (client.player.forwardSpeed > 0.01f) {
            client.player.setSprinting(true);
        }
    }

    private void handleStep(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null) {
            return;
        }
        try {
            var inst = p.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
            if (inst != null) {
                inst.setBaseValue(1.25);
            }
        } catch (Throwable ignored) {
        }
    }

    private void handleTriggerBot(MinecraftClient client) {
        if (client.interactionManager == null || client.crosshairTarget == null) {
            return;
        }
        if (client.crosshairTarget.getType() != HitResult.Type.ENTITY) {
            return;
        }
        Entity e = ((EntityHitResult) client.crosshairTarget).getEntity();
        if (!(e instanceof LivingEntity) || e == client.player) {
            return;
        }
        try {
            if (client.player.getAttackCooldownProgress(0.5f) < 0.9f) {
                return;
            }
        } catch (Throwable ignored) {
        }
        client.interactionManager.attackEntity(client.player, e);
        client.player.swingHand(Hand.MAIN_HAND);
    }

    private void handleAutoEat(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p.getHungerManager().getFoodLevel() > 14 || p.isUsingItem()) {
            return;
        }
        for (int i = 0; i < 9; i++) {
            ItemStack st = p.getInventory().getStack(i);
            if (st.isEmpty()) {
                continue;
            }
            String n = st.getItem().toString().toLowerCase();
            boolean food = n.contains("apple") || n.contains("bread") || n.contains("cooked")
                    || n.contains("beef") || n.contains("pork") || n.contains("chicken")
                    || n.contains("carrot") || n.contains("potato") || n.contains("cookie")
                    || n.contains("melon") || n.contains("stew") || n.contains("chorus");
            if (!food) {
                continue;
            }
            p.getInventory().setSelectedSlot(i);
            if (client.interactionManager != null) {
                client.interactionManager.interactItem(p, Hand.MAIN_HAND);
            }
            return;
        }
    }

    private void renderPlayerEsp(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null) {
            return;
        }
        List<String> lines = new ArrayList<>();
        Vec3d me = client.player.getEntityPos();
        for (PlayerEntity p : client.world.getPlayers()) {
            if (p == client.player) {
                continue;
            }
            double d = me.distanceTo(p.getEntityPos());
            if (d <= 64) {
                lines.add(p.getName().getString() + " " + (int) d + "m");
            }
        }
        int y = 140;
        context.fill(2, y - 4, 110, y + 14 + Math.min(lines.size(), 8) * 11, 0xAA000000);
        context.drawText(client.textRenderer, "PLAYER ESP", 4, y - 2, 0xFF55FFFF, true);
        for (int i = 0; i < Math.min(lines.size(), 8); i++) {
            context.drawText(client.textRenderer, lines.get(i), 4, y + 12 + i * 11, 0xFFFFFFFF, true);
        }
    }

    private void handleSpearBoost(MinecraftClient client) {
        if (client.player == null) {
            return;
        }
        ItemStack main = client.player.getMainHandStack();
        if (main.isEmpty()) {
            return;
        }
        if (!main.getItem().toString().toLowerCase().contains("spear")) {
            return;
        }
        client.attackCooldown = 0;
        try {
            client.player.getItemCooldownManager().set(main, 0);
        } catch (Throwable ignored) {
        }
    }

    private void handleVelocity(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null) {
            return;
        }
        Vec3d v = p.getVelocity();
        if (Math.abs(v.x) < 0.01 && Math.abs(v.z) < 0.01) {
            return;
        }
        p.setVelocity(v.x * 0.25, v.y, v.z * 0.25);
    }

    private void handleMiddlePearl(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null) {
            return;
        }
        long window = client.getWindow().getHandle();
        boolean down = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_MIDDLE) == GLFW.GLFW_PRESS;
        if (!down) {
            pearlClick = false;
            return;
        }
        if (pearlClick) {
            return;
        }
        pearlClick = true;
        ClientPlayerEntity p = client.player;
        PlayerInventory inv = p.getInventory();
        for (int i = 0; i < 9; i++) {
            ItemStack st = inv.getStack(i);
            if (st.isEmpty()) {
                continue;
            }
            if (!st.getItem().toString().toLowerCase().contains("pearl")) {
                continue;
            }
            inv.setSelectedSlot(i);
            client.interactionManager.interactItem(p, Hand.MAIN_HAND);
            return;
        }
    }

    private void handleAutoMace(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (client.world == null || client.interactionManager == null) {
            return;
        }
        boolean onGround = player.isOnGround();
        boolean jumped = wasOnGround && !onGround;
        wasOnGround = onGround;
        if (!jumped) {
            return;
        }
        PlayerEntity nearest = null;
        double best = HitboxConfig.maceDistance;
        Vec3d myPos = player.getEntityPos();
        for (PlayerEntity other : client.world.getPlayers()) {
            if (other == player) {
                continue;
            }
            double dist = myPos.distanceTo(other.getEntityPos());
            if (dist < best) {
                best = dist;
                nearest = other;
            }
        }
        if (nearest == null) {
            return;
        }
        int maceSlot = -1;
        PlayerInventory inv = player.getInventory();
        for (int i = 0; i < 9; i++) {
            ItemStack st = inv.getStack(i);
            if (!st.isEmpty() && st.isOf(Items.MACE)) {
                maceSlot = i;
                break;
            }
        }
        if (maceSlot < 0) {
            return;
        }
        inv.setSelectedSlot(maceSlot);
        if (best <= 6.0) {
            client.interactionManager.attackEntity(player, nearest);
            player.swingHand(Hand.MAIN_HAND);
        }
    }

    private void handleKillAura(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (client.world == null || client.interactionManager == null) {
            return;
        }
        try {
            if (player.getAttackCooldownProgress(0.5f) < 0.9f) {
                return;
            }
        } catch (Throwable ignored) {
        }
        double range = HitboxConfig.enabled ? HitboxConfig.reach : 3.0;
        Vec3d eye = player.getEyePos();
        Entity best = null;
        double bestDist = range;
        Box box = player.getBoundingBox().expand(range);
        for (Entity e : client.world.getOtherEntities(player, box)) {
            if (!(e instanceof LivingEntity living) || !living.isAlive() || e == player) {
                continue;
            }
            if (HitboxConfig.killAuraPlayersOnly && !(e instanceof PlayerEntity)) {
                continue;
            }
            if (HitboxConfig.criticals && (player.isOnGround() || player.getVelocity().y >= -0.08)) {
                continue;
            }
            double dist = eye.distanceTo(e.getEntityPos());
            if (dist < bestDist) {
                bestDist = dist;
                best = e;
            }
        }
        if (best == null) {
            return;
        }
        client.interactionManager.attackEntity(player, best);
        player.swingHand(Hand.MAIN_HAND);
    }

    private void handleAutoTotem(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (client.interactionManager == null) {
            return;
        }
        if (player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            return;
        }
        PlayerInventory inv = player.getInventory();
        int totemSlot = -1;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack st = inv.getStack(i);
            if (!st.isEmpty() && st.isOf(Items.TOTEM_OF_UNDYING)) {
                totemSlot = i;
                break;
            }
        }
        if (totemSlot < 0) {
            return;
        }
        int syncId = player.playerScreenHandler.syncId;
        int slotId = totemSlot < 9 ? totemSlot + 36 : totemSlot;
        try {
            client.interactionManager.clickSlot(syncId, slotId, 40, SlotActionType.SWAP, player);
        } catch (Throwable ignored) {
        }
    }

    private void handleAimAssist(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || client.world == null) {
            return;
        }
        Entity best = null;
        double bestAng = 25.0;
        Vec3d eye = p.getEyePos();
        float yaw = p.getYaw();
        float pitch = p.getPitch();
        for (Entity e : client.world.getPlayers()) {
            if (e == p || !(e instanceof LivingEntity living) || !living.isAlive()) {
                continue;
            }
            Vec3d t = e.getEntityPos().add(0, e.getHeight() * 0.6, 0);
            Vec3d d = t.subtract(eye).normalize();
            float ty = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
            float tp = (float) Math.toDegrees(-Math.asin(Math.max(-1, Math.min(1, d.y))));
            float dyaw = Math.abs(wrapDegrees(ty - yaw));
            float dpitch = Math.abs(tp - pitch);
            double ang = Math.sqrt(dyaw * dyaw + dpitch * dpitch);
            if (ang < bestAng && eye.distanceTo(e.getEntityPos()) <= 6.0) {
                bestAng = ang;
                best = e;
            }
        }
        if (best == null) {
            return;
        }
        Vec3d t = best.getEntityPos().add(0, best.getHeight() * 0.6, 0);
        Vec3d d = t.subtract(eye).normalize();
        float ty = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
        float tp = (float) Math.toDegrees(-Math.asin(Math.max(-1, Math.min(1, d.y))));
        p.setYaw(yaw + wrapDegrees(ty - yaw) * 0.35f);
        p.setPitch(pitch + (tp - pitch) * 0.35f);
    }

    private static float wrapDegrees(float a) {
        while (a > 180) {
            a -= 360;
        }
        while (a < -180) {
            a += 360;
        }
        return a;
    }

    private void handleAutoWTap(MinecraftClient client) {
        if (wtapTicks > 0) {
            client.options.forwardKey.setPressed(false);
            wtapTicks--;
            return;
        }
        if (client.player.handSwingTicks == 1) {
            wtapTicks = 2;
        }
    }

    private void handleAutoShield(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p.hurtTime <= 0) {
            return;
        }
        ItemStack off = p.getOffHandStack();
        ItemStack main = p.getMainHandStack();
        boolean hasShield = off.isOf(Items.SHIELD) || main.isOf(Items.SHIELD);
        if (!hasShield) {
            return;
        }
        Hand hand = off.isOf(Items.SHIELD) ? Hand.OFF_HAND : Hand.MAIN_HAND;
        if (!p.isUsingItem() && client.interactionManager != null) {
            client.interactionManager.interactItem(p, hand);
        }
    }

    private void handleShieldBreaker(MinecraftClient client) {
        if (client.interactionManager == null || client.crosshairTarget == null) {
            return;
        }
        if (client.crosshairTarget.getType() != HitResult.Type.ENTITY) {
            return;
        }
        Entity e = ((EntityHitResult) client.crosshairTarget).getEntity();
        if (!(e instanceof PlayerEntity pl) || !pl.isBlocking()) {
            return;
        }
        PlayerInventory inv = client.player.getInventory();
        for (int i = 0; i < 9; i++) {
            ItemStack st = inv.getStack(i);
            if (st.isEmpty()) {
                continue;
            }
            if (!st.getItem().toString().toLowerCase().contains("axe")) {
                continue;
            }
            inv.setSelectedSlot(i);
            client.interactionManager.attackEntity(client.player, e);
            client.player.swingHand(Hand.MAIN_HAND);
            return;
        }
    }

    private void handleSpeed(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (!p.isOnGround() || p.isTouchingWater()) {
            return;
        }
        if (p.forwardSpeed == 0 && p.sidewaysSpeed == 0) {
            return;
        }
        Vec3d v = p.getVelocity();
        p.setVelocity(v.x * 1.35, v.y, v.z * 1.35);
    }

    private void handleNoFall(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p.fallDistance > 2.5f) {
            p.fallDistance = 0;
            Vec3d v = p.getVelocity();
            if (v.y < -0.5) {
                p.setVelocity(v.x, -0.2, v.z);
            }
        }
    }

    private void handleJesus(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (!p.isTouchingWater() && !p.isInLava()) {
            return;
        }
        Vec3d v = p.getVelocity();
        p.setVelocity(v.x * 1.05, 0.05, v.z * 1.05);
    }

    private void handleBunnyHop(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (!p.isOnGround()) {
            return;
        }
        if (p.forwardSpeed > 0.01f) {
            p.jump();
        }
    }

    private void handleSprintReset(MinecraftClient client) {
        if (sprintResetTicks > 0) {
            client.player.setSprinting(false);
            sprintResetTicks--;
            return;
        }
        if (client.player.handSwingTicks == 1) {
            sprintResetTicks = 2;
        }
    }

    private void handleSafeWalk(MinecraftClient client) {
        ClientPlayerEntity p = client.play).toLowerCase().contains("pearl")) continue;
            inv.setSelectedSlot(i);
            client.interactionManager.interactItem(p, Hand.MAIN_HAND);
            return;
        }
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
            if (!(e instanceof LivingEntity living) || !living.isAlive() || e == player) continue;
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

    private void handleAimAssist(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || client.world == null) return;
        Entity best = null;
        double bestAng = 25.0;
        Vec3d eye = p.getEyePos();
        float yaw = p.getYaw();
        float pitch = p.getPitch();
        for (Entity e : client.world.getPlayers()) {
            if (e == p || !(e instanceof LivingEntity living) || !living.isAlive()) continue;
            Vec3d t = e.getEntityPos().add(0, e.getHeight() * 0.6, 0);
            Vec3d d = t.subtract(eye).normalize();
            float ty = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
            float tp = (float) Math.toDegrees(-Math.asin(Math.max(-1, Math.min(1, d.y))));
            float dyaw = Math.abs(wrapDegrees(ty - yaw));
            float dpitch = Math.abs(tp - pitch);
            double ang = Math.sqrt(dyaw * dyaw + dpitch * dpitch);
            if (ang < bestAng && eye.distanceTo(e.getEntityPos()) <= 6.0) {
                bestAng = ang;
                best = e;
            }
        }
        if (best == null) return;
        Vec3d t = best.getEntityPos().add(0, best.getHeight() * 0.6, 0);
        Vec3d d = t.subtract(eye).normalize();
        float ty = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
        float tp = (float) Math.toDegrees(-Math.asin(Math.max(-1, Math.min(1, d.y))));
        p.setYaw(yaw + wrapDegrees(ty - yaw) * 0.35f);
        p.setPitch(pitch + (tp - pitch) * 0.35f);
    }

    private static float wrapDegrees(float a) {
        while (a > 180) a -= 360;
        while (a < -180) a += 360;
        return a;
    }

    private void handleAutoWTap(MinecraftClient client) {
        if (wtapTicks > 0) {
            client.options.forwardKey.setPressed(false);
            wtapTicks--;
            return;
        }
        if (client.player.handSwingTicks == 1) wtapTicks = 2;
    }

    private void handleAutoShield(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p.hurtTime <= 0) return;
        ItemStack off = p.getOffHandStack();
        ItemStack main = p.getMainHandStack();
        boolean hasShield = off.isOf(Items.SHIELD) || main.isOf(Items.SHIELD);
        if (!hasShield) return;
        Hand hand = off.isOf(Items.SHIELD) ? Hand.OFF_HAND : Hand.MAIN_HAND;
        if (!p.isUsingItem() && client.interactionManager != null) {
            client.interactionManager.interactItem(p, hand);
        }
    }

    private void handleShieldBreaker(MinecraftClient client) {
        if (client.interactionManager == null || client.crosshairTarget == null) return;
        if (client.crosshairTarget.getType() != HitResult.Type.ENTITY) return;
        Entity e = ((EntityHitResult) client.crosshairTarget).getEntity();
        if (!(e instanceof PlayerEntity pl) || !pl.isBlocking()) return;
        PlayerInventory inv = client.player.getInventory();
        for (int i = 0; i < 9; i++) {
            ItemStack st = inv.getStack(i);
            if (st.isEmpty()) continue;
            if (!st.getItem().toString().toLowerCase().contains("axe")) continue;
            inv.setSelectedSlot(i);
            client.interactionManager.attackEntity(client.player, e);
            client.player.swingHand(Hand.MAIN_HAND);
            return;
        }
    }

    private void handleSpeed(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (!p.isOnGround() || p.isTouchingWater()) return;
        if (p.forwardSpeed == 0 && p.sidewaysSpeed == 0) return;
        Vec3d v = p.getVelocity();
        p.setVelocity(v.x * 1.35, v.y, v.z * 1.35);
    }

    private void handleNoFall(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p.fallDistance > 2.5f) {
            p.fallDistance = 0;
            Vec3d v = p.getVelocity();
            if (v.y < -0.5) p.setVelocity(v.x, -0.2, v.z);
        }
    }

    private void handleJesus(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (!p.isTouchingWater() && !p.isInLava()) return;
        Vec3d v = p.getVelocity();
        p.setVelocity(v.x * 1.05, 0.05, v.z * 1.05);
    }

    private void handleBunnyHop(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (!p.isOnGround()) return;
        if (p.forwardSpeed > 0.01f) p.jump();
    }

    private void handleSprintReset(MinecraftClient client) {
        if (sprintResetTicks > 0) {
            client.player.setSprinting(false);
            sprintResetTicks--;
            return;
        }
        if (client.player.handSwingTicks == 1) sprintResetTicks = 2;
    }

    private void handleSafeWalk(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (!p.isOnGround() || client.world == null) return;
        Vec3d pos = p.getEntityPos();
        BlockPos below = BlockPos.ofFloored(pos.x, pos.y - 0.1, pos.z);
        if (client.world.getBlockState(below).isAir()) {
            p.setSneaking(true);
        }
    }

    private void handleAutoArmor(MinecraftClient client) {
        if (client.interactionManager == null || client.currentScreen != null) return;
        ClientPlayerEntity p = client.player;
        PlayerInventory inv = p.getInventory();
        for (int i = 0; i < 36; i++) {
            ItemStack st = inv.getStack(i);
            if (st.isEmpty()) continue;
            String n = st.getItem().toString().toLowerCase();
            boolean armor = n.contains("helmet") || n.contains("chestplate") || n.contains("leggings")
                    || n.contains("boots") || n.contains("cap") || n.contains("tunic") || n.contains("pants");
            if (!armor) continue;
            int slotId = i < 9 ? i + 36 : i;
            try {
                client.interactionManager.clickSlot(p.playerScreenHandler.syncId, slotId, 0, SlotActionType.QUICK_MOVE, p);
            } catch (Throwable ignored) {}
            return;
        }
    }

    private void handleAutoTool(MinecraftClient client) {
        if (client.crosshairTarget == null || client.crosshairTarget.getType() != HitResult.Type.BLOCK) return;
        if (!client.options.attackKey.isPressed()) return;
        BlockHitResult bhr = (BlockHitResult) client.crosshairTarget;
        String mat = client.world.getBlockState(bhr.getBlockPos()).getBlock().toString().toLaceSlot = -1;
        PlayerInventory inv = player.getInventory();
        for (int i = 0; i < 9; i++) {
            ItemStack st = inv.getStack(i);
            if (!st.isEmpty() && st.isOf(Items.MACE)) {
                maceSlot = i;
                break;
            }
        }
        if (maceSlot < 0) {
            return;
        }
        inv.setSelectedSlot(maceSlot);
        if (best <= 6.0) {
            client.interactionManager.attackEntity(player, nearest);
            player.swingHand(Hand.MAIN_HAND);
        }
    }

    private void handleKillAura(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (client.world == null || client.interactionManager == null) {
            return;
        }
        try {
            if (player.getAttackCooldownProgress(0.5f) < 0.9f) {
                return;
            }
        } catch (Throwable ignored) {
        }

        double range = HitboxConfig.enabled ? HitboxConfig.reach : 3.0;
        Vec3d eye = player.getEyePos();
        Entity best = null;
        double bestDist = range;
        Box box = player.getBoundingBox().expand(range);

        for (Entity e : client.world.getOtherEntities(player, box)) {
            if (!(e instanceof LivingEntity living)) {
                continue;
            }
            if (!living.isAlive()) {
                continue;
            }
            if (e == player) {
                continue;
            }
            if (HitboxConfig.killAuraPlayersOnly && !(e instanceof PlayerEntity)) {
                continue;
            }
            if (HitboxConfig.criticals && (player.isOnGround() || player.getVelocity().y >= -0.08)) {
                continue;
            }
            double dist = eye.distanceTo(e.getEntityPos());
            if (dist < bestDist) {
                bestDist = dist;
                best = e;
            }
        }
        if (best == null) {
            return;
        }
        client.interactionManager.attackEntity(player, best);
        player.swingHand(Hand.MAIN_HAND);
    }

    private void handleAutoTotem(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (client.interactionManager == null) {
            return;
        }
        if (player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            return;
        }

        PlayerInventory inv = player.getInventory();
        int totemSlot = -1;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack st = inv.getStack(i);
            if (!st.isEmpty() && st.isOf(Items.TOTEM_OF_UNDYING)) {
                totemSlot = i;
                break;
            }
        }
        if (totemSlot < 0) {
            return;
        }

        int syncId = player.playerScreenHandler.syncId;
        int slotId = totemSlot < 9 ? totemSlot + 36 : totemSlot;
        try {
            client.interactionManager.clickSlot(syncId, slotId, 40, SlotActionType.SWAP, player);
        } catch (Throwable ignored) {
        }
    }
}
