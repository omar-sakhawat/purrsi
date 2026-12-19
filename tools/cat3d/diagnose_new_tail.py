"""Selection diagnostic only: never export or modify a production asset.

Mark a candidate tail region behind the body to evaluate its separation from the
arm before any sculpting/recolor. Spatial selection is deliberately untrusted.
"""
import os,sys,json,bpy
from mathutils import Vector
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src);bpy.context.view_layer.update()
body=max((o for o in bpy.context.scene.objects if o.type=='MESH'),key=lambda o:len(o.data.polygons))
pts=[body.matrix_world@v.co for v in body.data.vertices];lo=Vector([min(p[i] for p in pts) for i in range(3)]);hi=Vector([max(p[i] for p in pts) for i in range(3)]);h=hi.z-lo.z;cx=(lo.x+hi.x)/2
mat=bpy.data.materials.new('DIAGNOSTIC tail spatial selection');mat.use_nodes=True;mat.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value=(.8,.03,.5,1);body.data.materials.append(mat);idx=len(body.data.materials)-1
selected=[]
for f in body.data.polygons:
 p=body.matrix_world@f.center;x=(p.x-cx)/h;y=p.y/h;z=(p.z-lo.z)/h
 if x>.165 and y>.015 and .17<z<.55:
  f.material_index=idx;selected.append((x,y,z))
if len(selected)<30:raise RuntimeError('Selection too small to evaluate')
report={'selected_faces':len(selected),'total_faces':len(body.data.polygons),'bounds_normalized':[[min(a[i] for a in selected),max(a[i] for a in selected)] for i in range(3)],'status':'diagnostic selection only, not validated as tail'}
with open(os.path.join(out,'selection-report.json'),'w') as f:json.dump(report,f,indent=2)
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'tail-selection.glb'),export_format='GLB',export_animations=True,export_skins=True)
print(json.dumps(report))
