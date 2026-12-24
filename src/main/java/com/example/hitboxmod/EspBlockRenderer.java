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
    private static final int SCAN_INTERVAL = 12;
    private static final int MAX_BLOCKS = 35;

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
            int centerX = screenW / 2;
            int centerY = screenH / 2;

            Vec3d eye = client.player.getEyePos();
            float yaw = client.player.getYaw();
            float pitch = client.player.getPitch();
            double fov = client.options.getFov().getValue();

            // ===== TRACER (antena) =====
            for (EspEntry e : CACHED) {
                Vec3d target = Vec3d.ofCenter(e.pos);
                double dx = target.x - eye.x;
                double dy = target.y - eye.y;
                double dz = target.z - eye.z;

                double[] screen = worldToScreen(dx, dy, dz, yaw, pitch, fov, screenW, screenH);
                if (screen == null) continue;

                int sx = (int) screen[0];
                int sy = (int) screen[1];

                // hanya gambar kalau di depan kamera & dalam layar (dengan margin)
                if (sx < -50 || sy < -50 || sx > screenW + 50 || sy > screenH + 50) continue;

                int col = e.color | 0xFF000000;

                // garis dari crosshair ke target
                drawLine(context, centerX, centerY, sx, sy, col);

                // titik kecil di ujung antena
                context.fill(sx - 2, sy - 2, sx + 2, sy + 2, col);
            }

            // ===== LIST KIRI =====
            int listX = 4;
            int listY = 36;
            int maxShow = Math.min(CACHED.size(), 12);
            int panelH = 14 + maxShow * 11;

            context.fill(listX - 2, listY - 4, listX + 92, listY + panelH, 0xAA000000);
            context.fill(listX - 2, listY - 4, listX + 92, listY - 3, 0xFF00FF00);

            context.drawText(client.textRenderer, "§a§lESP BLOCK", listX, listY - 2, 0x00FF00, true);

            for (int i = 0; i < maxShow; i++) {
                EspEntry e = CACHED.get(i);
                String line = e.name + " §f" + (int) e.dist + "m";
                context.drawText(client.textRenderer, line, listX, listY + 12 + i * 11, e.color, true);
            }
        } catch (Throwable ignored) {
        }
    }

    /** Garis sederhana (Bresenham-style) pakai fill 1px */
    private static void drawLine(DrawContext context, int x0, int y0, int x1, int y1, int color) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;

        int x = x0;
        int y = y0;
        int steps = 0;
        int maxSteps = 400; // biar gak lag

        while (steps++ < maxSteps) {
            context.fill(x, y, x + 1, y + 1, color);
            if (x == x1 && y == y1) break;
            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x += sx;
            }
            if (e2 < dx) {
                err += dx;
                y += sy;
            }
        }
    }

    private static double[] worldToScreen(double dx, double dy, double dz,
                                         float yaw, float pitch, double fovDeg,
                                         int screenW, int screenH) {
        // Rotate yaw
        double yawR = Math.toRadians(-yaw);
        double cosY = Math.cos(yawR);
        double sinY = Math.sin(yawR);
        double x1 = dx * cosY - dz * sinY;
        double z1 = dx * sinY + dz * cosY;

        // Rotate pitch
        double pitchR = Math.toRadians(-pitch);
        double cosP = Math.cos(pitchR);
        double sinP = Math.sin(pitchR);
        double y1 = dy * cosP - z1 * sinP;
        double z2 = dy * sinP + z1 * cosP;

        // Di belakang kamera
        if (z2 <= 0.1) return null;

        double fovRad = Math.toRadians(fovDeg);
        double scale = (screenH * 0.5) / Math.tan(fovRad * 0.5);

        double screenX = screenW * 0.5 + (x1 / z2) * scale;
        double screenY = screenH * 0.5 - (y1 / z2) * scale;

        return new double[]{screenX, screenY};
    }
}
