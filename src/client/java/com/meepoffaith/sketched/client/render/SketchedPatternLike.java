package com.meepoffaith.sketched.client.render;

import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.client.render.HexPatternLike;
import net.minecraft.world.phys.Vec2;

import java.util.List;
import java.util.Objects;

/**
 * About identical to HexPatternLike
 * Has count of how many times a point has been passed, rather than just whether a point is passed multiple times.
 */
public interface SketchedPatternLike{
    List<Vec2> getNonSketchyPoints();
    String getName();
    List<Integer> countDups();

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

        public List<Integer> countDups(){
            return SketchedRenderLib.countDuplicateIndices(pat.positions());
        }
    }

    record PureLines(List<Vec2> lines, String name) implements SketchedPatternLike{
        public List<Vec2> getNonSketchyPoints(){
            return lines;
        }

        public String getName(){
            return name;
        }

        public List<Integer> countDups(){
            return SketchedRenderLib.countDuplicateIndices(
                lines().stream().map(p ->
                    // I hate mojang
                    new Vec2(p.x, p.y){
                        @Override public boolean equals(Object other){
                            if(other instanceof Vec2 otherVec) return p.equals(otherVec);
                            return false;
                        }

                        @Override public int hashCode(){ return Objects.hash(p.x, p.y); }
                    }).toList()
            );
        }
    }
}
