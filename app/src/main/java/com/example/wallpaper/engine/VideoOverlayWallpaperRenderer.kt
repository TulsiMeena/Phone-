package com.example.wallpaper.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.SurfaceTexture
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLSurface
import android.opengl.GLES11Ext
import android.opengl.GLES20
import android.opengl.GLUtils
import android.opengl.Matrix
import android.util.Log
import android.view.Surface
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

/**
 * Hardware-accelerated OpenGL ES 2.0 engine for Video Live Wallpaper with
 * high-performance interactive foreground overlay (Interactive Fish Engine).
 *
 * Guarantees:
 * 1. Looping video decoded via GPU zero-copy SurfaceTexture
 * 2. Background ocean video continuously plays and never freezes during user touch/interaction
 * 3. Interactive flying fish, splashes, and water ripples render directly above the video at 60 FPS
 * 4. Zero memory allocations during active frame loops
 * 5. Clean lifecycle management and leak-free resource teardown
 */
class VideoOverlayWallpaperRenderer {

    companion object {
        private const val TAG = "VideoOverlayRenderer"
        private const val FLOAT_SIZE_BYTES = 4
        private const val VERTICES_DATA_STRIDE_BYTES = 4 * FLOAT_SIZE_BYTES
        private const val VERTICES_DATA_POS_OFFSET = 0
        private const val VERTICES_DATA_UV_OFFSET = 2

        private const val VIDEO_VERTEX_SHADER = """
            attribute vec4 aPosition;
            attribute vec4 aTexCoord;
            uniform mat4 uSTMatrix;
            varying vec2 vTexCoord;
            void main() {
                gl_Position = aPosition;
                vTexCoord = (uSTMatrix * aTexCoord).xy;
            }
        """

        private const val VIDEO_FRAGMENT_SHADER = """
            #extension GL_OES_EGL_image_external : require
            precision mediump float;
            varying vec2 vTexCoord;
            uniform samplerExternalOES sTexture;
            void main() {
                gl_FragColor = texture2D(sTexture, vTexCoord);
            }
        """

        private const val OVERLAY_VERTEX_SHADER = """
            attribute vec4 aPosition;
            attribute vec2 aTexCoord;
            varying vec2 vTexCoord;
            void main() {
                gl_Position = aPosition;
                vTexCoord = aTexCoord;
            }
        """

        private const val OVERLAY_FRAGMENT_SHADER = """
            precision mediump float;
            varying vec2 vTexCoord;
            uniform sampler2D sOverlay;
            void main() {
                gl_FragColor = texture2D(sOverlay, vTexCoord);
            }
        """
    }

    private var eglDisplay: EGLDisplay = EGL14.EGL_NO_DISPLAY
    private var eglContext: EGLContext = EGL14.EGL_NO_CONTEXT
    private var eglSurface: EGLSurface = EGL14.EGL_NO_SURFACE

    private var videoProgram = 0
    private var overlayProgram = 0

    private var videoTextureId = 0
    private var overlayTextureId = 0

    private var surfaceTexture: SurfaceTexture? = null
    private var videoSurface: Surface? = null

    private var aPositionHandle = 0
    private var aTexCoordHandle = 0
    private var uSTMatrixHandle = 0

    private var aOverlayPosHandle = 0
    private var aOverlayTexHandle = 0
    private var uOverlaySamplerHandle = 0

    private val stMatrix = FloatArray(16)
    private var isEglInitialized = false

    private var surfaceWidth = 1080
    private var surfaceHeight = 1920
    private var overlayWidth = 540
    private var overlayHeight = 960

    // Full screen quad geometry
    private val quadVerticesData = floatArrayOf(
        // X, Y, U, V
        -1.0f, -1.0f, 0.0f, 0.0f,
         1.0f, -1.0f, 1.0f, 0.0f,
        -1.0f,  1.0f, 0.0f, 1.0f,
         1.0f,  1.0f, 1.0f, 1.0f
    )

