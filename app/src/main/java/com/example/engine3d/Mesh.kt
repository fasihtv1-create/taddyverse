package com.example.engine3d

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

class Mesh(
    vertices: FloatArray, // interleaved: x, y, z, nx, ny, nz, u, v (8 floats)
    indices: ShortArray
) {
    val indexCount: Int = indices.size
    val vertexBuffer: FloatBuffer
    val indexBuffer: ShortBuffer

    init {
        vertexBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(vertices)
                position(0)
            }
        indexBuffer = ByteBuffer.allocateDirect(indices.size * 2)
            .order(ByteOrder.nativeOrder())
            .asShortBuffer()
            .apply {
                put(indices)
                position(0)
            }
    }

    fun draw(aPos: Int, aNormal: Int, aUv: Int) {
        val stride = 8 * 4
        vertexBuffer.position(0)
        GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, stride, vertexBuffer)
        GLES20.glEnableVertexAttribArray(aPos)

        vertexBuffer.position(3)
        GLES20.glVertexAttribPointer(aNormal, 3, GLES20.GL_FLOAT, false, stride, vertexBuffer)
        GLES20.glEnableVertexAttribArray(aNormal)

        vertexBuffer.position(6)
        GLES20.glVertexAttribPointer(aUv, 2, GLES20.GL_FLOAT, false, stride, vertexBuffer)
        GLES20.glEnableVertexAttribArray(aUv)

        indexBuffer.position(0)
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, indexCount, GLES20.GL_UNSIGNED_SHORT, indexBuffer)
    }
}

object MeshLibrary {

    fun createSphere(stacks: Int = 20, slices: Int = 28): Mesh {
        val verts = ArrayList<Float>()
        val idx = ArrayList<Short>()
        for (i in 0..stacks) {
            val v = i.toFloat() / stacks
            val phi = v * PI.toFloat()
            val sinPhi = sin(phi)
            val cosPhi = cos(phi)
            for (j in 0..slices) {
                val u = j.toFloat() / slices
                val theta = u * 2f * PI.toFloat()
                val x = cos(theta) * sinPhi
                val y = cosPhi
                val z = sin(theta) * sinPhi
                verts.add(x); verts.add(y); verts.add(z)
                verts.add(x); verts.add(y); verts.add(z)
                verts.add(u); verts.add(v)
            }
        }
        val row = slices + 1
        for (i in 0 until stacks) {
            for (j in 0 until slices) {
                val a = (i * row + j).toShort()
                val b = ((i + 1) * row + j).toShort()
                val c = ((i + 1) * row + j + 1).toShort()
                val d = (i * row + j + 1).toShort()
                idx.add(a); idx.add(b); idx.add(d)
                idx.add(b); idx.add(c); idx.add(d)
            }
        }
        return Mesh(verts.toFloatArray(), idx.toShortArray())
    }

    /** Creates a rounded superellipsoid cushion/plush block for furniture, backpacks, ears, etc. */
    fun createRoundedBox(roundness: Float = 0.45f, stacks: Int = 14, slices: Int = 24): Mesh {
        val verts = ArrayList<Float>()
        val idx = ArrayList<Short>()
        val e = roundness.coerceIn(0.18f, 1.0f)

        fun spow(value: Float, exp: Float): Float {
            return if (value >= 0f) value.pow(exp) else -((-value).pow(exp))
        }

        for (i in 0..stacks) {
            val v = i.toFloat() / stacks
            val phi = (v - 0.5f) * PI.toFloat()
            val cPhi = cos(phi)
            val sPhi = sin(phi)
            for (j in 0..slices) {
                val u = j.toFloat() / slices
                val theta = u * 2f * PI.toFloat()
                val cTh = cos(theta)
                val sTh = sin(theta)
                val x = spow(cPhi, e) * spow(cTh, e)
                val y = spow(sPhi, e)
                val z = spow(cPhi, e) * spow(sTh, e)

                // Approximate smooth normal
                var nx = spow(cPhi, 2f - e) * spow(cTh, 2f - e)
                var ny = spow(sPhi, 2f - e)
                var nz = spow(cPhi, 2f - e) * spow(sTh, 2f - e)
                val len = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(1e-4f)
                nx /= len; ny /= len; nz /= len

                verts.add(x); verts.add(y); verts.add(z)
                verts.add(nx); verts.add(ny); verts.add(nz)
                verts.add(u); verts.add(v)
            }
        }
        val row = slices + 1
        for (i in 0 until stacks) {
            for (j in 0 until slices) {
                val a = (i * row + j).toShort()
                val b = ((i + 1) * row + j).toShort()
                val c = ((i + 1) * row + j + 1).toShort()
                val d = (i * row + j + 1).toShort()
                idx.add(a); idx.add(d); idx.add(b)
                idx.add(b); idx.add(d); idx.add(c)
            }
        }
        return Mesh(verts.toFloatArray(), idx.toShortArray())
    }

