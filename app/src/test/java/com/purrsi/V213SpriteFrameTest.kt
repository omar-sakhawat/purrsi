package com.purrsi

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.test.core.app.ApplicationProvider
import com.purrsi.data.LiveState
import com.purrsi.data.PurrsiPose
import com.purrsi.ui.Purrsi3DAtlasEngine
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * 2.1.3 — «گربه فریم به فریم».
 *
 * The cat is drawn from sprite atlases (`atlas_*`), and until now nothing ever looked at the frames
 * themselves: a clip with a blank frame, a frame pair that is byte-identical (the animation "sticks"), or a
 * clip whose bounding box jumps by a third of the canvas (the cat *twitches* between frames) would ship
 * silently. The screenshot tests only ever capture one frame of the idle clip, so all three classes of bug
 * were invisible to CI.
 *
 * This test walks **every frame of every clip ever used on the home screens**, and does three things:
 *  1. asserts none of them is empty (a blank frame in a loop is a visible blink);
 *  2. asserts no two *consecutive* frames are identical (that is a stalled animation);
 *  3. asserts the drawn bounding box does not move more than a quarter of the canvas between frames (that
 *     is the cat hopping around inside its own box).
 *
 * It also writes the frames as PNGs to `app/build/sprite-frames/<clip>/<pose>_<n>.png` and, for each clip,
 * a contact sheet `app/build/sprite-frames/sheet_<clip>.png`, so the frames can be *looked at* as an artifact
 * in CI rather than trusted. The sheets are generated here (not in a separate script) so the artifact and the
 * assertions can never disagree about which frames exist.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = DexApplication::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class V213SpriteFrameTest {

    private val size = 128

    /** The poses the home screens and the pet sheet actually ask for. */
    private val poses = listOf(
        PurrsiPose.IDLE, PurrsiPose.TALK, PurrsiPose.SIT, PurrsiPose.WALK, PurrsiPose.DANCE,
        PurrsiPose.SLEEP, PurrsiPose.WAVE, PurrsiPose.LAPTOP, PurrsiPose.COFFEE, PurrsiPose.GLASSES,
        PurrsiPose.READING, PurrsiPose.IDEA, PurrsiPose.SIU
    )

    private val liveStates = listOf(LiveState.IDLE, LiveState.LISTENING, LiveState.THINKING, LiveState.SPEAKING)

    @Test
    fun everyFrameOfEveryClipIsDrawableAndStable() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val outRoot = File("build/sprite-frames").apply { mkdirs() }
        var clips = 0
        var frames = 0
        val problems = mutableListOf<String>()

        for (pose in poses) for (live in liveStates) {
            val spec = runCatching {
                Purrsi3DAtlasEngine.specForPose(pose, live, isLoadingChat = false, facingLeft = false, sustainPhase = true)
            }.getOrNull() ?: continue
            val key = "${pose.id.lowercase()}_${live.name.lowercase()}"
            val dir = File(outRoot, key).apply { mkdirs() }
            clips++

            val bounds = mutableListOf<IntArray>()
            val digests = mutableListOf<Long>()
            for (f in spec.fromFrame..spec.toFrame) {
                val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                runCatching {
                    Purrsi3DAtlasEngine.drawAtlasFrame(ctx, canvas, spec, f, size.toFloat(), size.toFloat())
                }
                frames++

                // 1 + 3: ink and bounding box
                val px = IntArray(size * size)
                bmp.getPixels(px, 0, size, 0, 0, size, size)
                var l = size; var t = size; var r = -1; var b = -1; var ink = 0L
                for (y in 0 until size) for (x in 0 until size) {
                    val a = (px[y * size + x] ushr 24) and 0xFF
                    if (a > 32) {
                        ink++
                        if (x < l) l = x; if (x > r) r = x; if (y < t) t = y; if (y > b) b = y
                    }
                }
                if (ink < 40L) problems += "$key frame $f is (nearly) empty — $ink px"
                bounds += intArrayOf(l, t, r, b)
                digests += px.contentHashCode().toLong() * 31 + ink

                // artifact: the frame itself, upscaled so it can be judged by eye
                val big = Bitmap.createBitmap(size * 2, size * 2, Bitmap.Config.ARGB_8888)
                Canvas(big).drawBitmap(bmp, null, android.graphics.Rect(0, 0, size * 2, size * 2), android.graphics.Paint().apply { isFilterBitmap = false })
                File(dir, "${pose.id.lowercase()}_${f}.png").outputStream().use {
                    big.compress(Bitmap.CompressFormat.PNG, 100, it)
                }
            }

            // 2: consecutive identical frames = a stalled animation
            for (i in 1 until digests.size) {
                if (digests[i] == digests[i - 1]) problems += "$key frames ${spec.fromFrame + i - 1}/${spec.fromFrame + i} are identical"
            }
            // 3: the box must not teleport
            val tolerance = size * 0.25f
            for (i in 1 until bounds.size) {
                val a = bounds[i - 1]; val b = bounds[i]
                val dx = kotlin.math.abs(((a[0] + a[2]) / 2) - ((b[0] + b[2]) / 2))
                val dy = kotlin.math.abs(((a[1] + a[3]) / 2) - ((b[1] + b[3]) / 2))
                if (dx > tolerance || dy > tolerance) {
                    problems += "$key jumps ${dx}px right / ${dy}px down between frames ${spec.fromFrame + i - 1}/${spec.fromFrame + i}"
                }
            }

            contactSheet(dir, key, spec.fromFrame..spec.toFrame, outRoot)
        }

        println("[sprite-frames] clips=$clips frames=$frames problems=${problems.size}")
        problems.take(40).forEach { println("  ! $it") }
        // An empty run is a silent pass, which is the failure mode this test exists to prevent.
        assertTrue("no atlas clip was found for any home pose — the engine and the test disagree", clips > 0)
        assertTrue("sprite frame problems:\n" + problems.take(40).joinToString("\n"), problems.isEmpty())
    }

    private fun contactSheet(dir: File, key: String, range: IntRange, outRoot: File) {
        val poseId = key.substringBefore('_')
        val files = range.map { f -> File(dir, "${poseId}_$f.png") }.filter { it.exists() }
        if (files.isEmpty()) return
        val cols = minOf(files.size, 8)
        val rows = (files.size + cols - 1) / cols
        val sheet = Bitmap.createBitmap(cols * size, rows * size, Bitmap.Config.ARGB_8888)
        val c = Canvas(sheet)
        c.drawColor(android.graphics.Color.rgb(16, 16, 18))
        files.forEachIndexed { i, file ->
            val bmp = android.graphics.BitmapFactory.decodeFile(file.absolutePath) ?: return@forEachIndexed
            val dst = android.graphics.Rect((i % cols) * size, (i / cols) * size, (i % cols + 1) * size, (i / cols + 1) * size)
            c.drawBitmap(bmp, null, dst, android.graphics.Paint().apply { isFilterBitmap = false })
        }
        File(outRoot, "sheet_$key.png").outputStream().use { sheet.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
