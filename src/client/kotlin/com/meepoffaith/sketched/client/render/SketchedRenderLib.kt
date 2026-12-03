@file:JvmName("SketchedRenderLib")

package com.meepoffaith.sketched.client.render

import at.petrak.hexcasting.api.casting.math.HexCoord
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
            val p0 = barePoints[i - 2]
            val p1 = barePoints[i - 1]
            val p2 = barePoints[i]

            val prev = p0.add(p1.negated()) // Direction towards previous
            val next = p2.add(p1.negated()) // Direction towards next
            val angle = angleBetween(prev, next)
            val layer = bendLayers[i]

            if(layer > 0) {
                val spacing = angle / 6.0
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
    val dupeBends = HashMap<HexCoord, HashSet<PatternBend>>()
    for(i in 0 until pts.size){
        val bends = dupeBends.computeIfAbsent(pts[i]){ hashSetOf() }
        var bend = END
        if(i != 0 && i != pts.size - 1){
            bend = PatternBend.get(pts[i - 1], pts[i], pts[i + 1])
        }
        bends.add(bend)
        indexBends.add(bend)
        dupeBends[pts[i]] = bends
    }
    return computeLayers(pts, indexBends, dupeBends)
}

fun findLayersVecs(badPts: List<Vec2>): List<Int> {
    val pts = badPts.map{ v -> Vec2ButNotHorrible(v) } // Mojang, why

    val indexBends = mutableListOf<PatternBend>()
    val dupeBends = HashMap<Vec2ButNotHorrible, HashSet<PatternBend>>()
    for(i in 0 until pts.size){
        val bends = dupeBends.computeIfAbsent(pts[i]){ hashSetOf() }
        var bend = END
        if(i != 0 && i != pts.size - 1){
            bend = PatternBend.get(pts[i - 1], pts[i], pts[i + 1])
        }
        bends.add(bend)
        indexBends.add(bend)
        dupeBends[pts[i]] = bends
    }
    return computeLayers(pts, indexBends, dupeBends)
}

private fun <T> computeLayers(pts: List<T>, indexBends: List<PatternBend>, dupeBends: HashMap<T, HashSet<PatternBend>>): List<Int>{
    // No dupes, no need to check
    if(dupeBends.isEmpty()) return emptyList()

    val hasObtuse = HashSet<T>()
    val layers = mutableListOf<Int>()
    for((i, pt) in pts.withIndex()){
        val bends = dupeBends[pt]!!
        if(i == 0 || indexBends[i] == STRAIGHT || bends.size == 1){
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
        if(indexBends[i] == OBTUSE){
            // Has end or no straight -> Second obtuse is an extra layer out
            if(!hasStraight && hasObtuse.contains(pt)){
                layer++
            }
            hasObtuse.add(pt)
        }

        layers.add(layer)
    }
    return layers
}


