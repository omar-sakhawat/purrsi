# Realistic cat candidate — QA only

- Model: Maine Coon Cat (rigged); author/source: Grab3D, https://grab3d.com/models/animals/maine-coon-cat/
- Source rigged GLB: https://grab3d.com/dl/maine-coon-cat-rigged/maine-coon-cat-rigged.glb (21,528,508 bytes, SHA-256 `477bb68dc32066e0c85c8f0cf63afdb4dfd7cb0d197ff1c89a75264dc8d06ad6`).
- License: CC0 1.0, copy in `LICENSE.txt`. The publisher says the mesh and textures were AI-generated with Meshy and subsequently edited and checked in Blender; retain this disclosure.
- Source contains 300,000 triangles, 55 joints and five clips (`act-cute`, `idle`, `run`, `sleep`, `walk`); it is far too heavy to assume it works on a phone.
- QA variant `mainecat_world.glb`: glTF Transform CLI 4.2.1 `simplify --ratio 0.12 --error 0.01`, then `resize --width 1024 --height 1024`, then `tools/prepare_maine_candidate.py` to normalize skin weights and place the skinned mesh at a scene root. Result: 66,364 triangles, 7,072,832 bytes, SHA-256 `3d7539e8f3bec3e9ae2ab96da8d9452dd70cbeff1e9faee4399f3442be561671`.
- Validator reports zero errors and one tangent-space warning. Appearance, deformation, animation, loading, memory and performance need actual testing. No device compatibility, art-direction approval, or production integration is implied. Further optimization or alternative LODs may be needed.
