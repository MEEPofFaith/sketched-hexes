package com.meepoffaith.sketched.client.mixin;

import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.client.gui.PatternTooltipComponent;
import at.petrak.hexcasting.client.render.PatternColors;
import at.petrak.hexcasting.client.render.PatternSettings;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.meepoffaith.sketched.SketchedHexes;
import com.meepoffaith.sketched.client.render.SketchedPatternRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PatternTooltipComponent.class)
abstract class MixinTooltipDraw{
    @WrapOperation(method = "renderImage", at = @At(value = "INVOKE", target = "Lat/petrak/hexcasting/client/render/PatternRenderer;renderPattern(Lat/petrak/hexcasting/api/casting/math/HexPattern;Lcom/mojang/blaze3d/vertex/PoseStack;Lat/petrak/hexcasting/client/render/PatternSettings;Lat/petrak/hexcasting/client/render/PatternColors;DI)V"), remap = false)
    protected void sketched$render(HexPattern pattern, PoseStack ps, PatternSettings patSets, PatternColors patColors, double seed, int resPerUnit, Operation<Void> original){
        if(SketchedHexes.CONFIG.client.sketchTooltip()){
            SketchedPatternRenderer.renderPattern(pattern, ps, patSets, patColors, seed, resPerUnit);
        }else{
            original.call(pattern, ps, patSets, patColors, seed, resPerUnit);
        }
    }
}
