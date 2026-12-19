"""Reversible colour-only test: shift dark blue atlas accents towards teal.

The atlas is shared, so this is not semantic isolation or a new PBR texture.
Must compare all angles and animation in the Android preview before adoption.
"""
import json,os,sys,bpy
import numpy as np
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src)
body=max((o for o in bpy.context.scene.objects if o.type=='MESH'),key=lambda o:len(o.data.polygons))
mat=body.data.materials[0];bsdf=next(n for n in mat.node_tree.nodes if n.type=='BSDF_PRINCIPLED');link=bsdf.inputs['Base Color'].links
if len(link)!=1 or link[0].from_node.type!='TEX_IMAGE':raise RuntimeError('Unexpected atlas material')
img=link[0].from_node.image
if not img or list(img.size)!=[1024,1024]:raise RuntimeError('Unexpected atlas dimensions')
p=np.empty(len(img.pixels),dtype=np.float32);img.pixels.foreach_get(p);p=p.reshape((1024,1024,4));r,g,b=(p[:,:,i].copy() for i in range(3))
# Blender pixel buffer is linear-light. Use a soft saturation gate to avoid
# altering neutral grey fur, and fade through dark antialiased border pixels.
weight=np.clip((b-g-.0002)/.004,0,1)*np.clip((b-r-.0002)/.004,0,1)*np.clip((b-.001)/.004,0,1)*np.clip((.18-b)/.08,0,1)
p[:,:,1]=g+(b-g)*.90*weight
p[:,:,2]=b-(b-g)*.38*weight
img.pixels.foreach_set(p.ravel());img.update();img.filepath_raw=os.path.join(out,'teal-atlas.png');img.file_format='PNG';img.save();img.pack()
report={'atlas':img.name,'size':list(img.size),'affected_pixel_fraction':float(np.mean(weight>.1)),'strong_pixel_fraction':float(np.mean(weight>.9)),'method':'soft non-semantic dark-blue atlas shift towards teal','warning':'Shared atlas: inspect all surfaces and angles; no new material separation or texture detail.'}
with open(os.path.join(out,'teal-report.json'),'w') as f:json.dump(report,f,indent=2)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-teal-study.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-teal-study.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print('TEAL_REPORT',json.dumps(report))
