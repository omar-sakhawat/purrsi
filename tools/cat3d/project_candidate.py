"""Produce a temporary front-projected textured mesh for visual evaluation.

This is NOT a substitute for PBR maps, retopology, a rig or back/side textures.
It deliberately retains the source model's restrictive license.
"""
import os
import sys
import bpy
from mathutils import Vector

source, reference, out = map(os.path.abspath, sys.argv[sys.argv.index('--') + 1:])
bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=source)
meshes = [o for o in bpy.context.scene.objects if o.type == 'MESH']
if len(meshes) != 1:
    raise RuntimeError('Expected one combined candidate mesh')
obj = meshes[0]
bpy.context.view_layer.objects.active = obj
obj.select_set(True)
print('Before:', len(obj.data.polygons))
modifier = obj.modifiers.new('Prototype decimation', 'DECIMATE')
modifier.ratio = min(1, 22000 / max(1, len(obj.data.polygons)))
bpy.ops.object.modifier_apply(modifier=modifier.name)
print('After:', len(obj.data.polygons))
if len(obj.data.polygons) > 26000: raise RuntimeError('Mesh exceeds face budget')
bpy.context.view_layer.update()
positions = [obj.matrix_world @ v.co for v in obj.data.vertices]
xmin, xmax = min(v.x for v in positions), max(v.x for v in positions)
zmin, zmax = min(v.z for v in positions), max(v.z for v in positions)
uv = obj.data.uv_layers.active or obj.data.uv_layers.new(name='FrontProjection')
for polygon in obj.data.polygons:
    polygon.use_smooth = True
    for idx in polygon.loop_indices:
        vertex = positions[obj.data.loops[idx].vertex_index]
        # Image subject bounding rectangle measured from the selected reference.
        u = .145 + .735 * ((vertex.x - xmin) / (xmax - xmin))
        v = .055 + .87 * ((vertex.z - zmin) / (zmax - zmin))
        uv.data[idx].uv = (u, v)
image = bpy.data.images.load(reference, check_existing=True)
material = bpy.data.materials.new('TEMPORARY front image projection')
material.use_nodes = True
nodes = material.node_tree.nodes
bsdf = nodes.get('Principled BSDF')
tex = nodes.new('ShaderNodeTexImage')
tex.image = image
material.node_tree.links.new(tex.outputs['Color'], bsdf.inputs['Base Color'])
bsdf.inputs['Roughness'].default_value = .72
obj.data.materials.clear()
obj.data.materials.append(material)
image.pack()
bpy.ops.export_scene.gltf(filepath=out, export_format='GLB', export_animations=True)
print('OUTPUT_BYTES', os.path.getsize(out))
