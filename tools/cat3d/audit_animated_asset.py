#!/usr/bin/env python3
"""Report actual GLB animation and rig capabilities; never infer visual quality.

Usage: python3 tools/cat3d/audit_animated_asset.py path/to/model.glb
"""
import json
import os
import struct
import sys


def audit(path):
    with open(path, 'rb') as file:
        magic, version, total_length = struct.unpack('<4sII', file.read(12))
        if magic != b'glTF' or version != 2 or total_length != os.path.getsize(path):
            raise ValueError('Invalid glTF 2.0 binary header or size')
        length, chunk_type = struct.unpack('<II', file.read(8))
        if chunk_type != 0x4E4F534A or length > total_length - 20:
            raise ValueError('Invalid JSON chunk')
        gltf = json.loads(file.read(length).decode('utf-8'))
    nodes = gltf.get('nodes', [])
    joints = sorted({nodes[index].get('name', '') for skin in gltf.get('skins', []) for index in skin.get('joints', [])})
    animations = sorted(a.get('name', '') for a in gltf.get('animations', []))
    primitives = [p for mesh in gltf.get('meshes', []) for p in mesh.get('primitives', [])]
    return {
        'asset_bytes': total_length,
        'skins': len(gltf.get('skins', [])),
        'joints': joints,
        'animation_clips': animations,
        'morph_target_sets': sum(bool(p.get('targets')) for p in primitives),
        'required_pose_clips_missing': sorted(set(['idle', 'walk', 'sit', 'wave', 'talk', 'blink', 'tap_head', 'tap_belly', 'tap_paw']) - set(animations)),
        'limitations': [
            'Names alone do not prove visual quality, animation correctness, interoperability, performance or licensing.',
            'Scene geometry and theme environments are not assessed by this character-only inspection.'
        ]
    }

if __name__ == '__main__':
    if len(sys.argv) != 2:
        raise SystemExit(__doc__)
    print(json.dumps(audit(sys.argv[1]), ensure_ascii=False, indent=2))
