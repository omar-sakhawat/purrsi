# Experimental cat model candidate (not the final character)

- Cat Pilot by Tomcat94, https://opengameart.org/content/cat-pilot-rigged-animated
- Listed as CC0/public domain by the creator; credit is appreciated, not required.
- Upright rigged character with walk, run, cheer, goggle and flying animations and eye blendshapes, according to its author.
- The GitHub workflow `cat-pilot-export.yml` extracts only the FBX and texture from the author's demo archive, and exports an experimental glTF GLB with Blender. It does not include or use Unity.
- This is a candidate for evaluating a humanoid cat rig, not the approved custom sunglasses mascot. Its actual exported clips, blendshapes, materials, performance and Filament behavior still need verification. No assumption of production readiness.

First export (GitHub Actions run 50256938600): GLB 1,962,500 bytes, one skinned mesh, one `Eyes` morph. Only the active Cheer clip was exported, although seven rig actions were imported. Therefore it is not yet usable as a complete interactive model; the conversion was updated to export named animation tracks and must be verified again.

Second export (run 50257166576): 2,300,744-byte GLB with `Cheer`, `DefaultAnim`, `FlyingPlane`, `GogglesOn`, `PutOnGoggles`, `Run`, and `Walk`, one skinned mesh and an `Eyes` morph. This is now included **only in debug assets** for a real Filament rendering experiment. It does not implement the requested final character or touch/audio animations. The preview workflow must be checked for crashes and actually inspected; success in a GLB export alone does not establish successful rendering.
