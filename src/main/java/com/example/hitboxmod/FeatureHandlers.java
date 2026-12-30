package com.example.hitboxmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public final class FeatureHandlers {

    private static boolean wasOnGround = true;
    private static boolean pearlClick = false;
    private static int wtapTicks = 0;
    private static int sprintResetTicks = 0;

    private FeatureHandlers() {}

    public static void applyReach(MinecraftClient client) {
        double reach = HitboxConfig.enabled ? HitboxConfig.reach : 3.0;
        var inst = client.player.getAttributeInstance(EntityAttributes.ENTITY_INTERACTION_RANGE);
        if (inst != null && inst.getBaseValue() != reach) inst.setBaseValue(reach);
    }

    public static void autoSprint(MinecraftClient client) {
        if (client.player.forwardSpeed > 0.01f) client.player.setSprinting(true);
    }

    public static void step(MinecraftClient client) {
        try {
            var inst = client.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
            if (inst != null) inst.setBaseValue(HitboxConfig.stepHeight);
        } catch (Throwable ignored) {}
    }

    public static void triggerBot(MinecraftClient client) {
        if (client.interactionManager == null || client.crosshairTarget == null) return;
        if (client.crosshairTarget.getType() != HitResult.Type.ENTITY) return;
        Entity e = ((EntityHitResult) client.crosshairTarget).getEntity();
        if (!(e instanceof LivingEntity) || e == client.player) return;
        try {
            if (client.player.getAttackCooldownProgress(0.5f) < HitboxConfig.triggerBotCooldown) return;
        } catch (Throwable ignored) {}
        client.interactionManager.attackEntity(client.player, e);
        client.player.swingHand(Hand.MAIN_HAND);
    }

    public static void autoEat(MinecraftClient client) {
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

    public static void spearBoost(MinecraftClient client) {
        ItemStack main = client.player.getMainHandStack();
        if (main.isEmpty()) return;
        if (!main.getItem().toString().toLowerCase().contains("spear")) return;
        client.attackCooldown = 0;
        try {
            client.player.getItemCooldownManager().set(main, 0);
        } catch (Throwable ignored) {}
    }

    public static void velocity(MinecraftClient client) {
        Vec3d v = client.player.getVelocity();
        if (Math.abs(v.x) < 0.01 && Math.abs(v.z) < 0.01) return;
        double f = HitboxConfig.velocityFactor;
        client.player.setVelocity(v.x * f, v.y, v.z * f);
    }

    public static void middlePearl(MinecraftClient client) {
        if (client.interactionManager == null) return;
        long window = client.getWindow().getHandle();
        boolean down = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_MIDDLE) == GLFW.GLFW_PRESS;
        if (!down) {
            pearlClick = false;
            return;
        }
        if (pearlClick) return;
        pearlClick = true;
        PlayerInventory inv = client.player.getInventory();
        for (int i = 0; i < 9; i++) {
            ItemStack st = inv.getStack(i);
            if (st.isEmpty()) continue;
            if (!st.getItem().toString().toLowerCase().contains("pearl")) continue;
            inv.setSelectedSlot(i);
            client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
            return;
        }
    }

    public static void autoMace(MinecraftClient client) {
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

    public static void killAura(MinecraftClient client) {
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

    public static void autoTotem(MinecraftClient client) {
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
        int slotId = totemSlot < 9 ? totemSlot + 36 : totemSlot;
        try {
            client.interactionManager.clickSlot(
                    player.playerScreenHandler.syncId, slotId, 40, SlotActionType.SWAP, player);
        } catch (Throwable ignored) {}
    }

    public static void aimAssist(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || client.world == null) return;
        Entity best = null;
        double bestAng = HitboxConfig.aimFov;
        Vec3d eye = p.getEyePos();
        float yaw = p.getYaw();
        float pitch = p.getPitch();
        for (Entity e : client.world.getPlayers()) {
            if (e == p || !(e instanceof LivingEntity living) || !living.isAlive()) continue;
            Vec3d t = e.getEntityPos().add(0, e.getHeight() * 0.6, 0);
            Vec3d d = t.subtract(eye).normalize();
            float ty = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
            float tp = (float) Math.toDegrees(-Math.asin(Math.max(-1, Math.min(1, d.y))));
            float dyaw = Math.abs(wrap(ty - yaw));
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
        float s = (float) HitboxConfig.aimStrength;
        p.setYaw(yaw + wrap(ty - yaw) * s);
        p.setPitch(pitch + (tp - pitch) * s);
    }

    private static float wrap(float a) {
        while (a > 180) a -= 360;
        while (a < -180) a += 360;
        return a;
    }

    public static void autoWTap(MinecraftClient client) {
        if (wtapTicks > 0) {
            client.options.forwardKey.setPressed(false);
            wtapTicks--;
            return;
        }
        if (client.player.handSwingTicks == 1) {
            wtapTicks = HitboxConfig.wtapTicksSetting;
        }
    }

    public static void autoShield(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p.hurtTime <= 0) return;
        ItemStack off = p.getOffHandStack();
        ItemStack main = p.getMainHandStack();
        if (!off.isOf(Items.SHIELD) && !main.isOf(Items.SHIELD)) return;
        Hand hand = off.isOf(Items.SHIELD) ? Hand.OFF_HAND : Hand.MAIN_HAND;
        if (!p.isUsingItem() && client.interactionManager != null) {
            client.interactionManager.interactItem(p, hand);
        }
    }

    public static void shieldBreaker(MinecraftClient client) {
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

    public static void speed(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (!p.isOnGround() || p.isTouchingWater()) return;
        if (p.forwardSpeed == 0 && p.sidewaysSpeed == 0) return;
        Vec3d v = p.getVelocity();
        double m = HitboxConfig.speedMultiplier;
        p.setVelocity(v.x * m, v.y, v.z * m);
    }

    public static void noFall(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p.fallDistance > HitboxConfig.noFallThreshold) {
            p.fallDistance = 0;
            Vec3d v = p.getVelocity();
            if (v.y < -0.5) p.setVelocity(v.x, -0.2, v.z);
        }
    }

    public static void jesus(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (!p.isTouchingWater() && !p.isInLava()) return;
        Vec3d v = p.getVelocity();
        p.setVelocity(v.x * 1.05, HitboxConfig.jesusBoost, v.z * 1.05);
    }

    public static void bunnyHop(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p.isOnGround() && p.forwardSpeed > 0.01f) p.jump();
    }

    public static void sprintReset(MinecraftClient client) {
        if (sprintResetTicks > 0) {
            client.player.setSprinting(false);
            sprintResetTicks--;
            return;
        }
        if (client.player.handSwingTicks == 1) {
            sprintResetTicks = HitboxConfig.sprintResetTicksSetting;
        }
    }

    public static void safeWalk(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (!p.isOnGround() || client.world == null) return;
        Vec3d pos = p.getEntityPos();
        BlockPos below = BlockPos.ofFloored(pos.x, pos.y - 0.1, pos.z);
        if (client.world.getBlockState(below).isAir()) p.setSneaking(true);
    }

    public static void autoArmor(MinecraftClient client) {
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
                client.interactionManager.clickSlot(
                        p.playerScreenHandler.syncId, slotId, 0, SlotActionType.QUICK_MOVE, p);
            } catch (Throwable ignored) {}
            return;
        }
    }

    public static void autoTool(MinecraftClient client) {
        if (client.crosshairTarget == null || client.crosshairTarget.getType() != HitResult.Type.BLOCK) return;
        if (!client.options.attackKey.isPressed()) return;
        BlockHitResult bhr = (BlockHitResult) client.crosshairTarget;
        String mat = client.world.getBlockState(bhr.getBlockPos()).getBlock().toString().toLowerCase();
        String need = "pickaxe";
        if (mat.contains("log") || mat.contains("plank") || mat.contains("chest")) need = "axe";
        else if (mat.contains("dirt") || mat.contains("sand") || mat.contains("gravel") || mat.contains("clay")) need = "shovel";
        PlayerInventory inv = client.player.getInventory();
        for (int i = 0; i < 9; i++) {
            ItemStack st = inv.getStack(i);
            if (st.isEmpty()) continue;
            if (st.getItem().toString().toLowerCase().contains(need)) {
                inv.setSelectedSlot(i);
                return;
            }
        }
    }

    public static void autoPotion(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p.getHealth() > HitboxConfig.autoPotionHp || p.isUsingItem()) return;
        for (int i = 0; i < 9; i++) {
            ItemStack st = p.getInventory().getStack(i);
            if (st.isEmpty()) continue;
            String n = st.getItem().toString().toLowerCase();
            if (!(n.contains("potion") || n.contains("bottle"))) continue;
            p.getInventory().setSelectedSlot(i);
            if (client.interactionManager != null) client.interactionManager.interactItem(p, Hand.MAIN_HAND);
            return;
        }
    }

    public static void invCleaner(MinecraftClient client) {
        if (client.currentScreen != null || client.interactionManager == null) return;
        ClientPlayerEntity p = client.player;
        PlayerInventory inv = p.getInventory();
        for (int i = 0; i < 36; i++) {
            ItemStack st = inv.getStack(i);
            if (st.isEmpty()) continue;
            String n = st.getItem().toString().toLowerCase();
            boolean junk = n.contains("cobble") || n.contains("dirt") || n.contains("gravel")
                    || n.contains("netherrack") || n.contains("rotten") || n.contains("poisonous");
            if (!junk) continue;
            int slotId = i < 9 ? i + 36 : i;
            try {
                client.interactionManager.clickSlot(
                        p.playerScreenHandler.syncId, slotId, 1, SlotActionType.THROW, p);
            } catch (Throwable ignored) {}
            return;
        }
    }

    public static void renderPlayerEsp(DrawContext context) {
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

    public static void renderReachHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.currentScreen != null) return;
        double r = HitboxConfig.enabled ? HitboxConfig.reach : 3.0;
        context.drawText(client.textRenderer, String.format("Reach: %.1f", r), 4, 50, 0xFFFFFF55, true);
    }

    public static void renderEntityHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null) return;
        int y = 160;
        Vec3d me = client.player.getEntityPos();
        int shown = 0;
        for (Entity e : client.world.getEntities()) {
            if (e == client.player || !(e instanceof LivingEntity living) || !living.isAlive()) continue;
            boolean player = e instanceof PlayerEntity;
            if (player && !HitboxConfig.playerEsp && !HitboxConfig.nametag && !HitboxConfig.tracer) continue;
            if (!player && !HitboxConfig.mobEsp) continue;
            double d = me.distanceTo(e.getEntityPos());
            if (d > 48) continue;
            String line = e.getName().getString() + " " + (int) d + "m HP:" + (int) living.getHealth();
            context.drawText(client.textRenderer, line, 4, y + shown * 11, player ? 0xFF55FFFF : 0xFFFFAA55, true);
            shown++;
            if (shown >= 10) break;
        }
    }
}
