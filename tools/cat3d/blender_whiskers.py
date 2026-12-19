"""Add thin, separately skinned experimental whiskers to reference-derived cat.

The 2D-to-3D source has no independently modeled facial features. These curves
are a reversible approximation, not a full facial rig or final character.
"""
import math,os,sys,bpy
from mathutils import Vector
source,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=source)
cat=max([o for o in bpy.context.scene.objects if o.type=='MESH'],key=lambda o:len(o.data.polygons));rigs=[o for o in bpy.context.scene.objects if o.type=='ARMATURE']
if len(rigs)!=1 or 'Head' not in rigs[0].data.bones:raise RuntimeError('Expected cat head rig')
rig=rigs[0];bpy.context.view_layer.update()
points=[cat.matrix_world@Vector(c) for c in cat.bound_box];lo=Vector(tuple(min(v[i] for v in points) for i in range(3)));hi=Vector(tuple(max(v[i] for v in points) for i in range(3)));h=hi.z-lo.z;cx=(lo.x+hi.x)/2
inv=cat.matrix_world.inverted();direction=(inv.to_3x3()@Vector((0,1,0))).normalized()
def muzzle(x,z):
 origin=Vector((x,lo.y-h,z));hit,pos,normal,index=cat.ray_cast(inv@origin,direction)
 if not hit:raise RuntimeError('Could not find muzzle surface')
 return cat.matrix_world@pos
mat=bpy.data.materials.new('Whiskers | soft grey ivory');mat.diffuse_color=(.42,.43,.41,1);mat.use_nodes=True
node=mat.node_tree.nodes.get('Principled BSDF');node.inputs['Base Color'].default_value=(.42,.43,.41,1);node.inputs['Roughness'].default_value=.7
for side in [-1,1]:
 for i in range(3):
  # Base at the outside of the muzzle. Curve away gently and taper at the tip.
  z=lo.z+h*(.72-(i*.007));x=cx+side*h*.078;base=muzzle(x,z);base.y-=h*.005
  curve=bpy.data.curves.new('Whisker curve','CURVE');curve.dimensions='3D';curve.resolution_u=8;curve.bevel_depth=h*.00065;curve.bevel_resolution=1;curve.resolution_u=8
  spline=curve.splines.new('BEZIER');spline.bezier_points.add(2)
  for p,dx,dz,radius in zip(spline.bezier_points,[0,.077,.17],[0,(1-i)*.012,(1-i)*.026],[1,.75,.18]):
   p.co=base+Vector((side*h*dx,-h*dx*.16,h*dz));p.handle_left_type='AUTO';p.handle_right_type='AUTO';p.radius=radius
  obj=bpy.data.objects.new('Whisker %s %d'%('L' if side<0 else 'R',i),curve);bpy.context.collection.objects.link(obj);obj.data.materials.append(mat)
  bpy.ops.object.select_all(action='DESELECT');obj.select_set(True);bpy.context.view_layer.objects.active=obj;bpy.ops.object.convert(target='MESH');obj=bpy.context.object
  group=obj.vertex_groups.new(name='Head');group.add(list(range(len(obj.data.vertices))),1.0,'REPLACE');mod=obj.modifiers.new('Head motion','ARMATURE');mod.object=rig
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-whisker-experiment.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-whisker-experiment.glb'),export_format='GLB',export_animations=True,export_skins=True)
print('WHISKERS created six, bound to Head bone')
