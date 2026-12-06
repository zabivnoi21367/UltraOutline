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

        float alpha = clamp(config.opacity, 0.0f, 1.0f);

        int rgb = getCurrentColor();

        int color = ((int) (alpha * 255) << 24) | rgb;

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

    private static int getCurrentColor() {
        float hue;

        if (config.rainbow) {
            double time = System.currentTimeMillis() / 1000.0;

            hue = (float) (
                    (time * config.rainbowSpeed) % 1.0
            );
        } else {
            hue = config.hue;
        }

        hue = clamp(hue, 0.0f, 1.0f);

        float brightness = clamp(config.brightness, 0.0f, 1.0f);
        float darkness = clamp(config.darkness, 0.0f, 1.0f);

        int rgb = java.awt.Color.HSBtoRGB(
                hue,
                1.0f,
                brightness
        );

        int red = (rgb >> 16) & 0xFF;
        int green = (rgb >> 8) & 0xFF;
        int blue = rgb & 0xFF;

        float factor = 1.0f - darkness;

        red = Math.round(red * factor);
        green = Math.round(green * factor);
        blue = Math.round(blue * factor);

        return (red << 16) | (green << 8) | blue;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
