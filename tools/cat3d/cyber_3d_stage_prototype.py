"""Procedural CYBER *prototype* stage v2; render with current debug character.

Rich layered environment exported as real geometry: neon floor grid, glowing
wall emblem, holographic panels, floating light cubes, halo ring and light
towers. Textures and 2-D reference art are not used. Render is evidence of a
prototype, not production/Android QA.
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
stage=[]; animated=[]
def mat(name, color, metal=0, rough=.4, glow=0):
 m=bpy.data.materials.new(name);m.diffuse_color=(*color,1);m.use_nodes=True;p=m.node_tree.nodes.get('Principled BSDF');p.inputs['Base Color'].default_value=(*color,1);p.inputs['Metallic'].default_value=metal;p.inputs['Roughness'].default_value=rough
 if glow: p.inputs['Emission Color'].default_value=(*color,1);p.inputs['Emission Strength'].default_value=glow
 return m
carbon=mat('Anodised graphite',(.022,.036,.055),.7,.3); floor=mat('Dark polished floor',(.012,.022,.036),.55,.22)
teal=mat('Aqua light',(.025,.58,.65),.1,.3,2.2); magenta=mat('Magenta light',(.92,.07,.52),.1,.3,2.2); violet=mat('Violet light',(.42,.12,.95),.1,.3,1.9)
metal=mat('Brushed titanium',(.16,.22,.24),.85,.28); glass=mat('Holo glass',(.10,.16,.24),.6,.12,0); ember=mat('Ember accent',(.95,.32,.08),.1,.3,1.6)
def cube(name,loc,scale,material,bevel=.012,rot=None):
 bpy.ops.mesh.primitive_cube_add(size=1,location=(cx+loc[0]*h,cy+loc[1]*h,z0+loc[2]*h));o=bpy.context.object;o.name=name;o.dimensions=[x*h for x in scale]
 if rot: o.rotation_euler=[math.radians(a) for a in rot]
 bpy.ops.object.transform_apply(location=False,rotation=False,scale=True)
 if bevel:
  mod=o.modifiers.new('Rounded machined edges','BEVEL');mod.width=bevel*h;mod.segments=3
  mod=o.modifiers.new('Weighted normals','WEIGHTED_NORMAL')
 o.data.materials.append(material);stage.append(o);return o
def bar(name,a,b,r,material):
 a=Vector((cx+a[0]*h,cy+a[1]*h,z0+a[2]*h));b=Vector((cx+b[0]*h,cy+b[1]*h,z0+b[2]*h));v=b-a
 bpy.ops.mesh.primitive_cylinder_add(vertices=16,radius=r*h,depth=v.length,location=(a+b)/2);o=bpy.context.object;o.name=name;o.rotation_euler=v.to_track_quat('Z','Y').to_euler();o.data.materials.append(material);stage.append(o)
 for p in o.data.polygons:p.use_smooth=True
 return o
def torus(name,loc,major,minor,material,rot=(0,0,0)):
 bpy.ops.mesh.primitive_torus_add(major_radius=major*h,minor_radius=minor*h,major_segments=48,minor_segments=12,location=(cx+loc[0]*h,cy+loc[1]*h,z0+loc[2]*h));o=bpy.context.object;o.name=name;o.rotation_euler=[math.radians(a) for a in rot];o.data.materials.append(material);stage.append(o)
 for p in o.data.polygons:p.use_smooth=True
 return o
def loop_move(ob, path, base, delta, axis_index=None):
 """Transform loop over frames 1..31 that returns to its start."""
 ob.animation_data_create();attr=ob.location if path=='location' else ob.rotation_euler
 for frame, k in [(1,0.0),(16,1.0),(31,0.0)]:
  if axis_index is None:
   for i in range(3): attr[i]=base[i]+delta[i]*k
  else:
   attr[axis_index]=base[axis_index]+delta[axis_index]*k
  ob.keyframe_insert(data_path=path, frame=frame, group='Ambient')
 action=ob.animation_data.action;action.name='ambient_motion_%02d'%len(animated);ob.animation_data.action=None
 track=ob.animation_data.nla_tracks.new();track.name='ambient_motion';track.strips.new('ambient_motion',1,action)
 animated.append(ob)
# --- architecture: floor, neon grid, layered back wall -------------------
cube('Floor',(0,-.35,-.035),(3.9,5.9,.06),floor)
cube('Stage apron',(0,-.35,-.52),(3.92,5.92,.92),carbon,.02)
bar('Apron neon edge',(-1.96,-3.32,-.028),(1.96,-3.32,-.028),.014,teal)
for _q,_zq in enumerate((-.26,-.54,-.82)):
 bar('Apron light line',(-1.9,-3.325,_zq),(1.9,-3.325,_zq),.013,(teal,magenta,violet)[_q])
for i in range(-7,8):
 x=i*.22
 if abs(x)<1.75:
  bar('Floor grid line X',(x,-2.95,.004),(x,1.65,.004),.006, teal if i%3 else magenta)
for j in range(-13,8):
 y=j*.22-.25
 if -2.95<y<1.7:
  bar('Floor grid line Y',(-1.78,y,.004),(1.78,y,.004),.005, violet if j%4==0 else teal)
cube('Back wall',(0,.82,1.15),(3.9,.08,2.45),carbon)
cube('Far wall left',(-2.35,1.5,1.2),(.08,1.6,2.5),carbon,.02,rot=(0,0,24))
cube('Far wall right',(2.35,1.5,1.2),(.08,1.6,2.5),carbon,.02,rot=(0,0,-24))
# Asymmetric mechanical wall ribs with emissive inlays and LED chips.
for side in (-1,1):
 for i in range(4):
  x=side*(.56+i*.27)
  cube('Machined wall fin',(x,.74,1.08),(.075,.14,2.02),metal,.016)
  if i in (0,2):
   ob=bar('Vertical emissive inlay',(x,.645,.14),(x,.645,1.94),.009, teal if side<0 else magenta)
   loop_move(ob,'location',(ob.location.x,ob.location.y,ob.location.z),(0,0,.028 if side<0 else -.028))
  else:
   for k in range(6):
    cube('Wall LED chip',(x,.655,.32+k*.29),(.045,.02,.028),violet if (k+i)%2 else ember,.006)
 for j in range(5):
  z=.28+j*.36
  cube('Floating wall panel',(side*1.22,.64,z),(.58,.1,.26),carbon,.028)
  bar('Panel light edge',(side*.96,.575,z+.095),(side*1.47,.575,z+.095),.006,teal if j%2==0 else magenta)
  bar('Panel data line',(side*1.02,.575,z-.08),(side*1.38,.575,z-.08),.004,metal)
# --- glowing wall emblem behind the character ---------------------------
torus('Wall emblem outer',(0,.745,1.22),.46,.028,teal,rot=(90,0,0))
torus('Wall emblem inner',(0,.745,1.22),.34,.016,magenta,rot=(90,0,0))
for ang in (0,90,180,270):
 a=math.radians(ang)
 ob=bar('Emblem spoke',(0+math.cos(a)*.20,.745,1.22+math.sin(a)*.20),(0+math.cos(a)*.44,.745,1.22+math.sin(a)*.44),.012,violet)
# --- light towers flanking the stage ------------------------------------
for side in (-1,1):
 cube('Light tower body',(side*1.86,-.15,1.0),(.20,.20,2.15),carbon,.03)
 bar('Light tower core',(side*1.86,-.15,.10),(side*1.86,-.15,1.98),.05, teal if side<0 else magenta)
 cube('Light tower cap',(side*1.86,-.15,2.14),(.28,.28,.12),metal,.03)
# --- floating holographic screens with real bobbing motion --------------
for i,(hx,hy,hz,ry,col) in enumerate([(-1.05,-.28,1.62,-16,teal),(-.72,-.52,1.15,-24,magenta),(.95,-.30,1.70,14,violet),(1.18,-.55,1.12,22,teal)]):
 p=cube('Holographic screen',(hx,hy,hz),(.34,.012,.22),glass,.01,rot=(8,ry,0))
 for dz in (-.125,.125):
  b=bar('Holo frame',(hx-.16,hy-.012,hz+dz),(hx+.16,hy-.012,hz+dz),.007,col)
  loop_move(b,'location',(b.location.x,b.location.y,b.location.z),(0,0,.022*((-1)**i)))
 for k in range(3):
  cube('Holo glyph',(hx-.10+k*.10,hy-.018,hz+.02*k-.05),(.055,.006,.018),col,.003,rot=(8,ry,0))
 loop_move(p,'location',(p.location.x,p.location.y,p.location.z),(0,0,-.022*((-1)**i)))
# --- halo ring above the stage with spokes (visible rotation) -----------
ring=torus('Halo ring',(0,.30,1.90),.74,.030,violet)
spokes=[]
for ang in (0,90,180,270):
 a=math.radians(ang)
 spokes.append(cube('Halo spoke',(math.cos(a)*.66,.30,1.90+math.sin(a)*.66),(.14,.05,.05),teal,.008,rot=(0,-ang,0)))
# rotate halo and spokes together: parent-free keyframe each for a 90 degree loop
for ob in [ring]+spokes:
 ob.animation_data_create()
 base=tuple(ob.rotation_euler)
 for frame,k in [(1,0.0),(31,1.0)]:
  ob.rotation_euler=(base[0],base[1],base[2]+math.radians(90)*k)
  ob.keyframe_insert(data_path='rotation_euler',frame=frame,group='Ambient')
 action=ob.animation_data.action;action.name='ambient_motion_%02d'%len(animated);ob.animation_data.action=None
 track=ob.animation_data.nla_tracks.new();track.name='ambient_motion';track.strips.new('ambient_motion',1,action)
 animated.append(ob)
# --- drifting light cubes and sliding wall rails ------------------------
for i,(fx,fy,fz) in enumerate([(-1.5,-.9,.9),(-.9,-1.1,1.5),(-.35,-1.25,.62),(.42,-1.2,.98),(1.02,-1.05,1.42),(1.52,-.88,.72),(-1.28,-.72,1.95),(1.30,-.70,1.88)]):
 col=(teal,magenta,violet,ember)[i%4]
 c=cube('Floating light cube',(fx,fy,fz),(.085,.085,.085),col,.012,rot=(12*i,20*i,8*i))
 loop_move(c,'location',(c.location.x,c.location.y,c.location.z),(0,0,.05 if i%2==0 else -.05))
for j,z in enumerate((.52,1.02,1.52)):
 for side in (-1,1):
  r=bar('Sliding wall rail',(side*.28,.70,z),(side*1.52,.70,z),.010, magenta if j==1 else teal)
  loop_move(r,'location',(r.location.x,r.location.y,r.location.z),(side*.075,0,0))
# --- character platform with glowing floor ring -------------------------
bpy.ops.mesh.primitive_cylinder_add(vertices=64,radius=.55*h,depth=.045*h,location=(cx,cy,z0-.025*h));p=bpy.context.object;p.name='Character plinth';p.data.materials.append(metal);stage.append(p)
torus('Plinth light ring',(0,.0,.006),.62,.014,teal)
# Prototype ambient motion is actual transform animation on physical 3-D
# elements, not an animated 2-D background or a promise of final animation.
if not animated: raise RuntimeError('No ambient elements to animate')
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
scene=bpy.context.scene;scene.render.engine='CYCLES';scene.cycles.samples=24;scene.cycles.use_denoising=True;scene.render.resolution_x=720;scene.render.resolution_y=1080;scene.render.resolution_percentage=100;scene.render.image_settings.file_format='PNG';scene.world.color=(.035,.035,.055);scene.view_settings.view_transform='AgX'
def lamp(name,pos,target,color,energy,size):
 d=bpy.data.lights.new(name,'AREA');d.color=color;d.energy=energy*h*h;d.shape='DISK';d.size=size*h;o=bpy.data.objects.new(name,d);scene.collection.objects.link(o);o.location=(cx+pos[0]*h,cy+pos[1]*h,z0+pos[2]*h);o.rotation_euler=(Vector((cx+target[0]*h,cy+target[1]*h,z0+target[2]*h))-o.location).to_track_quat('-Z','Y').to_euler()
lamp('Soft key',(-1.6,-2.2,2.5),(0,0,.7),(.72,.9,1),360,1.8)
lamp('Cyan rim',(-1.2,.38,1.5),(0,0,.7),(.08,.9,1),330,1.1)
lamp('Warm rim',(1.4,.4,1.4),(0,0,.7),(1,.25,.07),340,1.1)
lamp('Front fill',(1,-2,1.3),(0,0,.7),(1,.92,.82),70,2)
camd=bpy.data.cameras.new('Review camera');cam=bpy.data.objects.new('Review camera',camd);scene.collection.objects.link(cam);scene.camera=cam;camd.type='ORTHO';camd.ortho_scale=2.42*h
for name,position in [('front',(0,-4,.78)),('angle',(-2.85,-3.6,1.12))]:
 cam.location=(cx+position[0]*h,cy+position[1]*h,z0+position[2]*h);cam.rotation_euler=(Vector((cx,cy,z0+.62*h))-cam.location).to_track_quat('-Z','Y').to_euler();scene.render.filepath=os.path.join(out,name+'.png');bpy.ops.render.render(write_still=True)
# Short low-resolution actual rendered scene animation for honest review.
cam.location=(cx,cy-4*h,z0+.78*h)
cam.rotation_euler=(Vector((cx,cy,z0+.62*h))-cam.location).to_track_quat('-Z','Y').to_euler()
scene.render.resolution_x=360; scene.render.resolution_y=540
scene.cycles.samples=4
scene.render.image_settings.file_format='PNG'
frames=os.path.join(out,'frames'); os.makedirs(frames,exist_ok=True)
for frame in range(1,32,3):
 scene.frame_set(frame); scene.render.filepath=os.path.join(frames,'%04d.png'%frame); bpy.ops.render.render(write_still=True)
with open(os.path.join(out,'report.json'),'w') as f: json.dump({'status':'prototype','environment':'separate 3D glb; combined GLB is an experimental QA asset','rendered_angles':['front','angle'],'character':'existing experimental debug asset; no new motion','android_tested':False,'theme':'CYBER only','object_count':len(stage),'animated_objects':len(animated),'environment_motion':'animated 3-D neon rails, holograms, halo ring, drifting light cubes, loop 31 frames','character_motion':'no new character animation'},f,indent=2)
