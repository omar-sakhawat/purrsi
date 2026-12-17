#!/usr/bin/env python3
"""Generate distinct simplified QA worlds around the animated placeholder cat."""
import json
import math
import struct
from pathlib import Path

root = Path(__file__).resolve().parents[1]
import sys
world = sys.argv[1]
rigged = '--rigged' in sys.argv[2:]
source = root / ('app/src/qa/assets/scene3d/riggedcat_world.glb' if rigged else 'app/src/qa/assets/scene3d/cat_animated.glb')
assert world in ('sakura', 'synthwave', 'cyber', 'arcade', 'holo', 'ember', 'gold', 'noir', 'glass', 'nothing', 'brutal', 'matrix')
target = root / ('app/src/qa/assets/scene3d/' + world + ('_rigged' if rigged else '') + '_world.glb')
b = source.read_bytes()
assert b[:4] == b'glTF' and struct.unpack_from('<I', b, 4)[0] == 2
json_size, json_kind = struct.unpack_from('<II', b, 12)
assert json_kind == 0x4e4f534a
model = json.loads(b[20:20 + json_size])
if rigged:
    # Scale the rig to match these QA platforms while keeping skinned meshes at
    # scene root, as required for portable glTF skinning semantics.
    scene = model['scenes'][model.get('scene', 0)]
    mesh_roots = [n for n in scene['nodes'] if 'skin' in model['nodes'][n]]
    skeleton_roots = [n for n in scene['nodes'] if n not in mesh_roots]
    if not mesh_roots or not skeleton_roots:
        raise ValueError('Expected separate skinned mesh and skeleton roots')
    wrapper = {'name': 'QA rigged cat skeleton placement', 'scale': [2.5, 2.5, 2.5], 'children': skeleton_roots}
    model['nodes'].append(wrapper)
    # glTF ignores parent transforms on a skinned mesh; only transform the rig.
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


from merge_gltf_scene import add_static_prop
props = root / 'app/src/qa/assets/scene3d/kenney-nature'
if world == 'sakura':
    ground = material('Sakura / garden stone', [0.22, 0.13, 0.27, 1])
    bark = material('Sakura / bark', [0.25, 0.12, 0.16, 1])
    bloom = material('Sakura / blossom', [0.95, 0.43, 0.63, 1])
    lantern = material('Sakura / lantern glow', [1.0, 0.72, 0.32, 1])
    add_mesh('Sakura garden floor', cone(0, -0.22, 0, 2.05, .16, 24, 1.95), ground)
    trunks=[]; flowers=[]; lamps=[]
    for x,z in [(-1.36,-.70),(1.38,-.77)]:
        trunks += cone(x,-.06,z,.15,1.45,8,.10)
        flowers += octa(x,1.45,z,.63,.42,.5)
        flowers += octa(x-.32,1.35,z-.03,.31,.23,.28)
        flowers += octa(x+.29,1.35,z+.05,.34,.24,.27)
    for x in [-1.12,1.12]:
        lamps += cone(x,-.04,.22,.055,.38,6,.055)
        lamps += octa(x,.48,.22,.12,.16,.12)
    add_mesh('Sakura trees', trunks, bark)
    add_mesh('Sakura blossoms', flowers, bloom)
    add_mesh('Sakura lanterns', lamps, lantern)
    add_static_prop(model, binary, props/'flower_purpleA.glb', 'Kenney garden flower', (-.95,0,.45), .38)
    add_static_prop(model, binary, props/'rock_smallFlatA.glb', 'Kenney garden rock', (.95,0,.25), .36)
elif world == 'synthwave':
    floor = material('Synthwave / midnight ground', [.10,.035,.20,1])
    neon = material('Synthwave / neon magenta', [1,.08,.56,1])
    sun = material('Synthwave / sunset orange', [1,.43,.18,1])
    aqua = material('Synthwave / cyan grid', [.06,.8,.94,1])
    add_mesh('Synthwave platform', cone(0,-.22,0,2.05,.16,24,1.95), floor)
    add_mesh('Synthwave sun', octa(0,1.25,-1.3,.68,.68,.045), sun)
    towers=[]
    for x,z,h in [(-1.7,-.8,1.1),(-1.4,-1.0,1.55),(1.45,-.9,1.28),(1.75,-.7,.9)]:
        towers += cone(x,-.06,z,.18,h,4,.18)
    add_mesh('Synthwave skyline',towers,neon)
    grid=[]
    for x in [-1.5,-1,-.5,0,.5,1,1.5]:
        grid += cone(x,-.04,.3,.02,.015,4,.02)
    for x,z in [(-1.45,-.45),(1.45,-.45)]:
        grid += cone(x,-.04,z,.035,.8,6,.02)
    add_mesh('Synthwave neon markers',grid,aqua)
    add_static_prop(model, binary, props/'tree_palm.glb', 'Kenney synthwave palm left', (-1.7,0,-.8), .6)
    add_static_prop(model, binary, props/'tree_palm.glb', 'Kenney synthwave palm right', (1.7,0,-.8), .6)
