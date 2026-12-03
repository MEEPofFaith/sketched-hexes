@file:JvmName("SketchedRenderLib")

package com.meepoffaith.sketched.client.render

import at.petrak.hexcasting.api.casting.math.HexCoord
import com.meepoffaith.sketched.SketchedHexes
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec2
import com.meepoffaith.sketched.client.render.PatternBend.*

/**
 * Split up a sequence of linePoints with a sketchy effect.
 */
fun makeSketchy(barePoints: List<Vec2>, bendLayers: List<Int>?, readabilityOffset: Float): List<Vec2> {
    // Nothing in, nothing out
    if(barePoints.isEmpty()) {
        return emptyList()
    }

    return if (bendLayers != null) {
        // Main changes are in this area
        val daisyChain = mutableListOf(barePoints[0])

        for(i in 2 until barePoints.size) {
            val p1 = barePoints[i - 1]
            val layer = bendLayers[i - 1]

            if(layer > 0) {
                val p0 = barePoints[i - 2]
                val p2 = barePoints[i]

                val prev = p0.add(p1.negated()) // Direction towards previous
                val next = p2.add(p1.negated()) // Direction towards next

                val spacing = angleBetween(prev, next) / 6.0
                val tangent = prev.scale(readabilityOffset * layer)
                for(j in 0..6){
                    daisyChain.add(p1.add(rotate(tangent, (spacing * j).toFloat())))
                }
            }else{
                daisyChain.add(p1)
            }
        }

        val secondLast = barePoints[barePoints.size - 2]
        val last = barePoints[barePoints.size - 1]
        val layer = bendLayers[barePoints.size - 1]
        val tangent = secondLast.add(last.negated()).scale(readabilityOffset * layer)

        daisyChain.add(last.add(tangent))

        daisyChain
    }else{
        barePoints
    }
}

fun rotate(vec: Vec2, theta: Float): Vec2 {
    val cos = Mth.cos(theta)
    val sin = Mth.sin(theta)
    return Vec2(vec.x * cos - vec.y * sin, vec.y * cos + vec.x * sin)
}

fun angleBetween(vec1: Vec2, vec2: Vec2): Float {
    return Mth.atan2(
        (vec1.x * vec2.y - vec1.y * vec2.x).toDouble(),
        (vec1.x * vec2.x + vec1.y * vec2.y).toDouble()
    ).toFloat()
}

fun findLayersCoords(pts: List<HexCoord>): List<Int> {
    val indexBends = mutableListOf<PatternBend>()
    val pointBends = HashMap<HexCoord, MutableList<PatternBend>>()
    for((i, pt) in pts.withIndex()){
        val bends = pointBends.computeIfAbsent(pt){ mutableListOf() }
        var bend = END
        if(i != 0 && i != pts.size - 1){
            bend = PatternBend.get(pts[i - 1], pt, pts[i + 1])
        }
        indexBends.add(bend)
        bends.add(bend)
        pointBends[pt] = bends
    }
    return computeLayers(pts, indexBends, pointBends)
}

fun findLayersVecs(badPts: List<Vec2>): List<Int> {
    val pts = badPts.map{ v -> Vec2ButNotHorrible(v) } // Mojang, why

    val indexBends = mutableListOf<PatternBend>()
    val pointBends = HashMap<Vec2ButNotHorrible, MutableList<PatternBend>>()
    for((i, pt) in pts.withIndex()){
        val bends = pointBends.computeIfAbsent(pt){ mutableListOf() }
        var bend = END
        if(i != 0 && i != pts.size - 1){
            bend = PatternBend.get(pts[i - 1], pt, pts[i + 1])
        }
        indexBends.add(bend)
        bends.add(bend)
        pointBends[pt] = bends
    }
    return computeLayers(pts, indexBends, pointBends)
}

private fun <T> computeLayers(pts: List<T>, indexBends: List<PatternBend>, pointBends: HashMap<T, MutableList<PatternBend>>): List<Int>{
    val layers = mutableListOf<Int>()
    val ptObtused = HashSet<T>()
    for((i, pt) in pts.withIndex()){
        val bends = pointBends[pt]!!
        if(i == 0 || indexBends[i] == STRAIGHT || (i < pts.size - 1 && bends.size <= 1)){
            layers.add(0)
            continue
        }

        var layer = 0
        val hasStraight = bends.contains(STRAIGHT)
        val hasEnd = bends.contains(END)

        // Has straight or end -> Bends always at least 1 layer out
        if(hasStraight || hasEnd || (indexBends[i] == ACUTE && bends.contains(OBTUSE))){
            layer++
        }
        if((!hasStraight || hasEnd) && indexBends[i] == OBTUSE){
            // Has end or no straight -> Second obtuse is an extra layer out
            if(ptObtused.contains(pt)) layer++
            ptObtused.add(pt)
        }

        layers.add(layer)
    }
    return layers
}


