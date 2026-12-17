#!/usr/bin/env python3
"""Build the experimental Ocean GLB from the licensed animated QA cat, without external assets.

The seabed, rocks, coral branches and bubble meshes are generated here and distributed with
Purrsi. The cat and its animations retain the provenance in scene3d/README.md.
"""
import json
import math
import struct
import sys
from pathlib import Path

root = Path(__file__).resolve().parents[1]
rigged = '--rigged' in sys.argv[1:]
source = root / ('app/src/qa/assets/scene3d/riggedcat_world.glb' if rigged else 'app/src/qa/assets/scene3d/cat_animated.glb')
target = root / ('app/src/qa/assets/scene3d/ocean' + ('_rigged' if rigged else '') + '_world.glb')
b = source.read_bytes()
assert b[:4] == b'glTF' and struct.unpack_from('<I', b, 4)[0] == 2
json_size, json_kind = struct.unpack_from('<II', b, 12)
assert json_kind == 0x4e4f534a
model = json.loads(b[20:20 + json_size])
if rigged:
    scene = model['scenes'][model.get('scene', 0)]
    mesh_roots = [n for n in scene['nodes'] if 'skin' in model['nodes'][n]]
    skeleton_roots = [n for n in scene['nodes'] if n not in mesh_roots]
    if not mesh_roots or not skeleton_roots:
        raise ValueError('Expected separate skinned mesh and skeleton roots')
    model['nodes'].append({'name': 'QA rigged cat skeleton placement', 'scale': [2.5, 2.5, 2.5], 'children': skeleton_roots})
    scene['nodes'] = mesh_roots + [len(model['nodes']) - 1]
    if 'KHR_materials_unlit' not in model.setdefault('extensionsUsed', []):
        model['extensionsUsed'].append('KHR_materials_unlit')
offset = 20 + json_size
bin_size, bin_kind = struct.unpack_from('<II', b, offset)
assert bin_kind == 0x004e4942
binary = bytearray(b[offset + 8:offset + 8 + bin_size])


def material(name, rgba):
    mats = model.setdefault('materials', [])
    mats.append({'name': name, 'doubleSided': True, 'pbrMetallicRoughness': {'baseColorFactor': rgba,
        'metallicFactor': 0, 'roughnessFactor': 1}, 'extensions': {'KHR_materials_unlit': {}}})
    return len(mats) - 1


def add_mesh(name, triangles, mat):
    while len(binary) % 4:
        binary.append(0)
    start = len(binary)
    flat = [coord for vertex in triangles for coord in vertex]
    binary.extend(struct.pack('<%sf' % len(flat), *flat))
    view = len(model['bufferViews'])
    model['bufferViews'].append({'buffer': 0, 'byteOffset': start, 'byteLength': len(flat) * 4, 'target': 34962})
    accessor = len(model['accessors'])
    model['accessors'].append({'bufferView': view, 'componentType': 5126, 'count': len(triangles), 'type': 'VEC3',
        'min': [min(v[i] for v in triangles) for i in range(3)],
        'max': [max(v[i] for v in triangles) for i in range(3)]})
    mesh = len(model['meshes'])
    model['meshes'].append({'name': name, 'primitives': [{'attributes': {'POSITION': accessor}, 'material': mat}]})
    node = len(model['nodes'])
    model['nodes'].append({'name': name, 'mesh': mesh})
    model['scenes'][model.get('scene', 0)]['nodes'].append(node)


def cone(cx, cy, cz, radius, height, sides=9, top_radius=0):
    triangles = []
    for i in range(sides):
        a, b = 2 * math.pi * i / sides, 2 * math.pi * (i + 1) / sides
        p = (cx + radius * math.cos(a), cy, cz + radius * math.sin(a))
        q = (cx + radius * math.cos(b), cy, cz + radius * math.sin(b))
        r = (cx + top_radius * math.cos(a), cy + height, cz + top_radius * math.sin(a))
        s = (cx + top_radius * math.cos(b), cy + height, cz + top_radius * math.sin(b))
        triangles += [p, q, s, p, s, r, (cx, cy, cz), q, p]
    return triangles


def octa(cx, cy, cz, x, y, z):
    t, b = (cx, cy+y, cz), (cx, cy-y, cz)
    ring = [(cx+x, cy, cz), (cx, cy, cz+z), (cx-x, cy, cz), (cx, cy, cz-z)]
    out = []
    for i in range(4):
        p, q = ring[i], ring[(i+1) % 4]
        out += [t, p, q, b, q, p]
    return out

sand = material('Ocean / deep sand', [0.08, 0.33, 0.35, 1])
stone = material('Ocean / stone', [0.13, 0.41, 0.43, 1])
coral = material('Ocean / coral', [0.98, 0.38, 0.42, 1])
seaweed = material('Ocean / seaweed', [0.13, 0.65, 0.52, 1])
bubble = material('Ocean / pearly bubbles', [0.63, 0.90, 0.96, 1])
add_mesh('Ocean seabed', cone(0, -0.22, 0, 2.05, .16, 24, 1.95), sand)
add_mesh('Ocean rocks', sum([octa(-1.32,-.03,-.40,.49,.30,.38), octa(1.34,-.04,-.48,.43,.26,.36)], []), stone)
branches = []
for x, z, h in [(-1.52,-.42,.72),(-1.27,-.53,.95),(-1.03,-.54,.58),(1.10,-.63,.62),(1.32,-.55,.85),(1.54,-.51,.54)]:
    branches += cone(x, .02, z, .065, h, 7, .03)
add_mesh('Ocean coral garden', branches, coral)
plants = []
for x,z,h in [(-1.73,.08,.65),(-1.54,.13,.83),(1.55,.18,.72),(1.72,.10,.9)]:
    plants += cone(x,.0,z,.075,h,6,.015)
add_mesh('Ocean plants', plants, seaweed)
bubbles=[]
for x,y,z,r in [(-1.3,1.2,-.9,.08),(-1.1,1.45,-.9,.05),(1.18,1.3,-.9,.09),(1.4,1.65,-.9,.06)]:
    bubbles += octa(x,y,z,r,r,r)
add_mesh('Ocean bubbles', bubbles, bubble)
# CC0 Kenney Nature Kit rocks: source and license are kept with these QA assets.
from merge_gltf_scene import add_static_prop
props = root / 'app/src/qa/assets/scene3d/kenney-nature'
add_static_prop(model, binary, props/'rock_largeA.glb', 'Kenney ocean rock left', (-1.5, -0.08, -0.8), 0.45)
add_static_prop(model, binary, props/'rock_smallFlatA.glb', 'Kenney ocean rock right', (1.4, -0.08, -0.85), 0.55)
while len(binary)%4: binary.append(0)
model['buffers'][0]['byteLength'] = len(binary)
j = json.dumps(model, separators=(',', ':')).encode(); j += b' ' * (-len(j) % 4)
result = struct.pack('<4sII', b'glTF', 2, 12 + 8 + len(j) + 8 + len(binary))
result += struct.pack('<II', len(j), 0x4e4f534a) + j + struct.pack('<II', len(binary), 0x004e4942) + binary
target.write_bytes(result)
print('Generated', target.relative_to(root), 'bytes', len(result), 'with animated cat and 5 ocean objects')
