"""Experimental neutral-black clothing texture adjustment, preserving the rig.

The source has one shared texture atlas; this conservative colour-based mask is
not true semantic material separation. It reduces strongly green dark pixels
while preserving cyan/blue pixels. A render review is mandatory: this can also
affect non-jacket pixels that share the same colour.
"""
import json,os,sys,bpy
import numpy as np
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src)
body=max([o for o in bpy.context.scene.objects if o.type=='MESH'],key=lambda o:len(o.data.polygons))
mat=body.data.materials[0];bsdf=next(n for n in mat.node_tree.nodes if n.type=='BSDF_PRINCIPLED')
link=bsdf.inputs['Base Color'].links
if len(link)!=1 or link[0].from_node.type!='TEX_IMAGE':raise RuntimeError('Unexpected shared atlas material')
img=link[0].from_node.image
if not img or list(img.size)!=[1024,1024]:raise RuntimeError('Unexpected base atlas')
pix=np.empty(len(img.pixels),dtype=np.float32);img.pixels.foreach_get(pix);pix=pix.reshape((1024,1024,4))
r,g,b=(pix[:,:,i].copy() for i in range(3))
# Unlike a hard threshold, this blend preserves gradients and avoids a sharp
# colour edge. Blue/teal material is deliberately not desaturated here.
excess=np.maximum(0,g-np.maximum(r,b));weight=np.clip((excess-.0015)/.022,0,1)*np.clip((.32-np.maximum.reduce([r,g,b]))/.20,0,1)
cyan_guard=np.clip((g-b-.001)/.018,0,1);weight*=cyan_guard
pix[:,:,1]=np.maximum(0,g-excess*.72*weight)
img.pixels.foreach_set(pix.ravel());img.update()
img.filepath_raw=os.path.join(out,'neutral-atlas.png');img.file_format='PNG';img.save();img.pack()
report={'atlas':img.name,'size':list(img.size),'modified_pixel_fraction':float(np.mean(weight>.1)),'method':'colour-based, non-semantic green reduction; no new PBR maps','warning':'Compare other objects and angles for unintended changes.'}
with open(os.path.join(out,'color-report.json'),'w') as f:json.dump(report,f,indent=2)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-jacket-color-study.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-jacket-color-study.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print('COLOR_REPORT',json.dumps(report))
