package com.meepoffaith.sketched.client.render

import at.petrak.hexcasting.api.casting.math.HexAngle
import at.petrak.hexcasting.api.casting.math.HexAngle.*
import at.petrak.hexcasting.api.casting.math.HexCoord
import at.petrak.hexcasting.api.casting.math.HexDir
import net.minecraft.util.Mth
import net.minecraft.world.level.block.state.properties.StairsShape
import net.minecraft.world.phys.Vec2
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.roundToInt

/**
 * Contains a direction pointing into a point, and a direction pointing away from that point
 */
class PatternBend(val dirIn: HexDir?, val dirOut: HexDir?) {
    enum class BendType{
        STRAIGHT, ACUTE, OBTUSE, START, END;
    }

    fun bendType(): BendType{
        if(dirIn == null) return BendType.START
        if(dirOut == null) return BendType.END

        val angle = dirOut.angleFrom(dirIn)
        return when(angle){
            FORWARD, BACK -> BendType.STRAIGHT
            LEFT, RIGHT -> BendType.OBTUSE
            LEFT_BACK, RIGHT_BACK -> BendType.ACUTE
        }
    }

    /**
     * Whether two obtuse bends cross over each other.
     * Assume this and the other bend are both obtuse.
     */
    fun obtuseCrosses(other: PatternBend): Boolean{
        val inAligned = dirIn == other.dirOut || dirIn == other.dirIn!!.rotatedBy(BACK)
        val outAligned = dirOut == other.dirIn || dirOut == other.dirOut!!.rotatedBy(BACK)
        return !inAligned || !outAligned
    }

    /**
     * Whether this bend (assumed to be END) is between the two ends of an obtuse bend
     */
    fun between(other: PatternBend): Boolean{
        val left = dirIn!!.angleFrom(other.dirIn!!) == LEFT && dirIn.angleFrom(other.dirOut!!) == LEFT_BACK
        val right = dirIn.angleFrom(other.dirIn) == RIGHT && dirIn.angleFrom(other.dirOut!!) == RIGHT_BACK
        return left || right
    }

    companion object{
        fun get(p0: HexCoord?, p1: HexCoord, p2: HexCoord?): PatternBend{
            val dirIn = if(p0 != null) p0.immediateDelta(p1)!! else null
            val dirOut = if(p2 != null) p1.immediateDelta(p2)!! else null
            return PatternBend(dirIn, dirOut)
        }

        fun get(p0: Vec2?, p1: Vec2, p2: Vec2?): PatternBend{
            val dirIn = if(p0 != null) vecDir(p1.add(p0.negated())) else null
            val dirOut = if(p2 != null) vecDir(p2.add(p1.negated())) else null
            return PatternBend(dirIn, dirOut)
        }

        private fun vecDir(vec: Vec2): HexDir{
            val angle = Mth.PI / 2 - atan2(vec.x, vec.y)
            return HexDir.entries[((angle / (Mth.PI / 3)).roundToInt() - 1).mod(6)]
        }
    }
}
