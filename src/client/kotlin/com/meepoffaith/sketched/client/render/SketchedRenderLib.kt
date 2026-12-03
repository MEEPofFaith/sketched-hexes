@file:JvmName("SketchedRenderLib")

package com.meepoffaith.sketched.client.render

import at.petrak.hexcasting.api.mod.HexConfig
import at.petrak.hexcasting.api.utils.TAU
import at.petrak.hexcasting.client.render.CAP_THETA
import at.petrak.hexcasting.client.render.VCDrawHelper
import at.petrak.hexcasting.client.render.getNoise
import com.mojang.blaze3d.vertex.VertexFormat
import net.minecraft.client.gui.screens.Screen
import net.minecraft.util.FastColor.ARGB32
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4f
import kotlin.math.abs
import kotlin.math.roundToInt

fun drawLineSeq(
    mat: Matrix4f,
    points: List<Vec2>,
    width: Float,
    z: Float,
    tail: Int,
    head: Int
) {
    return drawLineSeq(mat, points, width, tail, head, VCDrawHelper.Basic(z))
}

/**
 * Draw a sequence of linePoints spanning the given points.
 *
 * Please make sure to enable the right asinine shaders; see [GuiSpellcasting]
 */
fun drawLineSeq(
    mat: Matrix4f,
    points: List<Vec2>,
    width: Float,
    tail: Int,
    head: Int,
    vcHelper: VCDrawHelper
) {
    if (points.size <= 1) return

    val r1 = ARGB32.red(tail).toFloat()
    val g1 = ARGB32.green(tail).toFloat()
    val b1 = ARGB32.blue(tail).toFloat()
    val a = ARGB32.alpha(tail)
    val a1 = a.toFloat()
    val headSource = if (Screen.hasControlDown() != HexConfig.client().ctrlTogglesOffStrokeOrder())
        head
    else
        tail
    val r2 = ARGB32.red(headSource).toFloat()
    val g2 = ARGB32.green(headSource).toFloat()
    val b2 = ARGB32.blue(headSource).toFloat()
    val a2 = ARGB32.alpha(headSource).toFloat()

    var vc = vcHelper.vcSetupAndSupply(VertexFormat.Mode.TRIANGLES)

    val n = points.size
    val joinAngles = FloatArray(n)
    val joinOffsets = FloatArray(n)
    for (i in 2 until n) {
        val p0 = points[i - 2]
        val p1 = points[i - 1]
        val p2 = points[i]
        val prev = p1.add(p0.negated())
        val next = p2.add(p1.negated())
        val angle = angleBetween(prev, next)
        joinAngles[i - 1] = angle
        val clamp = prev.length().coerceAtMost(next.length()) / (width * 0.5f)
        joinOffsets[i - 1] = Mth.clamp(Mth.sin(angle) / (1 + Mth.cos(angle)), -clamp, clamp)
    }

    for (i in 0 until points.size - 1) {
        val p1 = points[i]
        val p2 = points[i + 1]
        // https://github.com/not-fl3/macroquad/blob/master/src/shapes.rs#L163
        // GuiComponent::innerFill line 52
        // fedor have useful variable names challenge (99% can't beat)
        val tangent = p2.add(p1.negated()).normalized().scale(width * 0.5f)
        val normal = Vec2(-tangent.y, tangent.x)

        fun color(time: Float): Int =
            ARGB32.color(Mth.lerp(time, a1, a2).toInt(), Mth.lerp(time, r1, r2).toInt(),
                Mth.lerp(time, g1, g2).toInt(), Mth.lerp(time, b1, b2).toInt())

        val color1 = color(i.toFloat() / n)
        val color2 = color((i + 1f) / n)
        val jlow = joinOffsets[i]
        val jhigh = joinOffsets[i + 1]
        // Draw the line segment as a hexagon, sort of
        // I can't imagine what the hell alwinfy is up to but this is implementing what TRIANGLE_FAN does
        // using normal triangles so we can send the entire segment to the buffer at once
        val p1Down = p1.add(tangent.scale(0f.coerceAtLeast(jlow))).add(normal)
        val p1Up = p1.add(tangent.scale(0f.coerceAtLeast(-jlow))).add(normal.negated())
        val p2Down = p2.add(tangent.scale(0f.coerceAtLeast(jhigh)).negated()).add(normal)
        val p2Up = p2.add(tangent.scale(0f.coerceAtLeast(-jhigh)).negated()).add(normal.negated())

        vcHelper.vertex(vc, color1, p1Down, mat)
        vcHelper.vertex(vc, color1, p1, mat)
        vcHelper.vertex(vc, color1, p1Up, mat)

        vcHelper.vertex(vc, color1, p1Down, mat)
        vcHelper.vertex(vc, color1, p1Up, mat)
        vcHelper.vertex(vc, color2, p2Up, mat)

        vcHelper.vertex(vc, color1, p1Down, mat)
        vcHelper.vertex(vc, color2, p2Up, mat)
        vcHelper.vertex(vc, color2, p2, mat)

        vcHelper.vertex(vc, color1, p1Down, mat)
        vcHelper.vertex(vc, color2, p2, mat)
        vcHelper.vertex(vc, color2, p2Down, mat)

        if (i > 0) {
            // Draw the connector to the next line segment
            val sangle = joinAngles[i]
            val angle = Math.abs(sangle)
            val rnormal = normal.negated()
            val joinSteps = Mth.ceil(angle * 180 / (CAP_THETA * Mth.PI))
            if (joinSteps < 1) {
                continue
            }

            if (sangle < 0) {
                var prevVert = Vec2(p1.x - rnormal.x, p1.y - rnormal.y)
                for (j in 1..joinSteps) {
                    val fan = rotate(rnormal, -sangle * (j.toFloat() / joinSteps))
                    val fanShift = Vec2(p1.x - fan.x, p1.y - fan.y)

                    vcHelper.vertex(vc, color1, p1, mat)
                    vcHelper.vertex(vc, color1, prevVert, mat)
                    vcHelper.vertex(vc, color1, fanShift, mat)
                    prevVert = fanShift
                }
            } else {
                val startFan = rotate(normal, -sangle)
                var prevVert = Vec2(p1.x - startFan.x, p1.y - startFan.y)
                for (j in joinSteps - 1 downTo 0) {
                    val fan = rotate(normal, -sangle * (j.toFloat() / joinSteps))
                    val fanShift = Vec2(p1.x - fan.x, p1.y - fan.y)

                    vcHelper.vertex(vc, color1, p1, mat)
                    vcHelper.vertex(vc, color1, prevVert, mat)
                    vcHelper.vertex(vc, color1, fanShift, mat)
                    prevVert = fanShift
                }
            }
        }
    }
    vcHelper.vcEndDrawer(vc)

    fun drawCaps(color: Int, point: Vec2, prev: Vec2) {
        val tangent = point.add(prev.negated()).normalized().scale(0.5f * width)
        val normal = Vec2(-tangent.y, tangent.x)
        val joinSteps = Mth.ceil(180f / CAP_THETA)
        vc = vcHelper.vcSetupAndSupply(VertexFormat.Mode.TRIANGLE_FAN)
        vcHelper.vertex(vc, color, point, mat)
        for (j in joinSteps downTo 0) {
            val fan = rotate(normal, -Mth.PI * (j.toFloat() / joinSteps))
            vcHelper.vertex(vc, color, Vec2(point.x + fan.x, point.y + fan.y), mat)
        }
        vcHelper.vcEndDrawer(vc)
    }
    drawCaps(ARGB32.color(a1.toInt(), r1.toInt(), g1.toInt(), b1.toInt()), points[0], points[1])
    drawCaps(ARGB32.color(a2.toInt(), r2.toInt(), g2.toInt(), b2.toInt()), points[n - 1], points[n - 2])
}

