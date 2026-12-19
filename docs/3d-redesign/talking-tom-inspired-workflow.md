# Mascot production workflow: lessons from Outfit7

Research sources:
- Outfit7 describes distinct concept, modelling, rigging, texturing, animation and export/publishing stages, using artist-authored working files and validated game exports: https://outfit7.com/blog/tech/outfit7s-art-pipeline
- Interview with Outfit7 engineers on *My Talking Tom Friends 2*: mobile quality tiers, custom rendering, animations, shadows and device testing: https://unity.com/blog/bringing-my-talking-tom-friends-2-to-life
- Official game image reference: https://talkingtomandfriends.com/apps/my-talking-tom-2

## Scope and visual target
This is an original gray, standing, adult/cool sunglass-wearing mascot: match `approved/gray-sunglasses-cat-projection.png`, not Talking Tom's face or trademarked design. Its soft visual finish and structured asset production are inspiration, not assets to copy. Earlier Google-generation and post-processing tests are exploratory, not art-approved.

## Production gates, not claims of completion
1. **Shape and silhouette**: produce clean, sculpted head/body forms; solve facial planes, ear volumes, paws and a smoothly curved tail at front, side, 3/4 and back. Do not accept seam rips. Separate head, muzzle, jacket, trousers, glasses and tail where needed. A four-view generated image is not proof of correct hidden geometry.
2. **Game mesh**: retopologize to animation-ready topology and assign UV islands intentionally. Bake high-resolution information to low-resolution normal/roughness maps. Check geometry integrity and visual silhouette; arbitrary decimation or smoothing is not retopology.
3. **Materials**: authored gray fur shading, fabric and restrained leather roughness, transparent/reflective lens controls; distinguish the look of fur from spiky geometry. Pack and size textures based on mobile measurements. Do not claim procedural upscaling is 2K authored detail.
4. **Rig and export**: armature plus appropriate facial controls where eventually required; preserve separately authored accessories and animation. Validate GLB, skin, morphs and clips; validate each engine's actual shader/texture support. Vertex deformation must be visually tested, not inferred from names.
5. **Review and performance**: compare real Blender renders to the reference, then render in Android; measure real devices, memory and frame rate. The existing emulator visual-only test is not full functional QA.

## Current blockers
- The current reference-derived mesh fuses major features and contains sharp surface folds; retexturing and higher samples cannot create proper groom or fix its underlying silhouette.
- Strong smoothing experiments visibly tore the tail and head at discontinuities; they were rejected, not placed in the app.
- Last two third-party 3D generation endpoints hit GPU-duration/free-quota limits. Their terms and model/output licenses would still need review even if generation succeeded.
- Existing debug GLB is a prototype, not an approved character or a final release. Do not ship without the user's review and explicit approval.

## Acceptance checklist
- Multi-angle comparison to approved image; visually coherent, no patchy artifacts, holes or obvious planar tail.
- Independent physical/material regions; detailed original fur treatment, clean face/glasses and readable shirt emblem.
- Portable offline GLB + project source; capture real Android render and verify skin/animations; triangle count and texture/memory budget documented.
- License/usage provenance recorded for every third-party input; no Outfit7 model or trademarked assets incorporated.
