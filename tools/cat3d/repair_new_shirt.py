"""Experimental UV-space shirt-logo repaint for the new mascot.

Keeps the original mesh, UVs, armature, skinning and animation. The mistaken
image-derived chest mark is covered with a feathered dark ink patch and a
simple procedural paw, rasterized onto a copied atlas using existing UVs. This
is not a sculpt, full PBR bake, or final artwork. Multi-view and Android review
are essential; UV overlap, geometry relief and seams can introduce artifacts.
"""
import os,sys,json,math,bpy
import numpy as np
from mathutils import Vector
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src)
body=max((o for o in bpy.context.scene.objects if o.type=='MESH'),key=lambda o:len(o.data.polygons));bpy.context.view_layer.update()
if not body.data.uv_layers.active or len(body.data.materials)!=1:raise RuntimeError('Unexpected mascot layout')
pts=[body.matrix_world@v.co for v in body.data.vertices];lo=Vector([min(p[i] for p in pts) for i in range(3)]);hi=Vector([max(p[i] for p in pts) for i in range(3)]);h=hi.z-lo.z;cx=(lo.x+hi.x)/2-h*.022;cz=lo.z+h*.535
original=body.data.materials[0];material=original.copy();material.name='EXPERIMENT | repaired shirt atlas';nodes=material.node_tree.nodes;bsdf=next(n for n in nodes if n.type=='BSDF_PRINCIPLED');links=bsdf.inputs['Base Color'].links
if len(links)!=1 or links[0].from_node.type!='TEX_IMAGE':raise RuntimeError('Unexpected atlas material')
node=links[0].from_node;image=node.image.copy();image.name='EXPERIMENT | shirt repaint atlas';node.image=image
w,hh=image.size
if min(w,hh)<1024:raise RuntimeError('Unexpected atlas size')
p=np.empty(len(image.pixels),dtype=np.float32);image.pixels.foreach_get(p);p=p.reshape((hh,w,4));uv=body.data.uv_layers.active.data
body.data.materials.append(material);slot=len(body.data.materials)-1;normalmat=body.matrix_world.to_3x3().inverted().transposed();faces=0;painted=0
# Paint at the original texel resolution. Blend to existing colour toward the
# outside, and place a paw made of 4 soft ellipses plus a broad centre pad.
def softedge(v):
 t=np.clip(v,0,1);return t*t*(3-2*t)
for face in body.data.polygons:
 center=body.matrix_world@face.center;dx=(center.x-cx)/h;dz=(center.z-cz)/h;normal=(normalmat@face.normal).normalized()
 if abs(dx)>.075 or abs(dz)>.10 or normal.y>-.22 or len(face.loop_indices)!=3:continue
 loops=list(face.loop_indices);uvs=np.array([[uv[i].uv.x*(w-1),uv[i].uv.y*(hh-1)] for i in loops]);coords=np.array([[pts[body.data.loops[i].vertex_index].x,pts[body.data.loops[i].vertex_index].z] for i in loops])
 x0=max(0,int(np.floor(uvs[:,0].min())));x1=min(w-1,int(np.ceil(uvs[:,0].max())));y0=max(0,int(np.floor(uvs[:,1].min())));y1=min(hh-1,int(np.ceil(uvs[:,1].max())))
 if x1<x0 or y1<y0 or (x1-x0)*(y1-y0)>w*hh*.05:continue
 a,b,c=uvs;den=(b[1]-c[1])*(a[0]-c[0])+(c[0]-b[0])*(a[1]-c[1])
 if abs(den)<1e-8:continue
 X,Y=np.meshgrid(np.arange(x0,x1+1)+.5,np.arange(y0,y1+1)+.5);u=((b[1]-c[1])*(X-c[0])+(c[0]-b[0])*(Y-c[1]))/den;v=((c[1]-a[1])*(X-c[0])+(a[0]-c[0])*(Y-c[1]))/den;t=1-u-v;inside=(u>=-.001)&(v>=-.001)&(t>=-.001)
 xx=(u*coords[0,0]+v*coords[1,0]+t*coords[2,0]-cx)/h;zz=(u*coords[0,1]+v*coords[1,1]+t*coords[2,1]-cz)/h
 # Cosine-like feather avoids a hard rectangular material boundary.
 patch=softedge((.067-np.abs(xx))/.016)*softedge((.091-np.abs(zz))/.018)*inside
 if not np.any(patch>.001):continue
 # Elliptic paw, sized and placed in normalized model coordinates.
 def ellipse(x,z,rx,rz):return softedge((1-np.sqrt(((xx-x)/rx)**2+((zz-z)/rz)**2))/.18)
 paw=ellipse(0,-.021,.030,.024)
 for x,z in [(-.036,.014),(-.013,.031),(.013,.031),(.036,.014)]:paw=np.maximum(paw,ellipse(x,z,.009,.014))
 paw*=patch
 region=p[y0:y1+1,x0:x1+1,:3];dark=np.array([.035,.038,.041],dtype=np.float32);ivory=np.array([.54,.54,.51],dtype=np.float32)
 region[:]=region*(1-patch[:,:,None])+dark*patch[:,:,None];region[:]=region*(1-paw[:,:,None])+ivory*paw[:,:,None]
 face.material_index=slot;faces+=1;painted+=int(np.count_nonzero(patch>.01))
if faces<20 or painted<50:raise RuntimeError('Insufficient shirt paint coverage')
image.pixels.foreach_set(p.ravel());image.filepath_raw=os.path.join(out,'shirt-atlas.png');image.file_format='PNG';image.save();image.pack()
report={'method':'procedural feathered UV-space repaint over generated shirt','painted_faces':faces,'pixel_samples':painted,'atlas_size':[w,hh],'limitations':'Experimental approximation; check UV overlap, raised original logo, patch seams and animation on Android.'}
with open(os.path.join(out,'shirt-report.json'),'w') as f:json.dump(report,f,indent=2)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-repainted-shirt.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-repainted-shirt.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print('SHIRT_REPORT',json.dumps(report))
