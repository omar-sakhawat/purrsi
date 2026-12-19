"""Read-only Blender diagnostics for candidate shape; not a quality verdict."""
import bpy,os,sys,json,bmesh
from collections import Counter
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(os.path.dirname(out),exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src)
meshes=[o for o in bpy.context.scene.objects if o.type=='MESH'];summary=[]
for ob in meshes:
 if len(ob.data.polygons)<100:continue
 me=ob.data;bm=bmesh.new();bm.from_mesh(me);bm.edges.ensure_lookup_table()
 deg=Counter(len(e.link_faces) for e in bm.edges)
 groups=Counter(tuple(round(float(c),6) for c in v.co) for v in me.vertices)
 summary.append({'name':ob.name,'vertices':len(me.vertices),'triangles':sum(len(p.vertices)-2 for p in me.polygons),'materials':len(me.materials),'uv_layers':len(me.uv_layers),'position_groups_shared_by_vertices':sum(1 for v in groups.values() if v>1),'vertices_in_shared_position_groups':sum(v for v in groups.values() if v>1),'edge_face_counts':{str(k):v for k,v in sorted(deg.items())},'boundary_edges':deg[1],'nonmanifold_over_two_face_edges':sum(v for k,v in deg.items() if k>2)})
 bm.free()
r={'source':os.path.basename(src),'meshes':summary,'skins':sum(o.type=='ARMATURE' for o in bpy.context.scene.objects),'actions':[a.name for a in bpy.data.actions],'limitations':['UV seams create boundary edges and duplicated positions legitimately; counts alone do not prove holes.','No deformation, material quality, animation or device performance validated.']}
with open(out,'w') as f:json.dump(r,f,indent=2)
print(json.dumps(r,indent=2))
