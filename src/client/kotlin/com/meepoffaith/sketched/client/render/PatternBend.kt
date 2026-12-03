package com.meepoffaith.sketched.client.render

import at.petrak.hexcasting.api.casting.math.HexAngle.*
import at.petrak.hexcasting.api.casting.math.HexCoord
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec2
import kotlin.math.acos

enum class PatternBend {
    STRAIGHT, ACUTE, OBTUSE, START, END;

    companion object{
        private val slice = Mth.PI / 3.0

        fun get(p0: HexCoord, p1: HexCoord, p2: HexCoord): PatternBend {
            val dirIn = p0.immediateDelta(p1)!!
            val dirOut = p1.immediateDelta(p2)!!
            val angle = dirOut.angleFrom(dirIn)
            return when(angle){
                FORWARD, BACK -> STRAIGHT
                LEFT, RIGHT -> OBTUSE
                LEFT_BACK, RIGHT_BACK -> ACUTE
            }
        }

        fun get(p0: Vec2, p1: Vec2, p2: Vec2): PatternBend {
            val dirIn = p0.add(p1.negated())
            val dirOut = p2.add(p1.negated())
            val dot = dirIn.dot(dirOut)
            val mul = dirIn.length() * dirOut.length()
            val uAngle = acos(dot / mul)
            return if(uAngle < slice + 0.001) {
                ACUTE;
            }else if(uAngle < 2.0 * slice + 0.001){
                OBTUSE;
            }else{
                STRAIGHT;
            }
        }
    }
}
