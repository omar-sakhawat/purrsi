"""Create a deliberately low-detail *prototype* of the approved gray cat.

Blender only: produces an independent, original rigged GLB from primitive geometry.
This is NOT the photorealistic approved design, and needs real character art.
"""
import math
import os
import sys
import bpy

out = os.path.abspath(sys.argv[sys.argv.index('--') + 1])
bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)
for action in list(bpy.data.actions):
    bpy.data.actions.remove(action)

# Linear-material colours, kept separate for future palette/accessory work.
def mat(name, color, metallic=0.0, roughness=.75):
    m = bpy.data.materials.new(name)
    m.diffuse_color = (*color, 1)
    m.use_nodes = True
    node = m.node_tree.nodes.get('Principled BSDF')
    node.inputs['Base Color'].default_value = (*color, 1)
    node.inputs['Metallic'].default_value = metallic
    node.inputs['Roughness'].default_value = roughness
    return m
fur = mat('Fur - smoky grey', (.24, .27, .30))
fur_light = mat('Fur - muzzle and paws', (.43, .45, .47))
ear_inner = mat('Inner ears', (.25, .19, .21))
jacket = mat('Jacket - charcoal', (.035, .045, .052), .08, .52)
shirt = mat('Shirt', (.06, .07, .075))
teal = mat('Jacket accents - teal', (.025, .19, .21), .1, .46)
lenses = mat('Sunglass lenses', (.012, .017, .019), .2, .18)
frame = mat('Glasses frame', (.09, .11, .12), .65, .3)
nose = mat('Nose', (.08, .07, .075))
silver = mat('Sunglasses highlights and zipper', (.48, .53, .55), .65, .3)
whisker = mat('Whiskers', (.63, .65, .66), .05, .7)
paw_mark = mat('Paw emblem', (.54, .57, .58), 0, .8)
eye_iris = mat('Iris behind removable glasses', (.16, .48, .44), .05, .25)
eye_pupil = mat('Pupil behind removable glasses', (.01, .014, .014), .05, .2)

# Armature in Blender coordinates: Z up and front facing negative Y.
rig_data = bpy.data.armatures.new('PurrsiRig')
rig = bpy.data.objects.new('PurrsiRig', rig_data)
bpy.context.collection.objects.link(rig)
bpy.context.view_layer.objects.active = rig
rig.select_set(True)
bpy.ops.object.mode_set(mode='EDIT')
def bone(name, head, tail, parent=None):
    b = rig_data.edit_bones.new(name)
    b.head, b.tail = head, tail
    if parent: b.parent = rig_data.edit_bones[parent]
    return b
bone('Root', (0, 0, 0), (0, 0, .5))
bone('Spine', (0, 0, .65), (0, 0, 1.3), 'Root')
bone('Neck', (0, 0, 1.3), (0, 0, 1.5), 'Spine')
bone('Head', (0, 0, 1.5), (0, 0, 2.05), 'Neck')
bone('Arm.L', (-.35, 0, 1.23), (-.69, 0, .91), 'Spine')
bone('Arm.R', (.35, 0, 1.23), (.69, 0, .91), 'Spine')
bone('Leg.L', (-.19, 0, .65), (-.19, 0, .18), 'Root')
bone('Leg.R', (.19, 0, .65), (.19, 0, .18), 'Root')
bone('Tail', (.25, .14, .62), (.75, .14, .82), 'Root')
bpy.ops.object.mode_set(mode='OBJECT')
rig.select_set(False)

# Rigidly weighted primitive pieces keep the first rig small and inspectable.
def attach(obj, name, material, bone_name):
    obj.name = name
    bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    obj.data.materials.append(material)
    group = obj.vertex_groups.new(name=bone_name)
    group.add(list(range(len(obj.data.vertices))), 1.0, 'REPLACE')
    modifier = obj.modifiers.new('Purrsi skeleton', 'ARMATURE')
    modifier.object = rig
    obj.parent = rig
    for poly in obj.data.polygons: poly.use_smooth = True
    return obj

def ball(name, pos, scale, material, bone_name, segments=28, rings=16):
    bpy.ops.mesh.primitive_uv_sphere_add(segments=segments, ring_count=rings, location=pos)
    obj = bpy.context.object
    obj.scale = scale
    return attach(obj, name, material, bone_name)

