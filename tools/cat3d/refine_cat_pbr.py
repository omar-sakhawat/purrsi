"""Non-production 2K texture + subtle normal experiment for Purrsi cat.

The source uses a single material/atlas across fur, leather and sunglasses.
Resampling 1K textures to 2K does NOT recover true detail; the new normal is
synthetic isotropic micrograin, not hand-painted directional fur or leather.
Compare on Android and preserve source, rig and morphs. No claim of final art.
"""
import json,os,sys,bpy
import numpy as np
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src)
mesh=max([o for o in bpy.context.scene.objects if o.type=='MESH'],key=lambda o:len(o.data.polygons));materials=[m for m in mesh.data.materials if m and m.use_nodes]
if len(materials)!=1:raise RuntimeError('Expected single source atlas material')
mat=materials[0];bsdf=next((n for n in mat.node_tree.nodes if n.type=='BSDF_PRINCIPLED'),None)
if bsdf is None:raise RuntimeError('Source PBR shader missing')
report={'source_material':mat.name,'textures':[],'note':'2K images are upsampled from existing 1K atlas; normal is synthetic non-directional grain.'}
# Resize existing atlas images without changing the semantic channel layout.
for image in list({n.image for n in mat.node_tree.nodes if n.type=='TEX_IMAGE' and n.image}):
 before=list(image.size)
 if before != [1024,1024]:raise RuntimeError('Unexpected atlas size: '+str(before))
 color_space=image.colorspace_settings.name
 image.scale(2048,2048)
 path=os.path.join(out,'upsampled-'+image.name.replace('/','_')+'.png')
 image.filepath_raw=path;image.file_format='PNG';image.save()
 image.pack();image.colorspace_settings.name=color_space
 report['textures'].append({'name':image.name,'from':before,'to':list(image.size),'color_space':color_space,'file':os.path.basename(path)})
# Tiny isotropic grain as tangent-space normal; deliberately subtle so it is
# less likely to exaggerate UV seams or ruin low-resolution mobile rendering.
rng=np.random.default_rng(173);s=2048
noise=rng.normal(0,1,(s,s)).astype(np.float32)
gx=(np.roll(noise,-1,axis=1)-np.roll(noise,1,axis=1))*.010
gy=(np.roll(noise,-1,axis=0)-np.roll(noise,1,axis=0))*.010
rgba=np.empty((s,s,4),dtype=np.float32);rgba[:,:,0]=.5+gx;rgba[:,:,1]=.5+gy;rgba[:,:,2]=1.0;rgba[:,:,3]=1.0
normal=bpy.data.images.new('EXPERIMENT micrograin normal',width=s,height=s,alpha=False,float_buffer=False);normal.colorspace_settings.name='Non-Color';normal.pixels.foreach_set(rgba.ravel());normal.update()
normal_path=os.path.join(out,'synthetic-micrograin-normal.png');normal.filepath_raw=normal_path;normal.file_format='PNG';normal.save();normal.pack()
tex=mat.node_tree.nodes.new('ShaderNodeTexImage');tex.name='EXPERIMENT micrograin normal';tex.image=normal
nm=mat.node_tree.nodes.new('ShaderNodeNormalMap');nm.inputs['Strength'].default_value=.18
mat.node_tree.links.new(tex.outputs['Color'],nm.inputs['Color']);mat.node_tree.links.new(nm.outputs['Normal'],bsdf.inputs['Normal'])
with open(os.path.join(out,'texture-report.json'),'w') as f:json.dump(report,f,indent=2)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-pbr-study.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-pbr-study.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print('EXPERIMENTAL_2K_ATLAS_AND_SYNTHETIC_GRAIN exported')