    /** Tapered cylinder centered on Y from -0.5 to +0.5 with optional flared pleats/ruffles. */
    fun createSkirt(
        topRadius: Float = 0.56f,
        bottomRadius: Float = 1.0f,
        pleatAmp: Float = 0.08f,
        pleatCount: Int = 10,
        stacks: Int = 8,
        slices: Int = 36,
        doubleSided: Boolean = true
    ): Mesh {
        val verts = ArrayList<Float>()
        val idx = ArrayList<Short>()
        for (i in 0..stacks) {
            val v = i.toFloat() / stacks
            val y = 0.5f - v
            val flare = v.pow(1.18f)
            val baseR = topRadius + (bottomRadius - topRadius) * flare
            for (j in 0..slices) {
                val u = j.toFloat() / slices
                val theta = u * 2f * PI.toFloat()
                val pleat = sin(theta * pleatCount) * pleatAmp * v
                val r = baseR + pleat
                val x = cos(theta) * r
                val z = sin(theta) * r
                val nx = cos(theta)
                val nz = sin(theta)
                val ny = (bottomRadius - topRadius) * 0.65f
                val len = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(1e-4f)
                verts.add(x); verts.add(y); verts.add(z)
                verts.add(nx / len); verts.add(ny / len); verts.add(nz / len)
                verts.add(u); verts.add(v)
            }
        }
        val row = slices + 1
        for (i in 0 until stacks) {
            for (j in 0 until slices) {
                val a = (i * row + j).toShort()
                val b = ((i + 1) * row + j).toShort()
                val c = ((i + 1) * row + j + 1).toShort()
                val d = (i * row + j + 1).toShort()
                idx.add(a); idx.add(b); idx.add(d)
                idx.add(b); idx.add(c); idx.add(d)
                if (doubleSided) {
                    idx.add(a); idx.add(d); idx.add(b)
                    idx.add(b); idx.add(d); idx.add(c)
                }
            }
        }
        return Mesh(verts.toFloatArray(), idx.toShortArray())
    }

