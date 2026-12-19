"""Reversible head-surface smoothing trial with a diagnostic selection overlay.

Designed to reduce lumpy geometry at the back and sides of the generated fur,
without changing topology, UVs or skin weights. It cannot create realistic fur.
Coordinate-welded adjacency keeps coincident UV seam positions in sync. Front
sunglasses and central muzzle are excluded geometrically; multi-view review is
mandatory because the selection is only heuristic.
"""
import bpy,os,sys,json
from mathutils import Vector
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src)
body=max((o for o in bpy.context.scene.objects if o.type=='MESH'),key=lambda o:len(o.data.polygons));bpy.context.view_layer.update()
if body.data.shape_keys:raise RuntimeError('Shape key data needs explicit handling')
world=[body.matrix_world@v.co for v in body.data.vertices];lo=Vector([min(v[i] for v in world) for i in range(3)]);hi=Vector([max(v[i] for v in world) for i in range(3)]);h=hi.z-lo.z;cx=(lo.x+hi.x)/2
# Group coincident vertices (mesh duplicated at UV/material seams). Never merge
# actual topology: the mapping only ensures a common position displacement.
keys={};groups=[];ids=[]
for i,p in enumerate(world):
 key=tuple(round(float(x),5) for x in p)
 if key not in keys:keys[key]=len(groups);groups.append([])
 g=keys[key];groups[g].append(i);ids.append(g)
pos=[sum((world[i] for i in group),Vector())/len(group) for group in groups];adj=[set() for _ in groups]
for e in body.data.edges:
 a,b=(ids[i] for i in e.vertices)
 if a!=b:adj[a].add(b);adj[b].add(a)
def s(a,b,x):
 t=max(0.,min(1.,(x-a)/(b-a)));return t*t*(3-2*t)
weights=[]
for p in pos:
 z=(p.z-lo.z)/h;x=abs(p.x-cx)/h;y=p.y/h
 # rear head and lateral cheeks; no front-central glasses/muzzle or ear tips
 band=s(.705,.755,z)*(1-s(.86,.90,z) if os.environ.get('PURRSI_SMOOTH_FUR')=='1' else 1-s(.91,.955,z)); rear=s(-.035,.035,y); side=s(.125,.17,x)*s(-.10,-.045,y)
 weights.append(band*max(rear,side))
selected=[i for i,w in enumerate(weights) if w>.1]
if not 30<len(selected)<len(pos)*.45:raise RuntimeError('Unsafe head mask size '+str(len(selected)))
orig=[p.copy() for p in pos];v=[p.copy() for p in pos]
for k in ((.36,.32,.25) if os.environ.get('PURRSI_SMOOTH_FUR')=='1' else (.30,-.31,.30,-.31,.22,-.23)):
 prev=[p.copy() for p in v]
 for i in selected:
  if adj[i]:
   mean=sum((prev[j] for j in adj[i]),Vector())/len(adj[i]);candidate=prev[i]+(mean-prev[i])*k*weights[i]
   delta=candidate-orig[i];cap=.007*h
   v[i]=orig[i]+delta.normalized()*cap if delta.length>cap else candidate
inv=body.matrix_world.inverted()
for g in selected:
 d=v[g]-orig[g]
 for i in groups[g]:body.data.vertices[i].co=inv@(world[i]+d)
body.data.update();disp=[(v[i]-orig[i]).length for i in selected]
report={'selected_welded_positions':len(selected),'total_welded_positions':len(pos),'max_displacement_fraction_height':max(disp)/h,'mean_displacement_fraction_height':sum(disp)/len(disp)/h,'method':'reversible bounded smoothing with welded coordinate groups; optional stronger fur smoothing','warning':'No fur sculpt; geometric selection and animations require visual/device review.'}
with open(os.path.join(out,'head-report.json'),'w') as f:json.dump(report,f,indent=2)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-head-study.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-head-study.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
m=bpy.data.materials.new('DIAGNOSTIC ONLY | smoothed head');m.use_nodes=True;m.node_tree.nodes.get('Principled BSDF').inputs['Base Color'].default_value=(.8,.08,.5,1);body.data.materials.append(m);idx=len(body.data.materials)-1
for face in body.data.polygons:
 if sum(weights[ids[i]] for i in face.vertices)/len(face.vertices)>.1:face.material_index=idx
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'head-selection.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print('HEAD_REPORT',json.dumps(report))
