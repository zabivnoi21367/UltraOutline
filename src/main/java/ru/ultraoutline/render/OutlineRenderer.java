package ru.ultraoutline.render;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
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

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            render(context.matrixStack(), context.consumers(), context.camera().getPos());
        });
    }

    private static void render(
            MatrixStack matrices,
            net.minecraft.client.render.VertexConsumerProvider consumers,
            Vec3d cameraPos
    ) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (!config.enabled || client.world == null || client.player == null) {
            return;
        }

        if (!(client.crosshairTarget instanceof BlockHitResult hit)) {
            return;
        }

        BlockPos pos = hit.getBlockPos();

        if (!client.world.getBlockState(pos).isAir()) {
            Box box = new Box(pos).expand(0.002)
                    .offset(-cameraPos.x, -cameraPos.y, -cameraPos.z);

            int color = config.getColor();

            float red = ((color >> 16) & 255) / 255f;
            float green = ((color >> 8) & 255) / 255f;
            float blue = (color & 255) / 255f;

            VertexConsumer vertexConsumer =
                    consumers.getBuffer(RenderLayer.getLines());

            matrices.push();

            matrices.translate(0, 0, 0);

            net.minecraft.client.render.WorldRenderer.drawBox(
                    matrices,
                    vertexConsumer,
                    box,
                    red,
                    green,
                    blue,
                    config.opacity
            );

            matrices.pop();
        }
    }
}
