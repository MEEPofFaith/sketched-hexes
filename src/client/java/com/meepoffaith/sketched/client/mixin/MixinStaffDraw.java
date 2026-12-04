package com.meepoffaith.sketched.client.mixin;

import at.petrak.hexcasting.client.gui.GuiSpellcasting;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.meepoffaith.sketched.SketchedHexes;
import com.meepoffaith.sketched.client.render.SketchedRenderLib;
import net.minecraft.world.phys.Vec2;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Set;

@Mixin(GuiSpellcasting.class)
abstract class MixinStaffDraw{
    @WrapOperation(method = "render", at = @At(value = "INVOKE:ALL", target = "Lat/petrak/hexcasting/client/render/RenderLib;drawPatternFromPoints(Lorg/joml/Matrix4f;Ljava/util/List;Ljava/util/Set;ZIIFFFD)V"), remap = false)
    protected void sketched$staffRender(Matrix4f mat, List<? extends Vec2> points, Set<Integer> dupIndices, boolean drawLast, int tail, int head, float flowIrregular, float readabilityOffset, float lastSegmentLenProportion, double seed, Operation<Void> original){
        if(SketchedHexes.CONFIG.client.sketchStaff()){
            SketchedRenderLib.drawPatternFromPoints(mat, points, drawLast, tail, head, flowIrregular, readabilityOffset, seed);
        }else{
            original.call(mat, points, dupIndices, drawLast, tail, head, flowIrregular, readabilityOffset, lastSegmentLenProportion, seed);
        }
    }
}
