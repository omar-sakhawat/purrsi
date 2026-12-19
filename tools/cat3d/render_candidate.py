"""Render the unrigged, untextured image-to-3D candidate, not production art."""
import math
import os
import sys
import bpy
from mathutils import Vector

source, output_dir = map(os.path.abspath, sys.argv[sys.argv.index('--') + 1:])
os.makedirs(output_dir, exist_ok=True)
bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=source)
if os.environ.get('PURRSI_REVIEW_HIDE_GLASSES') == '1':
    for o in bpy.context.scene.objects:
        if o.name == 'Sunglasses': o.hide_render = True
meshes = [x for x in bpy.context.scene.objects if x.type == 'MESH']
if not meshes: raise RuntimeError('No mesh found')
bpy.context.view_layer.update()
# glTF armatures can import a hidden Icosphere bone widget of unit size.
# Exclude it and tiny accessories from camera framing, but keep them rendered.
framing_meshes = [obj for obj in meshes if len(obj.data.polygons) > 100] or meshes
points = [obj.matrix_world @ Vector(corner) for obj in framing_meshes for corner in obj.bound_box]
minimum = Vector(tuple(min(p[i] for p in points) for i in range(3)))
maximum = Vector(tuple(max(p[i] for p in points) for i in range(3)))
center = (minimum + maximum) / 2
extent = max(maximum - minimum)
print('BOUNDS', tuple(minimum), tuple(maximum), 'MESHES', len(meshes))
print('TRIANGLES', sum(len(o.data.polygons) for o in meshes))
scene = bpy.context.scene
scene.render.engine = 'CYCLES'
scene.cycles.device = 'CPU'
scene.cycles.samples = int(os.environ.get('PURRSI_RENDER_SAMPLES','8'))
scene.cycles.use_denoising = True
scene.render.resolution_x = int(os.environ.get('PURRSI_RENDER_WIDTH','480'))
scene.render.resolution_y = int(os.environ.get('PURRSI_RENDER_HEIGHT','600'))
scene.render.resolution_percentage = 100
scene.render.image_settings.file_format = 'PNG'
scene.world.color = (.08, .08, .08)
scene.view_settings.view_transform = 'AgX'

def lamp(name, xyz, energy, size):
    data = bpy.data.lights.new(name, 'AREA'); data.energy = energy; data.shape = 'DISK'; data.size = size
    ob = bpy.data.objects.new(name, data); scene.collection.objects.link(ob); ob.location = center + Vector(xyz) * extent
    ob.rotation_euler = (center - ob.location).to_track_quat('-Z', 'Y').to_euler()
lamp('Key', (2,-3,3), 500*extent*extent, 4*extent)
lamp('Fill', (-2,-2,1), 260*extent*extent, 4*extent)
lamp('Rim', (1,2,2), 400*extent*extent, 3*extent)
cam_data=bpy.data.cameras.new('Camera'); cam=bpy.data.objects.new('Camera',cam_data);scene.collection.objects.link(cam);scene.camera=cam
cam_data.type='ORTHO';cam_data.ortho_scale=extent*1.35
for name, xyz in [('front',(0,-4,.1)),('back',(0,4,.1)),('left',(-4,0,.1)),('right',(4,0,.1))]:
    cam.location=center+Vector(xyz)*extent
    cam.rotation_euler=(center-cam.location).to_track_quat('-Z','Y').to_euler()
    scene.render.filepath=os.path.join(output_dir,name+'.png');bpy.ops.render.render(write_still=True)
