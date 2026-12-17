package com.purrsi.diag.scene3d

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.Bundle
import android.os.SystemClock
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/** QA-only preview of the same animated cat component used by the Ocean home stage. */
class SceneProbeActivity : ComponentActivity() {
    private var directView: AnimatedCatView? = null
    private var staticView: GLSurfaceView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val world = intent.getStringExtra("world")?.takeIf { it in setOf("ocean", "sakura", "synthwave", "cyber", "arcade", "holo", "ember", "gold", "noir", "glass", "nothing", "brutal", "matrix", "riggedcat", "mainecat", "blinkcat", "illustrated-sakura", "illustrated-arcade", "illustrated-glass", "sakura_rigged", "ocean_rigged", "synthwave_rigged", "cyber_rigged", "arcade_rigged", "holo_rigged", "ember_rigged", "gold_rigged", "noir_rigged", "glass_rigged", "nothing_rigged", "brutal_rigged", "matrix_rigged") } ?: "ocean"
        when (intent.getStringExtra("probe")) {
            // Controls isolate graphics/emulator issues from Compose interop.
            "static" -> {
                val mesh = assets.open("scene3d/cat_mesh.bin").use { it.readBytes() }
                staticView = GLSurfaceView(this).apply {
                    setEGLContextClientVersion(2)
                    setRenderer(ProbeRenderer(mesh))
                }
                setContentView(staticView)
            }
            "direct" -> {
                directView = AnimatedCatView(this, world)
                setContentView(directView)
            }
            else -> {
                val clip = intent.getStringExtra("clip")?.takeIf {
                    (world == "riggedcat" && it in setOf("idle", "idle_alt", "walk", "run", "jump", "eat", "sit", "sleep", "call")) ||
                        (world in setOf("blinkcat", "illustrated-sakura", "illustrated-arcade", "illustrated-glass") && it in setOf("open", "closed"))
                }
                setContent { Stage3dCat(animate = true, sleeping = false, touchTicket = 0, world = world, previewClip = clip) }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        staticView?.onResume()
        directView?.resumeRendering()
    }

    override fun onPause() {
        directView?.pauseRendering()
        staticView?.onPause()
        super.onPause()
    }
}

/** Static CC0 cat and seabed; this QA sample is not a rigged or animated pet. */
internal class ProbeRenderer(mesh: ByteArray) : GLSurfaceView.Renderer {
    private val vertexCount = mesh.size / 24
    private val vertices = ByteBuffer.allocateDirect(mesh.size).order(ByteOrder.LITTLE_ENDIAN).apply {
        put(mesh); position(0)
    }.asFloatBuffer()
    private val projection = FloatArray(16)
    private val view = FloatArray(16)
    private val model = FloatArray(16)
    private val viewModel = FloatArray(16)
    private val mvp = FloatArray(16)
    private var program = 0

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.015f, 0.12f, 0.18f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        val vs = compile(GLES20.GL_VERTEX_SHADER, """
            uniform mat4 uMvp;
            attribute vec3 aPosition;
            attribute vec3 aColor;
            varying vec3 vColor;
            void main() { gl_Position = uMvp * vec4(aPosition, 1.0); vColor = aColor; }
        """.trimIndent())
        val fs = compile(GLES20.GL_FRAGMENT_SHADER, """
            precision mediump float;
            varying vec3 vColor;
            void main() { gl_FragColor = vec4(vColor, 1.0); }
        """.trimIndent())
        program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vs)
        GLES20.glAttachShader(program, fs)
        GLES20.glLinkProgram(program)
        val linked = IntArray(1)
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, linked, 0)
        val error = GLES20.glGetProgramInfoLog(program)
        GLES20.glDeleteShader(vs)
        GLES20.glDeleteShader(fs)
        check(linked[0] != 0) { "3D probe link failed: $error" }
        Matrix.setLookAtM(view, 0, 0f, 1.0f, 5.5f, 0f, 0f, 0f, 0f, 1f, 0f)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val aspect = width.toFloat() / height.coerceAtLeast(1)
        Matrix.perspectiveM(projection, 0, 45f, aspect.coerceAtLeast(0.01f), 0.1f, 30f)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        Matrix.setIdentityM(model, 0)
        Matrix.rotateM(model, 0, (SystemClock.uptimeMillis() % 12000L) * 0.03f, 0f, 1f, 0f)
        Matrix.multiplyMM(viewModel, 0, view, 0, model, 0)
        Matrix.multiplyMM(mvp, 0, projection, 0, viewModel, 0)
        GLES20.glUseProgram(program)
        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(program, "uMvp"), 1, false, mvp, 0)
        val position = GLES20.glGetAttribLocation(program, "aPosition")
        val color = GLES20.glGetAttribLocation(program, "aColor")
        vertices.position(0)
        GLES20.glVertexAttribPointer(position, 3, GLES20.GL_FLOAT, false, 24, vertices)
        vertices.position(3)
        GLES20.glVertexAttribPointer(color, 3, GLES20.GL_FLOAT, false, 24, vertices)
        GLES20.glEnableVertexAttribArray(position)
        GLES20.glEnableVertexAttribArray(color)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount)
        GLES20.glDisableVertexAttribArray(position)
        GLES20.glDisableVertexAttribArray(color)
    }

    private fun compile(type: Int, source: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, source)
        GLES20.glCompileShader(shader)
        val compiled = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0)
        if (compiled[0] == 0) {
            val message = GLES20.glGetShaderInfoLog(shader)
            GLES20.glDeleteShader(shader)
            error("3D probe shader failed: $message")
        }
        return shader
    }
}
