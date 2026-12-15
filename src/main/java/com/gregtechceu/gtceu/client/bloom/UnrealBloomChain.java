package com.gregtechceu.gtceu.client.bloom;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.resources.ResourceLocation;

import org.joml.Matrix4f;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;

import java.io.IOException;
import java.util.List;

/** Full-resolution depth and highlights, half-resolution Gaussian blur. */
final class UnrealBloomChain extends PostChain {

    private static final List<String> BLUR_TARGETS = List.of("swap_b0", "swap_b1", "swap_b2", "swap_b3", "swap_b4");

    private final PostPass mask;
    private final int visibilityQuery;

    UnrealBloomChain(Minecraft mc, ResourceLocation id) throws IOException {
        super(mc.getTextureManager(), mc.getResourceManager(), mc.getMainRenderTarget(), id);
        try {
            mask = new PostPass(mc.getResourceManager(), GTCEu.id("bloom_mask").toString(), getTempTarget("final"),
                    getTempTarget("highlight"), false);
        } catch (IOException | RuntimeException e) {
            super.close();
            throw e;
        }
        visibilityQuery = GL15.glGenQueries();
    }

    @Override
    public void addTempTarget(String name, int width, int height) {
        // Keep blur buffers out of PostChain's automatic full-resolution resize list.
        if (BLUR_TARGETS.contains(name)) {
            super.addTempTarget(name, (width + 1) / 2, (height + 1) / 2);
        } else {
            super.addTempTarget(name, width, height);
        }
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        int blurWidth = (width + 1) / 2;
        int blurHeight = (height + 1) / 2;
        for (String name : BLUR_TARGETS) {
            var target = getTempTarget(name);
            if (target.width != blurWidth || target.height != blurHeight) {
                target.resize(blurWidth, blurHeight, Minecraft.ON_OSX);
            }
        }
        mask.setOrthoMatrix(new Matrix4f().setOrtho(0, width, 0, height, 0.1f, 1000.0f));
    }

    @Override
    public void process(float partialTicks) {
        // Other renderers may already have an occlusion query in progress.
        if (visibilityQuery == 0 || GL15.glGetQueryi(GL15.GL_SAMPLES_PASSED, GL15.GL_CURRENT_QUERY) != 0) {
            mask.process(partialTicks);
            super.process(partialTicks);
            return;
        }

        // Count non-transparent samples while copying the depth-tested highlights for the composite pass.
        GL15.glBeginQuery(GL15.GL_SAMPLES_PASSED, visibilityQuery);
        try {
            mask.process(partialTicks);
        } finally {
            GL15.glEndQuery(GL15.GL_SAMPLES_PASSED);
        }

        // Consume the result on the GPU, without reading a pixel count on the render thread.
        GL30.glBeginConditionalRender(visibilityQuery, GL30.GL_QUERY_WAIT);
        try {
            super.process(partialTicks);
        } finally {
            GL30.glEndConditionalRender();
        }
    }

    @Override
    public void close() {
        if (visibilityQuery != 0) {
            GL15.glDeleteQueries(visibilityQuery);
        }
        mask.close();
        super.close();
    }
}