elif world == 'cyber':
    floor = material('Cyber / street', [.025,.035,.075,1])
    tower = material('Cyber / architecture', [.09,.10,.20,1])
    magenta = material('Cyber / neon magenta', [.98,.08,.38,1])
    cyan = material('Cyber / neon cyan', [.04,.82,.92,1])
    add_mesh('Cyber street', cone(0,-.22,0,2.05,.16,24,1.95), floor)
    buildings=[]; signs=[]
    for x,z,h in [(-1.65,-.9,1.9),(-1.15,-1.2,1.45),(1.20,-1.2,1.7),(1.72,-.9,2.1)]:
        buildings += cone(x,-.06,z,.22,h,4,.22)
        signs += octa(x,.7,z+.22,.15,.28,.025)
    add_mesh('Cyber skyline',buildings,tower)
    add_mesh('Cyber signs',signs,magenta)
    lights=[]
    for x in [-1.65,-.8,0,.8,1.65]: lights += cone(x,-.045,.8,.035,.025,6,.035)
    add_mesh('Cyber street lights',lights,cyan)
elif world == 'arcade':
    floor = material('Arcade / platform', [.14,.10,.34,1])
    block = material('Arcade / blocks', [.12,.67,.67,1])
    accent = material('Arcade / cherry', [.98,.24,.43,1])
    gold = material('Arcade / coins', [1,.75,.12,1])
    add_mesh('Arcade game floor', cone(0,-.22,0,2.05,.16,8,1.95), floor)
    cubes=[]; coins=[]
    for x,z,h in [(-1.4,-.8,.65),(-1.1,-1.0,1.05),(1.2,-.9,.8),(1.55,-.8,1.2)]:
        cubes += cone(x,-.06,z,.3,h,4,.3)
    for x,y in [(-1.5,1.3),(-1.0,1.55),(1.0,1.5),(1.5,1.35)]:
        coins += octa(x,y,-.9,.13,.16,.035)
    add_mesh('Arcade towers',cubes,block)
    add_mesh('Arcade coins',coins,gold)
    add_mesh('Arcade heart gem',octa(0,1.55,-1.05,.18,.2,.08),accent)
elif world == 'holo':
    floor = material('Holo / floor', [.025,.08,.15,1])
    light = material('Holo / hologram', [.08,.85,.85,1])
    frame = material('Holo / frame', [.12,.25,.33,1])
    add_mesh('Holo platform',cone(0,-.22,0,2.05,.16,24,1.95),floor)
    pillars=[]; lights=[]
    for x,z in [(-1.5,-.8),(1.5,-.8)]:
        pillars += cone(x,-.06,z,.16,1.6,8,.12)
        lights += octa(x,1.65,z,.18,.18,.18)
    add_mesh('Holo pillars',pillars,frame)
    add_mesh('Holo beacons',lights,light)
elif world == 'ember':
    floor = material('Ember / charcoal', [.15,.07,.04,1])
    rock = material('Ember / stone', [.26,.13,.08,1])
    glow = material('Ember / glow', [1,.35,.07,1])
    add_mesh('Ember ground',cone(0,-.22,0,2.05,.16,20,1.95),floor)
    stones=[]; sparks=[]
    for x,z,h in [(-1.4,-.8,.85),(-1.1,-1.0,1.15),(1.2,-.9,1.0),(1.6,-.7,.7)]:
        stones += octa(x,h*.35-.06,z,.4,h*.5,.32)
    for x,y,z in [(-1.25,1.1,-.5),(-1.6,1.5,-.7),(1.3,1.3,-.7),(1.6,1.7,-.5)]:
        sparks += octa(x,y,z,.06,.08,.06)
    add_mesh('Ember stones',stones,rock)
    add_mesh('Ember sparks',sparks,glow)
elif world == 'gold':
    floor = material('Gold / marble', [.10,.075,.045,1])
    gold = material('Gold / metallic', [.85,.62,.22,1])
    accent = material('Gold / highlights', [1,.85,.5,1])
    add_mesh('Gold gallery floor',cone(0,-.22,0,2.05,.16,24,1.95),floor)
    columns=[]; ornaments=[]
    for x,z in [(-1.5,-.8),(1.5,-.8)]:
        columns += cone(x,-.06,z,.18,1.7,12,.18)
        ornaments += octa(x,1.7,z,.25,.12,.25)
    add_mesh('Gold gallery columns',columns,gold)
    add_mesh('Gold ornaments',ornaments,accent)
