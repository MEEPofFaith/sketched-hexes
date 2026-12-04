package com.meepoffaith.sketched.client.mixin;

import at.petrak.hexcasting.client.gui.GuiSpellcasting;
import at.petrak.hexcasting.client.render.RenderLib;
import com.meepoffaith.sketched.SketchedHexes;
import com.meepoffaith.sketched.client.render.SketchedRenderLib;
import net.minecraft.world.phys.Vec2;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;
import java.util.Set;

@Mixin(GuiSpellcasting.class)
abstract class MixinStaffDraw{
    @Redirect(method = "render", at = @At(value = "INVOKE:ALL", target = "Lat/petrak/hexcasting/client/render/RenderLib;drawPatternFromPoints(Lorg/joml/Matrix4f;Ljava/util/List;Ljava/util/Set;ZIIFFFD)V"), remap = false)
    protected void sketched$staffRender(Matrix4f mat, List<? extends Vec2> points, Set<Integer> dupIndices, boolean drawLast, int tail, int head, float flowIrregular, float readabilityOffset, float lastSegmentLenProportion, double seed){
        if(SketchedHexes.CONFIG.client.sketchStaff()){
            SketchedRenderLib.drawPatternFromPoints(mat, points, drawLast, tail, head, flowIrregular, readabilityOffset, seed);
        }else{
            RenderLib.drawPatternFromPoints(mat, points, dupIndices, drawLast, tail, head, flowIrregular, readabilityOffset, lastSegmentLenProportion, seed);
        }
    }
}
