package com.meepoffaith.sketched.client.mixin;

import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.client.render.PatternColors;
import at.petrak.hexcasting.client.render.PatternSettings;
import at.petrak.hexcasting.client.render.WorldlyPatternRenderHelpers;
import com.meepoffaith.sketched.SketchedHexes;
import com.meepoffaith.sketched.client.render.SketchedWorldlyPatternRenderHelpers;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(WorldlyPatternRenderHelpers.class)
abstract class MixinScrollDraw{
    @Redirect(method = "renderPatternForScroll", at = @At(value = "INVOKE", target = "Lat/petrak/hexcasting/client/render/WorldlyPatternRenderHelpers;renderPattern(Lat/petrak/hexcasting/api/casting/math/HexPattern;Lat/petrak/hexcasting/client/render/PatternSettings;Lat/petrak/hexcasting/client/render/PatternColors;DLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/phys/Vec3;Ljava/lang/Float;II)V"), remap = false)
    private static void sketched$scrollRender(HexPattern pattern, PatternSettings patSets, PatternColors patColors, double seed, PoseStack ps, MultiBufferSource bufSource, Vec3 normal, Float zOffset, int light, int blockSize){
        if(SketchedHexes.CONFIG.client.sketchScrolls()){
            SketchedWorldlyPatternRenderHelpers.renderPattern(pattern, patSets, patColors, seed, ps, bufSource, normal, zOffset, light, blockSize);
        }else{
            WorldlyPatternRenderHelpers.renderPattern(pattern, patSets, patColors, seed, ps, bufSource, normal, zOffset, light, blockSize);
        }
    }
}