    /** Tapered closed cylinder aligned along Y (-0.5 .. +0.5). */
    fun createCylinder(
        topRadius: Float = 1f,
        bottomRadius: Float = 1f,
        slices: Int = 24,
        capped: Boolean = true
    ): Mesh {
        val verts = ArrayList<Float>()
        val idx = ArrayList<Short>()
        val slope = bottomRadius - topRadius
        val nLen = sqrt(1f + slope * slope).coerceAtLeast(1e-4f)
        val nySide = slope / nLen
        val nrSide = 1f / nLen

        for (i in 0..1) {
            val y = if (i == 0) 0.5f else -0.5f
            val r = if (i == 0) topRadius else bottomRadius
            for (j in 0..slices) {
                val u = j.toFloat() / slices
                val theta = u * 2f * PI.toFloat()
                val ct = cos(theta)
                val st = sin(theta)
                verts.add(ct * r); verts.add(y); verts.add(st * r)
                verts.add(ct * nrSide); verts.add(nySide); verts.add(st * nrSide)
                verts.add(u); verts.add(i.toFloat())
            }
        }
        val row = slices + 1
        for (j in 0 until slices) {
            val a = j.toShort()
            val b = (row + j).toShort()
            val c = (row + j + 1).toShort()
            val d = (j + 1).toShort()
            idx.add(a); idx.add(b); idx.add(d)
            idx.add(b); idx.add(c); idx.add(d)
        }

        if (capped) {
            // Top cap
            val topCenter = (verts.size / 8).toShort()
            verts.add(0f); verts.add(0.5f); verts.add(0f)
            verts.add(0f); verts.add(1f); verts.add(0f)
            verts.add(0.5f); verts.add(0.5f)
            val topStart = (verts.size / 8)
            for (j in 0..slices) {
                val u = j.toFloat() / slices
                val theta = u * 2f * PI.toFloat()
                val ct = cos(theta)
                val st = sin(theta)
                verts.add(ct * topRadius); verts.add(0.5f); verts.add(st * topRadius)
                verts.add(0f); verts.add(1f); verts.add(0f)
                verts.add(0.5f + ct * 0.5f); verts.add(0.5f + st * 0.5f)
            }
            for (j in 0 until slices) {
                idx.add(topCenter); idx.add((topStart + j + 1).toShort()); idx.add((topStart + j).toShort())
            }

            // Bottom cap
            val botCenter = (verts.size / 8).toShort()
            verts.add(0f); verts.add(-0.5f); verts.add(0f)
            verts.add(0f); verts.add(-1f); verts.add(0f)
            verts.add(0.5f); verts.add(0.5f)
            val botStart = (verts.size / 8)
            for (j in 0..slices) {
                val u = j.toFloat() / slices
                val theta = u * 2f * PI.toFloat()
                val ct = cos(theta)
                val st = sin(theta)
                verts.add(ct * bottomRadius); verts.add(-0.5f); verts.add(st * bottomRadius)
                verts.add(0f); verts.add(-1f); verts.add(0f)
                verts.add(0.5f + ct * 0.5f); verts.add(0.5f + st * 0.5f)
            }
            for (j in 0 until slices) {
                idx.add(botCenter); idx.add((botStart + j).toShort()); idx.add((botStart + j + 1).toShort())
            }
        }
        return Mesh(verts.toFloatArray(), idx.toShortArray())
    }

    /** Torus ring lying in XZ plane, centered at origin. */
    fun createTorus(
        majorR: Float = 0.8f,
        minorR: Float = 0.18f,
        majorSeg: Int = 28,
        minorSeg: Int = 14
    ): Mesh {
        val verts = ArrayList<Float>()
        val idx = ArrayList<Short>()
        for (i in 0..majorSeg) {
            val u = i.toFloat() / majorSeg
            val theta = u * 2f * PI.toFloat()
            val ct = cos(theta); val st = sin(theta)
            for (j in 0..minorSeg) {
                val v = j.toFloat() / minorSeg
                val phi = v * 2f * PI.toFloat()
                val cp = cos(phi); val sp = sin(phi)
                val r = majorR + minorR * cp
                val x = r * ct
                val y = minorR * sp
                val z = r * st
                val nx = cp * ct
                val ny = sp
                val nz = cp * st
                verts.add(x); verts.add(y); verts.add(z)
                verts.add(nx); verts.add(ny); verts.add(nz)
                verts.add(u); verts.add(v)
            }
        }
        val row = minorSeg + 1
        for (i in 0 until majorSeg) {
            for (j in 0 until minorSeg) {
                val a = (i * row + j).toShort()
                val b = ((i + 1) * row + j).toShort()
                val c = ((i + 1) * row + j + 1).toShort()
                val d = (i * row + j + 1).toShort()
                idx.add(a); idx.add(b); idx.add(d)
                idx.add(b); idx.add(c); idx.add(d)
            }
        }
        return Mesh(verts.toFloatArray(), idx.toShortArray())
    }

