package ru.ultraoutline.render;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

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

        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider consumers = context.consumers();

        if (matrices == null || consumers == null) {
            return;
        }

        BlockPos pos = hit.getBlockPos();

        if (client.world.getBlockState(pos).isAir()) {
            return;
        }

        Vec3d cameraPos = context.camera().getPos();

        Box box = new Box(pos)
                .expand(0.002)
                .offset(
                        -cameraPos.x,
                        -cameraPos.y,
                        -cameraPos.z
                );

        float red = config.red / 255.0f;
        float green = config.green / 255.0f;
        float blue = config.blue / 255.0f;
        float alpha = Math.max(0.0f, Math.min(1.0f, config.opacity));

        VertexConsumer vertexConsumer =
                consumers.getBuffer(RenderLayer.getLines());

        matrices.push();

        WorldRenderer.drawBox(
                matrices,
                vertexConsumer,
                box,
                red,
                green,
                blue,
                alpha
        );

        matrices.pop();
    }
}
