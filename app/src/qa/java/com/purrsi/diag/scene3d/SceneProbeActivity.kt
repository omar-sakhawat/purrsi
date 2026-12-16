package com.purrsi.diag.scene3d

import android.app.Activity
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.Bundle
import android.os.SystemClock
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/** QA-only offline 3D rendering probe; this is not the final pet or a themed scene. */
class SceneProbeActivity : Activity() {
    private lateinit var surface: GLSurfaceView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        surface = GLSurfaceView(this).apply {
            setEGLContextClientVersion(2)
            setRenderer(ProbeRenderer())
        }
        setContentView(surface)
    }

    override fun onResume() { super.onResume(); if (::surface.isInitialized) surface.onResume() }
    override fun onPause() { if (::surface.isInitialized) surface.onPause(); super.onPause() }
}

/** A depth-tested, face-colored tetrahedron. No textures, network, external assets or native dependencies. */
private class ProbeRenderer : GLSurfaceView.Renderer {
    private val data = floatArrayOf(
        // Each face has its own color so depth and rotation are apparent.
         0f,  1f,  0f,  0.32f, 0.85f, 0.95f,
        -1f, -1f,  1f,  0.32f, 0.85f, 0.95f,
         1f, -1f,  1f,  0.32f, 0.85f, 0.95f,
         0f,  1f,  0f,  0.55f, 0.37f, 0.90f,
         1f, -1f,  1f,  0.55f, 0.37f, 0.90f,
         0f, -1f, -1f,  0.55f, 0.37f, 0.90f,
         0f,  1f,  0f,  0.15f, 0.45f, 0.70f,
         0f, -1f, -1f,  0.15f, 0.45f, 0.70f,
        -1f, -1f,  1f,  0.15f, 0.45f, 0.70f,
        -1f, -1f,  1f,  0.09f, 0.18f, 0.35f,
         0f, -1f, -1f,  0.09f, 0.18f, 0.35f,
         1f, -1f,  1f,  0.09f, 0.18f, 0.35f,
    )
    private val vertices = ByteBuffer.allocateDirect(data.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
        put(data); position(0)
    }
    private val projection = FloatArray(16)
    private val view = FloatArray(16)
    private val model = FloatArray(16)
    private val viewModel = FloatArray(16)
    private val mvp = FloatArray(16)
    private var program = 0

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.025f, 0.045f, 0.09f, 1f)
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
        Matrix.setLookAtM(view, 0, 0f, 1.1f, 5f, 0f, 0f, 0f, 0f, 1f, 0f)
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
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 12)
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
