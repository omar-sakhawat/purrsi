"""Experimental teal pocket accents on image-retextured cat atlas.

The image-to-material result lost the teal pockets. This paints a feathered
UV-space approximation, not an actual material split. UV sharing and geometric
selection can affect other regions. Compare all views; do not release unreviewed.
"""
import bpy,os,sys,json,numpy as np
from mathutils import Vector
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src)
body=max((o for o in bpy.context.scene.objects if o.type=='MESH'),key=lambda o:len(o.data.polygons));bpy.context.view_layer.update()
if len(body.data.materials)!=1 or not body.data.uv_layers.active:raise RuntimeError('Unexpected material or UV')
pts=[body.matrix_world@v.co for v in body.data.vertices];lo=Vector([min(p[i] for p in pts) for i in range(3)]);hi=Vector([max(p[i] for p in pts) for i in range(3)]);h=hi.z-lo.z;cx=(lo.x+hi.x)/2-h*.022
# Isolate candidate faces in a duplicate material and image. Shared UV coordinates
# can then no longer recolour faces that retain the original material.
original=body.data.materials[0];mat=original.copy();mat.name='Experimental pocket accents';body.data.materials.append(mat)
bs=next(n for n in mat.node_tree.nodes if n.type=='BSDF_PRINCIPLED');link=bs.inputs['Base Color'].links
if len(link)!=1 or link[0].from_node.type!='TEX_IMAGE':raise RuntimeError('Unexpected atlas')
texture=link[0].from_node;img=texture.image.copy();texture.image=img;w,hh=img.size;uv=body.data.uv_layers.active.data;mask=np.zeros((hh,w),dtype=np.float32);faces=0
for face in body.data.polygons:
 if len(face.loop_indices)!=3:continue
 p=body.matrix_world@face.center;xx=(p.x-cx)/h;zz=(p.z-lo.z)/h
 normal=(body.matrix_world.to_3x3() @ face.normal).normalized()
 if not (.35<zz<.55 and .085<abs(xx)<.205 and p.y<-.04*h and normal.y<-.35):continue
 loops=list(face.loop_indices);uvs=np.array([[uv[i].uv.x*(w-1),uv[i].uv.y*(hh-1)] for i in loops]);world=np.array([[(pts[body.data.loops[i].vertex_index].x-cx)/h,(pts[body.data.loops[i].vertex_index].z-lo.z)/h] for i in loops])
 x0=max(0,int(np.floor(uvs[:,0].min())));x1=min(w-1,int(np.ceil(uvs[:,0].max())));y0=max(0,int(np.floor(uvs[:,1].min())));y1=min(hh-1,int(np.ceil(uvs[:,1].max())))
 if x1<x0 or y1<y0 or (x1-x0)*(y1-y0)>w*hh*.025:continue
 a,b,c=uvs;den=(b[1]-c[1])*(a[0]-c[0])+(c[0]-b[0])*(a[1]-c[1])
 if abs(den)<1e-8:continue
 X,Y=np.meshgrid(np.arange(x0,x1+1)+.5,np.arange(y0,y1+1)+.5);u=((b[1]-c[1])*(X-c[0])+(c[0]-b[0])*(Y-c[1]))/den;v=((c[1]-a[1])*(X-c[0])+(a[0]-c[0])*(Y-c[1]))/den;t=1-u-v;inside=(u>=-.01)&(v>=-.01)&(t>=-.01)
 x=u*world[0,0]+v*world[1,0]+t*world[2,0];z=u*world[0,1]+v*world[1,1]+t*world[2,1]
 # Pockets are tall, slanted narrow ovals on either side of shirt.
 xmid=np.where(x<0,-.139,.139);shear=np.where(x<0,-.20,.20)*(z-.435);r=np.sqrt(((x-xmid-shear)/.026)**2+((z-.435)/.061)**2)
 weight=np.clip((1-r)/.28,0,1);weight=weight*weight*(3-2*weight)*inside;roi=mask[y0:y1+1,x0:x1+1];roi[:]=np.maximum(roi,weight)
 if np.max(weight)>.05:
  face.material_index=1;faces+=1
p=np.empty(len(img.pixels),dtype=np.float32);img.pixels.foreach_get(p);p=p.reshape((hh,w,4));rgb=p[:,:,:3];lum=.2126*rgb[:,:,0]+.7152*rgb[:,:,1]+.0722*rgb[:,:,2]
target=np.stack([lum*.45,lum*1.22,lum*1.42],axis=2);weight=mask*.88;rgb[:]=np.clip(rgb*(1-weight[:,:,None])+target*weight[:,:,None],0,1)
if faces<20 or np.sum(mask>.1)<30:raise RuntimeError('Empty pocket accent mask')
img.pixels.foreach_set(p.ravel());img.update();img.filepath_raw=os.path.join(out,'teal-pocket-atlas.png');img.file_format='PNG';img.save();img.pack()
report={'method':'isolated face material and feathered UV atlas tint inside projected pocket ellipses','candidate_triangles':faces,'modified_texel_fraction':float(np.mean(mask>.1)),'warning':'Heuristic mask and shared UVs require front, side and back review.'}
with open(os.path.join(out,'accent-report.json'),'w') as f:json.dump(report,f,indent=2)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-teal-pockets.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-teal-pockets.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print('ACCENT_REPORT',json.dumps(report))