fun rotate(vec: Vec2, theta: Float): Vec2 {
    val cos = Mth.cos(theta)
    val sin = Mth.sin(theta)
    return Vec2(vec.x * cos - vec.y * sin, vec.y * cos + vec.x * sin)
}

/**
 * Split up a sequence of linePoints with a sketchy effect.
 * Nearly identical to RenderLib.makeZappy
 * @param hops: rough number of points to subdivide each segment into
 */
fun makeSketchy(
    barePoints: List<Vec2>, dupIndices: Set<Int>?, hops: Int, variance: Float, flowIrregular: Float,
    readabilityOffset: Float, lastSegmentLenProportion: Float, seed: Double
): List<Vec2> {
    // Nothing in, nothing out
    if(barePoints.isEmpty()) {
        return emptyList()
    }
    fun sketchify(points: List<Vec2>, truncateLast: Boolean): List<Vec2> {
        val scaleVariance = { it: Double -> 1.0.coerceAtMost(8 * (0.5 - abs(0.5 - it))) }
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

            // for a list of length n, there will be n-1 pairs,
            // and so the last index will be (n-1)-1
            val maxJ = if (truncateLast && i == points.size - 2) {
                (lastSegmentLenProportion * hops.toFloat()).roundToInt()
            } else hops

            for (j in 1..maxJ) {
                val progress = j.toDouble() / (hops + 1)
                // Add the next hop...
                val pos = src.add(delta.scale(progress.toFloat()))
                // as well as some random variance...
                // (We use i, j (segment #, subsegment #) as seeds for the Perlin noise)
                val minorPerturb = getNoise(i.toDouble(), j.toDouble(), 0.0) * flowIrregular
                val theta = (3 * getNoise(
                    i + progress + minorPerturb,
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

    return if (dupIndices != null) {
        // Main changes are in this area
        val daisyChain = mutableListOf<Vec2>()
        val visited = HashSet<Int>()

        visited.add(vec2Hash(barePoints[0]))
        daisyChain.add(barePoints[0])
        for(i in 2 until barePoints.size) {
            val p0 = barePoints[i - 2]
            val p1 = barePoints[i - 1]
            val p2 = barePoints[i]
            val pHash = vec2Hash(p1)

            val prev = p0.add(p1.negated()) // Direction towards previous
            val next = p2.add(p1.negated()) // Direction towards next
            val angle = angleBetween(prev, next)

            if(visited.contains(pHash) && dupIndices.contains(i - 1) && abs(angle - Mth.PI) > 0.001) {
                val spacing = angle / 6.0
                val tangent = prev.scale(readabilityOffset)
                for(j in 0..6){
                    daisyChain.add(p1.add(rotate(tangent, (spacing * j).toFloat())))
                }
            }else{
                daisyChain.add(p1)
            }
            visited.add(pHash)
        }
        daisyChain.add(barePoints[barePoints.size - 1])

        sketchify(daisyChain, dupIndices.contains(barePoints.size - 1))
    } else {
        sketchify(barePoints, true)
    }
}

fun angleBetween(vec1: Vec2, vec2: Vec2): Float {
    return Mth.atan2(
        (vec1.x * vec2.y - vec1.y * vec2.x).toDouble(),
        (vec1.x * vec2.x + vec1.y * vec2.y).toDouble()
    ).toFloat()
}

// Horrible
fun vec2Hash(vec: Vec2): Int {
    return Vec3(vec.x.toDouble(), vec.y.toDouble(), 0.0).hashCode()
}
