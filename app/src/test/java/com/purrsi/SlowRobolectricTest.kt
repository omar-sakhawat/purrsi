package com.purrsi

/**
 * 2.1.3 — marks the tests that launch `MainActivity` under Robolectric.
 *
 * They are the suite's whole runtime: Robolectric's Compose support never fully releases the frame/looper
 * work of an activity it started (robolectric#9043), so the backlog — and the time each later start needs —
 * grows with every class. They are real tests and they keep running, but in the nightly `robolectric-nightly`
 * workflow where a 45-minute budget is fine, instead of blocking a release build on a 2-core runner.
 */
interface SlowRobolectricTest
