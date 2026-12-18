"""Experimental Blender sole repair; never modifies the production asset.

Closes only small boundary loops on the very bottom of the existing rigged
candidate. Exports an editable .blend and a separate review GLB; visual and
animation review are required before any use in the app.
"""
import json, os, sys
import bpy, bmesh
from mathutils import Vector

source, out = map(os.path.abspath, sys.argv[sys.argv.index('--')+1:])
os.makedirs(out, exist_ok=True)
bpy.ops.object.select_all(action='SELECT'); bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=source)
meshes=[o for o in bpy.context.scene.objects if o.type=='MESH']
if not meshes: raise RuntimeError('No cat mesh imported')
# glTF import may split one cat into material primitives. Repair the largest
# primitive only; leave smaller accessories untouched and report the split.
obj=max(meshes, key=lambda o: len(o.data.polygons)); print('IMPORTED_MESHES', [(o.name,len(o.data.polygons)) for o in meshes])
bm=bmesh.new();bm.from_mesh(obj.data)
zmin=min(v.co.z for v in bm.verts); zmax=max(v.co.z for v in bm.verts); height=zmax-zmin
# Connected components of boundary edges; reject anything reaching above the
# bottom 3.5% or spanning a suspiciously large part of the character.
remaining=set(e for e in bm.edges if e.is_boundary);loops=[]
while remaining:
    seed=remaining.pop(); component={seed}; stack=[seed]
    while stack:
        e=stack.pop()
        for v in e.verts:
            for nxt in v.link_edges:
                if nxt in remaining:
                    remaining.remove(nxt);component.add(nxt);stack.append(nxt)
    loops.append(component)
report={'total_boundary_components':len(loops),'components':[],'height':height}
for edges in loops:
    verts={v for e in edges for v in e.verts}; maxz=max(v.co.z for v in verts)
    span=max(max(v.co[i] for v in verts)-min(v.co[i] for v in verts) for i in (0,1))
    closed=all(sum(e in edges for e in v.link_edges)==2 for v in verts)
    eligible=closed and maxz < zmin+height*.035 and span < height*.32 and len(edges)>=3
    before=len(bm.faces)
    if eligible: bmesh.ops.holes_fill(bm,edges=list(edges),sides=0)
    added=len(bm.faces)-before
    report['components'].append({'edges':len(edges),'max_z_fraction':(maxz-zmin)/height,'span_fraction':span/height,'closed':closed,'faces_added':added})
bm.normal_update();bm.to_mesh(obj.data);bm.free();obj.data.update()
# Keep all existing animation and skin data; export as a review copy only.
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-sole-review.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-sole-review.glb'),export_format='GLB',export_animations=True,export_skins=True)
with open(os.path.join(out,'repair-report.json'),'w') as f:json.dump(report,f,indent=2)
print('REPAIR_REPORT',json.dumps(report))