def cone(name, pos, radius, height, material, bone_name):
    bpy.ops.mesh.primitive_cone_add(vertices=24, radius1=radius, radius2=0, depth=height, location=pos)
    return attach(bpy.context.object, name, material, bone_name)

def connector(name, a, b, width, material, bone_name):
    from mathutils import Vector
    va, vb = Vector(a), Vector(b)
    midpoint = (va + vb) * .5
    obj = ball(name, midpoint, (width, width, (va-vb).length * .65), material, bone_name)
    obj.rotation_euler = (vb-va).to_track_quat('Z', 'Y').to_euler()
    return obj

ball('Jacket torso', (0, 0, .98), (.42, .24, .51), jacket, 'Spine')
ball('Shirt front', (0, -.205, 1.0), (.24, .035, .38), shirt, 'Spine')
# The approved concept has a paw logo and jacket hardware.
ball('Paw print pad', (0, -.249, 1.01), (.11, .013, .085), paw_mark, 'Spine')
for i, (x,z) in enumerate([(-.12,1.105), (-.045,1.15), (.045,1.15), (.12,1.105)]):
    ball('Paw print toe '+str(i), (x, -.249, z), (.03, .012, .04), paw_mark, 'Spine', 16, 10)
connector('Left zipper', (-.215, -.233, 1.31), (-.17, -.235, .69), .009, silver, 'Spine')
connector('Right zipper', (.215, -.233, 1.31), (.17, -.235, .69), .009, silver, 'Spine')
connector('Left pocket rim', (-.36, -.20, .90), (-.23, -.23, .86), .014, teal, 'Spine')
connector('Right pocket rim', (.36, -.20, .90), (.23, -.23, .86), .014, teal, 'Spine')
connector('Jacket teal trim left', (-.29, -.20, 1.25), (-.20, -.22, .68), .018, teal, 'Spine')
connector('Jacket teal trim right', (.29, -.20, 1.25), (.20, -.22, .68), .018, teal, 'Spine')
ball('Head', (0, 0, 1.77), (.49, .32, .42), fur, 'Head', 40, 24)
eyes = []
for side in (-1, 1):
    tag = 'L' if side < 0 else 'R'
    cone('Ear.'+tag, (side*.32, .005, 2.14), .18, .38, fur, 'Head')
    cone('Ear inset.'+tag, (side*.32, -.10, 2.13), .092, .22, ear_inner, 'Head')
    # Eye geometry is behind the opaque glasses; blink can be tested with
    # the accessory hidden in a later iteration. Not visually exposed yet.
    eye = ball('Eye.'+tag, (side*.215, -.288, 1.80), (.12, .035, .105), eye_iris, 'Head')
    eye.shape_key_add(name='Basis')
    blink_key = eye.shape_key_add(name='blink')
    for vert in blink_key.data:
        vert.co.z *= .06
    eyes.append((eye, blink_key))
    ball('Pupil.'+tag, (side*.215, -.325, 1.80), (.045, .014, .07), eye_pupil, 'Head')
    ball('Sunglasses rim.'+tag, (side*.215, -.309, 1.80), (.205, .045, .185), frame, 'Head')
    ball('Sunglasses lens.'+tag, (side*.215, -.350, 1.80), (.175, .026, .155), lenses, 'Head')
    connector('Sunglasses arm.'+tag, (side*.36, -.32, 1.84), (side*.48, -.18, 1.84), .019, frame, 'Head')
    connector('Lens glint.'+tag, (side*.21-.05, -.377, 1.88), (side*.21+.005, -.377, 1.905), .008, silver, 'Head')
    connector('Arm.'+tag, (side*.34, 0, 1.24), (side*.58, -.01, .90), .105, jacket, 'Arm.'+tag)
    ball('Paw.'+tag, (side*.58, -.01, .87), (.12, .11, .13), fur_light, 'Arm.'+tag)
    connector('Leg.'+tag, (side*.19, 0, .65), (side*.19, 0, .19), .14, jacket, 'Leg.'+tag)
    ball('Foot.'+tag, (side*.19, -.095, .13), (.16, .22, .105), fur_light, 'Leg.'+tag)
connector('Glasses bridge', (-.08, -.36, 1.81), (.08, -.36, 1.81), .025, frame, 'Head')
muzzle = ball('Muzzle', (0, -.30, 1.60), (.22, .13, .13), fur_light, 'Head')
muzzle.shape_key_add(name='Basis')
key = muzzle.shape_key_add(name='mouthOpen')
for vert in key.data:
    if vert.co.z < 0:
        vert.co.z -= .08
