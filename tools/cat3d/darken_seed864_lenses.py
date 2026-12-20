"""Reversible dark lens color variant, no topology/animation changes.
Selection is spatial and can capture skin or miss lens edges: review all views.
"""
import bpy,os,sys,json,numpy as np
from mathutils import Vector
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src);bpy.context.view_layer.update()
body=max((o for o in bpy.context.scene.objects if o.type=='MESH'),key=lambda o:len(o.data.polygons))
pts=[body.matrix_world@v.co for v in body.data.vertices];lo=Vector([min(p[i] for p in pts) for i in range(3)]);hi=Vector([max(p[i] for p in pts) for i in range(3)]);h=hi.z-lo.z;cx=(lo.x+hi.x)/2-h*.022
if not 1<=len(body.data.materials)<=2:raise RuntimeError('Unexpected materials')
mat=body.data.materials[0].copy();mat.name='EXPERIMENT dark lens texture';body.data.materials.append(mat);idx=len(body.data.materials)-1;bs=next(n for n in mat.node_tree.nodes if n.type=='BSDF_PRINCIPLED');links=bs.inputs['Base Color'].links
if len(links)!=1 or links[0].from_node.type!='TEX_IMAGE':raise RuntimeError('Unexpected base texture')
tex=links[0].from_node;img=tex.image.copy();tex.image=img;w,hh=img.size;px=np.empty(len(img.pixels),dtype=np.float32);img.pixels.foreach_get(px);px=px.reshape(hh,w,4);px[:,:,:3]*=.32
img.pixels.foreach_set(px.ravel());img.update();img.filepath_raw=os.path.join(out,'dark-lens-atlas.png');img.file_format='PNG';img.save();img.pack()
count=0
for f in body.data.polygons:
 p=body.matrix_world@f.center;zn=(p.z-lo.z)/h
 inside=p.y<-.12*h and any(((p.x-(cx+side*.077*h))/(.057*h))**2+((zn-.80)/.052)**2<1 for side in (-1,1))
 if inside:f.material_index=idx;count+=1
if not 50<count<3000:raise RuntimeError('Unexpected lens selection '+str(count))
report={'method':'duplicate lens-region material with darkened base texture','selected_faces':count,'limitations':['Approximate lens selection could hit face or ears; needs four-view comparison.','Still fused geometry, not a standalone lens; roughness/metallic unchanged.']}
with open(os.path.join(out,'lens-report.json'),'w') as f:json.dump(report,f,indent=2)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-dark-lens-study.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-dark-lens-study.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print(json.dumps(report))
