package ru.ultraoutline.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

public final class OutlinePipelines {

    public static final RenderPipeline THROUGH_WALLS =
            RenderPipelines.register(
                    RenderPipeline.builder()
                            .withLocation(Identifier.of(
                                    "ultraoutline",
                                    "pipeline/through_walls"
                            ))
                            .withVertexShader("core/position_color")
                            .withFragmentShader("core/position_color")
                            .withVertexFormat(
                                    VertexFormats.POSITION_COLOR,
                                    VertexFormat.DrawMode.LINES
                            )
                            .withDepthTestFunction(
                                    DepthTestFunction.NO_DEPTH_TEST
                            )
                            .withDepthWrite(false)
                            .build()
            );

    private OutlinePipelines() {
    }
}
