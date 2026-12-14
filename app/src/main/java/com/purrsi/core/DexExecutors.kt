package com.purrsi.core

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 2.1.5 — one place that says where work runs.
 *
 * Before this, the app's startup path ran model-directory scans, JSON reads, SharedPreferences reads and a
 * SoundPool decode of nine audio files on the main thread inside `DexApplication.onCreate`. None of it was
 * slow enough to ANR on a fast phone, which is exactly why it survived: it was invisible on the dev device and
 * visible as a cold-start jank on a two-core phone.
 *
 * Every one of those calls now goes through [io] / [default], and the scope is a [SupervisorJob] so one failing
 * warm-up (no network, no key, corrupt pack) cannot cancel the rest. Work is deliberately *not* tied to any
 * Activity: this is process-scoped, and [cancelAll] exists for tests, not for lifecycle.
 */
object DexExecutors {

    /** Blocking work: disk, SharedPreferences, packages, sockets. */
    val io: CoroutineDispatcher = Dispatchers.IO

    /** Pure CPU: parsing, decoding, arithmetic. */
    val default: CoroutineDispatcher = Dispatchers.Default

    private val job = SupervisorJob()
    val scope: CoroutineScope = CoroutineScope(job + Dispatchers.Default)

    /** Fire-and-forget on [default]. Never throws into the caller. */
    fun background(tag: String, block: suspend () -> Unit): Job =
        scope.launch(default) { guarded(tag) { block() } }

    /** Fire-and-forget on [io]. Use for anything that touches disk or a socket. */
    fun ioTask(tag: String, block: suspend () -> Unit): Job =
        scope.launch(io) { guarded(tag) { block() } }

    /** Like [background], but lets the caller await the result. */
    suspend fun <T> onDefault(block: () -> T): T = withContext(default) { block() }

    /** Like [ioTask], but lets the caller await the result. */
    suspend fun <T> onIo(block: () -> T): T = withContext(io) { block() }

    private suspend fun guarded(tag: String, block: suspend () -> Unit) {
        try {
            block()
        } catch (c: kotlinx.coroutines.CancellationException) {
            // Cancellation is not a failure: rethrow so structured concurrency still tears the task down.
            throw c
        } catch (t: Throwable) {
            runCatching {
                com.purrsi.diag.DexDiagLog.record("EXEC", "$tag failed: ${t.javaClass.simpleName}")
            }
        }
    }

    /** Tests only: drains and cancels the process scope. */
    fun cancelAll() {
        job.cancel()
    }
}
