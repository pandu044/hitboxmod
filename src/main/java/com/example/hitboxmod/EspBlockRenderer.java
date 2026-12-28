package com.example.hitboxmod;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.math.BlockPos;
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
    private static final int SCAN_INTERVAL = 8;
    private static final int MAX_BLOCKS = 40;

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

            // ===== TRACER ke tengah block =====
            for (EspEntry e : CACHED) {
                // pusat block (bukan sudut)
                Vec3d target = new Vec3d(
                        e.pos.getX() + 0.5,
                        e.pos.getY() + 0.5,
                        e.pos.getZ() + 0.5
                );

                double dx = target.x - eye.x;
                double dy = target.y - eye.y;
                double dz = target.z - eye.z;

                double[] screen = worldToScreen(dx, dy, dz, yaw, pitch, fov, screenW, screenH);
                if (screen == null) continue;

                int sx = (int) Math.round(screen[0]);
                int sy = (int) Math.round(screen[1]);

                // skip kalau jauh di luar layar
                if (sx < -80 || sy < -80 || sx > screenW + 80 || sy > screenH + 80) continue;

                int col = e.color | 0xFF000000;

                // garis dari crosshair ke block
                drawLine(context, centerX, centerY, sx, sy, col);

                // titik di ujung (nempel ke block)
                context.fill(sx - 2, sy - 2, sx + 3, sy + 3, col);

                // kotak kecil di sekitar titik
                int s = 4;
                context.fill(sx - s, sy - s, sx + s, sy - s + 1, col);
                context.fill(sx - s, sy + s - 1, sx + s, sy + s, col);
                context.fill(sx - s, sy - s, sx - s + 1, sy + s, col);
                context.fill(sx + s - 1, sy - s, sx + s, sy + s, col);
            }

            // ===== LIST KIRI =====
            int listX = 4;
            int listY = 36;
            int maxShow = Math.min(CACHED.size(), 12);
            int panelH = 14 + maxShow * 11;

            context.fill(listX - 2, listY - 4, listX + 92, listY + panelH, 0xAA000000);
            context.fill(listX - 2, listY - 4, listX + 92, listY - 3, 0xFF00FF00);

            context.drawText(client.textRenderer, "ESP BLOCK", listX, listY - 2, 0xFF00FF00, true);

            for (int i = 0; i < maxShow; i++) {
                EspEntry e = CACHED.get(i);
                String line = e.name + " " + (int) e.dist + "m";
                context.drawText(client.textRenderer, line, listX, listY + 12 + i * 11, e.color | 0xFF000000, true);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void drawLine(DrawContext context, int x0, int y0, int x1, int y1, int color) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;

        int x = x0;
        int y = y0;
        int steps = 0;

        while (steps++ < 500) {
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
        // Rotasi yaw (Minecraft: yaw 0 = +Z)
        double yawR = Math.toRadians(yaw);
        double cosY = Math.cos(yawR);
        double sinY = Math.sin(yawR);

        // putar ke ruang kamera
        double x = dx * cosY + dz * sinY;
        double z = -dx * sinY + dz * cosY;
        double y = dy;

        // Rotasi pitch
        double pitchR = Math.toRadians(pitch);
        double cosP = Math.cos(pitchR);
        double sinP = Math.sin(pitchR);

        double y2 = y * cosP - z * sinP;
        double z2 = y * sinP + z * cosP;

        // di belakang kamera
        if (z2 <= 0.05) return null;

        double fovRad = Math.toRadians(fovDeg);
        double scale = (screenH * 0.5) / Math.tan(fovRad * 0.5);

        double screenX = screenW * 0.5 + (x / z2) * scale;
        double screenY = screenH * 0.5 - (y2 / z2) * scale;

        return new double[]{screenX, screenY};
    }
}
