package ru.ultraoutline.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;

public class OutlinePipelines {

    public static final RenderPipeline THROUGH_WALLS =
            RenderPipelines.register(
                    RenderPipeline.builder(
                            RenderPipelines.DEBUG_FILLED_SNIPPET
                    )
                    .withLocation(
                            Identifier.of(
                                    "ultraoutline",
                                    "pipeline/through_walls"
                            )
                    )
                    .withDepthTestFunction(
                            DepthTestFunction.NO_DEPTH_TEST
                    )
                    .build()
            );

    private OutlinePipelines() {
    }
}
