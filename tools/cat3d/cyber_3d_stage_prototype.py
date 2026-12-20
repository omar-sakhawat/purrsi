"""Procedural CYBER *prototype* stage; render with current debug character.

Environment is exported separately as real geometry; textures and 2-D reference art
are not used. Render is evidence of a prototype, not production/Android QA.
"""
import bpy, math, os, sys, json
from mathutils import Vector

args=sys.argv[sys.argv.index('--')+1:]; source=os.path.abspath(args[0]); out=os.path.abspath(args[1]); os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT'); bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=source)
character_objects=list(bpy.context.scene.objects)
bpy.context.view_layer.update()
cat=[o for o in bpy.context.scene.objects if o.type=='MESH' and len(o.data.polygons)>100]
if not cat: raise RuntimeError('No character mesh found')
pts=[o.matrix_world @ Vector(corner) for o in cat for corner in o.bound_box]
lo=Vector([min(p[i] for p in pts) for i in range(3)]); hi=Vector([max(p[i] for p in pts) for i in range(3)])
h=hi.z-lo.z; cx=(hi.x+lo.x)/2; cy=(hi.y+lo.y)/2; z0=lo.z
if h<=0: raise RuntimeError('Empty character bounds')
print('CHARACTER_BOUNDS',list(lo),list(hi),flush=True)
# Coordinate system: model faces -Y, Z up. All dimensions are relative to cat height.
stage=[]
def mat(name, color, metal=0, rough=.4, glow=0):
 m=bpy.data.materials.new(name);m.diffuse_color=(*color,1);m.use_nodes=True;p=m.node_tree.nodes.get('Principled BSDF');p.inputs['Base Color'].default_value=(*color,1);p.inputs['Metallic'].default_value=metal;p.inputs['Roughness'].default_value=rough
 if glow: p.inputs['Emission Color'].default_value=(*color,1);p.inputs['Emission Strength'].default_value=glow
 return m
carbon=mat('Anodised graphite',(.022,.036,.055),.7,.3); floor=mat('Dark polished floor',(.018,.03,.045),.45,.3); teal=mat('Aqua light',(.025,.58,.65),.1,.3,3); orange=mat('Warm accent',(.85,.19,.045),.1,.3,2); metal=mat('Brushed titanium',(.16,.22,.24),.8,.3)
def cube(name,loc,scale,material,bevel=.012):
 bpy.ops.mesh.primitive_cube_add(size=1,location=(cx+loc[0]*h,cy+loc[1]*h,z0+loc[2]*h));o=bpy.context.object;o.name=name;o.dimensions=[x*h for x in scale];bpy.ops.object.transform_apply(location=False,rotation=False,scale=True)
 if bevel:
  mod=o.modifiers.new('Rounded machined edges','BEVEL');mod.width=bevel*h;mod.segments=3
  mod=o.modifiers.new('Weighted normals','WEIGHTED_NORMAL')
 o.data.materials.append(material);stage.append(o);return o
def bar(name,a,b,r,material):
 a=Vector((cx+a[0]*h,cy+a[1]*h,z0+a[2]*h));b=Vector((cx+b[0]*h,cy+b[1]*h,z0+b[2]*h));v=b-a
 bpy.ops.mesh.primitive_cylinder_add(vertices=16,radius=r*h,depth=v.length,location=(a+b)/2);o=bpy.context.object;o.name=name;o.rotation_euler=v.to_track_quat('Z','Y').to_euler();o.data.materials.append(material);stage.append(o)
 for p in o.data.polygons:p.use_smooth=True
cube('Floor',(0,.15,-.035),(3.6,3.1,.06),floor)
cube('Back wall',(0,.75,1.06),(3.6,.08,2.25),carbon)
# Asymmetric mechanical wall ribs, layered panels and physical emitter strips.
for side in (-1,1):
 for i in range(4):
  x=side*(.56+i*.27)
  cube('Machined wall fin', (x,.69,1.02),(.07,.13,1.91),metal,.016)
  if i in (0,2):bar('Vertical emissive inlay',(x,.61,.16),(x,.61,1.83),.008, teal if side<0 else orange)
 for j in range(4):
  z=.34+j*.34
  cube('Floating wall panel',(side*1.14,.60,z),(.55,.09,.24),carbon,.025)
  bar('Panel detail',(side*.98,.54,z-.07),(side*1.29,.54,z-.07),.005,teal if j%2==0 else metal)
