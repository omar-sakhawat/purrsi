"""Non-destructive PBR study for the partially extracted sunglasses lenses.

The body and rims remain image-derived. Only the separate experimental lens
faces get their own material; this does not reconstruct a complete frame.
"""
import os,sys,bpy
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src)
lens=bpy.data.objects.get('Sunglasses')
if not lens or lens.type!='MESH' or not lens.data.materials:raise RuntimeError('Separate experimental lens mesh missing')
source=lens.data.materials[0];mat=source.copy();mat.name='EXPERIMENT | dark lenses'
shader=next((n for n in mat.node_tree.nodes if n.type=='BSDF_PRINCIPLED'),None)
if not shader:raise RuntimeError('Lens PBR material missing')
for name,value in [('Metallic',.10),('Roughness',.12)]:
 socket=shader.inputs[name]
 for link in list(socket.links):mat.node_tree.links.remove(link)
 socket.default_value=value
# Keep original projected base color and original mesh/UV so only reflectivity
# changes; avoid unsupported glTF extensions until the Android path is tested.
lens.data.materials[0]=mat
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-lens-pbr-study.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-lens-pbr-study.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print('EXPERIMENTAL separate lens material',mat.name,'roughness',shader.inputs['Roughness'].default_value)
