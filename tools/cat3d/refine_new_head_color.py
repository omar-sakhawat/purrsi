"""Conservative head-fur atlas adjustment on the new reference mascot.

Face UV footprints provide an approximate mask; near-neutral, light atlas pixels
are darkened toward the reference's gray fur. Black lens pixels are protected.
This is a reversible visual study, not semantic material separation or a new
fur texture. Shared UVs/texels can affect other surfaces; inspect all views.
"""
import bpy,os,sys,json,numpy as np
from mathutils import Vector
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src)
body=max((o for o in bpy.context.scene.objects if o.type=='MESH'),key=lambda o:len(o.data.polygons));bpy.context.view_layer.update()
if len(body.data.materials)!=1 or not body.data.uv_layers.active:raise RuntimeError('Unexpected material or UV layout')
world=[body.matrix_world@v.co for v in body.data.vertices];lo=Vector([min(p[i] for p in world) for i in range(3)]);hi=Vector([max(p[i] for p in world) for i in range(3)]);h=hi.z-lo.z
mat=body.data.materials[0];bs=next(n for n in mat.node_tree.nodes if n.type=='BSDF_PRINCIPLED');links=bs.inputs['Base Color'].links
if len(links)!=1 or links[0].from_node.type!='TEX_IMAGE':raise RuntimeError('Unexpected base color')
img=links[0].from_node.image;w,hh=img.size
if min(w,hh)<1024:raise RuntimeError('Unexpected texture size')
uv=body.data.uv_layers.active.data;mask=np.zeros((hh,w),dtype=np.float32);lens_mask=np.zeros((hh,w),dtype=np.float32);muzzle_mask=np.zeros((hh,w),dtype=np.float32);foot_mask=np.zeros((hh,w),dtype=np.float32);faces=0
for f in body.data.polygons:
 if len(f.loop_indices)!=3:continue
 p=body.matrix_world@f.center;zn=(p.z-lo.z)/h
 is_foot=zn<.13
 if zn<.685 and not is_foot:continue
 # Front-most two circles correspond to the glossy sunglasses. Protect them;
 # their black and cyan highlights should not receive the fur adjustment.
 cx=(lo.x+hi.x)/2-h*.022
 is_lens=p.y<-.12*h and any(((p.x-(cx+side*.077*h))/(.065*h))**2+((zn-.80)/.06)**2<1.15 for side in (-1,1))
 is_muzzle=p.y<-.10*h and .69<zn<.775 and abs(p.x-cx)<.09*h and not is_lens
 coords=np.array([[uv[i].uv.x*(w-1),uv[i].uv.y*(hh-1)] for i in f.loop_indices]);x0=max(0,int(np.floor(coords[:,0].min())));x1=min(w-1,int(np.ceil(coords[:,0].max())));y0=max(0,int(np.floor(coords[:,1].min())));y1=min(hh-1,int(np.ceil(coords[:,1].max())))
 if x1<x0 or y1<y0 or (x1-x0)*(y1-y0)>w*hh*.025:continue
 a,b,c=coords;den=(b[1]-c[1])*(a[0]-c[0])+(c[0]-b[0])*(a[1]-c[1])
 if abs(den)<1e-7:continue
 X,Y=np.meshgrid(np.arange(x0,x1+1)+.5,np.arange(y0,y1+1)+.5);u=((b[1]-c[1])*(X-c[0])+(c[0]-b[0])*(Y-c[1]))/den;v=((c[1]-a[1])*(X-c[0])+(a[0]-c[0])*(Y-c[1]))/den;t=1-u-v
 inside=(u>=-.01)&(v>=-.01)&(t>=-.01);target=foot_mask if is_foot else (lens_mask if is_lens else (muzzle_mask if is_muzzle else mask));target[y0:y1+1,x0:x1+1]=np.maximum(target[y0:y1+1,x0:x1+1],inside);faces+=1
pix=np.empty(len(img.pixels),dtype=np.float32);img.pixels.foreach_get(pix);pix=pix.reshape((hh,w,4));rgb=pix[:,:,:3];mx=rgb.max(axis=2);mn=rgb.min(axis=2);avg=rgb.mean(axis=2)
# Soft guards for dark glasses/nose and strongly coloured accents.
light=np.clip((avg-.025)/.075,0,1);neutral=np.clip((.12+avg*.25-(mx-mn))/.08,0,1);weight=mask*light*neutral
rgb*=1-.20*weight[:,:,None]
# Gently tone the near-white front muzzle toward the reference's gray fur,
# without affecting black outlines, nose, teeth or saturated features.
muzzle_weight=muzzle_mask*light*neutral
rgb*=1-.24*muzzle_weight[:,:,None]
# The generated feet were close to white. Shift only light, neutral foot
# texels gently toward the reference's gray without touching dark pants.
foot_weight=foot_mask*light*neutral
rgb*=1-.28*foot_weight[:,:,None]
# The generated model has vivid cyan cast on ear edges and lens highlights;
# reference reflections are mostly neutral. Soften only cyan pixels within
# the head/lens UV mask; the teal jacket is left out of this selection.
red,green,blue=(rgb[:,:,i].copy() for i in range(3));lum=.2126*red+.7152*green+.0722*blue
cyan=np.clip((np.minimum(green,blue)-red-.003)/.025,0,1)*np.clip((lum-.012)/.035,0,1)*np.maximum(np.maximum(mask,lens_mask),muzzle_mask)*.72
rgb[:]=rgb*(1-cyan[:,:,None])+lum[:,:,None]*cyan[:,:,None]
img.pixels.foreach_set(pix.ravel());img.update();img.filepath_raw=os.path.join(out,'head-gray-atlas.png');img.file_format='PNG';img.save();img.pack()
report={'method':'head UV triangle mask with neutral-light colour guard','masked_triangles':faces,'changed_pixel_fraction':float(np.mean(weight>.1)),'cyan_adjusted_pixel_fraction':float(np.mean(cyan>.1)),'muzzle_adjusted_pixel_fraction':float(np.mean(muzzle_weight>.1)),'foot_adjusted_pixel_fraction':float(np.mean(foot_weight>.1)),'atlas_size':[w,hh],'warning':'Approximate shared-atlas edit; not hair geometry, PBR separation or a final result.'}
if faces<100 or not np.any(weight>.1):raise RuntimeError('Empty head mask')
with open(os.path.join(out,'head-color-report.json'),'w') as f:json.dump(report,f,indent=2)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-gray-head.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-gray-head.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print('HEAD_COLOR_REPORT',json.dumps(report))