# Character platform separate from model.
bpy.ops.mesh.primitive_cylinder_add(vertices=64,radius=.55*h,depth=.045*h,location=(cx,cy,z0-.025*h));p=bpy.context.object;p.name='Character plinth';p.data.materials.append(metal);stage.append(p)
# Prototype ambient motion is actual transform animation on physical 3-D
# light strips, not an animated 2-D background or a promise of final animation.
animated = [ob for ob in stage if ob.name.startswith('Vertical emissive inlay')]
if not animated: raise RuntimeError('No ambient elements to animate')
for i, ob in enumerate(animated):
    ob.animation_data_create()
    z = ob.location.z
    for frame, offset in [(1, 0.0), (16, .025 if i % 2 == 0 else -.025), (31, 0.0)]:
        ob.location.z = z + offset * h
        ob.keyframe_insert(data_path='location', frame=frame, group='Ambient')
    action = ob.animation_data.action
    action.name = 'ambient_motion_%02d' % i
    ob.animation_data.action = None
    track = ob.animation_data.nla_tracks.new(); track.name = 'ambient_motion'
    track.strips.new('ambient_motion', 1, action)
scene = bpy.context.scene; scene.frame_start = 1; scene.frame_end = 31; scene.render.fps = 10
scene.frame_set(1)
# Exports only scene geometry; character and its experimental rig remain separate.
bpy.ops.object.select_all(action='DESELECT')
for ob in stage:ob.select_set(True)
bpy.context.view_layer.objects.active=stage[0]
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cyber-stage-prototype.glb'),export_format='GLB',use_selection=True,export_animations=True,export_animation_mode='NLA_TRACKS')
# A combined review asset is kept separate from the app and release. This
# gives Filament QA one GLB with character skin and 3-D stage together.
bpy.ops.object.select_all(action='DESELECT')
for ob in stage + character_objects: ob.select_set(True)
bpy.context.view_layer.objects.active=stage[0]
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cyber-combined-experimental.glb'),export_format='GLB',use_selection=True,export_animations=True,export_animation_mode='NLA_TRACKS',export_skins=True)
scene=bpy.context.scene;scene.render.engine='CYCLES';scene.cycles.samples=24;scene.cycles.use_denoising=True;scene.render.resolution_x=720;scene.render.resolution_y=1080;scene.render.resolution_percentage=100;scene.render.image_settings.file_format='PNG';scene.world.color=(.08,.08,.08);scene.view_settings.view_transform='AgX'
def lamp(name,pos,target,color,energy,size):
 d=bpy.data.lights.new(name,'AREA');d.color=color;d.energy=energy*h*h;d.shape='DISK';d.size=size*h;o=bpy.data.objects.new(name,d);scene.collection.objects.link(o);o.location=(cx+pos[0]*h,cy+pos[1]*h,z0+pos[2]*h);o.rotation_euler=(Vector((cx+target[0]*h,cy+target[1]*h,z0+target[2]*h))-o.location).to_track_quat('-Z','Y').to_euler()
lamp('Soft key',(-1.6,-2.2,2.5),(0,0,.7),(.72,.9,1),600,1.8)
lamp('Cyan rim',(-1.2,.38,1.5),(0,0,.7),(.08,.9,1),450,1.1)
lamp('Warm rim',(1.4,.4,1.4),(0,0,.7),(1,.25,.07),500,1.1)
lamp('Front fill',(1,-2,1.3),(0,0,.7),(1,.92,.82),180,2)
camd=bpy.data.cameras.new('Review camera');cam=bpy.data.objects.new('Review camera',camd);scene.collection.objects.link(cam);scene.camera=cam;camd.type='ORTHO';camd.ortho_scale=2.30*h
for name,position in [('front',(0,-4,.67)),('angle',(-2.7,-3.5,1.0))]:
 cam.location=(cx+position[0]*h,cy+position[1]*h,z0+position[2]*h);cam.rotation_euler=(Vector((cx,cy,z0+.53*h))-cam.location).to_track_quat('-Z','Y').to_euler();scene.render.filepath=os.path.join(out,name+'.png');bpy.ops.render.render(write_still=True)
# Short low-resolution actual rendered scene animation for honest review.
cam.location=(cx,cy-4*h,z0+.67*h)
cam.rotation_euler=(Vector((cx,cy,z0+.53*h))-cam.location).to_track_quat('-Z','Y').to_euler()
scene.render.resolution_x=360; scene.render.resolution_y=540
scene.cycles.samples=4
scene.render.image_settings.file_format='PNG'
frames=os.path.join(out,'frames'); os.makedirs(frames,exist_ok=True)
for frame in range(1,32,3):
 scene.frame_set(frame); scene.render.filepath=os.path.join(frames,'%04d.png'%frame); bpy.ops.render.render(write_still=True)
with open(os.path.join(out,'report.json'),'w') as f: json.dump({'status':'prototype','environment':'separate 3D glb; combined GLB is an experimental QA asset','rendered_angles':['front','angle'],'character':'existing experimental debug asset; no new motion','android_tested':False,'theme':'CYBER only','object_count':len(stage),'environment_motion':'animated 3D light strips, loop 31 frames','character_motion':'no new character animation'},f,indent=2)
