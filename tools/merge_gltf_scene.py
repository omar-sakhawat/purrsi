"""Merge self-contained static GLB meshes into a GLB scene, preserving embedded cat animations.

Only simple static GLBs without skins, animations, textures or extensions are accepted as props;
unsupported content fails rather than silently changing an asset. The caller supplies placements.
"""
import copy
import json
import struct
from pathlib import Path


def read_glb(path):
    b = Path(path).read_bytes()
    magic, version, length = struct.unpack_from('<4sII', b)
    if magic != b'glTF' or version != 2 or length != len(b):
        raise ValueError('Invalid GLB')
    n, kind = struct.unpack_from('<II', b, 12)
    if kind != 0x4e4f534a:
        raise ValueError('Missing glTF JSON')
    doc = json.loads(b[20:20+n])
    off = 20+n
    size, kind = struct.unpack_from('<II', b, off)
    if kind != 0x004e4942:
        raise ValueError('Missing glTF binary')
    return doc, bytearray(b[off+8:off+8+size])


def write_glb(path, doc, binary):
    while len(binary) % 4:
        binary.append(0)
    doc['buffers'][0]['byteLength'] = len(binary)
    j = json.dumps(doc, separators=(',', ':')).encode()
    j += b' ' * (-len(j) % 4)
    data = struct.pack('<4sII', b'glTF', 2, 28+len(j)+len(binary))
    data += struct.pack('<II', len(j), 0x4e4f534a)+j+struct.pack('<II', len(binary), 0x004e4942)+binary
    Path(path).write_bytes(data)


def add_static_prop(dest, binary, path, name, translation, scale):
    src, raw = read_glb(path)
    if any(src.get(k) for k in ('skins', 'animations', 'textures', 'images', 'cameras')):
        raise ValueError('Only untextured static props are supported')
    if any(n.get('extensions') for n in src.get('nodes', [])):
        raise ValueError('Node extensions are not supported')
    while len(binary) % 4:
        binary.append(0)
    base = len(binary)
    binary.extend(raw)
    offsets = {key: len(dest.setdefault(key, [])) for key in ('bufferViews','accessors','materials','meshes','nodes')}
    for bv in src.get('bufferViews', []):
        x=copy.deepcopy(bv)
        if x.get('buffer', 0) != 0 or x.get('extensions'):
            raise ValueError('Unsupported buffer view')
        x['buffer'] = 0
        x['byteOffset'] = base + x.get('byteOffset', 0)
        dest['bufferViews'].append(x)
    for acc in src.get('accessors', []):
        x=copy.deepcopy(acc)
        if 'sparse' in x:
            raise ValueError('Sparse accessor unsupported')
        if 'bufferView' in x:
            x['bufferView'] += offsets['bufferViews']
        dest['accessors'].append(x)
    for mat in src.get('materials', []):
        x=copy.deepcopy(mat)
        if x.get('extensions'):
            raise ValueError('Material extensions unsupported')
        dest['materials'].append(x)
    for mesh in src.get('meshes', []):
        x=copy.deepcopy(mesh)
        for prim in x.get('primitives', []):
            if prim.get('extensions') or prim.get('targets'):
                raise ValueError('Primitive extensions and morph targets unsupported')
            prim['attributes'] = {key: value+offsets['accessors'] for key,value in prim['attributes'].items()}
            if 'indices' in prim:
                prim['indices'] += offsets['accessors']
            if 'material' in prim:
                prim['material'] += offsets['materials']
        dest['meshes'].append(x)
    roots = src['scenes'][src.get('scene', 0)]['nodes']
    # Some source GLBs contain an unused parent that also points at a scene root.
    # Preserve only child edges reachable from that scene; otherwise wrapping the
    # declared root would give it two parents and Filament rejects the entire GLB.
    reachable = set()
    pending = list(roots)
    while pending:
        idx = pending.pop()
        if idx in reachable:
            continue
        reachable.add(idx)
        pending.extend(src['nodes'][idx].get('children', []))
    for node_index, node in enumerate(src.get('nodes', [])):
        x=copy.deepcopy(node)
        if node_index not in reachable:
            x.pop('children', None)
        if 'mesh' in x:
            x['mesh'] += offsets['meshes']
        if 'children' in x:
            x['children'] = [c+offsets['nodes'] for c in x['children']]
        dest['nodes'].append(x)
    roots=src['scenes'][src.get('scene', 0)]['nodes']
    wrapper = {'name': name, 'translation': list(translation), 'scale': [scale]*3,
               'children': [n+offsets['nodes'] for n in roots]}
    dest['nodes'].append(wrapper)
    dest['scenes'][dest.get('scene', 0)]['nodes'].append(len(dest['nodes'])-1)
