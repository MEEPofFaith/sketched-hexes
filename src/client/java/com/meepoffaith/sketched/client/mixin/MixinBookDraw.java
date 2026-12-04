package com.meepoffaith.sketched.client.mixin;

import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.client.render.PatternColors;
import at.petrak.hexcasting.client.render.PatternRenderer;
import at.petrak.hexcasting.client.render.PatternSettings;
import at.petrak.hexcasting.interop.patchouli.AbstractPatternComponent;
import com.meepoffaith.sketched.SketchedHexes;
import com.meepoffaith.sketched.SketchedHexesConfig;
import com.meepoffaith.sketched.client.render.SketchedPatternRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractPatternComponent.class)
abstract class MixinBookDraw{
    @Redirect(method = "render", at = @At(value = "INVOKE", target = "Lat/petrak/hexcasting/client/render/PatternRenderer;renderPattern(Lat/petrak/hexcasting/api/casting/math/HexPattern;Lcom/mojang/blaze3d/vertex/PoseStack;Lat/petrak/hexcasting/client/render/PatternSettings;Lat/petrak/hexcasting/client/render/PatternColors;DI)V"), remap = false)
    protected void sketched$render(HexPattern pattern, PoseStack ps, PatternSettings patSets, PatternColors patColors, double seed, int resPerUnit){
        if(SketchedHexes.CONFIG.client.sketchBook()){
            SketchedPatternRenderer.renderPattern(pattern, ps, patSets, patColors, seed, resPerUnit);
        }else{
            PatternRenderer.renderPattern(pattern, ps, patSets, patColors, seed, resPerUnit);
        }
    }
}
