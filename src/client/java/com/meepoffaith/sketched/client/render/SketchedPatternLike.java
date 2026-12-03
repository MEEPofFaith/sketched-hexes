package com.meepoffaith.sketched.client.render;

import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.client.render.HexPatternLike;
import net.minecraft.world.phys.Vec2;

import java.util.HashMap;
import java.util.List;

/**
 * About identical to HexPatternLike
 * Has count of how many times a point has been passed, rather than just whether a point is passed multiple times.
 */
public interface SketchedPatternLike{
    List<Vec2> getNonSketchyPoints();
    String getName();
    HashMap<Integer, Integer> bendLayers();

    static SketchedPatternLike of(HexPattern pat){
        return new SketchedPatternOfAnActualHexPattern(pat);
    }

    static SketchedPatternLike of(List<Vec2> lines, String name){
        return new PureLines(lines, name);
    }

    static SketchedPatternLike of(HexPatternLike patLike){
        return new PureLines(patLike.getNonZappyPoints(), patLike.getName());
    }

    record SketchedPatternOfAnActualHexPattern(HexPattern pat) implements SketchedPatternLike{
        public List<Vec2> getNonSketchyPoints(){
            return pat.toLines(1, Vec2.ZERO);
        }

        public String getName(){
            return pat.getStartDir() + "-" + pat.anglesSignature();
        }

        @Override
        public HashMap<Integer, Integer> bendLayers(){
            return SketchedRenderLib.findLayersCoords(pat.positions());
        }
    }

    record PureLines(List<Vec2> lines, String name) implements SketchedPatternLike{
        public List<Vec2> getNonSketchyPoints(){
            return lines;
        }

        public String getName(){
            return name;
        }

        @Override
        public HashMap<Integer, Integer> bendLayers(){
            return SketchedRenderLib.findLayersVecs(lines);
        }
    }
}
