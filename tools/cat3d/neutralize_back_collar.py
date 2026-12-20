"""Review-only back-collar correction on seed 864.
Clone material/texture and assign only to selected rear collar faces so shared
UVs elsewhere do not change. Visually inspect every angle; not semantic garment
separation and not a production asset. No geometry or skin-weight changes.
"""
import bpy,os,sys,json,numpy as np
from mathutils import Vector
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src);bpy.context.view_layer.update()
body=max((o for o in bpy.context.scene.objects if o.type=='MESH'),key=lambda o:len(o.data.polygons))
if len(body.data.materials)!=1:raise RuntimeError('Unexpected material layout')
pts=[body.matrix_world@v.co for v in body.data.vertices];lo=Vector([min(p[i] for p in pts) for i in range(3)]);hi=Vector([max(p[i] for p in pts) for i in range(3)]);h=hi.z-lo.z;cx=(lo.x+hi.x)/2
mat=body.data.materials[0].copy();mat.name='EXPERIMENT restrained rear collar';body.data.materials.append(mat);bs=next(n for n in mat.node_tree.nodes if n.type=='BSDF_PRINCIPLED');links=bs.inputs['Base Color'].links
if len(links)!=1 or links[0].from_node.type!='TEX_IMAGE':raise RuntimeError('Unexpected base texture')
tex=links[0].from_node;img=tex.image.copy();tex.image=img;w,hh=img.size;px=np.empty(len(img.pixels),dtype=np.float32);img.pixels.foreach_get(px);px=px.reshape(hh,w,4);rgb=px[:,:,:3];r,g,b=(rgb[:,:,i].copy() for i in range(3));lum=.2126*r+.7152*g+.0722*b
cyan=np.clip((np.minimum(g,b)-r-.003)/.025,0,1)*np.clip((lum-.015)/.06,0,1)*.88;neutral=np.stack([lum*.74,lum*.77,lum*.80],axis=2);rgb[:]=np.clip(rgb*(1-cyan[:,:,None])+neutral*cyan[:,:,None],0,1)
img.pixels.foreach_set(px.ravel());img.update();img.filepath_raw=os.path.join(out,'collar-atlas.png');img.file_format='PNG';img.save();img.pack()
count=0
for face in body.data.polygons:
 p=body.matrix_world@face.center;x=abs((p.x-cx)/h);z=(p.z-lo.z)/h
 if .585<z<.715 and x<.155 and p.y>.025*h:face.material_index=1;count+=1
if not 50<count<5000:raise RuntimeError('Unexpected rear-collar selection '+str(count))
report={'method':'rear collar faces assigned duplicate material with cyan reduction','selected_faces':count,'changed_texel_fraction':float(np.mean(cyan>.1)),'warning':'Selection and shared UV still require front, back, side and animation review.'}
with open(os.path.join(out,'collar-report.json'),'w') as f:json.dump(report,f,indent=2)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-collar-study.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-collar-study.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print(json.dumps(report))
