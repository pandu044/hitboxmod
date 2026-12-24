package com.example.hitboxmod;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class EspBlockRenderer {

    private static final List<EspEntry> CACHED = new ArrayList<>();
    private static int tickCounter = 0;
    private static final int SCAN_INTERVAL = 10;   // scan tiap 10 tick (~0.5 detik)
    private static final int MAX_BLOCKS = 200;     // max block digambar

    private record EspEntry(BlockPos pos, int color) {}

    public static void register() {
        // Scan di tick (aman + ringan)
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
                scan(client);
            } catch (Throwable ignored) {
                CACHED.clear();
            }
        });

        // Gambar dari cache
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(context -> {
            try {
                render(context);
            } catch (Throwable ignored) {
            }
        });
    }

    private static void scan(MinecraftClient client) {
        CACHED.clear();
        World world = client.world;
        if (world == null || client.player == null) return;

        int range = (int) Math.min(HitboxConfig.espRange, 48.0); // hard cap 48
        BlockPos playerPos = client.player.getBlockPos();

        for (int x = -range; x <= range && CACHED.size() < MAX_BLOCKS; x++) {
            for (int y = -range; y <= range && CACHED.size() < MAX_BLOCKS; y++) {
                for (int z = -range; z <= range && CACHED.size() < MAX_BLOCKS; z++) {
                    BlockPos pos = playerPos.add(x, y, z);
                    if (!world.isChunkLoaded(pos)) continue;

                    BlockState state = world.getBlockState(pos);
                    int color = getColor(state.getBlock());
                    if (color == 0) continue;

                    CACHED.add(new EspEntry(pos.toImmutable(), color));
                }
            }
        }
    }

    private static void render(WorldRenderContext context) {
        if (!HitboxConfig.espBlock || CACHED.isEmpty()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        Vec3d cam = client.player.getEyePos();
        MatrixStack matrices = context.matrices();
        VertexConsumerProvider consumers = context.consumers();
        if (matrices == null || consumers == null) return;

        VertexConsumer lines = consumers.getBuffer(RenderLayers.lines());
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        double ax = 0; // antena mulai dari mata (cam = eye)
        double ay = 0;
        double az = 0;

        for (EspEntry e : CACHED) {
            drawBox(matrix, lines, e.pos, cam, e.color);

            float a = ((e.color >> 24) & 0xFF) / 255f;
            float r = ((e.color >> 16) & 0xFF) / 255f;
            float g = ((e.color >> 8) & 0xFF) / 255f;
            float b = (e.color & 0xFF) / 255f;

            double cx = e.pos.getX() + 0.5 - cam.x;
            double cy = e.pos.getY() + 0.5 - cam.y;
            double cz = e.pos.getZ() + 0.5 - cam.z;
            line(matrix, lines, ax, ay, az, cx, cy, cz, r, g, b, a);
        }
    }

    private static int getColor(Block block) {
        if (HitboxConfig.espChest && (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST)) return 0xFF00FF00;
        if (HitboxConfig.espEnderChest && block == Blocks.ENDER_CHEST) return 0xFFAA00FF;
        if (HitboxConfig.espSpawner && block == Blocks.SPAWNER) return 0xFFFF0000;
        if (HitboxConfig.espShulker && block.getTranslationKey().contains("shulker_box")) return 0xFF00FFFF;
        if (HitboxConfig.espHopper && block == Blocks.HOPPER) return 0xFFFFAA00;
        if (HitboxConfig.espFurnace && (block == Blocks.FURNACE || block == Blocks.BLAST_FURNACE || block == Blocks.SMOKER)) return 0xFFFF8800;
        return 0;
    }

    private static void drawBox(Matrix4f matrix, VertexConsumer lines, BlockPos pos, Vec3d cam, int argb) {
        float a = ((argb >> 24) & 0xFF) / 255f;
        float r = ((argb >> 16) & 0xFF) / 255f;
        float g = ((argb >> 8) & 0xFF) / 255f;
        float b = (argb & 0xFF) / 255f;

        double x1 = pos.getX() - cam.x;
        double y1 = pos.getY() - cam.y;
        double z1 = pos.getZ() - cam.z;
        double x2 = x1 + 1, y2 = y1 + 1, z2 = z1 + 1;

        line(matrix, lines, x1, y1, z1, x2, y1, z1, r, g, b, a);
        line(matrix, lines, x2, y1, z1, x2, y1, z2, r, g, b, a);
        line(matrix, lines, x2, y1, z2, x1, y1, z2, r, g, b, a);
        line(matrix, lines, x1, y1, z2, x1, y1, z1, r, g, b, a);
        line(matrix, lines, x1, y2, z1, x2, y2, z1, r, g, b, a);
        line(matrix, lines, x2, y2, z1, x2, y2, z2, r, g, b, a);
        line(matrix, lines, x2, y2, z2, x1, y2, z2, r, g, b, a);
        line(matrix, lines, x1, y2, z2, x1, y2, z1, r, g, b, a);
        line(matrix, lines, x1, y1, z1, x1, y2, z1, r, g, b, a);
        line(matrix, lines, x2, y1, z1, x2, y2, z1, r, g, b, a);
        line(matrix, lines, x2, y1, z2, x2, y2, z2, r, g, b, a);
        line(matrix, lines, x1, y1, z2, x1, y2, z2, r, g, b, a);
    }

    private static void line(Matrix4f matrix, VertexConsumer lines,
                             double x1, double y1, double z1,
                             double x2, double y2, double z2,
                             float r, float g, float b, float a) {
        float dx = (float) (x2 - x1);
        float dy = (float) (y2 - y1);
        float dz = (float) (z2 - z1);
        lines.vertex(matrix, (float) x1, (float) y1, (float) z1).color(r, g, b, a).normal(dx, dy, dz);
        lines.vertex(matrix, (float) x2, (float) y2, (float) z2).color(r, g, b, a).normal(dx, dy, dz);
    }
}
