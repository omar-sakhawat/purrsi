"""Export the CC0 Cat Pilot source as an experimental GLB in GitHub Actions.
Run with Blender: blender -b --python tools/export_pilot_cat.py -- INPUT.fbx TEXTURE.png OUTPUT.glb
"""
import os
import sys
import bpy

args = sys.argv[sys.argv.index('--') + 1:]
if len(args) != 3:
    raise ValueError('expected FBX, texture, and output paths')
fbx, texture, output = map(os.path.abspath, args)
bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.fbx(filepath=fbx)
meshes = [obj for obj in bpy.context.scene.objects if obj.type == 'MESH']
armatures = [obj for obj in bpy.context.scene.objects if obj.type == 'ARMATURE']
if not meshes or not armatures:
    raise RuntimeError('Expected both meshes and a skeleton')
print('MESHES:', [(x.name, len(x.data.polygons)) for x in meshes])
print('ARMATURES:', [x.name for x in armatures])
print('ACTIONS:', [(x.name, tuple(x.frame_range)) for x in bpy.data.actions])
# Explicitly embed the original texture: source FBX points to the author's machine.
image = bpy.data.images.load(texture, check_existing=True)
for obj in meshes:
    for material in obj.data.materials:
        if material is None:
            continue
        material.use_nodes = True
        nodes = material.node_tree.nodes
        bsdf = next((n for n in nodes if n.type == 'BSDF_PRINCIPLED'), None)
        if bsdf:
            tex = nodes.new('ShaderNodeTexImage')
            tex.image = image
            material.node_tree.links.new(tex.outputs['Color'], bsdf.inputs['Base Color'])
            material.node_tree.links.new(tex.outputs['Alpha'], bsdf.inputs['Alpha'])
# Make named NLA tracks from the imported FBX actions; the exporter otherwise
# includes only whichever action happens to be active at import time.
for obj in armatures + [obj.data.shape_keys for obj in meshes if obj.data.shape_keys]:
    is_rig = obj in armatures
    prefix = 'Armature|' if is_rig else 'Key|'
    animation_data = obj.animation_data_create()
    animation_data.action = None
    for track in list(animation_data.nla_tracks):
        animation_data.nla_tracks.remove(track)
    for action in bpy.data.actions:
        if not action.name.startswith(prefix) or '|Armature|' not in action.name:
            continue
        name = action.name.rsplit('|', 1)[-1]
        track = animation_data.nla_tracks.new()
        track.name = name
        track.strips.new(name, int(action.frame_range[0]), action)
# Blender merges NLA tracks of the same name across rig and shape-key objects.
properties = bpy.ops.export_scene.gltf.get_rna_type().properties
options = {'filepath': output, 'export_format': 'GLB', 'export_animations': True, 'export_morph': True}
if 'export_nla_strips' in properties:
    options['export_nla_strips'] = True
if 'export_animation_mode' in properties:
    options['export_animation_mode'] = 'NLA_TRACKS'
bpy.ops.export_scene.gltf(**options)
print('GLB_BYTES:', os.path.getsize(output))
