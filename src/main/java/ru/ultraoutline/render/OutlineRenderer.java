package ru.ultraoutline.render;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

import ru.ultraoutline.config.OutlineConfig;

public class OutlineRenderer {

    private static OutlineConfig config;

    public static void register(OutlineConfig outlineConfig) {
        config = outlineConfig;

        WorldRenderEvents.AFTER_ENTITIES.register(
                OutlineRenderer::render
        );
    }

    private static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (config == null || !config.enabled) {
            return;
        }

        if (client.world == null || client.player == null) {
            return;
        }

        if (!(client.crosshairTarget instanceof BlockHitResult hit)) {
            return;
        }

        BlockPos pos = hit.getBlockPos();

        if (client.world.getBlockState(pos).isAir()) {
            return;
        }

        MatrixStack matrices = context.matrices();

        if (matrices == null || context.consumers() == null) {
            return;
        }

        Vec3d cameraPos = client.gameRenderer
                .getCamera()
                .getCameraPos();

        VoxelShape shape = client.world
                .getBlockState(pos)
                .getOutlineShape(client.world, pos);

        if (shape.isEmpty()) {
            return;
        }

        float alpha = Math.max(
                0.0f,
                Math.min(1.0f, config.opacity)
        );

        int color =
                ((int) (alpha * 255) << 24)
                | (config.red << 16)
                | (config.green << 8)
                | config.blue;

        VertexConsumer vertexConsumer =
                context.consumers().getBuffer(RenderLayers.LINES);

        VertexRendering.drawOutline(
                matrices,
                vertexConsumer,
                shape,
                pos.getX() - cameraPos.x,
                pos.getY() - cameraPos.y,
                pos.getZ() - cameraPos.z,
                color,
                config.thickness
        );
    }
}
