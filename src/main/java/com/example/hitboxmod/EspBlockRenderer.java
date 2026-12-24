package com.example.hitboxmod;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class EspBlockRenderer {

    private static final List<EspEntry> CACHED = new ArrayList<>();
    private static int tickCounter = 0;
    private static final int SCAN_INTERVAL = 20;
    private static final int MAX_BLOCKS = 60;

    private record EspEntry(BlockPos pos, int color, String name) {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!HitboxConfig.espBlock) {
                CACHED.clear();
                return;
            }
            if (client.player == null || client.world == null) return;

            tickCounter++;
            if (tickCounter < SCAN_INTERVAL) return;
            tickCounter = 0;

            try {
                scanBlockEntities(client);
            } catch (Throwable t) {
                CACHED.clear();
            }
        });

        HudRenderCallback.EVENT.register(EspBlockRenderer::renderHud);
    }

    /** Scan lewat BlockEntity — jauh lebih ringan & akurat untuk chest */
    private static void scanBlockEntities(MinecraftClient client) {
        CACHED.clear();
        World world = client.world;
        if (world == null || client.player == null) return;

        BlockPos playerPos = client.player.getBlockPos();
        int range = (int) Math.min(HitboxConfig.espRange, 48.0);
        int chunkR = (range >> 4) + 1;
        int pcx = playerPos.getX() >> 4;
        int pcz = playerPos.getZ() >> 4;

        for (int cx = pcx - chunkR; cx <= pcx + chunkR && CACHED.size() < MAX_BLOCKS; cx++) {
            for (int cz = pcz - chunkR; cz <= pcz + chunkR && CACHED.size() < MAX_BLOCKS; cz++) {
                if (!world.isChunkLoaded(cx, cz)) continue;
                WorldChunk chunk = world.getChunk(cx, cz);
                Map<BlockPos, BlockEntity> map = chunk.getBlockEntities();
                if (map == null || map.isEmpty()) continue;

                for (Map.Entry<BlockPos, BlockEntity> entry : map.entrySet()) {
                    if (CACHED.size() >= MAX_BLOCKS) break;
                    BlockPos pos = entry.getKey();
                    if (!pos.isWithinDistance(playerPos, range)) continue;

                    BlockEntity be = entry.getValue();
                    EspEntry esp = classify(be);
                    if (esp != null) CACHED.add(esp);
                }
            }
        }
    }

    private static EspEntry classify(BlockEntity be) {
        BlockEntityType<?> type = be.getType();
        BlockPos pos = be.getPos();

        if (HitboxConfig.espChest && (type == BlockEntityType.CHEST || type == BlockEntityType.TRAPPED_CHEST || type == BlockEntityType.BARREL))
            return new EspEntry(pos.toImmutable(), 0xFF00FF00, "Chest");
        if (HitboxConfig.espEnderChest && type == BlockEntityType.ENDER_CHEST)
            return new EspEntry(pos.toImmutable(), 0xFFAA00FF, "EnderChest");
        if (HitboxConfig.espSpawner && type == BlockEntityType.MOB_SPAWNER)
            return new EspEntry(pos.toImmutable(), 0xFFFF0000, "Spawner");
        if (HitboxConfig.espShulker && type == BlockEntityType.SHULKER_BOX)
            return new EspEntry(pos.toImmutable(), 0xFF00FFFF, "Shulker");
        if (HitboxConfig.espHopper && type == BlockEntityType.HOPPER)
            return new EspEntry(pos.toImmutable(), 0xFFFFAA00, "Hopper");
        if (HitboxConfig.espFurnace && (type == BlockEntityType.FURNACE || type == BlockEntityType.BLAST_FURNACE || type == BlockEntityType.SMOKER))
            return new EspEntry(pos.toImmutable(), 0xFFFF8800, "Furnace");
        return null;
    }

    private static void renderHud(DrawContext context, RenderTickCounter tickCounter) {
        if (!HitboxConfig.espBlock || CACHED.isEmpty()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.currentScreen != null) return;

        try {
            int screenW = client.getWindow().getScaledWidth();
            int screenH = client.getWindow().getScaledHeight();
            Vec3d eye = client.player.getEyePos();
            float yaw = client.player.getYaw();
            float pitch = client.player.getPitch();

            for (EspEntry e : CACHED) {
                Vec3d target = Vec3d.ofCenter(e.pos);
                double dx = target.x - eye.x;
                double dy = target.y - eye.y;
                double dz = target.z - eye.z;
                double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (dist < 0.8) continue;

                double[] screen = worldToScreen(dx, dy, dz, yaw, pitch, screenW, screenH);
                if (screen == null) continue;

                int sx = (int) screen[0];
                int sy = (int) screen[1];
                int size = MathHelper.clamp((int) (50.0 / dist), 6, 22);
                int col = e.color;

                // fill semi transparan
                context.fill(sx - size, sy - size, sx + size, sy + size, (col & 0x00FFFFFF) | 0x66000000);
                // border
                context.fill(sx - size, sy - size, sx + size, sy - size + 1, col | 0xFF000000);
                context.fill(sx - size, sy + size - 1, sx + size, sy + size, col | 0xFF000000);
                context.fill(sx - size, sy - size, sx - size + 1, sy + size, col | 0xFF000000);
                context.fill(sx + size - 1, sy - size, sx + size, sy + size, col | 0xFF000000);

                String label = e.name + " " + (int) dist + "m";
                int tw = client.textRenderer.getWidth(label);
                context.drawText(client.textRenderer, label, sx - tw / 2, sy + size + 2, col | 0xFF000000, true);
            }
        } catch (Throwable ignored) {
        }
    }

    private static double[] worldToScreen(double dx, double dy, double dz,
                                         float yaw, float pitch,
                                         int screenW, int screenH) {
        double yawRad = Math.toRadians(-yaw);
        double cosY = Math.cos(yawRad), sinY = Math.sin(yawRad);
        double x1 = dx * cosY - dz * sinY;
        double z1 = dx * sinY + dz * cosY;

        double pitchRad = Math.toRadians(-pitch);
        double cosP = Math.cos(pitchRad), sinP = Math.sin(pitchRad);
        double y1 = dy * cosP - z1 * sinP;
        double z2 = dy * sinP + z1 * cosP;

        if (z2 <= 0.15) return null;

        double scale = (screenH / 2.0) / Math.tan(Math.toRadians(35.0));
        double sx = screenW / 2.0 + (x1 / z2) * scale;
        double sy = screenH / 2.0 - (y1 / z2) * scale;

        if (sx < -40 || sy < -40 || sx > screenW + 40 || sy > screenH + 40) return null;
        return new double[]{sx, sy};
    }
}
