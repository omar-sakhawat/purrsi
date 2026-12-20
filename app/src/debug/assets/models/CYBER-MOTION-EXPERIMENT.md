# Experimental Cyber motion-stage asset

`cat_cyber_motion_stage_experimental.glb` is a separate debug-only review asset. It reuses the existing Purrsi cat, adds the experimental 10-joint / 12-clip character rig, and combines it with the procedural Cyber stage. The existing `cat_character.glb` and `cat_cyber_combined.glb` are preserved unchanged.

- Preview only: launch the debug app with `purrsi_3d_preview=true` and `purrsi_motion_stage_preview=true`.
- The scene includes animated 3-D stage props; this is not a production theme or a release asset.
- The character has no morph targets, so blink and lip-sync are not included.
- The raised paw intersects face/whisker geometry in the source pose. `ArmRaise` rotations are conservatively capped at ±20° to reduce deformation; this still limits how far the paw can travel.
- Android emulator QA passed in workflow run `50620073390` (API 30): GLB loaded via Filament/Vulkan, the `wave` clip started, a screen tap played `tap_belly`, and frame-change/no-crash checks passed. This is emulator QA, not yet a real-device or release gate; the artifact is `cat-cyber-motion-preview`.
