package com.meepoffaith.sketched.client.render;

import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.client.render.PatternColors;
import at.petrak.hexcasting.client.render.PatternRenderer;
import at.petrak.hexcasting.client.render.PatternSettings;
import at.petrak.relocated.jankson.annotation.Nullable;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;

public class SketchedWorldlyPatternRenderHelpers{
    /**
     * Renders a pattern in world space based on the given transform requirements
     * Identical to the one in base hex, except it targets SketchedPatternRender
     */
    public static void renderPattern(HexPattern pattern, PatternSettings patSets, PatternColors patColors,
                                     double seed, PoseStack ps, MultiBufferSource bufSource, Vec3 normal, @Nullable Float zOffset,
                                     int light, int blockSize)
    {
        ps.pushPose();

        float z = zOffset != null ? zOffset : ((-1f / 16f) - 0.01f);

        normal = normal != null ? normal : new Vec3(0, 0, -1);

        ps.translate(0,0, z);
        ps.scale(blockSize, blockSize, 1);


        PoseStack noNormalInv = new PoseStack();
        noNormalInv.scale(1, 1, -1);
        ps.mulPoseMatrix(noNormalInv.last().pose());

        SketchedPatternRenderer.renderPattern(pattern, ps, new PatternRenderer.WorldlyBits(bufSource, light, normal),
            patSets, patColors, seed, blockSize * 512);

        ps.popPose();
    }
}
