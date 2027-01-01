package com.example.engine3d

import android.opengl.GLES20
import android.util.Log

/**
 * Plush soft-shading GLSL shader with:
 * - Key + ambient + pastel rim-fuzz lighting (gives teddy bears that soft huggable plush edge!)
 * - Procedural fur & fabric patterns (0=Plush, 1=Velvet, 2=Curly, 3=Fleece, 4=Patchwork, 5=Knit)
 * - Procedural wallpaper patterns (10=Stripe, 11=Clouds, 12=Dots, 13=Check, 14=Stars, 15=Damask)
 * - Soft radial contact shadow mode (20)
 * - Glossy specular mode for eyes, noses, jewelry, glass, satin bows
 */
class TeddyShader {
    val programId: Int

    val uMvp: Int
    val uModel: Int
    val uColor: Int
    val uAccentColor: Int
    val uAlpha: Int
    val uLightDir: Int
    val uKeyColor: Int
    val uAmbientColor: Int
    val uRimColor: Int
    val uGloss: Int
    val uFuzz: Int
    val uPatternId: Int
    val uUnlit: Int
    val uCameraPos: Int

    val aPos: Int
    val aNormal: Int
    val aUv: Int

    init {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER)
        programId = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vs)
            GLES20.glAttachShader(it, fs)
            GLES20.glLinkProgram(it)
            val linkStatus = IntArray(1)
            GLES20.glGetProgramiv(it, GLES20.GL_LINK_STATUS, linkStatus, 0)
            if (linkStatus[0] == 0) {
                Log.e("TeddyShader", "Program link error: ${GLES20.glGetProgramInfoLog(it)}")
            }
        }
        GLES20.glDeleteShader(vs)
        GLES20.glDeleteShader(fs)

        aPos = GLES20.glGetAttribLocation(programId, "aPos")
        aNormal = GLES20.glGetAttribLocation(programId, "aNormal")
        aUv = GLES20.glGetAttribLocation(programId, "aUv")

        uMvp = GLES20.glGetUniformLocation(programId, "uMvp")
        uModel = GLES20.glGetUniformLocation(programId, "uModel")
        uColor = GLES20.glGetUniformLocation(programId, "uColor")
        uAccentColor = GLES20.glGetUniformLocation(programId, "uAccentColor")
        uAlpha = GLES20.glGetUniformLocation(programId, "uAlpha")
        uLightDir = GLES20.glGetUniformLocation(programId, "uLightDir")
        uKeyColor = GLES20.glGetUniformLocation(programId, "uKeyColor")
        uAmbientColor = GLES20.glGetUniformLocation(programId, "uAmbientColor")
        uRimColor = GLES20.glGetUniformLocation(programId, "uRimColor")
        uGloss = GLES20.glGetUniformLocation(programId, "uGloss")
        uFuzz = GLES20.glGetUniformLocation(programId, "uFuzz")
        uPatternId = GLES20.glGetUniformLocation(programId, "uPatternId")
        uUnlit = GLES20.glGetUniformLocation(programId, "uUnlit")
        uCameraPos = GLES20.glGetUniformLocation(programId, "uCameraPos")
    }

    fun use() {
        GLES20.glUseProgram(programId)
    }

    fun setColorHex(hex: Long, alpha: Float = 1f) {
        val r = ((hex shr 16) and 0xFF) / 255f
        val g = ((hex shr 8) and 0xFF) / 255f
        val b = (hex and 0xFF) / 255f
        GLES20.glUniform3f(uColor, r, g, b)
        GLES20.glUniform1f(uAlpha, alpha)
    }

    fun setAccentHex(hex: Long) {
        val r = ((hex shr 16) and 0xFF) / 255f
        val g = ((hex shr 8) and 0xFF) / 255f
        val b = (hex and 0xFF) / 255f
        GLES20.glUniform3f(uAccentColor, r, g, b)
    }

    private fun compileShader(type: Int, code: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, code)
        GLES20.glCompileShader(shader)
        val compiled = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0)
        if (compiled[0] == 0) {
            Log.e("TeddyShader", "Shader compile error: ${GLES20.glGetShaderInfoLog(shader)}")
        }
        return shader
    }

    companion object {
        private const val VERTEX_SHADER = """
            uniform mat4 uMvp;
            uniform mat4 uModel;
            attribute vec3 aPos;
            attribute vec3 aNormal;
            attribute vec2 aUv;
            varying vec3 vNormal;
            varying vec3 vWorldPos;
            varying vec3 vLocalPos;
            varying vec2 vUv;
            void main() {
                vec4 worldPos = uModel * vec4(aPos, 1.0);
                vWorldPos = worldPos.xyz;
                vLocalPos = aPos;
                vNormal = normalize(mat3(uModel) * aNormal);
                vUv = aUv;
                gl_Position = uMvp * vec4(aPos, 1.0);
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec3 uColor;
            uniform vec3 uAccentColor;
            uniform float uAlpha;
            uniform vec3 uLightDir;
            uniform vec3 uKeyColor;
            uniform vec3 uAmbientColor;
            uniform vec3 uRimColor;
            uniform float uGloss;
            uniform float uFuzz;
            uniform int uPatternId;
            uniform int uUnlit;
            uniform vec3 uCameraPos;

            varying vec3 vNormal;
            varying vec3 vWorldPos;
            varying vec3 vLocalPos;
            varying vec2 vUv;

            float hash(vec2 p) {
                return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);
            }

            void main() {
                // Soft radial contact shadow disc
                if (uPatternId == 20) {
                    float dist = length(vUv - vec2(0.5)) * 2.0;
                    float shadowAlpha = smoothstep(1.0, 0.05, dist) * uAlpha;
                    gl_FragColor = vec4(uColor, shadowAlpha);
                    return;
                }

                // Soft blush cheek feather disc
                if (uPatternId == 21) {
                    float dist = length(vUv - vec2(0.5)) * 2.0;
                    float blush = smoothstep(1.0, 0.12, dist) * uAlpha;
                    gl_FragColor = vec4(uColor, blush);
                    return;
                }

                vec3 baseColor = uColor;

                // Procedural plush fur & fabric textures
                if (uPatternId == 0) {
                    // Classic Plush: subtle velvety micro-fiber grain
                    float n = hash(floor(vUv * 48.0)) - 0.5;
                    float grain = sin(vLocalPos.x * 38.0 + vLocalPos.y * 22.0) * 0.025 + n * 0.04;
                    baseColor = clamp(baseColor + vec3(grain), 0.0, 1.0);
                } else if (uPatternId == 1) {
                    // Velvet Smooth: silky directional sheen
                    float wave = sin(vLocalPos.y * 14.0) * 0.025;
                    baseColor = clamp(baseColor + vec3(wave), 0.0, 1.0);
                } else if (uPatternId == 2) {
                    // Curly Sherpa Fur
                    float c1 = sin(vLocalPos.x * 26.0) * sin(vLocalPos.y * 26.0) * cos(vLocalPos.z * 26.0);
                    baseColor = clamp(baseColor + vec3(c1 * 0.09), 0.0, 1.0);
                } else if (uPatternId == 3) {
                    // Soft Fleece Pebbles
                    vec2 cell = fract(vUv * 18.0) - 0.5;
                    float bump = smoothstep(0.5, 0.1, length(cell));
                    baseColor = mix(baseColor * 0.90, baseColor * 1.07, bump);
                } else if (uPatternId == 4) {
                    // Pastel Patchwork Quilted Checks
                    float px = floor(vLocalPos.x * 5.0 + 10.0);
                    float py = floor(vLocalPos.y * 5.0 + 10.0);
                    float pz = floor(vLocalPos.z * 5.0 + 10.0);
                    float checker = mod(px + py + pz, 2.0);
                    baseColor = mix(baseColor, mix(baseColor, vec3(1.0, 0.96, 0.92), 0.28), checker);
                } else if (uPatternId == 5) {
                    // Knit Ribbing
                    float rib = sin(vUv.x * 95.0) * 0.06 + sin(vUv.y * 55.0) * 0.03;
                    baseColor = clamp(baseColor + vec3(rib), 0.0, 1.0);
                } else if (uPatternId == 10) {
                    // Wallpaper: Blush vertical stripes
                    float s = step(0.5, fract(vUv.x * 10.0));
                    baseColor = mix(baseColor, uAccentColor, s * 0.45);
                } else if (uPatternId == 11) {
                    // Wallpaper: Soft clouds wave
                    float w = smoothstep(0.35, 0.65, sin(vUv.x * 20.0 + sin(vUv.y * 12.0)) * 0.5 + 0.5);
                    baseColor = mix(baseColor, uAccentColor, w * 0.4);
                } else if (uPatternId == 12) {
                    // Wallpaper: Cream polka dots
                    vec2 p = fract(vUv * 8.0) - 0.5;
                    float d = smoothstep(0.24, 0.18, length(p));
                    baseColor = mix(baseColor, uAccentColor, d * 0.55);
                } else if (uPatternId == 13) {
                    // Wallpaper: Pastel gingham check
                    float cx = step(0.5, fract(vUv.x * 8.0));
                    float cy = step(0.5, fract(vUv.y * 8.0));
                    baseColor = mix(baseColor, uAccentColor, (cx + cy) * 0.22);
                } else if (uPatternId == 14) {
                    // Wallpaper: Tiny stars/twinkles
                    vec2 p = fract(vUv * 7.0) - 0.5;
                    float d = smoothstep(0.16, 0.08, abs(p.x) + abs(p.y));
                    baseColor = mix(baseColor, vec3(1.0, 0.96, 0.78), d * 0.7);
                } else if (uPatternId == 15) {
                    // Wallpaper: Diamond damask
                    float d = abs(fract(vUv.x * 6.0) - 0.5) + abs(fract(vUv.y * 6.0) - 0.5);
                    float line = smoothstep(0.42, 0.49, d);
                    baseColor = mix(baseColor, uAccentColor, line * 0.45);
                } else if (uPatternId == 16) {
                    // Floor wood planks
                    float plank = smoothstep(0.03, 0.06, fract(vUv.y * 10.0));
                    float grain = sin(vUv.x * 45.0 + vUv.y * 6.0) * 0.025;
                    baseColor = mix(baseColor * 0.88, baseColor + vec3(grain), plank);
                } else if (uPatternId == 17) {
                    // Fabric stripe for clothes/socks
                    float s = step(0.5, fract(vUv.y * 6.0));
                    baseColor = mix(baseColor, uAccentColor, s * 0.78);
                }

                if (uUnlit == 1) {
                    gl_FragColor = vec4(baseColor, uAlpha);
                    return;
                }

                vec3 N = normalize(vNormal);
                vec3 L = normalize(uLightDir);
                vec3 V = normalize(uCameraPos - vWorldPos);
                vec3 H = normalize(L + V);

                // Soft half-Lambert wrap diffuse — makes plush fur look velvety & bright everywhere!
                float ndl = dot(N, L) * 0.5 + 0.5;
                float diff = smoothstep(0.05, 0.98, ndl);

                // Opposite gentle fill light
                vec3 fillDir = normalize(vec3(-L.x, 0.35, -L.z * 0.6));
                float fill = max(dot(N, fillDir), 0.0) * 0.28;

                // Plush velvet rim fuzz halo
                float fresnel = pow(1.0 - max(dot(N, V), 0.0), 2.3);
                vec3 rim = uRimColor * fresnel * uFuzz * 0.68;

                // Glossy specular highlight (for eyes, noses, jewelry, shoes)
                float specPower = mix(10.0, 68.0, uGloss);
                float spec = pow(max(dot(N, H), 0.0), specPower) * uGloss * 0.92;

                vec3 lit = baseColor * (uAmbientColor + uKeyColor * diff * 0.62 + vec3(0.95, 0.90, 1.0) * fill)
                         + rim
                         + vec3(1.0, 0.98, 0.96) * spec;

                gl_FragColor = vec4(clamp(lit, 0.0, 1.0), uAlpha);
            }
        """
    }
}
