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
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class EspBlockRenderer {

    private static final List<EspEntry> CACHED = new ArrayList<>();
    private static int tickCounter = 0;
    private static final int SCAN_INTERVAL = 15;
    private static final int MAX_BLOCKS = 50;

    private record EspEntry(BlockPos pos, int color, String name, double dist) {}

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

    private static void scanBlockEntities(MinecraftClient client) {
        CACHED.clear();
        World world = client.world;
        if (world == null || client.player == null) return;

        BlockPos playerPos = client.player.getBlockPos();
        Vec3d eye = client.player.getEyePos();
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
                    double dist = Math.sqrt(pos.getSquaredDistance(eye));
                    if (dist > range) continue;

                    EspEntry esp = classify(entry.getValue(), dist);
                    if (esp != null) CACHED.add(esp);
                }
            }
        }

        // urut dari terdekat
        CACHED.sort(Comparator.comparingDouble(EspEntry::dist));
    }

    private static EspEntry classify(BlockEntity be, double dist) {
        BlockEntityType<?> type = be.getType();
        BlockPos pos = be.getPos();

        if (HitboxConfig.espChest && (type == BlockEntityType.CHEST || type == BlockEntityType.TRAPPED_CHEST || type == BlockEntityType.BARREL))
            return new EspEntry(pos.toImmutable(), 0xFF00FF00, "Chest", dist);
        if (HitboxConfig.espEnderChest && type == BlockEntityType.ENDER_CHEST)
            return new EspEntry(pos.toImmutable(), 0xFFAA00FF, "Ender", dist);
        if (HitboxConfig.espSpawner && type == BlockEntityType.MOB_SPAWNER)
            return new EspEntry(pos.toImmutable(), 0xFFFF0000, "Spawner", dist);
        if (HitboxConfig.espShulker && type == BlockEntityType.SHULKER_BOX)
            return new EspEntry(pos.toImmutable(), 0xFF00FFFF, "Shulker", dist);
        if (HitboxConfig.espHopper && type == BlockEntityType.HOPPER)
            return new EspEntry(pos.toImmutable(), 0xFFFFAA00, "Hopper", dist);
        if (HitboxConfig.espFurnace && (type == BlockEntityType.FURNACE || type == BlockEntityType.BLAST_FURNACE || type == BlockEntityType.SMOKER))
            return new EspEntry(pos.toImmutable(), 0xFFFF8800, "Furnace", dist);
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
            double fov = client.options.getFov().getValue();

            // ===== 1) Kotak di world (proyeksi diperbaiki) =====
            for (EspEntry e : CACHED) {
                Vec3d target = Vec3d.ofCenter(e.pos);
                double dx = target.x - eye.x;
                double dy = target.y - eye.y;
                double dz = target.z - eye.z;

                double[] screen = worldToScreen(dx, dy, dz, yaw, pitch, fov, screenW, screenH);
                if (screen == null) continue;

                int sx = (int) screen[0];
                int sy = (int) screen[1];
                if (sx < 2 || sy < 2 || sx > screenW - 2 || sy > screenH - 2) continue;

                int size = MathHelper.clamp((int) (80.0 / Math.max(e.dist, 1.0)), 5, 16);
                int col = e.color | 0xFF000000;

                // border saja (lebih rapi, tidak penuh layar)
                context.fill(sx - size, sy - size, sx + size, sy - size + 1, col);
                context.fill(sx - size, sy + size - 1, sx + size, sy + size, col);
                context.fill(sx - size, sy - size, sx - size + 1, sy + size, col);
                context.fill(sx + size - 1, sy - size, sx + size, sy + size, col);

                // titik tengah
                context.fill(sx - 1, sy - 1, sx + 1, sy + 1, col);
            }

            // ===== 2) Daftar kiri atas (selalu akurat) =====
            int listX = 4;
            int listY = 40;
            int shown = 0;
            for (EspEntry e : CACHED) {
                if (shown >= 12) break; // max 12 baris
                String line = e.name + " " + (int) e.dist + "m";
                context.drawText(client.textRenderer, line, listX, listY + shown * 10, e.color | 0xFF000000, true);
                shown++;
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Proyeksi world → screen pakai FOV game + aspect ratio.
     * null = di belakang kamera / di luar layar jauh.
     */
    private static double[] worldToScreen(double dx, double dy, double dz,
                                         float yaw, float pitch, double fovDeg,
                                         int screenW, int screenH) {
        // yaw (Y axis)
        double yawR = Math.toRadians(-yaw);
        double cy = Math.cos(yawR), sy = Math.sin(yawR);
        double x1 = dx * cy - dz * sy;
        double z1 = dx * sy + dz * cy;

        // pitch (X axis)
        double pitchR = Math.toRadians(-pitch);
        double cp = Math.cos(pitchR), sp = Math.sin(pitchR);
        double y1 = dy * cp - z1 * sp;
        double z2 = dy * sp + z1 * cp;

        if (z2 <= 0.05) return null; // belakang kamera

        // FOV vertikal → scale
        double fovRad = Math.toRadians(fovDeg);
        double scaleY = (screenH * 0.5) / Math.tan(fovRad * 0.5);
        double aspect = (double) screenW / (double) screenH;
        double scaleX = scaleY * aspect;

        // koreksi: pakai scale sama (lebih stabil di mobile)
        double scale = (screenH * 0.5) / Math.tan(fovRad * 0.5);

        double sx = screenW * 0.5 + (x1 / z2) * scale;
        double sy = screenH * 0.5 - (y1 / z2) * scale;

        return new double[]{sx, sy};
    }
}
