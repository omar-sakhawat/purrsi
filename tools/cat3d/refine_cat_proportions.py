"""Reversible debug-only proportions study for the image-derived Purrsi cat.

This is not a finished character. The body, fur, clothes, frames and lenses
share a textured mesh/material, so per-part PBR values and actual sculpted
cloth/fur cannot safely be claimed. Morphs and the armature are kept and the
same smooth world-space deformation is applied to shape keys and rest bones.
Visual, animation, topology and device review are required after export.
"""
import json, math, os, sys
import bpy
from mathutils import Vector
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src)
meshes=[o for o in bpy.context.scene.objects if o.type=='MESH' and o.name!='Icosphere'];rigs=[o for o in bpy.context.scene.objects if o.type=='ARMATURE']
if not meshes or len(rigs)!=1:raise RuntimeError('Expected cat meshes and one armature')
rig=rigs[0];body=max(meshes,key=lambda o:len(o.data.polygons));bpy.context.view_layer.update()
pts=[body.matrix_world@Vector(c) for c in body.bound_box];lo=Vector(tuple(min(p[i] for p in pts) for i in range(3)));hi=Vector(tuple(max(p[i] for p in pts) for i in range(3)));h=hi.z-lo.z;cx=(lo.x+hi.x)/2
if h<1e-6:raise RuntimeError('Degenerate bounds')
def smooth(a,b,x):
 t=max(0.0,min(1.0,(x-a)/(b-a)));return t*t*(3-2*t)
def deform(p):
 q=p.copy();zn=(p.z-lo.z)/h
 # Grow everything above feet progressively; target ~15% longer lower body.
 q.z += h*.095*smooth(.03,.64,zn)
 # Restrict narrowing to the actual central head. A lateral falloff protects
 # the outstretched hand and tail from unwanted compression.
 head=smooth(.65,.78,zn);lateral=1-smooth(.21,.30,abs(p.x-cx)/h)
 q.x=cx+(p.x-cx)*(1-.08*head*lateral)
 return q
report={'body_mesh':body.name,'meshes':[],'source_bounds':[list(lo),list(hi)],'height':h,'rig':rig.name,'bones':[b.name for b in rig.data.bones]}
for obj in meshes:
 mw=obj.matrix_world.copy();inv=mw.inverted();keys=obj.data.shape_keys
 if keys:
  for key in keys.key_blocks:
   for v in key.data:v.co=inv@deform(mw@v.co)
 else:
  for v in obj.data.vertices:v.co=inv@deform(mw@v.co)
 for face in obj.data.polygons:face.use_smooth=True
 obj.data.update()
 report['meshes'].append({'name':obj.name,'polygons':len(obj.data.polygons),'shape_keys':[k.name for k in keys.key_blocks] if keys else [],'uv_layers':[u.name for u in obj.data.uv_layers], 'materials':[m.name for m in obj.data.materials if m]})
# Adjust rest joints with the same mapping so weighted meshes remain attached.
bpy.ops.object.select_all(action='DESELECT');rig.select_set(True);bpy.context.view_layer.objects.active=rig
rw=rig.matrix_world.copy();ri=rw.inverted();bpy.ops.object.mode_set(mode='EDIT')
for b in rig.data.edit_bones:
 b.head=ri@deform(rw@b.head);b.tail=ri@deform(rw@b.tail)
bpy.ops.object.mode_set(mode='OBJECT')
report['images']=[{'name':i.name,'size':list(i.size),'source':i.source} for i in bpy.data.images if i.size[0]>0]
with open(os.path.join(out,'asset-report.json'),'w') as f:json.dump(report,f,indent=2)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-proportions-study.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-proportions-study.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print('EXPERIMENT_EXPORTED',len(meshes),'meshes','NO_FINAL_PBR_BAKE')
