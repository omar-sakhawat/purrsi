"""Experimental front-view reference projection onto the 3D TRELLIS mesh.

A test of visual similarity, not a complete multi-view texture or final model.
The source PBR material is retained on other-facing surfaces. Alignment and
seams must be checked against front, side and back renders before any use.
"""
import os,sys,bpy
from mathutils import Vector
from array import array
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
# Filament gltfio 1.56 crashed while loading the WebP extension from an
# earlier experiment. Re-encode the embedded texture as baseline PNG.
source_image=bpy.data.images.load(ref,check_existing=True)
png_path=os.path.join(out,'reference-texture.png')
source_image.filepath_raw=png_path;source_image.file_format='PNG';source_image.save()
image=bpy.data.images.load(png_path,check_existing=False);image.pack()
m=bpy.data.materials.new('EXPERIMENT - projected reference front');m.use_nodes=True
nodes=m.node_tree.nodes;links=m.node_tree.links;uvnode=nodes.new('ShaderNodeUVMap');uvnode.uv_map='ReferenceFront';tex=nodes.new('ShaderNodeTexImage');tex.image=image;links.new(uvnode.outputs['UV'],tex.inputs['Vector']);pbr=nodes.get('Principled BSDF');links.new(tex.outputs['Color'],pbr.inputs['Base Color']);pbr.inputs['Roughness'].default_value=.7
cat.data.materials.append(m);slot=len(cat.data.materials)-1
mask_image=bpy.data.images.load(os.path.join(os.path.dirname(ref),'gray-front-projection-mask.png'),check_existing=True)
mw,mh=mask_image.size
pixels=array('f',mask_image.pixels[:])
def foreground(uv_coord):
 u,v=uv_coord
 if not (0<=u<1 and 0<=v<1):return False
 return pixels[(min(mh-1,int(v*mh))*mw+min(mw-1,int(u*mw)))*4]>.9
normal_matrix=cat.matrix_world.to_3x3().inverted().transposed();selected=0
for face in cat.data.polygons:
 normal=(normal_matrix@face.normal).normalized()
 p=cat.matrix_world@face.center
 nz=(p.z-lo.z)/h; nx=(p.x-lo.x)/w
 # Restrict the projection to the central shirt: face and extremities
 # distort with an image-only projection and retain their original PBR.
 if normal.y<-.30 and .32<nz<.62 and .30<nx<.70 and all(foreground(uv.data[i].uv) for i in face.loop_indices):
  face.material_index=slot;selected+=1
print('PROJECTED_FACES',selected,'TOTAL',len(cat.data.polygons),'BOUNDS',tuple(lo),tuple(hi))
# Remove only the old procedural overlaid paw shapes; the projected shirt
# already carries the reference emblem and both together appear doubled.
for obj in list(bpy.context.scene.objects):
 if obj.name.startswith('Paw emblem'): bpy.data.objects.remove(obj,do_unlink=True)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-reference-projection.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-reference-projection.glb'),export_format='GLB',export_animations=True,export_skins=True)
