# Native 3D prototype status

This is a work-in-progress preview, not a replacement for the existing Compose home.
A debug build can open it with `adb shell am start -n app.purrsi/com.purrsi.MainActivity --ez purrsi_3d_preview true`.
The existing app uses Compose; the separate preview screen uses `activity_main.xml` and a native SurfaceView.
There is no bundled model: the fallback explains the missing asset. Add a licensed self-contained `app/src/main/assets/cat3d/cat.glb` for the preview.

Implemented: Filament 1.56.0, model loading, animation selection and cross-fade, main-thread rendering with lifecycle pause, bounded smooth touch-driven head/neck rotation if the exact nodes exist, RMS input and mouthOpen/jawOpen morph weight updates if the target exists. `submitPcm` is an API only; the preview does not record, request mic permission, or connect to voice output. The controller does not claim real-time speech lip-sync until that integration and its latency are tested.

Not yet implemented: true 3D ray hit tests, quaternion slerp, randomized idle coroutine/microanimations, mapping reactions to body taps, voice PCM integration, animated-model fixture, device performance/lifecycle testing. Current interpolation eases Euler angles, not quaternion slerp. Exact bone axes/names depend on the model; the example does not preserve unrelated morph target weights if the same GLB animates them. Do not claim natural animation based on a build alone.

The pre-existing app has other dependencies; adding an Apache-licensed renderer does not establish that the entire existing app has zero proprietary binary dependencies. The original release workflow `android-ci.yml` has signing, safety and publication guards, so it remains unchanged. `android-debug.yml` adds the requested unsigned `./gradlew assembleDebug` on all pushes and PRs without altering release behavior.

Debug-only launcher `Purrsi 3D Preview` includes the simplified Grab3D Maine Coon candidate from the QA assets. See `app/src/debug/assets/cat3d/MODEL-SOURCE.md` and `LICENSE.txt`: CC0, AI-assisted source, ~66k triangles. This is a technical placeholder, not an approved character. Its idle clip exists, but the model has no eye or mouth morphs; touch look-at and lip-sync are not established. Debug artifacts share the application ID `app.purrsi`, so Android may replace a compatible installed version or reject a different signature; preserve existing data before installation.