    /** Cute puffy 3D heart lying upright in XY plane facing +Z. */
    fun createHeart(segments: Int = 36, depth: Float = 0.35f): Mesh {
        val verts = ArrayList<Float>()
        val idx = ArrayList<Short>()
        val scale = 1f / 17f

        fun hx(t: Float): Float = (16f * sin(t).pow(3)) * scale
        fun hy(t: Float): Float = (13f * cos(t) - 5f * cos(2f * t) - 2f * cos(3f * t) - cos(4f * t)) * scale + 0.1f

        val rings = 4
        // Front center
        verts.add(0f); verts.add(0.05f); verts.add(depth)
        verts.add(0f); verts.add(0f); verts.add(1f)
        verts.add(0.5f); verts.add(0.5f)
        val frontCenter = 0

        for (r in 1..rings) {
            val rf = r.toFloat() / rings
            val z = depth * cos(rf * PI.toFloat() * 0.5f)
            for (i in 0..segments) {
                val t = (i.toFloat() / segments) * 2f * PI.toFloat()
                val x = hx(t) * rf
                val y = hy(t) * rf
                val nx = x * 0.8f
                val ny = y * 0.8f
                val nz = (z / depth.coerceAtLeast(0.01f)).coerceAtLeast(0.2f)
                val len = sqrt(nx * nx + ny * ny + nz * nz)
                verts.add(x); verts.add(y); verts.add(z)
                verts.add(nx / len); verts.add(ny / len); verts.add(nz / len)
                verts.add(0.5f + x * 0.5f); verts.add(0.5f + y * 0.5f)
            }
        }
        val row = segments + 1
        for (i in 0 until segments) {
            idx.add(frontCenter.toShort())
            idx.add((1 + i).toShort())
            idx.add((1 + i + 1).toShort())
        }
        for (r in 0 until rings - 1) {
            val s0 = 1 + r * row
            val s1 = 1 + (r + 1) * row
            for (i in 0 until segments) {
                idx.add((s0 + i).toShort()); idx.add((s1 + i).toShort()); idx.add((s0 + i + 1).toShort())
                idx.add((s1 + i).toShort()); idx.add((s1 + i + 1).toShort()); idx.add((s0 + i + 1).toShort())
            }
        }

        // Back side
        val backCenter = verts.size / 8
        verts.add(0f); verts.add(0.05f); verts.add(-depth)
        verts.add(0f); verts.add(0f); verts.add(-1f)
        verts.add(0.5f); verts.add(0.5f)
        val backRingStart = backCenter + 1
        for (r in 1..rings) {
            val rf = r.toFloat() / rings
            val z = -depth * cos(rf * PI.toFloat() * 0.5f)
            for (i in 0..segments) {
                val t = (i.toFloat() / segments) * 2f * PI.toFloat()
                val x = hx(t) * rf
                val y = hy(t) * rf
                val nx = x * 0.8f
                val ny = y * 0.8f
                val nz = (z / depth.coerceAtLeast(0.01f)).coerceAtMost(-0.2f)
                val len = sqrt(nx * nx + ny * ny + nz * nz)
                verts.add(x); verts.add(y); verts.add(z)
                verts.add(nx / len); verts.add(ny / len); verts.add(nz / len)
                verts.add(0.5f + x * 0.5f); verts.add(0.5f + y * 0.5f)
            }
        }
        for (i in 0 until segments) {
            idx.add(backCenter.toShort())
            idx.add((backRingStart + i + 1).toShort())
            idx.add((backRingStart + i).toShort())
        }
        for (r in 0 until rings - 1) {
            val s0 = backRingStart + r * row
            val s1 = backRingStart + (r + 1) * row
            for (i in 0 until segments) {
                idx.add((s0 + i).toShort()); idx.add((s0 + i + 1).toShort()); idx.add((s1 + i).toShort())
                idx.add((s1 + i).toShort()); idx.add((s0 + i + 1).toShort()); idx.add((s1 + i + 1).toShort())
            }
        }
        return Mesh(verts.toFloatArray(), idx.toShortArray())
    }

