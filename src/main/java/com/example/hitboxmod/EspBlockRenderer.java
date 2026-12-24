package com.example.hitboxmod;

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

public class EspBlockRenderer {

    public static void register() {
        // 1.21.11: AFTER_TRANSLUCENT sudah tidak ada → pakai BEFORE_DEBUG_RENDER
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(EspBlockRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        if (!HitboxConfig.espBlock) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        World world = client.world;
        // camera dari client (context 1.21.11 tidak punya camera())
        Vec3d cam = client.gameRenderer.getCamera().getPos();

        MatrixStack matrices = context.matrices();
        VertexConsumerProvider consumers = context.consumers();
        if (matrices == null || consumers == null) return;

        int range = (int) HitboxConfig.espRange;
        BlockPos playerPos = client.player.getBlockPos();

        Vec3d eye = client.player.getEyePos();
        double ax = eye.x - cam.x;
        double ay = eye.y - cam.y;
        double az = eye.z - cam.z;

        VertexConsumer lines = consumers.getBuffer(RenderLayers.lines());
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        for (int x = -range; x <= range; x++) {
            for (int y = -range; y <= range; y++) {
                for (int z = -range; z <= range; z++) {
                    BlockPos pos = playerPos.add(x, y, z);
                    if (!world.isChunkLoaded(pos)) continue;

                    BlockState state = world.getBlockState(pos);
                    Block block = state.getBlock();
                    int color = getColor(block);
                    if (color == 0) continue;

                    drawBox(matrix, lines, pos, cam, color);

                    float a = ((color >> 24) & 0xFF) / 255f;
                    float r = ((color >> 16) & 0xFF) / 255f;
                    float g = ((color >> 8) & 0xFF) / 255f;
                    float b = (color & 0xFF) / 255f;

                    double cx = pos.getX() + 0.5 - cam.x;
                    double cy = pos.getY() + 0.5 - cam.y;
                    double cz = pos.getZ() + 0.5 - cam.z;
                    line(matrix, lines, ax, ay, az, cx, cy, cz, r, g, b, a);
                }
            }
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
