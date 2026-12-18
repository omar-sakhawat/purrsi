#!/usr/bin/env python3
"""Check a self-contained GLB against Purrsi's target character contract.

No rendering or animation-quality assertions are made by this static check.
"""
import argparse
import json
import struct
import sys
from pathlib import Path

REQUIRED_CLIPS = {'idle', 'blink', 'purr', 'tap_head', 'tap_belly', 'talk'}
MOUTH_NAMES = {'mouthopen', 'jawopen'}


def read_glb(path):
    data = Path(path).read_bytes()
    if len(data) < 20:
        raise ValueError('file is too short to be a GLB')
    magic, version, total = struct.unpack_from('<4sII', data)
    if magic != b'glTF' or version != 2 or total != len(data):
        raise ValueError('invalid GLB 2 header or declared length')
    size, kind = struct.unpack_from('<I4s', data, 12)
    if kind != b'JSON' or size > len(data) - 20:
        raise ValueError('invalid GLB JSON chunk')
    return json.loads(data[20:20 + size])


def inspect(model):
    nodes = {str(node.get('name', '')).lower() for node in model.get('nodes', [])}
    clips = {str(clip.get('name', '')).lower() for clip in model.get('animations', [])}
    morphs = {str(name).lower() for mesh in model.get('meshes', [])
              for name in mesh.get('extras', {}).get('targetNames', [])}
    external = [item.get('uri') for group in ('buffers', 'images')
                for item in model.get(group, [])
                if item.get('uri') and not item['uri'].startswith('data:')]
    issues = []
    if not model.get('meshes'): issues.append('no mesh')
    if not model.get('skins'): issues.append('no skeleton/skin')
    if not {'head', 'neck'} <= nodes: issues.append('missing named Head and/or Neck nodes')
    missing = sorted(REQUIRED_CLIPS - clips)
    if missing: issues.append('missing clips: ' + ', '.join(missing))
    if not morphs.intersection(MOUTH_NAMES): issues.append('missing mouthOpen/jawOpen morph')
    if external: issues.append('external resources: ' + ', '.join(external))
    return {'passed': not issues, 'issues': issues, 'clips': sorted(clips),
            'morphs': sorted(morphs), 'node_count': len(model.get('nodes', [])),
            'mesh_count': len(model.get('meshes', [])), 'skin_count': len(model.get('skins', []))}


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('glb')
    args = p.parse_args()
    try:
        report = inspect(read_glb(args.glb))
    except (OSError, ValueError, json.JSONDecodeError, struct.error) as e:
        print(json.dumps({'passed': False, 'issues': [str(e)]}, ensure_ascii=False, indent=2))
        return 2
    print(json.dumps(report, ensure_ascii=False, indent=2))
    return 0 if report['passed'] else 1


if __name__ == '__main__':
    sys.exit(main())
