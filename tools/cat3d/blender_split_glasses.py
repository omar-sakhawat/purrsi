"""Experimental separation of the image-derived cat's dark lens geometry.

The source is a fused single mesh with painted sunglasses. This extracts faces
in conservative front-of-head lens regions, retaining UVs and armature weights.
It does not claim a complete frame, reconstruct hidden eyes, or repair holes.
"""
import os,sys,bpy
from mathutils import Vector
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src)
cat=max([o for o in bpy.context.scene.objects if o.type=='MESH'],key=lambda o:len(o.data.polygons));bpy.context.view_layer.update()
pts=[cat.matrix_world@Vector(c) for c in cat.bound_box];lo=Vector(tuple(min(v[i] for v in pts) for i in range(3)));hi=Vector(tuple(max(v[i] for v in pts) for i in range(3)));h=hi.z-lo.z;cx=(lo.x+hi.x)/2
inverse=cat.matrix_world.inverted();direction=(inverse.to_3x3()@Vector((0,1,0))).normalized();centres=[]
for side in (-1,1):
 x=cx+side*h*.10;z=lo.z+h*.80;hit,loc,normal,idx=cat.ray_cast(inverse@Vector((x,lo.y-h,z)),direction)
 if not hit:raise RuntimeError('Lens centre ray missed mesh')
 y=(cat.matrix_world@loc).y;centres.append((x,y,z));print('LENS_CENTRE',side,x,y,z)
for vertex in cat.data.vertices: vertex.select=False
for edge in cat.data.edges: edge.select=False
for face in cat.data.polygons:
 face.select=False
for face in cat.data.polygons:
 p=cat.matrix_world@face.center
 lens_region=any(((p.x-x)/(h*.083))**2+((p.z-z)/(h*.080))**2<1.0 and p.y<y+h*.035 for x,y,z in centres)
 # Include the small bridge joining the two frames, but never extend down
 # into the nose/muzzle. This remains an experimental geometric extraction.
 mean_depth=sum(c[1] for c in centres)/2
 bridge=abs(p.x-cx)<h*.033 and lo.z+h*.787<p.z<lo.z+h*.818 and p.y<mean_depth+h*.035
 face.select=lens_region or bridge
n=sum(f.select for f in cat.data.polygons);print('SELECTED_LENS_FACES',n)
if n<10 or n>5000:raise RuntimeError('Unexpected lens selection size')
bpy.ops.object.select_all(action='DESELECT');cat.select_set(True);bpy.context.view_layer.objects.active=cat
bpy.context.tool_settings.mesh_select_mode=(False,False,True)
bpy.ops.object.mode_set(mode='EDIT');bpy.ops.mesh.separate(type='SELECTED');bpy.ops.object.mode_set(mode='OBJECT')
parts=[o for o in bpy.context.selected_objects if o.type=='MESH' and o!=cat]
if len(parts)!=1:raise RuntimeError('Lens separation failed')
glasses=parts[0];glasses.name='Sunglasses'
if len(cat.data.polygons)<10000 or len(glasses.data.polygons)>5000:raise RuntimeError('Unsafe separation: lost body geometry')
print('SEPARATE_LENS_POLYGONS',len(glasses.data.polygons),'BODY_POLYGONS',len(cat.data.polygons))
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-separated-lenses.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-separated-lenses.glb'),export_format='GLB',export_animations=True,export_skins=True)
print('EXPERIMENT_ONLY No underlying eyes reconstructed')
