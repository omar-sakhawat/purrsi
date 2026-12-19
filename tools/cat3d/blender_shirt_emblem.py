"""Prototype a separate, projected paw emblem for the cat's jacket/shirt.

This is a reversible design experiment. The generated GLB is not production.
"""
import math, os, sys
import bpy
from mathutils import Vector
source,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=source)
meshes=[o for o in bpy.context.scene.objects if o.type=='MESH' and len(o.data.polygons)>100]
if len(meshes)!=1:raise RuntimeError('Expected one primary cat mesh')
cat=meshes[0];bpy.context.view_layer.update()
points=[cat.matrix_world@Vector(c) for c in cat.bound_box]
lo=Vector(tuple(min(v[i] for v in points) for i in range(3)));hi=Vector(tuple(max(v[i] for v in points) for i in range(3)));height=hi.z-lo.z
print('CAT_BOUNDS',tuple(lo),tuple(hi),'HEIGHT',height)
# The generated cat faces -Y in Blender after GLB round-trip.
# The asymmetric waving paw/tail shift the mesh bounding box, so the shirt
# centre is adjusted slightly from bbox centre after visual review.
cx=(lo.x+hi.x)/2; cz=lo.z+height*.49
mat=bpy.data.materials.new('Paw emblem | soft ivory');mat.diffuse_color=(.82,.83,.80,1);mat.use_nodes=True
bsdf=mat.node_tree.nodes.get('Principled BSDF');bsdf.inputs['Base Color'].default_value=(.82,.83,.80,1);bsdf.inputs['Roughness'].default_value=.85
inv=cat.matrix_world.inverted(); direction=(inv.to_3x3() @ Vector((0,1,0))).normalized()
def surface(x,z):
    origin=Vector((x,lo.y-height,z));hit,location,normal,index=cat.ray_cast(inv@origin,direction)
    if not hit:raise RuntimeError('Emblem projection missed body at '+str((x,z)))
    return cat.matrix_world@location+Vector((0,-height*.004,0))
def patch(name,x,z,rx,rz,rotation=0):
    coords=[(x,z)]+[(x+rx*math.cos(a)*math.cos(rotation)-rz*math.sin(a)*math.sin(rotation),z+rx*math.cos(a)*math.sin(rotation)+rz*math.sin(a)*math.cos(rotation)) for a in [2*math.pi*i/32 for i in range(32)]]
    verts=[surface(*p) for p in coords];faces=[(0,i+1,(i+1)%32+1) for i in range(32)]
    me=bpy.data.meshes.new(name);me.from_pydata(verts,[],faces);me.update();ob=bpy.data.objects.new(name,me);bpy.context.collection.objects.link(ob);ob.data.materials.append(mat)
patch('Paw emblem pad',cx,cz,height*.045,height*.033)
for i,(dx,dz,ang) in enumerate([(-.052,.047,-.34),(-.019,.068,-.12),(.019,.068,.12),(.052,.047,.34)]):
    patch('Paw emblem toe '+str(i+1),cx+height*dx,cz+height*dz,height*.013,height*.019,ang)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-emblem-design.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-emblem-design.glb'),export_format='GLB',export_animations=True,export_skins=True)
print('Emblem prototype exported')