    /** 5-pointed puffy star in XY plane. */
    fun createStar(points: Int = 5, innerR: Float = 0.45f, depth: Float = 0.25f): Mesh {
        val verts = ArrayList<Float>()
        val idx = ArrayList<Short>()
        val total = points * 2
        // Front center
        verts.add(0f); verts.add(0f); verts.add(depth)
        verts.add(0f); verts.add(0f); verts.add(1f)
        verts.add(0.5f); verts.add(0.5f)
        // Back center
        verts.add(0f); verts.add(0f); verts.add(-depth)
        verts.add(0f); verts.add(0f); verts.add(-1f)
        verts.add(0.5f); verts.add(0.5f)

        val ringStart = 2
        for (i in 0..total) {
            val angle = (i.toFloat() / total) * 2f * PI.toFloat() + PI.toFloat() / 2f
            val r = if (i % 2 == 0) 1f else innerR
            val x = cos(angle) * r
            val y = sin(angle) * r
            val len = sqrt(x * x + y * y).coerceAtLeast(1e-4f)
            verts.add(x); verts.add(y); verts.add(0f)
            verts.add(x / len); verts.add(y / len); verts.add(0.25f)
            verts.add(0.5f + x * 0.5f); verts.add(0.5f + y * 0.5f)
        }
        for (i in 0 until total) {
            idx.add(0); idx.add((ringStart + i).toShort()); idx.add((ringStart + i + 1).toShort())
            idx.add(1); idx.add((ringStart + i + 1).toShort()); idx.add((ringStart + i).toShort())
        }
        return Mesh(verts.toFloatArray(), idx.toShortArray())
    }

    /** Flat disc lying in XZ plane, facing +Y. */
    fun createDisc(slices: Int = 36): Mesh {
        val verts = ArrayList<Float>()
        val idx = ArrayList<Short>()
        verts.add(0f); verts.add(0f); verts.add(0f)
        verts.add(0f); verts.add(1f); verts.add(0f)
        verts.add(0.5f); verts.add(0.5f)
        for (i in 0..slices) {
            val u = i.toFloat() / slices
            val theta = u * 2f * PI.toFloat()
            val x = cos(theta)
            val z = sin(theta)
            verts.add(x); verts.add(0f); verts.add(z)
            verts.add(0f); verts.add(1f); verts.add(0f)
            verts.add(0.5f + x * 0.5f); verts.add(0.5f + z * 0.5f)
        }
        for (i in 0 until slices) {
            idx.add(0); idx.add((1 + i + 1).toShort()); idx.add((1 + i).toShort())
        }
        return Mesh(verts.toFloatArray(), idx.toShortArray())
    }

    /** Unit quad lying in XY plane facing +Z (-0.5..0.5). */
    fun createQuad(): Mesh {
        val verts = floatArrayOf(
            -0.5f, -0.5f, 0f, 0f, 0f, 1f, 0f, 1f,
            0.5f, -0.5f, 0f, 0f, 0f, 1f, 1f, 1f,
            0.5f, 0.5f, 0f, 0f, 0f, 1f, 1f, 0f,
            -0.5f, 0.5f, 0f, 0f, 0f, 1f, 0f, 0f
        )
        val idx = shortArrayOf(0, 1, 2, 0, 2, 3)
        return Mesh(verts, idx)
    }

    /** Small curved arc segment used for smiles, eyelashes, rainbows, handles. */
    fun createArc(radius: Float = 1f, tubeR: Float = 0.14f, arcRad: Float = PI.toFloat() * 0.8f, segs: Int = 18, minorSeg: Int = 8): Mesh {
        val verts = ArrayList<Float>()
        val idx = ArrayList<Short>()
        val start = -arcRad / 2f
        for (i in 0..segs) {
            val u = i.toFloat() / segs
            val theta = start + u * arcRad
            val cx = sin(theta) * radius
            val cy = -cos(theta) * radius
            val rx = sin(theta)
            val ry = -cos(theta)
            for (j in 0..minorSeg) {
                val v = j.toFloat() / minorSeg
                val phi = v * 2f * PI.toFloat()
                val cp = cos(phi); val sp = sin(phi)
                val x = cx + rx * cp * tubeR
                val y = cy + ry * cp * tubeR
                val z = sp * tubeR
                verts.add(x); verts.add(y); verts.add(z)
                verts.add(rx * cp); verts.add(ry * cp); verts.add(sp)
                verts.add(u); verts.add(v)
            }
        }
        val row = minorSeg + 1
        for (i in 0 until segs) {
            for (j in 0 until minorSeg) {
                val a = (i * row + j).toShort()
                val b = ((i + 1) * row + j).toShort()
                val c = ((i + 1) * row + j + 1).toShort()
                val d = (i * row + j + 1).toShort()
                idx.add(a); idx.add(b); idx.add(d)
                idx.add(b); idx.add(c); idx.add(d)
            }
        }
        return Mesh(verts.toFloatArray(), idx.toShortArray())
    }
}
