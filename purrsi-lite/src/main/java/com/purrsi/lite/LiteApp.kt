package com.purrsi.lite

import android.app.Application
import com.purrsi.lite.core.LiteExecutors

/**
 * Purrsi Lite's Application.
 *
 * The whole of `onCreate` is one field assignment. Everything the 2.1.5 `DexApplication` did — nine warm-ups, a
 * SoundPool decode, two directory scans, an ML Kit query — is either not needed here yet or is started by the
 * screen that needs it. A cold start should be: unpark, attach base context, done.
 */
class LiteApp : Application() {
    override fun onCreate() {
        super.onCreate()
        LiteExecutors.install(this)
    }
}
