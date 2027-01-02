package com.example.hitboxmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class FeatureHandlers {

    private static boolean wasOnGround = true;
    private static boolean pearlClick = false;
    private static int crystalTick = 0;
    private static int webTick = 0;
    private static int anchorTick = 0;
    private static boolean fakeSpawned = false;
    private static int wtapTicks = 0;
    private static int sprintResetTicks = 0;
    private static int armorTick = 0;
    private static int potionTick = 0;
    private static int cleanTick = 0;

    public static void applyReach(MinecraftClient client) {
        if (client.player == null) return;
        double reach = HitboxConfig.enabled ? HitboxConfig.reach : 3.0;
        try {
            var inst = client.player.getAttributeInstance(EntityAttributes.ENTITY_INTERACTION_RANGE);
            if (inst != null && inst.getBaseValue() != reach) inst.setBaseValue(reach);
        } catch (Throwable ignored) {}
    }

    public static void autoSprint(MinecraftClient client) {
        if (client.player != null && client.player.forwardSpeed > 0.01f) {
            client.player.setSprinting(true);
        }
    }

    public static void step(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null) return;
        try {
            var inst = p.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
            if (inst != null) inst.setBaseValue(HitboxConfig.stepHeight);
        } catch (Throwable ignored) {}
    }

    public static void speed(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || !p.isOnGround()) return;
        Vec3d v = p.getVelocity();
        double m = HitboxConfig.speedMultiplier;
        p.setVelocity(v.x * m, v.y, v.z * m);
    }

    public static void noFall(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null) return;
        if (p.fallDistance > HitboxConfig.noFallThreshold) p.fallDistance = 0;
    }

    public static void jesus(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null) return;
        if (p.isTouchingWater() || p.isInLava()) {
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x, HitboxConfig.jesusBoost, v.z);
        }
    }

    public static void bunnyHop(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null) return;
        if (p.isOnGround() && p.forwardSpeed > 0.01f) p.jump();
    }

    public static void triggerBot(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null || client.crosshairTarget == null) return;
        if (client.crosshairTarget.getType() != HitResult.Type.ENTITY) return;
        Entity e = ((EntityHitResult) client.crosshairTarget).getEntity();
        if (!(e instanceof LivingEntity) || e == client.player) return;
        try {
            if (client.player.getAttackCooldownProgress(0.5f) < HitboxConfig.triggerBotCooldown) return;
        } catch (Throwable ignored) {}
        client.interactionManager.attackEntity(client.player, e);
        client.player.swingHand(Hand.MAIN_HAND);
    }

    public static void killAura(MinecraftClient client) {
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
            if (!(e instanceof LivingEntity living) || !living.isAlive()) continue;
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

    public static void autoTotem(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.interactionManager == null) return;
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

    public static void autoMace(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || client.interactionManager == null) return;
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
        PlayerInventory inv = player.getInventory();
        int maceSlot = -1;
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

    public static void lungeMacro(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null) return;

        ItemStack main = p.getMainHandStack();
        if (main.isEmpty()) return;
        if (!main.getItem().toString().toLowerCase().contains("spear")) return;

        try {
            p.getItemCooldownManager().set(main, 0);
        } catch (Throwable ignored) {}

        if (!client.options.attackKey.isPressed()) return;

        try {
            p.resetLastAttackedTicks();
        } catch (Throwable ignored) {}

        p.swingHand(Hand.MAIN_HAND);

        if (client.interactionManager != null) {
            try {
                client.interactionManager.interactItem(p, Hand.MAIN_HAND);
            } catch (Throwable ignored) {}
        }
    }

    public static void autoEat(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || client.interactionManager == null) return;
        if (p.getHungerManager().getFoodLevel() > 14 || p.isUsingItem()) return;
        for (int i = 0; i < 9; i++) {
            ItemStack st = p.getInventory().getStack(i);
            if (st.isEmpty()) continue;
            String n = st.getItem().toString().toLowerCase();
            boolean food = n.contains("apple") || n.contains("bread") || n.contains("cooked")
                    || n.contains("beef") || n.contains("pork") || n.contains("chicken")
                    || n.contains("carrot") || n.contains("potato") || n.contains("cookie");
            if (!food) continue;
            p.getInventory().setSelectedSlot(i);
            client.interactionManager.interactItem(p, Hand.MAIN_HAND);
            return;
        }
    }

    public static void velocity(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null) return;
        Vec3d v = p.getVelocity();
        if (Math.abs(v.x) < 0.01 && Math.abs(v.z) < 0.01) return;
        double f = HitboxConfig.velocityFactor;
        p.setVelocity(v.x * f, v.y, v.z * f);
    }

    public static void middlePearl(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null) return;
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

    public static void aimAssist(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || client.world == null) return;
        Entity best = null;
        double bestAng = HitboxConfig.aimFov;
        Vec3d eye = p.getEyePos();
        for (PlayerEntity o : client.world.getPlayers()) {
            if (o == p) continue;
            Vec3d to = o.getEyePos().subtract(eye).normalize();
            Vec3d look = p.getRotationVec(1f);
            double dot = look.dotProduct(to);
            double ang = Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, dot))));
            if (ang < bestAng) {
                bestAng = ang;
                best = o;
            }
        }
        if (best == null) return;
        Vec3d to = best.getEyePos().subtract(eye);
        double yaw = Math.toDegrees(Math.atan2(-to.x, to.z));
        double pitch = Math.toDegrees(-Math.atan2(to.y, Math.sqrt(to.x * to.x + to.z * to.z)));
        float s = (float) HitboxConfig.aimStrength;
        p.setYaw(p.getYaw() + (float) (yaw - p.getYaw()) * s);
        p.setPitch(p.getPitch() + (float) (pitch - p.getPitch()) * s);
    }

    public static void boatFly(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || p.getVehicle() == null) return;
        Entity boat = p.getVehicle();
        if (!boat.getType().toString().toLowerCase().contains("boat")) return;
        double speed = 1.1;
        float yaw = p.getYaw();
        double rad = Math.toRadians(yaw);
        double x = 0, z = 0, y = 0;
        if (client.options.forwardKey.isPressed()) {
            x -= Math.sin(rad) * speed;
            z += Math.cos(rad) * speed;
        }
        if (client.options.backKey.isPressed()) {
            x += Math.sin(rad) * speed;
            z -= Math.cos(rad) * speed;
        }
        if (client.options.jumpKey.isPressed()) y = 0.6;
        if (client.options.sneakKey.isPressed()) y = -0.6;
        boat.setVelocity(x, y, z);
    }

    public static void flight(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || p.getVehicle() != null) return;
        double s = HitboxConfig.flightSpeed * 0.4;
        float yaw = p.getYaw();
        double rad = Math.toRadians(yaw);
        double x = 0, z = 0, y = 0;
        if (client.options.forwardKey.isPressed()) {
            x -= Math.sin(rad) * s;
            z += Math.cos(rad) * s;
        }
        if (client.options.backKey.isPressed()) {
            x += Math.sin(rad) * s;
            z -= Math.cos(rad) * s;
        }
        if (client.options.leftKey.isPressed()) {
            x += Math.cos(rad) * s;
            z += Math.sin(rad) * s;
        }
        if (client.options.rightKey.isPressed()) {
            x -= Math.cos(rad) * s;
            z -= Math.sin(rad) * s;
        }
        if (client.options.jumpKey.isPressed()) y = s;
        if (client.options.sneakKey.isPressed()) y = -s;
        p.setVelocity(x, y, z);
        p.fallDistance = 0;
    }

    public static void scaffold(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || client.world == null || client.interactionManager == null) return;
        if (p.isOnGround()) return;
        BlockPos below = p.getBlockPos().down();
        if (!client.world.getBlockState(below).isAir()) return;
        PlayerInventory inv = p.getInventory();
        int slot = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack st = inv.getStack(i);
            if (!st.isEmpty() && st.getItem() instanceof BlockItem) {
                slot = i;
                break;
            }
        }
        if (slot < 0) return;
        inv.setSelectedSlot(slot);
        BlockHitResult bhr = new BlockHitResult(Vec3d.ofCenter(below), Direction.UP, below, false);
        client.interactionManager.interactBlock(p, Hand.MAIN_HAND, bhr);
        p.swingHand(Hand.MAIN_HAND);
    }

    public static void autoWeb(MinecraftClient client) {
        if (++webTick % 5 != 0) return;
        ClientPlayerEntity p = client.player;
        if (p == null || client.world == null || client.interactionManager == null) return;
        PlayerInventory inv = p.getInventory();
        int webSlot = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack st = inv.getStack(i);
            if (!st.isEmpty() && st.getItem().toString().toLowerCase().contains("cobweb")) {
                webSlot = i;
                break;
            }
        }
        if (webSlot < 0) return;
        PlayerEntity target = null;
        double best = 4.5;
        Vec3d me = p.getEntityPos();
        for (PlayerEntity o : client.world.getPlayers()) {
            if (o == p) continue;
            double d = me.distanceTo(o.getEntityPos());
            if (d < best) {
                best = d;
                target = o;
            }
        }
        if (target == null) return;
        BlockPos pos = target.getBlockPos();
        if (!client.world.getBlockState(pos).isAir()) return;
        inv.setSelectedSlot(webSlot);
        BlockHitResult bhr = new BlockHitResult(Vec3d.ofCenter(pos), Direction.UP, pos.down(), false);
        client.interactionManager.interactBlock(p, Hand.MAIN_HAND, bhr);
        p.swingHand(Hand.MAIN_HAND);
    }

    public static void autoCrystal(MinecraftClient client) {
        if (++crystalTick % 4 != 0) return;
        ClientPlayerEntity p = client.player;
        if (p == null || client.world == null || client.interactionManager == null) return;
        Box box = p.getBoundingBox().expand(4.5);
        for (Entity e : client.world.getOtherEntities(p, box)) {
            if (e.getType().toString().toLowerCase().contains("crystal")) {
                client.interactionManager.attackEntity(p, e);
                p.swingHand(Hand.MAIN_HAND);
                return;
            }
        }
        int slot = -1;
        PlayerInventory inv = p.getInventory();
        for (int i = 0; i < 9; i++) {
            ItemStack st = inv.getStack(i);
            if (!st.isEmpty() && st.getItem().toString().toLowerCase().contains("crystal")) {
                slot = i;
                break;
            }
        }
        if (slot < 0) return;
        PlayerEntity target = null;
        double best = 5.0;
        for (PlayerEntity o : client.world.getPlayers()) {
            if (o == p) continue;
            double d = p.getEntityPos().distanceTo(o.getEntityPos());
            if (d < best) {
                best = d;
                target = o;
            }
        }
        if (target == null) return;
        BlockPos base = target.getBlockPos().down();
        inv.setSelectedSlot(slot);
        BlockHitResult bhr = new BlockHitResult(Vec3d.ofCenter(base), Direction.UP, base, false);
        client.interactionManager.interactBlock(p, Hand.MAIN_HAND, bhr);
        p.swingHand(Hand.MAIN_HAND);
    }

    public static void anchorAssist(MinecraftClient client) {
        if (++anchorTick % 6 != 0) return;
        ClientPlayerEntity p = client.player;
        if (p == null || client.world == null || client.interactionManager == null) return;
        PlayerInventory inv = p.getInventory();
        int slot = -1, glow = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack st = inv.getStack(i);
            if (st.isEmpty()) continue;
            String n = st.getItem().toString().toLowerCase();
            if (n.contains("respawn_anchor") || n.contains("anchor")) slot = i;
            if (n.contains("glowstone")) glow = i;
        }
        PlayerEntity target = null;
        double best = 5.0;
        for (PlayerEntity o : client.world.getPlayers()) {
            if (o == p) continue;
            double d = p.getEntityPos().distanceTo(o.getEntityPos());
            if (d < best) {
                best = d;
                target = o;
            }
        }
        if (target == null) return;
        BlockPos pos = target.getBlockPos().add(1, 0, 0);
        if (slot >= 0 && client.world.getBlockState(pos).isAir()) {
            inv.setSelectedSlot(slot);
            BlockHitResult bhr = new BlockHitResult(Vec3d.ofCenter(pos.down()), Direction.UP, pos.down(), false);
            client.interactionManager.interactBlock(p, Hand.MAIN_HAND, bhr);
            p.swingHand(Hand.MAIN_HAND);
            return;
        }
        if (glow >= 0) {
            inv.setSelectedSlot(glow);
            BlockHitResult bhr = new BlockHitResult(Vec3d.ofCenter(pos), Direction.UP, pos, false);
            client.interactionManager.interactBlock(p, Hand.MAIN_HAND, bhr);
            p.swingHand(Hand.MAIN_HAND);
        }
    }

    public static void criticals2(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || !p.isOnGround()) return;
        if (client.options.attackKey.isPressed() || p.handSwingTicks == 1) {
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x, 0.11, v.z);
        }
    }

    public static void noRender(MinecraftClient client) {
        try {
            client.options.getCloudRenderMode().setValue(net.minecraft.client.option.CloudRenderMode.OFF);
        } catch (Throwable ignored) {}
        if (client.world != null) {
            try {
                client.world.setRainGradient(0f);
            } catch (Throwable ignored) {}
        }
    }

    public static void fakePlayer(MinecraftClient client) {
        if (!HitboxConfig.fakePlayer) {
            fakeSpawned = false;
            return;
        }
        if (fakeSpawned || client.player == null) return;
        fakeSpawned = true;
    }

    public static void autoWTap(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null) return;
        if (p.handSwingTicks == 1) {
            wtapTicks = HitboxConfig.wtapTicksSetting;
        }
        if (wtapTicks > 0) {
            client.options.forwardKey.setPressed(false);
            p.forwardSpeed = 0;
            wtapTicks--;
        }
    }

    public static void autoShield(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || client.world == null) return;
        ItemStack off = p.getOffHandStack();
        if (!off.getItem().toString().toLowerCase().contains("shield")) return;
        boolean danger = false;
        Vec3d me = p.getEntityPos();
        for (PlayerEntity o : client.world.getPlayers()) {
            if (o == p) continue;
            if (me.distanceTo(o.getEntityPos()) < 4.0) {
                danger = true;
                break;
            }
        }
        client.options.useKey.setPressed(danger);
    }

    public static void shieldBreaker(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || client.interactionManager == null || client.crosshairTarget == null) return;
        if (client.crosshairTarget.getType() != HitResult.Type.ENTITY) return;
        Entity e = ((EntityHitResult) client.crosshairTarget).getEntity();
        if (!(e instanceof PlayerEntity other) || !other.isBlocking()) return;
        PlayerInventory inv = p.getInventory();
        for (int i = 0; i < 9; i++) {
            ItemStack st = inv.getStack(i);
            if (!st.isEmpty() && st.getItem().toString().toLowerCase().contains("axe")) {
                inv.setSelectedSlot(i);
                break;
            }
        }
        try {
            if (p.getAttackCooldownProgress(0.5f) < 0.9f) return;
        } catch (Throwable ignored) {}
        client.interactionManager.attackEntity(p, other);
        p.swingHand(Hand.MAIN_HAND);
    }

    public static void safeWalk(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || client.world == null || !p.isOnGround()) return;
        float yaw = p.getYaw();
        double rad = Math.toRadians(yaw);
        double fx = -Math.sin(rad) * 0.35;
        double fz = Math.cos(rad) * 0.35;
        BlockPos front = BlockPos.ofFloored(p.getX() + fx, p.getY() - 0.1, p.getZ() + fz);
        if (client.world.getBlockState(front).isAir() && client.world.getBlockState(front.down()).isAir()) {
            p.setSneaking(true);
        }
    }

    public static void sprintReset(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null) return;
        if (p.handSwingTicks == 1) {
            sprintResetTicks = HitboxConfig.sprintResetTicksSetting;
            p.setSprinting(false);
        }
        if (sprintResetTicks > 0) {
            sprintResetTicks--;
            if (sprintResetTicks == 0) p.setSprinting(true);
        }
    }

    public static void autoArmor(MinecraftClient client) {
        if (++armorTick % 25 != 0) return;
        ClientPlayerEntity p = client.player;
        if (p == null || client.interactionManager == null) return;
        PlayerInventory inv = p.getInventory();
        for (int i = 9; i < 36; i++) {
            ItemStack st = inv.getStack(i);
            if (st.isEmpty()) continue;
            String n = st.getItem().toString().toLowerCase();
            if (!(n.contains("helmet") || n.contains("chestplate") || n.contains("leggings")
                    || n.contains("boots") || n.contains("cap") || n.contains("tunic"))) continue;
            try {
                int syncId = p.playerScreenHandler.syncId;
                client.interactionManager.clickSlot(syncId, i, 0, SlotActionType.QUICK_MOVE, p);
            } catch (Throwable ignored) {}
            break;
        }
    }

    public static void autoTool(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || client.world == null || client.crosshairTarget == null) return;
        if (client.crosshairTarget.getType() != HitResult.Type.BLOCK) return;
        BlockHitResult bhr = (BlockHitResult) client.crosshairTarget;
        String bn = client.world.getBlockState(bhr.getBlockPos()).getBlock().toString().toLowerCase();
        PlayerInventory inv = p.getInventory();
        int best = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack st = inv.getStack(i);
            if (st.isEmpty()) continue;
            String n = st.getItem().toString().toLowerCase();
            if ((bn.contains("ore") || bn.contains("stone") || bn.contains("cobble") || bn.contains("deepslate")) && n.contains("pickaxe")) {
                best = i;
                break;
            }
            if ((bn.contains("log") || bn.contains("wood") || bn.contains("plank")) && n.contains("axe")) {
                best = i;
                break;
            }
            if ((bn.contains("dirt") || bn.contains("sand") || bn.contains("gravel") || bn.contains("grass")) && n.contains("shovel")) {
                best = i;
                break;
            }
        }
        if (best >= 0) inv.setSelectedSlot(best);
    }

    public static void autoPotion(MinecraftClient client) {
        if (++potionTick % 12 != 0) return;
        ClientPlayerEntity p = client.player;
        if (p == null || client.interactionManager == null) return;
        if (p.getHealth() > HitboxConfig.autoPotionHp) return;
        PlayerInventory inv = p.getInventory();
        for (int i = 0; i < 9; i++) {
            ItemStack st = inv.getStack(i);
            if (st.isEmpty()) continue;
            String n = st.getItem().toString().toLowerCase();
            if (n.contains("potion") || n.contains("splash")) {
                inv.setSelectedSlot(i);
                client.interactionManager.interactItem(p, Hand.MAIN_HAND);
                return;
            }
        }
    }

    public static void invCleaner(MinecraftClient client) {
        if (++cleanTick % 40 != 0) return;
        ClientPlayerEntity p = client.player;
        if (p == null || client.interactionManager == null) return;
        PlayerInventory inv = p.getInventory();
        for (int i = 9; i < 36; i++) {
            ItemStack st = inv.getStack(i);
            if (st.isEmpty()) continue;
            String n = st.getItem().toString().toLowerCase();
            boolean junk = n.contains("cobble") || n.contains("dirt") || n.contains("gravel")
                    || n.contains("netherrack") || n.contains("rotten") || n.contains("poisonous");
            if (!junk) continue;
            try {
                int syncId = p.playerScreenHandler.syncId;
                client.interactionManager.clickSlot(syncId, i, 1, SlotActionType.THROW, p);
            } catch (Throwable ignored) {}
            break;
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

    public static void renderReachCircle(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.currentScreen != null) return;
        double reach = HitboxConfig.enabled ? HitboxConfig.reach : 3.0;
        int cx = client.getWindow().getScaledWidth() / 2;
        int cy = client.getWindow().getScaledHeight() / 2;
        int radius = (int) (18 + reach * 4);
        for (int i = 0; i < 360; i += 6) {
            double rad = Math.toRadians(i);
            int x = cx + (int) (Math.cos(rad) * radius);
            int y = cy + (int) (Math.sin(rad) * radius);
            context.fill(x, y, x + 1, y + 1, 0x8800FF88);
        }
        context.drawText(client.textRenderer, String.format("R %.1f", reach), cx + radius + 4, cy - 4, 0xFF55FF55, true);
    }

    public static void renderReachHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        String s = "Reach: " + (HitboxConfig.enabled ? String.format("%.1f", HitboxConfig.reach) : "3.0");
        context.drawText(client.textRenderer, s, 4, 4, 0xFF55FF55, true);
    }

    public static void renderMobEsp(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null) return;
        List<String> lines = new ArrayList<>();
        Vec3d me = client.player.getEntityPos();
        for (Entity e : client.world.getEntities()) {
            if (!(e instanceof LivingEntity living) || e instanceof PlayerEntity) continue;
            if (!living.isAlive()) continue;
            double d = me.distanceTo(e.getEntityPos());
            if (d > 48) continue;
            lines.add(e.getName().getString() + " " + (int) d + "m");
            if (lines.size() >= 8) break;
        }
        int y = 50;
        context.fill(2, y - 4, 120, y + 14 + lines.size() * 11, 0xAA000000);
        context.drawText(client.textRenderer, "MOB ESP", 4, y - 2, 0xFFFFAA00, true);
        for (int i = 0; i < lines.size(); i++) {
            context.drawText(client.textRenderer, lines.get(i), 4, y + 12 + i * 11, 0xFFFFFFFF, true);
        }
    }

    public static void renderTracer(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null) return;
        int cx = client.getWindow().getScaledWidth() / 2;
        int cy = client.getWindow().getScaledHeight() / 2;
        Vec3d me = client.player.getEntityPos();
        float yaw = client.player.getYaw();
        for (PlayerEntity o : client.world.getPlayers()) {
            if (o == client.player) continue;
            Vec3d t = o.getEntityPos().subtract(me);
            if (t.length() > 64) continue;
            double ang = Math.toDegrees(Math.atan2(-t.x, t.z)) - yaw;
            while (ang < -180) ang += 360;
            while (ang > 180) ang -= 360;
            if (Math.abs(ang) > 90) continue;
            int tx = cx + (int) (ang * 2);
            int ty = cy - 20;
            for (int s = 0; s <= 20; s++) {
                int x = cx + (tx - cx) * s / 20;
                int y = cy + (ty - cy) * s / 20;
                context.fill(x, y, x + 1, y + 1, 0xFFFF5555);
            }
        }
    }

    public static void renderNametag(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null) return;
        Vec3d me = client.player.getEntityPos();
        int y = 220;
        for (PlayerEntity o : client.world.getPlayers()) {
            if (o == client.player) continue;
            double d = me.distanceTo(o.getEntityPos());
            if (d > 64) continue;
            String line = o.getName().getString() + " [" + (int) o.getHealth() + "HP] " + (int) d + "m";
            context.fill(2, y - 1, 4 + client.textRenderer.getWidth(line) + 4, y + 10, 0x88000000);
            context.drawText(client.textRenderer, line, 4, y, 0xFFFFFF55, true);
            y += 12;
            if (y > client.getWindow().getScaledHeight() - 20) break;
        }
    }
}