    private val overlayVerticesData = floatArrayOf(
        // X, Y, U, V (Y flipped for standard Android Canvas coordinates)
        -1.0f, -1.0f, 0.0f, 1.0f,
         1.0f, -1.0f, 1.0f, 1.0f,
        -1.0f,  1.0f, 0.0f, 0.0f,
         1.0f,  1.0f, 1.0f, 0.0f
    )

    private val vertexBuffer: FloatBuffer = ByteBuffer.allocateDirect(quadVerticesData.size * FLOAT_SIZE_BYTES)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply {
            put(quadVerticesData)
            position(0)
        }

    private val overlayVertexBuffer: FloatBuffer = ByteBuffer.allocateDirect(overlayVerticesData.size * FLOAT_SIZE_BYTES)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply {
            put(overlayVerticesData)
            position(0)
        }

    // Overlay Canvas & Bitmap
    private var overlayBitmap: Bitmap? = null
    private var overlayCanvas: Canvas? = null

    val fishEngine = InteractiveFishEngine()

    fun isReady(): Boolean = isEglInitialized && videoSurface != null

    fun getVideoSurface(): Surface? = videoSurface

    /**
     * Initializes EGL context on the provided SurfaceHolder Surface.
     */
    fun initEgl(surface: Surface, width: Int, height: Int): Boolean {
        releaseEgl()

        surfaceWidth = if (width > 0) width else 1080
        surfaceHeight = if (height > 0) height else 1920

        try {
            eglDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
            if (eglDisplay == EGL14.EGL_NO_DISPLAY) {
                Log.e(TAG, "eglGetDisplay failed")
                return false
            }

            val version = IntArray(2)
            if (!EGL14.eglInitialize(eglDisplay, version, 0, version, 1)) {
                Log.e(TAG, "eglInitialize failed")
                return false
            }

            val attribList = intArrayOf(
                EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                EGL14.EGL_RED_SIZE, 8,
                EGL14.EGL_GREEN_SIZE, 8,
                EGL14.EGL_BLUE_SIZE, 8,
                EGL14.EGL_ALPHA_SIZE, 8,
                EGL14.EGL_DEPTH_SIZE, 0,
                EGL14.EGL_STENCIL_SIZE, 0,
                EGL14.EGL_NONE
            )

            val configs = arrayOfNulls<EGLConfig>(1)
            val numConfigs = IntArray(1)
            if (!EGL14.eglChooseConfig(eglDisplay, attribList, 0, configs, 0, configs.size, numConfigs, 0) || numConfigs[0] == 0) {
                Log.e(TAG, "eglChooseConfig failed")
                return false
            }
            val eglConfig = configs[0]

            val contextAttribs = intArrayOf(
                EGL14.EGL_CONTEXT_CLIENT_VERSION, 2,
                EGL14.EGL_NONE
            )
            eglContext = EGL14.eglCreateContext(eglDisplay, eglConfig, EGL14.EGL_NO_CONTEXT, contextAttribs, 0)
            if (eglContext == EGL14.EGL_NO_CONTEXT) {
                Log.e(TAG, "eglCreateContext failed")
                return false
            }

            val surfaceAttribs = intArrayOf(EGL14.EGL_NONE)
            eglSurface = EGL14.eglCreateWindowSurface(eglDisplay, eglConfig, surface, surfaceAttribs, 0)
            if (eglSurface == EGL14.EGL_NO_SURFACE) {
                Log.e(TAG, "eglCreateWindowSurface failed")
                return false
            }

            if (!EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)) {
                Log.e(TAG, "eglMakeCurrent failed")
                return false
            }

            // Calculate optimized overlay resolution (half resolution with bilinear filtering)
            overlayWidth = (surfaceWidth / 2).coerceAtLeast(360)
            overlayHeight = (surfaceHeight / 2).coerceAtLeast(640)

            // Prepare Overlay Bitmap & Canvas
            val bm = Bitmap.createBitmap(overlayWidth, overlayHeight, Bitmap.Config.ARGB_8888)
            overlayBitmap = bm
            overlayCanvas = Canvas(bm)

            // Build OpenGL shaders & textures
            initGl()

            isEglInitialized = true
            return true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize EGL/GL engine", e)
            releaseEgl()
            return false
        }
    }

    private fun initGl() {
        // 1. Video OES texture & program
        videoProgram = createProgram(VIDEO_VERTEX_SHADER, VIDEO_FRAGMENT_SHADER)
        aPositionHandle = GLES20.glGetAttribLocation(videoProgram, "aPosition")
        aTexCoordHandle = GLES20.glGetAttribLocation(videoProgram, "aTexCoord")
        uSTMatrixHandle = GLES20.glGetUniformLocation(videoProgram, "uSTMatrix")

        val textures = IntArray(2)
        GLES20.glGenTextures(2, textures, 0)
        videoTextureId = textures[0]
        overlayTextureId = textures[1]

        // Bind OES texture for MediaPlayer
        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, videoTextureId)
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)

        surfaceTexture = SurfaceTexture(videoTextureId).apply {
            setDefaultBufferSize(surfaceWidth, surfaceHeight)
        }
        videoSurface = Surface(surfaceTexture)
        Matrix.setIdentityM(stMatrix, 0)

        // 2. Overlay program & texture
        overlayProgram = createProgram(OVERLAY_VERTEX_SHADER, OVERLAY_FRAGMENT_SHADER)
        aOverlayPosHandle = GLES20.glGetAttribLocation(overlayProgram, "aPosition")
        aOverlayTexHandle = GLES20.glGetAttribLocation(overlayProgram, "aTexCoord")
        uOverlaySamplerHandle = GLES20.glGetUniformLocation(overlayProgram, "sOverlay")

        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, overlayTextureId)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        overlayBitmap?.let { bm ->
            GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bm, 0)
        }

        GLES20.glViewport(0, 0, surfaceWidth, surfaceHeight)
    }

    /**
     * Renders a combined frame: looping ocean video + interactive flying fish overlay.
     */
    fun renderFrame(dtSec: Float, isFishEnabled: Boolean) {
        if (!isEglInitialized || eglDisplay == EGL14.EGL_NO_DISPLAY || eglSurface == EGL14.EGL_NO_SURFACE) return

        try {
            // Update decoded video frame from MediaPlayer
            surfaceTexture?.let { st ->
                try {
                    st.updateTexImage()
                    st.getTransformMatrix(stMatrix)
                } catch (_: Exception) {}
            }

            GLES20.glViewport(0, 0, surfaceWidth, surfaceHeight)
            GLES20.glClearColor(0.02f, 0.08f, 0.20f, 1.0f)
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)

            // 1. Render Looping Ocean Video Quad
            GLES20.glDisable(GLES20.GL_BLEND)
            GLES20.glUseProgram(videoProgram)

            vertexBuffer.position(VERTICES_DATA_POS_OFFSET)
            GLES20.glVertexAttribPointer(aPositionHandle, 2, GLES20.GL_FLOAT, false, VERTICES_DATA_STRIDE_BYTES, vertexBuffer)
            GLES20.glEnableVertexAttribArray(aPositionHandle)

            vertexBuffer.position(VERTICES_DATA_UV_OFFSET)
            GLES20.glVertexAttribPointer(aTexCoordHandle, 2, GLES20.GL_FLOAT, false, VERTICES_DATA_STRIDE_BYTES, vertexBuffer)
            GLES20.glEnableVertexAttribArray(aTexCoordHandle)

            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, videoTextureId)
            GLES20.glUniformMatrix4fv(uSTMatrixHandle, 1, false, stMatrix, 0)

            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)

            // 2. Render Interactive Fish & Splashes Overlay
            if (isFishEnabled) {
                fishEngine.update(dtSec, surfaceWidth.toFloat(), surfaceHeight.toFloat())

                if (fishEngine.hasActiveEffects()) {
                    val canvas = overlayCanvas
                    val bm = overlayBitmap
                    if (canvas != null && bm != null) {
                        // Clear canvas transparently
                        canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
                        val saveCount = canvas.save()
                        canvas.scale(overlayWidth.toFloat() / surfaceWidth.toFloat(), overlayHeight.toFloat() / surfaceHeight.toFloat())
                        fishEngine.draw(canvas, surfaceWidth.toFloat(), surfaceHeight.toFloat())
                        canvas.restoreToCount(saveCount)

                        // Upload updated overlay texture to GPU with zero reallocation
                        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, overlayTextureId)
                        GLUtils.texSubImage2D(GLES20.GL_TEXTURE_2D, 0, 0, 0, bm)

                        // Enable Alpha Blending for transparent foreground
                        GLES20.glEnable(GLES20.GL_BLEND)
                        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

                        GLES20.glUseProgram(overlayProgram)

                        overlayVertexBuffer.position(VERTICES_DATA_POS_OFFSET)
                        GLES20.glVertexAttribPointer(aOverlayPosHandle, 2, GLES20.GL_FLOAT, false, VERTICES_DATA_STRIDE_BYTES, overlayVertexBuffer)
                        GLES20.glEnableVertexAttribArray(aOverlayPosHandle)

                        overlayVertexBuffer.position(VERTICES_DATA_UV_OFFSET)
                        GLES20.glVertexAttribPointer(aOverlayTexHandle, 2, GLES20.GL_FLOAT, false, VERTICES_DATA_STRIDE_BYTES, overlayVertexBuffer)
                        GLES20.glEnableVertexAttribArray(aOverlayTexHandle)

                        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
                        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, overlayTextureId)
                        GLES20.glUniform1i(uOverlaySamplerHandle, 0)

                        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
                        GLES20.glDisable(GLES20.GL_BLEND)
                    }
                }
            }

            EGL14.eglSwapBuffers(eglDisplay, eglSurface)
        } catch (e: Exception) {
            Log.e(TAG, "Error during renderFrame", e)
        }
    }

    /**
     * Handles user touch on the Android Home Screen or Preview.
     */
    fun onTouch(x: Float, y: Float, intensity: Float = 1.0f) {
        fishEngine.spawnFish(x, y, surfaceWidth.toFloat(), surfaceHeight.toFloat(), intensity)
    }

    fun release() {
        releaseEgl()
    }

    private fun releaseEgl() {
        isEglInitialized = false

        videoSurface?.release()
        videoSurface = null

        surfaceTexture?.release()
        surfaceTexture = null

        overlayBitmap?.recycle()
        overlayBitmap = null
        overlayCanvas = null

        if (eglDisplay != EGL14.EGL_NO_DISPLAY) {
            EGL14.eglMakeCurrent(eglDisplay, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)

            if (eglSurface != EGL14.EGL_NO_SURFACE) {
                EGL14.eglDestroySurface(eglDisplay, eglSurface)
                eglSurface = EGL14.EGL_NO_SURFACE
            }

            if (eglContext != EGL14.EGL_NO_CONTEXT) {
                EGL14.eglDestroyContext(eglDisplay, eglContext)
                eglContext = EGL14.EGL_NO_CONTEXT
            }

            EGL14.eglTerminate(eglDisplay)
            eglDisplay = EGL14.EGL_NO_DISPLAY
        }
    }

    private fun loadShader(shaderType: Int, source: String): Int {
        var shader = GLES20.glCreateShader(shaderType)
        if (shader != 0) {
            GLES20.glShaderSource(shader, source)
            GLES20.glCompileShader(shader)
            val compiled = IntArray(1)
            GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0)
            if (compiled[0] == 0) {
                val log = GLES20.glGetShaderInfoLog(shader)
                GLES20.glDeleteShader(shader)
                shader = 0
                throw RuntimeException("Could not compile shader $shaderType: $log")
            }
        }
        return shader
    }

    private fun createProgram(vertexSource: String, fragmentSource: String): Int {
        val vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, vertexSource)
        val fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentSource)

        var program = GLES20.glCreateProgram()
        if (program != 0) {
            GLES20.glAttachShader(program, vertexShader)
            GLES20.glAttachShader(program, fragmentShader)
            GLES20.glLinkProgram(program)
            val linkStatus = IntArray(1)
            GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, linkStatus, 0)
            if (linkStatus[0] != GLES20.GL_TRUE) {
                val log = GLES20.glGetProgramInfoLog(program)
                GLES20.glDeleteProgram(program)
                program = 0
                throw RuntimeException("Could not link program: $log")
            }
        }
        return program
    }
}