elif world == 'noir':
    floor = material('Noir / dark atelier', [.035,.032,.032,1])
    brass = material('Noir / brass', [.72,.52,.23,1])
    cloth = material('Noir / curtain', [.18,.08,.085,1])
    add_mesh('Noir atelier floor', cone(0,-.22,0,2.05,.16,24,1.95), floor)
    arches=[]; drapes=[]
    for x in (-1.48,1.48):
        arches += cone(x,-.06,-.8,.075,1.9,8,.075)
        arches += octa(x,1.82,-.8,.18,.12,.1)
        drapes += cone(x*1.14,-.06,-1.06,.28,1.75,4,.18)
    add_mesh('Noir brass lamp stands',arches,brass)
    add_mesh('Noir velvet curtains',drapes,cloth)
elif world == 'glass':
    floor = material('Glass / iris floor', [.16,.14,.34,1])
    crystal = material('Glass / crystal blue', [.36,.78,.95,1])
    rose = material('Glass / crystal rose', [.91,.54,.88,1])
    add_mesh('Glass floating plinth',cone(0,-.22,0,2.05,.16,16,1.95),floor)
    prisms=[]; glints=[]
    for x,z,h in [(-1.5,-.75,1.25),(-1.05,-1.05,.75),(1.1,-1,.9),(1.5,-.75,1.35)]:
        prisms += octa(x,h*.5,z,.24,h*.5,.22)
    for x,y in [(-1.55,1.55),(-.95,1.8),(.95,1.75),(1.5,1.62)]:
        glints += octa(x,y,-1,.1,.14,.06)
    add_mesh('Glass crystal forms',prisms,crystal)
    add_mesh('Glass pink glints',glints,rose)
elif world == 'nothing':
    floor = material('Dot matrix / charcoal', [.07,.07,.07,1])
    dots = material('Dot matrix / white', [.92,.92,.92,1])
    red = material('Dot matrix / red', [.9,.08,.1,1])
    add_mesh('Dot matrix stage',cone(0,-.22,0,2.05,.16,16,1.95),floor)
    pattern=[]
    for x in [-1.7,-1.4,-1.1,1.1,1.4,1.7]:
        for y in [.25,.55,.85,1.15,1.45,1.75]:
            pattern += octa(x,y,-.9,.045,.045,.045)
    add_mesh('Dot matrix light array',pattern,dots)
    add_mesh('Dot matrix red marker',octa(0,1.9,-1,.12,.12,.05),red)
elif world == 'brutal':
    floor = material('Brutal / cream', [.93,.79,.57,1])
    blue = material('Brutal / cobalt', [.12,.28,.84,1])
    yellow = material('Brutal / yellow', [1,.75,.08,1])
    pink = material('Brutal / pink', [.98,.22,.5,1])
    add_mesh('Brutal pop platform',cone(0,-.22,0,2.05,.16,8,1.95),floor)
    blocks=[]; accents=[]
    for x,z,h in [(-1.45,-.9,1.25),(1.45,-.9,.9)]:
        blocks += cone(x,-.06,z,.32,h,4,.32)
        accents += octa(x,h+.25,z,.29,.29,.12)
    add_mesh('Brutal blue sculptures',blocks,blue)
    add_mesh('Brutal yellow gems',accents,yellow)
    add_mesh('Brutal pink centerpiece',octa(0,1.9,-1.1,.24,.24,.12),pink)
elif world == 'matrix':
    floor = material('Matrix / deep green', [.015,.065,.035,1])
    dark = material('Matrix / dark pillars', [.03,.16,.075,1])
    code = material('Matrix / code', [.18,.95,.35,1])
    add_mesh('Matrix terminal floor',cone(0,-.22,0,2.05,.16,20,1.95),floor)
    pillars=[]; glyphs=[]
    for x,z,h in [(-1.6,-.95,1.75),(-1.1,-1.2,1.35),(1.1,-1.2,1.5),(1.6,-.95,1.9)]:
        pillars += cone(x,-.06,z,.2,h,4,.2)
        for y in [.3,.58,.86,1.14]: glyphs += octa(x,y,z+.19,.045,.075,.025)
    add_mesh('Matrix pillars',pillars,dark)
    add_mesh('Matrix falling code',glyphs,code)
while len(binary)%4: binary.append(0)
model['buffers'][0]['byteLength'] = len(binary)
j = json.dumps(model, separators=(',', ':')).encode(); j += b' ' * (-len(j) % 4)
result = struct.pack('<4sII', b'glTF', 2, 12 + 8 + len(j) + 8 + len(binary))
result += struct.pack('<II', len(j), 0x4e4f534a) + j + struct.pack('<II', len(binary), 0x004e4942) + binary
target.write_bytes(result)
print('Generated',target.relative_to(root),'bytes',len(result))
