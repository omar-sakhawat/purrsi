package com.purrsi.lite.core

import android.content.Context
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Where work runs, stated once.
 *
 * Three rules, enforced by this being the only place `Dispatchers` is named outside a view model:
 *   1. A frame never waits on disk. Anything that touches a file, a preference or a socket goes to [io].
 *   2. A frame never waits on arithmetic. Parsing/decoding goes to [cpu].
 *   3. A failure in one warm-up cannot cancel another. The scope is a [SupervisorJob] and the handler logs instead
 *      of crashing the process.
 */
class LiteExecutors private constructor() {

    @Suppress("unused")
    private val app: Context? = null

    companion object {
        val io: CoroutineDispatcher get() = Dispatchers.IO
        val cpu: CoroutineDispatcher get() = Dispatchers.Default

        private val handler = CoroutineExceptionHandler { _, t ->
            // A background failure must never reach the main thread's uncaught handler.
            android.util.Log.w("PurrsiLite", "background failure: ${t.javaClass.simpleName}", t)
        }

        val scope: CoroutineScope by lazy { CoroutineScope(SupervisorJob() + Dispatchers.Default + handler) }

        fun install(context: Context) {
            // Nothing to do today: no libraries to initialise, no caches to warm. Kept as a seam so a future
            // dependency is initialised here rather than in every Activity's onCreate.
            if (context.applicationContext == null) error("unreachable")
        }

        /** Fire-and-forget on [io]; never throws into the caller. */
        fun io(tag: String, block: suspend () -> Unit) {
            scope.launch(io) { guarded(tag, block) }
        }

        /** Fire-and-forget on [cpu]; never throws into the caller. */
        fun cpu(tag: String, block: suspend () -> Unit) {
            scope.launch(cpu) { guarded(tag, block) }
        }

        suspend fun <T> awaitIo(block: () -> T): T = withContext(io) { block() }
        suspend fun <T> awaitCpu(block: () -> T): T = withContext(cpu) { block() }

        /** Same as [awaitIo] for work that is itself suspending (a network call, a streamed reply). */
        suspend fun <T> awaitIoSuspend(block: suspend () -> T): T = withContext(io) { block() }

        private suspend fun guarded(tag: String, block: suspend () -> Unit) {
            try {
                block()
            } catch (c: kotlinx.coroutines.CancellationException) {
                throw c
            } catch (t: Throwable) {
                android.util.Log.w("PurrsiLite", "$tag failed: ${t.javaClass.simpleName}", t)
            }
        }
    }
}
