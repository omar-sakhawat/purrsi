#!/usr/bin/env python3
"""Prepare an untextured vertex-color QA variant of the CC0 Vuena rigged cat.

The original textured model aborts in Filament's mipmap blit shader on the CI
software GPU. As a reversible experiment, sample its albedo texture at existing
vertices and store linear vertex colors. Fine texture detail can be lost. Keep
LOD0 active and LOD1 inactive; preserve meshes, bones and animation clips.
This is a candidate only, not a production-quality replacement for the source.
"""
import io
import struct
from pathlib import Path
from PIL import Image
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
image = doc['images'][0]
view = doc['bufferViews'][image['bufferView']]
start = view.get('byteOffset', 0)
pixels = Image.open(io.BytesIO(binary[start:start+view['byteLength']])).convert('RGB')
width, height = pixels.size

def linear(byte):
    value = byte / 255
    return round(255 * (value / 12.92 if value <= .04045 else ((value + .055) / 1.055) ** 2.4))

for mesh in doc['meshes']:
    for primitive in mesh['primitives']:
        acc = doc['accessors'][primitive['attributes']['TEXCOORD_0']]
        bv = doc['bufferViews'][acc['bufferView']]
        if acc['type'] != 'VEC2' or acc['componentType'] != 5126 or bv.get('buffer', 0) != 0:
            raise ValueError('Expected single-buffer float UV coordinates')
        off = bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
        stride = bv.get('byteStride', 8)
        colors = bytearray()
        for i in range(acc['count']):
            u, v = struct.unpack_from('<ff', binary, off + i * stride)
            # glTF's image origin and UV convention are both top-left.
            x = min(width - 1, max(0, int((u % 1.0) * width)))
            y = min(height - 1, max(0, int((v % 1.0) * height)))
            r, g, b = pixels.getpixel((x, y))
            colors.extend((linear(r), linear(g), linear(b), 255))
        while len(binary) % 4:
            binary.append(0)
        offset = len(binary)
        binary.extend(colors)
        index = len(doc['bufferViews'])
        doc['bufferViews'].append({'buffer': 0, 'byteOffset': offset, 'byteLength': len(colors), 'target': 34962})
        index_acc = len(doc['accessors'])
        doc['accessors'].append({'bufferView': index, 'componentType': 5121, 'normalized': True, 'count': acc['count'], 'type': 'VEC4'})
        primitive['attributes']['COLOR_0'] = index_acc

for mat in doc['materials']:
    mat['pbrMetallicRoughness'] = {'baseColorFactor': [1, 1, 1, 1], 'metallicFactor': 0, 'roughnessFactor': 1}
    mat.pop('extensions', None)
doc.pop('textures', None)
doc.pop('images', None)
doc.pop('samplers', None)
doc.pop('extensionsUsed', None)
doc.pop('extensionsRequired', None)
write_glb(target, doc, binary)
print('Prepared', target.relative_to(root), 'with LOD0 and sampled vertex colors')
