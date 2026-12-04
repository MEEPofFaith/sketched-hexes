package com.meepoffaith.sketched.client.mixin;

import at.petrak.hexcasting.client.render.PatternTextureManager;
import com.meepoffaith.sketched.client.render.SketchedTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PatternTextureManager.class)
abstract class MixinPatternTextureManager{
    @Inject(method = "repaint", at = @At(value = "TAIL"), remap = false)
    private static void stetchy$repaint(CallbackInfo ci){
        SketchedTextureManager.repaint(); // Repaint my textures when base hex textures are repainted
    }
}
