#!/usr/bin/env python3
"""Prepare the CC0 Vuena cat as a standalone QA-only rig/animation candidate.

Both LOD meshes are active scene roots in the original; hide LOD1 from the scene
so the two skinned meshes do not overlap. This intentionally preserves the source
geometry, materials, embedded textures, skeleton and all animation clips.
"""
from pathlib import Path
from merge_gltf_scene import read_glb, write_glb

root = Path(__file__).resolve().parents[1]
source = root / 'docs/3d-redesign/reference/vuena/cat-source.glb'
target = root / 'app/src/qa/assets/scene3d/riggedcat_world.glb'
doc, binary = read_glb(source)
scene = doc['scenes'][doc.get('scene', 0)]
lod1 = [i for i in scene['nodes'] if doc['nodes'][i].get('name') == 'cat_LOD1']
if len(lod1) != 1:
    raise ValueError('Expected exactly one active cat_LOD1 scene root')
scene['nodes'].remove(lod1[0])
write_glb(target, doc, binary)
print('Prepared', target.relative_to(root), 'with LOD0 active and LOD1 retained but inactive')
