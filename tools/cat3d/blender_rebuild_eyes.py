"""Prototype independent eyes under experimentally separated image-derived lenses.

Mesh holes, eye proportions and blink require visual testing. Debug only.
"""
import os,sys,bpy
from mathutils import Vector
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src)
cat=max([o for o in bpy.context.scene.objects if o.type=='MESH'],key=lambda o:len(o.data.polygons));rig=next(o for o in bpy.context.scene.objects if o.type=='ARMATURE');glasses=bpy.data.objects.get('Sunglasses')
if not glasses:raise RuntimeError('Experimental separate lenses missing')
bpy.context.view_layer.update();pts=[cat.matrix_world@Vector(c) for c in cat.bound_box];lo=Vector(tuple(min(v[i] for v in pts) for i in range(3)));hi=Vector(tuple(max(v[i] for v in pts) for i in range(3)));h=hi.z-lo.z;cx=(lo.x+hi.x)/2
inv=glasses.matrix_world.inverted();direction=(inv.to_3x3()@Vector((0,1,0))).normalized()
def lens_depth(x,z):
 hit,loc,normal,index=glasses.ray_cast(inv@Vector((x,lo.y-h,z)),direction)
 if not hit:raise RuntimeError('Cannot find separate lens at centre')
 return (glasses.matrix_world@loc).y
def material(name,color,rough):
 m=bpy.data.materials.new(name);m.use_nodes=True;m.diffuse_color=(*color,1);n=m.node_tree.nodes.get('Principled BSDF');n.inputs['Base Color'].default_value=(*color,1);n.inputs['Roughness'].default_value=rough;return m
white=material('Eye whites',(.20,.21,.18),.52);iris=material('Iris amber green',(.16,.20,.07),.35);pupil=material('Eye pupil',(.012,.015,.008),.22)
def eye_piece(name,x,y,z,sx,sy,sz,mat):
 bpy.ops.mesh.primitive_uv_sphere_add(segments=24,ring_count=12,location=(x,y,z));o=bpy.context.object;o.name=name;o.scale=(h*sx,h*sy,h*sz);bpy.ops.object.transform_apply(location=False,rotation=False,scale=True)
 o.data.materials.append(mat)
 for f in o.data.polygons:f.use_smooth=True
 o.shape_key_add(name='Basis');key=o.shape_key_add(name='blink')
 for p in key.data:p.co.z*=.08
 group=o.vertex_groups.new(name='Head');group.add(list(range(len(o.data.vertices))),1,'REPLACE');mod=o.modifiers.new('Head motion','ARMATURE');mod.object=rig
 for frame,value in [(1,0),(4,1),(8,0)]:key.value=value;key.keyframe_insert('value',frame=frame)
 action=o.data.shape_keys.animation_data.action;action.name='blink_'+name;o.data.shape_keys.animation_data.action=None
 track=o.data.shape_keys.animation_data.nla_tracks.new();track.name='blink';track.strips.new('blink',1,action)
 return o
for side in (-1,1):
 x=cx+side*h*.10;z=lo.z+h*.80;y=lens_depth(x,z)
 eye_piece('Eye '+str(side),x,y+h*.032,z,.039,.010,.023,white)
 eye_piece('Iris '+str(side),x,y+h*.017,z,.021,.006,.020,iris)
 eye_piece('Pupil '+str(side),x,y+h*.009,z,.006,.003,.016,pupil)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-independent-eyes.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-independent-eyes.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print('Experimental eyes exported; verify hidden-lens render and blink playback')
