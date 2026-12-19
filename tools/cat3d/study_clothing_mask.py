"""Diagnostic jacket face selection for a future independently authored material.

Reversible coarse spatial + UV-colour selection. It is deliberately bright in
render and must NOT be shipped: visual review must identify false positives and
false negatives before using it to author or bake any leather material.
"""
import os,sys,json,bpy
import numpy as np
from mathutils import Vector
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src)
body=max((o for o in bpy.context.scene.objects if o.type=='MESH'),key=lambda o:len(o.data.polygons));bpy.context.view_layer.update()
pts=[body.matrix_world@Vector(c) for c in body.bound_box];lo=Vector([min(p[i] for p in pts) for i in range(3)]);hi=Vector([max(p[i] for p in pts) for i in range(3)]);h=hi.z-lo.z;cx=(lo.x+hi.x)/2
if h<=0 or not body.data.uv_layers.active:raise RuntimeError('Missing bounds or UV')
mat=body.data.materials[0];node=next(n for n in mat.node_tree.nodes if n.type=='BSDF_PRINCIPLED');links=node.inputs['Base Color'].links
if len(links)!=1 or links[0].from_node.type!='TEX_IMAGE':raise RuntimeError('Atlas not found')
img=links[0].from_node.image;w,hh=img.size
pixels=np.empty(len(img.pixels),dtype=np.float32);img.pixels.foreach_get(pixels);pixels=pixels.reshape((hh,w,4));uv=body.data.uv_layers.active.data
m=bpy.data.materials.new('DIAGNOSTIC ONLY - candidate jacket faces');m.diffuse_color=(0.05,0.8,0.8,1);m.use_nodes=True;b=m.node_tree.nodes.get('Principled BSDF');b.inputs['Base Color'].default_value=(.02,.8,.8,1);b.inputs['Roughness'].default_value=.8
body.data.materials.append(m);idx=len(body.data.materials)-1;chosen=[]
for face in body.data.polygons:
 center=body.matrix_world@face.center;z=(center.z-lo.z)/h;x=abs(center.x-cx)/h
 # Restrict to the jacket-height band and sides, leaving central shirt alone.
 # Atlas values alone cannot identify materials; colour is an additional guard.
 uvs=[uv[i].uv for i in face.loop_indices];u=sum(t.x for t in uvs)/len(uvs)%1;v=sum(t.y for t in uvs)/len(uvs)%1
 rgb=pixels[min(hh-1,int(v*hh)),min(w-1,int(u*w)),:3]
 if .36<z<.625 and x<.27 and not (center.y>.07 and x>.19) and (center.y>0.005 or x>.060) and float(max(rgb))<.12:
  chosen.append(face.index)
# Majority denoising over actual mesh edge adjacency reduces the large number
# of isolated triangular speckles. This still is not semantic segmentation.
edge_faces={}
for face in body.data.polygons:
 for edge in face.edge_keys:edge_faces.setdefault(tuple(sorted(edge)),[]).append(face.index)
neighbors=[set() for _ in body.data.polygons]
for faces in edge_faces.values():
 if len(faces)==2:
  a,c=faces;neighbors[a].add(c);neighbors[c].add(a)
selected=set(chosen)
for iteration in range(2):
 updated=set()
 for face in body.data.polygons:
  i=face.index; ns=neighbors[i]; votes=sum(j in selected for j in ns)
  if i in selected and (not ns or votes>=1):updated.add(i)
  elif i not in selected and len(ns)>=2 and votes>=2:updated.add(i)
 selected=updated
chosen=sorted(selected)
for i in chosen:body.data.polygons[i].material_index=idx
report={'method':'diagnostic front/back spatial band plus dark atlas sample and adjacency majority; not semantic segmentation','mesh':body.name,'selected_faces':len(chosen),'total_faces':len(body.data.polygons),'fraction':len(chosen)/len(body.data.polygons),'height':h,'bounds':[list(lo),list(hi)],'warning':'Cyan overlay is a mask visualization, not final material; inspect all angles for misses and false positives.'}
if len(chosen)<20:raise RuntimeError('Diagnostic mask nearly empty')
with open(os.path.join(out,'mask-report.json'),'w') as f:json.dump(report,f,indent=2)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-mask-diagnostic.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-mask-diagnostic.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print('MASK_REPORT',json.dumps(report))

# A reversible roughness-only leather trial using the very same imperfect
# polygon selection. Base color remains the original atlas; this is not a
# semantic bake, no normal map or new leather colour is claimed.
leather=mat.copy();leather.name='EXPERIMENT | CC0 leather roughness, imperfect mask';body.data.materials[idx]=leather
bsdf=next(n for n in leather.node_tree.nodes if n.type=='BSDF_PRINCIPLED')
for link in list(bsdf.inputs['Roughness'].links):leather.node_tree.links.remove(link)
for link in list(bsdf.inputs['Metallic'].links):leather.node_tree.links.remove(link)
bsdf.inputs['Metallic'].default_value=0.0
rough_path=os.path.join(os.path.dirname(os.path.abspath(__file__)),'materials','Leather026_1K-JPG_Roughness.jpg')
rough_source=bpy.data.images.load(rough_path,check_existing=True);rough_source.colorspace_settings.name='Non-Color'
# The raw source made the jacket excessively glossy. Lift its roughness in
# linear data space, preserving its measured small-scale variation.
rp=np.empty(len(rough_source.pixels),dtype=np.float32);rough_source.pixels.foreach_get(rp);rp=rp.reshape((-1,4));rp[:,:3]=.48+.52*rp[:,:3]
rough_img=bpy.data.images.new('Leather026 adjusted roughness study',width=rough_source.size[0],height=rough_source.size[1],alpha=True);rough_img.colorspace_settings.name='Non-Color';rough_img.pixels.foreach_set(rp.ravel());rough_img.filepath_raw=os.path.join(out,'leather-adjusted-roughness.png');rough_img.file_format='PNG';rough_img.save();rough_img.pack()
tex=leather.node_tree.nodes.new('ShaderNodeTexImage');tex.image=rough_img;tex.label='ambientCG Leather026 adjusted roughness CC0 1.0'
leather.node_tree.links.new(tex.outputs['Color'],bsdf.inputs['Roughness'])
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-leather-roughness-study.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-leather-roughness-study.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print('LEATHER_TRIAL_EXPORTED: atlas base colour + independently textured roughness on imperfect mask only')
