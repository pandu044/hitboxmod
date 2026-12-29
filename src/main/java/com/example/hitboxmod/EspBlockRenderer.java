package com.example.hitboxmod;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2586;
import net.minecraft.class_2591;
import net.minecraft.class_2818;
import net.minecraft.class_310;
import net.minecraft.class_332;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class EspBlockRenderer {

    private static final List<EspEntry> CACHED = new ArrayList<>();
    private static int tickCounter = 0;
    private static final int SCAN_INTERVAL = 8;
    private static final int MAX_BLOCKS = 40;

    private record EspEntry(class_2338 pos, int color, String name, double dist) {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!HitboxConfig.espBlock) {
                CACHED.clear();
                return;
            }
            if (client.field_1724 == null || client.field_1687 == null) return;
            tickCounter++;
            if (tickCounter < SCAN_INTERVAL) return;
            tickCounter = 0;
            try {
                scanBlockEntities(client);
            } catch (Throwable t) {
                CACHED.clear();
            }
        });
        HudRenderCallback.EVENT.register((context, tc) -> {
            try {
                renderHud(context);
            } catch (Throwable ignored) {
            }
        });
    }

    private static void scanBlockEntities(class_310 client) {
        CACHED.clear();
        class_1937 world = client.field_1687;
        if (world == null || client.field_1724 == null) return;

        class_2338 playerPos = client.field_1724.method_24515();
        class_243 eye = client.field_1724.method_33571();
        int range = (int) Math.min(HitboxConfig.espRange, 48.0);
        int chunkR = (range >> 4) + 1;
        int pcx = playerPos.method_10263() >> 4;
        int pcz = playerPos.method_10260() >> 4;

        for (int cx = pcx - chunkR; cx <= pcx + chunkR && CACHED.size() < MAX_BLOCKS; cx++) {
            for (int cz = pcz - chunkR; cz <= pcz + chunkR && CACHED.size() < MAX_BLOCKS; cz++) {
                if (!world.method_8393(cx, cz)) continue;
                class_2818 chunk = world.method_8497(cx, cz);
                Map<class_2338, class_2586> map = chunk.method_12214();
                if (map == null || map.isEmpty()) continue;

                for (Map.Entry<class_2338, class_2586> entry : map.entrySet()) {
                    if (CACHED.size() >= MAX_BLOCKS) break;
                    class_2338 pos = entry.getKey();
                    double dist = Math.sqrt(pos.method_19770(eye));
                    if (dist > range) continue;
                    EspEntry esp = classify(entry.getValue(), dist);
                    if (esp != null) CACHED.add(esp);
                }
            }
        }
        CACHED.sort(Comparator.comparingDouble(EspEntry::dist));
    }

    private static EspEntry classify(class_2586 be, double dist) {
        class_2591<?> type = be.method_11017();
        class_2338 pos = be.method_11016();

        if (HitboxConfig.espChest && (type == class_2591.field_11914 || type == class_2591.field_11891 || type == class_2591.field_16411))
            return new EspEntry(pos.method_10062(), 0xFF00FF00, "Chest", dist);
        if (HitboxConfig.espEnderChest && type == class_2591.field_11901)
            return new EspEntry(pos.method_10062(), 0xFFAA00FF, "Ender", dist);
        if (HitboxConfig.espSpawner && type == class_2591.field_11889)
            return new EspEntry(pos.method_10062(), 0xFFFF0000, "Spawner", dist);
        if (HitboxConfig.espShulker && type == class_2591.field_11896)
            return new EspEntry(pos.method_10062(), 0xFF00FFFF, "Shulker", dist);
        if (HitboxConfig.espHopper && type == class_2591.field_11888)
            return new EspEntry(pos.method_10062(), 0xFFFFAA00, "Hopper", dist);
        if (HitboxConfig.espFurnace && (type == class_2591.field_11903 || type == class_2591.field_16415 || type == class_2591.field_16414))
            return new EspEntry(pos.method_10062(), 0xFFFF8800, "Furnace", dist);
        return null;
    }

    private static void renderHud(class_332 context) {
        if (!HitboxConfig.espBlock || CACHED.isEmpty()) return;
        class_310 client = class_310.method_1551();
        if (client.field_1724 == null || client.field_1755 != null) return;

        int screenW = client.method_22683().method_4486();
        int screenH = client.method_22683().method_4502();
        int centerX = screenW / 2;
        int centerY = screenH / 2;

        class_243 eye = client.field_1724.method_33571();
        float yaw = client.field_1724.method_36454();
        float pitch = client.field_1724.method_36455();
        double fov = 70.0;
        try {
            fov = client.field_1690.method_41808().method_41753();
        } catch (Throwable ignored) {
        }

        for (EspEntry e : CACHED) {
            double dx = e.pos.method_10263() + 0.5 - eye.field_1352;
            double dy = e.pos.method_10264() + 0.5 - eye.field_1351;
            double dz = e.pos.method_10260() + 0.5 - eye.field_1350;

            double[] screen = worldToScreen(dx, dy, dz, yaw, pitch, fov, screenW, screenH);
            if (screen == null) continue;

            int sx = (int) Math.round(screen[0]);
            int sy = (int) Math.round(screen[1]);
            if (sx < -80 || sy < -80 || sx > screenW + 80 || sy > screenH + 80) continue;

            int col = e.color | 0xFF000000;
            drawLine(context, centerX, centerY, sx, sy, col);
            context.method_25294(sx - 2, sy - 2, sx + 3, sy + 3, col);
        }

        int listX = 4;
        int listY = 36;
        int maxShow = Math.min(CACHED.size(), 12);
        context.method_25294(listX - 2, listY - 4, listX + 92, listY + 14 + maxShow * 11, 0xAA000000);
        context.method_51433(client.field_1772, "ESP BLOCK", listX, listY - 2, 0xFF00FF00, true);
        for (int i = 0; i < maxShow; i++) {
            EspEntry e = CACHED.get(i);
            context.method_51433(client.field_1772, e.name + " " + (int) e.dist + "m",
                    listX, listY + 12 + i * 11, e.color | 0xFF000000, true);
        }
    }

    private static void drawLine(class_332 context, int x0, int y0, int x1, int y1, int color) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;
        int x = x0, y = y0, steps = 0;
        while (steps++ < 800) {
            context.method_25294(x, y, x + 1, y + 1, color);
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
        double yawR = Math.toRadians(-yaw);
        double pitchR = Math.toRadians(-pitch);
        double cosY = Math.cos(yawR);
        double sinY = Math.sin(yawR);
        double cosP = Math.cos(pitchR);
        double sinP = Math.sin(pitchR);

        double x1 = dx * cosY + dz * sinY;
        double z1 = -dx * sinY + dz * cosY;
        double y1 = dy;

        double y2 = y1 * cosP - z1 * sinP;
        double z2 = y1 * sinP + z1 * cosP;
        double x2 = x1;

        if (z2 <= 0.05) return null;

        double fov = Math.max(30.0, Math.min(fovDeg, 120.0));
        double scale = (screenH * 0.5) / Math.tan(Math.toRadians(fov) * 0.5);
        double sx = screenW * 0.5 + (x2 / z2) * scale;
        double sy = screenH * 0.5 - (y2 / z2) * scale;
        return new double[]{sx, sy};
    }
}