ball('Nose', (0, -.418, 1.65), (.055, .026, .035), nose, 'Head')
connector('Mouth line left', (-.12, -.414, 1.58), (0, -.435, 1.55), .009, nose, 'Head')
connector('Mouth line right', (0, -.435, 1.55), (.12, -.414, 1.58), .009, nose, 'Head')
for side in (-1, 1):
    for idx in range(3):
        z = 1.59 - idx*.025
        connector('Whisker %s %s' % (side, idx), (side*.16, -.39, z),
                  (side*.57, -.30, z + (.035 - idx*.04)), .0035, whisker, 'Head')
connector('Tail lower', (.30, .15, .55), (.60, .16, .62), .105, fur, 'Tail')
connector('Tail middle', (.60, .16, .62), (.78, .16, .84), .09, fur, 'Tail')
connector('Tail tip', (.78, .16, .84), (.79, .16, 1.05), .075, fur_light, 'Tail')

# Make simple skeletal clips with explicit neutral returns. This is a blockout,
# not high-quality facial or performance animation. Record clips as NLA tracks.
rig.animation_data_create()
def clip(name, frames, duration):
    action = bpy.data.actions.new(name)
    rig.animation_data.action = action
    for f, rotations in frames:
        for pb in rig.pose.bones:
            pb.rotation_mode = 'XYZ'
            pb.rotation_euler = (0, 0, 0)
            if pb.name in rotations: pb.rotation_euler = rotations[pb.name]
            pb.keyframe_insert(data_path='rotation_euler', frame=f, group=pb.name)
    rig.animation_data.action = None
    track = rig.animation_data.nla_tracks.new()
    track.name = name
    track.strips.new(name, 1, action)
    return action
clip('idle', [(1, {}), (30, {'Head': (.02, 0, .03), 'Tail': (0, .08, 0)}), (60, {})], 60)
clip('blink', [(1, {}), (5, {'Head': (.02, 0, 0)}), (10, {})], 10)
clip('purr', [(1, {}), (12, {'Head': (.04, 0, .035)}), (24, {})], 24)
clip('tap_head', [(1, {}), (10, {'Head': (-.16, 0, .12)}), (24, {})], 24)
clip('tap_belly', [(1, {}), (10, {'Spine': (.12, 0, 0), 'Arm.L': (0, 0, -.20), 'Arm.R': (0, 0, .20)}), (26, {})], 26)
clip('talk', [(1, {}), (10, {'Head': (.04, 0, .025)}), (20, {})], 20)
# Put a matching neutral morph track into each clip; live audio can override it.
keys = muzzle.data.shape_keys
keys.animation_data_create()
for name in ['idle','blink','purr','tap_head','tap_belly','talk']:
    action = bpy.data.actions.new('morph_'+name)
    keys.animation_data.action = action
    for f, val in [(1, 0), (10, .35 if name == 'talk' else 0), (20, 0)]:
        key.value = val
        key.keyframe_insert(data_path='value', frame=f)
    keys.animation_data.action = None
    track = keys.animation_data.nla_tracks.new()
    track.name = name
    track.strips.new(name, 1, action)

# True blink morphs exist on both eye meshes, but remain hidden by the lenses.
# Export neutral shape tracks for other clips so those clips reset the eye shape.
for eye, blink_key in eyes:
    keys = eye.data.shape_keys
    keys.animation_data_create()
    for name in ['idle','blink','purr','tap_head','tap_belly','talk']:
        action = bpy.data.actions.new(eye.name + '_' + name)
        keys.animation_data.action = action
        for f, val in [(1, 0), (5, 1 if name == 'blink' else 0), (10, 0)]:
            blink_key.value = val
            blink_key.keyframe_insert(data_path='value', frame=f)
        keys.animation_data.action = None
        track = keys.animation_data.nla_tracks.new()
        track.name = name
        track.strips.new(name, 1, action)

bpy.context.scene.frame_set(1)
bpy.ops.export_scene.gltf(filepath=out, export_format='GLB', export_animations=True,
                          export_animation_mode='NLA_TRACKS', export_morph=True)
print('GRAY_MASCOT_GLB', os.path.getsize(out))
