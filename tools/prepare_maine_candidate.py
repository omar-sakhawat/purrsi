#!/usr/bin/env python3
"""Fix skin weights and root placement in a glTF-Transform-optimized QA cat.

Input is a local GLB, not downloaded by this script. Keep the original source
unmodified; this is an experimental mobile candidate, not production art.
"""
import struct
import sys
from pathlib import Path
from merge_gltf_scene import read_glb, write_glb

if len(sys.argv) != 3:
    raise SystemExit('Usage: prepare_maine_candidate.py input.glb output.glb')
doc, binary = read_glb(Path(sys.argv[1]))
for mesh in doc.get('meshes', []):
    for primitive in mesh.get('primitives', []):
        weights = primitive.get('attributes', {}).get('WEIGHTS_0')
        if weights is None:
            continue
        acc = doc['accessors'][weights]
        if acc['componentType'] != 5126 or acc['type'] != 'VEC4' or 'sparse' in acc:
            raise ValueError('Expected non-sparse float32 vec4 skin weights')
        view = doc['bufferViews'][acc['bufferView']]
        if view.get('buffer', 0) != 0:
            raise ValueError('Expected a single embedded buffer')
        offset = view.get('byteOffset', 0) + acc.get('byteOffset', 0)
        stride = view.get('byteStride', 16)
        for i in range(acc['count']):
            at = offset + stride * i
            values = struct.unpack_from('<4f', binary, at)
            total = sum(values)
            if total <= 0:
                raise ValueError(f'Zero skin weights at vertex {i}')
            struct.pack_into('<4f', binary, at, *(v / total for v in values))

# This input's armature parent has no transform. Relocate its skinned mesh to
# a scene root, where glTF specifies skinned mesh transforms unambiguously.
scene = doc['scenes'][doc.get('scene', 0)]
for root in list(scene['nodes']):
    node = doc['nodes'][root]
    if any(k in node for k in ('matrix', 'translation', 'rotation', 'scale')):
        raise ValueError('Refusing to move a mesh from a transformed parent')
    children = node.get('children', [])
    skinned = [n for n in children if 'skin' in doc['nodes'][n]]
    if skinned:
        node['children'] = [n for n in children if n not in skinned]
        scene['nodes'].extend(skinned)
write_glb(Path(sys.argv[2]), doc, binary)
