"""Non-destructive, head-skinned lens reflection experiment for the debug cat.
The underlying glasses are still baked into the source mesh, not removable.
"""
import os,sys,bpy
from mathutils import Vector
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src)
cat=max([o for o in bpy.context.scene.objects if o.type=='MESH'],key=lambda o:len(o.data.polygons));rig=next(o for o in bpy.context.scene.objects if o.type=='ARMATURE');bpy.context.view_layer.update()
pts=[cat.matrix_world@Vector(c) for c in cat.bound_box];lo=Vector(tuple(min(v[i] for v in pts) for i in range(3)));hi=Vector(tuple(max(v[i] for v in pts) for i in range(3)));h=hi.z-lo.z;cx=(lo.x+hi.x)/2
inv=cat.matrix_world.inverted();direction=(inv.to_3x3()@Vector((0,1,0))).normalized()
def surface(x,z):
 hit,loc,normal,idx=cat.ray_cast(inv@Vector((x,lo.y-h,z)),direction)
 if not hit:raise RuntimeError('lens highlight projection failed')
 return cat.matrix_world@loc+Vector((0,-h*.003,0))
mat=bpy.data.materials.new('Soft lens reflection');mat.diffuse_color=(.11,.12,.12,1);mat.use_nodes=True
shader=mat.node_tree.nodes.get('Principled BSDF');shader.inputs['Base Color'].default_value=(.11,.12,.12,1);shader.inputs['Roughness'].default_value=.35
for side in (-1,1):
 # Small asymmetrical reflection near the upper outside of each black lens.
 x=cx+side*h*.10-h*.018;z=lo.z+h*.825
 coords=[(x-h*.014,z-h*.015),(x+h*.009,z-h*.011),(x+h*.018,z+h*.015),(x-h*.004,z+h*.018)]
 verts=[surface(a,b) for a,b in coords];me=bpy.data.meshes.new('Lens highlight');me.from_pydata(verts,[],[(0,1,2),(0,2,3)]);me.update()
 obj=bpy.data.objects.new('Lens reflection '+str(side),me);bpy.context.collection.objects.link(obj);obj.data.materials.append(mat)
 group=obj.vertex_groups.new(name='Head');group.add(list(range(4)),1,'REPLACE');mod=obj.modifiers.new('Head motion','ARMATURE');mod.object=rig
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-lens-experiment.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-lens-experiment.glb'),export_format='GLB',export_animations=True,export_skins=True)
print('Lens highlight prototype exported; underlying glasses not separate')
