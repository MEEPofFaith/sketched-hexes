@file:JvmName("SketchedRenderLib")

package com.meepoffaith.sketched.client.render

import at.petrak.hexcasting.api.casting.math.HexCoord
import at.petrak.hexcasting.api.utils.TAU
import at.petrak.hexcasting.client.ClientTickCounter
import at.petrak.hexcasting.client.render.*
import com.meepoffaith.sketched.SketchedPatterns
import com.meepoffaith.sketched.client.render.PatternBend.BendType.*
import com.mojang.blaze3d.vertex.VertexFormat
import net.minecraft.util.FastColor
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec2
import org.joml.Matrix4f
import kotlin.math.abs
import kotlin.math.sin

/**
 * Split up a sequence of linePoints with a sketchy effect.
 */
fun makeSketchy(barePoints: List<Vec2>, bendLayers: List<Int>?, hops: Int, variance: Float, speed: Float, flowIrregular: Float,
                readabilityOffset: Float, seed: Double
): List<Vec2> {
    // Nothing in, nothing out
    if(barePoints.isEmpty()) {
        return emptyList()
    }

    fun sketchify(points: List<Vec2>): List<Vec2> {
        if(SketchedPatterns.CONFIG.client.straightLines()) return points

        val scaleVariance = { it: Double -> 1.0.coerceAtMost(8 * (0.5 - abs(0.5 - it))) }
        val zSeed = ClientTickCounter.getTotal().toDouble() * speed
        // Create our output list of zap points
        val sketchyPts = ArrayList<Vec2>(points.size * hops)
        sketchyPts.add(points[0])
        // For each segment in the original...
        for ((i, pair) in points.zipWithNext().withIndex()) {
            val (src, target) = pair
            val delta = target.add(src.negated())
            // Take hop distance
            val hopDist = Mth.sqrt(src.distanceToSqr(target)) / hops
            // Compute how big the radius of variance should be
            val maxVariance = hopDist * variance

            for (j in 1..hops) {
                val progress = j.toDouble() / (hops + 1)
                // Add the next hop...
                val pos = src.add(delta.scale(progress.toFloat()))
                // as well as some random variance...
                // (We use i, j (segment #, subsegment #) as seeds for the Perlin noise)
                val minorPerturb = getNoise(i.toDouble(), j.toDouble(), sin(zSeed)) * flowIrregular
                val theta = (3 * getNoise(
                    i + progress + minorPerturb - zSeed,
                    1337.0,
                    seed
                ) * TAU).toFloat()
                val r = (getNoise(
                    i + progress,
                    69420.0,
                    seed
                ) * maxVariance * scaleVariance(progress)).toFloat()
                val randomHop = Vec2(r * Mth.cos(theta), r * Mth.sin(theta))
                // Then record the new location.
                sketchyPts.add(pos.add(randomHop))

                if (j == hops) {
                    // Finally, we hit the destination, add that too
                    // but we might not hit the destination if we want to stop short
                    sketchyPts.add(target)
                }
            }
        }
        return sketchyPts
    }

    return sketchify(if (bendLayers != null) {
        val daisyChain = mutableListOf(barePoints[0])

        for(i in 1 until barePoints.size - 1) {
            val p1 = barePoints[i]
            val layer = bendLayers[i]

            if(layer > 0) {
                val p0 = barePoints[i - 1]
                val p2 = barePoints[i + 1]

                val prev = p0.add(p1.negated()) // Direction towards previous
                val next = p2.add(p1.negated()) // Direction towards next

                val angle = angleBetween(prev, next)
                val segments = (if (angle > Mth.PI / 2) 6 else 3) * layer
                val spacing = angle / segments
                val tangent = prev.scale(readabilityOffset * layer)
                for(j in 0..segments){
                    daisyChain.add(p1.add(rotate(tangent, (spacing * j))))
                }
            }else{
                daisyChain.add(p1)
            }
        }

        val secondLast = barePoints[barePoints.size - 2]
        val last = barePoints[barePoints.size - 1]
        val layer = bendLayers[barePoints.size - 1]
        val tangent = secondLast.add(last.negated()).scale(readabilityOffset)

        val endPoint = last.add(tangent.scale(layer.toFloat()))

        daisyChain.add(endPoint)

        // Cursed madness
        if(SketchedPatterns.CONFIG.client.endArrow()){
            val halfTan = tangent.scale(0.5f)
            daisyChain.add(endPoint.add(rotate(halfTan, Mth.PI / 6)))
            daisyChain.add(endPoint)
            daisyChain.add(endPoint.add(rotate(halfTan, -Mth.PI / 6)))
            daisyChain.add(endPoint)
        }

        daisyChain
    }else{
        barePoints
    })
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
        val bend = PatternBend.get(
            if(i == 0) null else pts[i - 1],
            pt,
            if(i == pts.size - 1) null else pts[i + 1]
        )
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
        val bend = PatternBend.get(
            if(i == 0) null else pts[i - 1],
            pt,
            if(i == pts.size - 1) null else pts[i + 1]
        )
        indexBends.add(bend)
        bends.add(bend)
        pointBends[pt] = bends
    }
    return computeLayers(pts, indexBends, pointBends)
}

