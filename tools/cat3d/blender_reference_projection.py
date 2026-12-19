"""Experimental front-view reference projection onto the 3D TRELLIS mesh.

A test of visual similarity, not a complete multi-view texture or final model.
The source PBR material is retained on other-facing surfaces. Alignment and
seams must be checked against front, side and back renders before any use.
"""
import os,sys,bpy
from mathutils import Vector
src,ref,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src)
cat=max([o for o in bpy.context.scene.objects if o.type=='MESH'],key=lambda o:len(o.data.polygons));bpy.context.view_layer.update()
points=[cat.matrix_world@v.co for v in cat.data.vertices];lo=Vector(tuple(min(v[i] for v in points) for i in range(3)));hi=Vector(tuple(max(v[i] for v in points) for i in range(3)));w=hi.x-lo.x;h=hi.z-lo.z
if not w or not h:raise RuntimeError('Invalid cat bounds')
uv=cat.data.uv_layers.new(name='ReferenceFront')
for face in cat.data.polygons:
 for idx in face.loop_indices:
  p=points[cat.data.loops[idx].vertex_index]; nx=(p.x-lo.x)/w;nz=(p.z-lo.z)/h
  # Calibrated from face anchors in the supplied portrait; this remains
  # approximate because a single photograph cannot describe hidden sides.
  uv.data[idx].uv=(.151+.595*nx, .035+.91*nz)
image=bpy.data.images.load(ref,check_existing=True);image.pack();m=bpy.data.materials.new('EXPERIMENT - projected reference front');m.use_nodes=True
nodes=m.node_tree.nodes;links=m.node_tree.links;uvnode=nodes.new('ShaderNodeUVMap');uvnode.uv_map='ReferenceFront';tex=nodes.new('ShaderNodeTexImage');tex.image=image;links.new(uvnode.outputs['UV'],tex.inputs['Vector']);pbr=nodes.get('Principled BSDF');links.new(tex.outputs['Color'],pbr.inputs['Base Color']);pbr.inputs['Roughness'].default_value=.7
cat.data.materials.append(m);slot=len(cat.data.materials)-1
normal_matrix=cat.matrix_world.to_3x3().inverted().transposed();selected=0
for face in cat.data.polygons:
 normal=(normal_matrix@face.normal).normalized()
 if normal.y<-.30:
  face.material_index=slot;selected+=1
print('PROJECTED_FACES',selected,'TOTAL',len(cat.data.polygons),'BOUNDS',tuple(lo),tuple(hi))
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-reference-projection.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-reference-projection.glb'),export_format='GLB',export_animations=True,export_skins=True)