private fun <T> computeLayers(pts: List<T>, indexBends: List<PatternBend>, pointBends: HashMap<T, MutableList<PatternBend>>): List<Int>{
    val layers = mutableListOf<Int>()
    val ptAcuted = HashSet<T>()
    val ptObtused = HashSet<T>()
    for((i, pt) in pts.withIndex()){
        val bends = pointBends[pt]!!
        val bend = indexBends[i]
        if(i == 0 || bend.bendType() == STRAIGHT || (i < pts.size - 1 && bends.size <= 1)){
            layers.add(0)
            continue
        }

        var layer = 0
        val hasStraight = bends.find{ b -> b.bendType() == STRAIGHT} != null
        val hasStart = bends.find{ b -> b.bendType() == START} != null
        val obtuses = bends.filter{ b -> b.bendType() == OBTUSE }
        val isEnd = bend.bendType() == END

        if(
            hasStraight || isEnd || hasStart ||
            (bend.bendType() == ACUTE && obtuses.isNotEmpty())
        ){
            layer++
        }
        if(!hasStraight){
            if(obtuses.size == 2 && bend.bendType() == OBTUSE && (!hasStart || obtuses[0].obtuseCrosses(obtuses[1]))){
                if(ptObtused.contains(pt)){
                    layer++
                }
                ptObtused.add(pt)
            }
            if(obtuses.isEmpty() && !hasStart && bend.bendType() == ACUTE){
                if(ptAcuted.contains(pt)){
                    layer++
                }
                ptAcuted.add(pt)
            }
            if(isEnd && obtuses.find{ b -> bend.between(b) } != null){
                layer++
            }
        }

        layers.add(layer)
    }
    return layers
}

/**
 * Draw a hex pattern from the given list of non-zappy points (as in, do the *style* of drawing it,
 * you have to do the conversion yourself.)
 */
fun drawPatternFromPoints(
    mat: Matrix4f,
    points: List<Vec2>,
    drawLast: Boolean,
    tail: Int,
    head: Int,
    flowIrregular: Float,
    readabilityOffset: Float,
    seed: Double
) {
    val sketchyPts = makeSketchy(points, findLayersVecs(points), 10, 2.5f, 0.1f, flowIrregular, readabilityOffset, seed)
    val nodes = if (drawLast) {
        points
    } else {
        points.dropLast(1)
    }
    drawLineSeq(mat, sketchyPts, 5f, 0f, tail, head)
    drawLineSeq(mat, sketchyPts, 2f, 1f, screenCol(tail), screenCol(head))
    for (node in nodes) {
        drawSpot(
            mat,
            node,
            2f,
            dodge(FastColor.ARGB32.red(head)) / 255f,
            dodge(FastColor.ARGB32.green(head)) / 255f,
            dodge(FastColor.ARGB32.blue(head)) / 255f,
            FastColor.ARGB32.alpha(head) / 255f
        )
    }
}

fun drawArrow(mat: Matrix4f, point: Vec2, dir: Float, radius: Float, color: Int, vcHelper: VCDrawHelper){
    val vc = vcHelper.vcSetupAndSupply(VertexFormat.Mode.TRIANGLE_FAN);
    val fixDir = Mth.PI / 2 - dir // Why

    vcHelper.vertex(vc, color, point.add(Vec2(Mth.cos(fixDir), Mth.sin(fixDir)).scale(radius * 2)), mat)

    for(i in -1..1){
        val theta = (TAU * i / 6 + Mth.PI).toFloat()
        val rx = Mth.cos(fixDir + theta) * radius + point.x
        val ry = Mth.sin(fixDir + theta) * radius + point.y
        vcHelper.vertex(vc, color, Vec2(rx, ry), mat)
    }

    vcHelper.vcEndDrawer(vc)
}
