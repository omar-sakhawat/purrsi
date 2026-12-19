"""Isolated tail geometry study on the candidate mesh; never a final asset.
Selection was visualized from four views. Weighted Taubin passes soften surface
without remeshing. Existing topology, UV, armature and skin weights are retained.
The body/tail connection, silhouette and motion still require human/device QA.
"""
import os,sys,json,bpy
from mathutils import Vector
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src);bpy.context.view_layer.update()
body=max((o for o in bpy.context.scene.objects if o.type=='MESH'),key=lambda o:len(o.data.polygons))
if body.data.shape_keys:raise RuntimeError('Study must not discard morph targets')
if len([x for x in bpy.context.scene.objects if x.type=='ARMATURE'])!=1:raise RuntimeError('Unexpected rig')
pts=[body.matrix_world@v.co for v in body.data.vertices];lo=Vector([min(p[i] for p in pts) for i in range(3)]);hi=Vector([max(p[i] for p in pts) for i in range(3)]);h=hi.z-lo.z;cx=(lo.x+hi.x)/2

def sm(a,b,x):
 t=max(0.,min(1.,(x-a)/(b-a)));return t*t*(3.-2*t)
w=[]
for p in pts:
 x=(p.x-cx)/h;y=p.y/h;z=(p.z-lo.z)/h
 w.append(sm(.15,.20,x)*sm(.12,.16,y)*sm(.17,.21,z)*(1-sm(.45,.48,z)))
adj=[set() for _ in pts]
for e in body.data.edges:
 a,b=e.vertices;adj[a].add(b);adj[b].add(a)
selection=[i for i,x in enumerate(w) if x>.01]
if not 60<len(selection)<len(pts)*.12:raise RuntimeError('Selection outside expected range: '+str(len(selection)))
orig=[p.copy() for p in pts];v=[p.copy() for p in pts]
for k in (.40,-.41)*8:
 before=[p.copy() for p in v]
 for i in selection:
  ns=adj[i]
  if ns:
   avg=sum((before[j] for j in ns),Vector())/len(ns)
   v[i]=before[i]+(avg-before[i])*(k*w[i])
# Keep any outlier below 0.6% of model height, including boundary vertices.
clamped=0
for i in selection:
 delta=v[i]-orig[i]
 if delta.length>.006*h:
  v[i]=orig[i]+delta.normalized()*(.006*h);clamped+=1
inv=body.matrix_world.inverted()
for i in selection:body.data.vertices[i].co=inv@v[i]
body.data.update();dis=[(v[i]-orig[i]).length/h for i in selection]
if max(dis)>.012:raise RuntimeError('Displacement exceeded safety bound')
report={'method':'weighted alternating Laplacian passes in previously diagnosed tail region; no remesh','selected_vertices':len(selection),'clamped_vertices':clamped,'max_relative_displacement':max(dis),'mean_relative_displacement':sum(dis)/len(dis),'warning':'Experimental sculpt, must inspect UV, silhouette, seam and deformation; does not create fur.'}
with open(os.path.join(out,'sculpt-report.json'),'w') as f:json.dump(report,f,indent=2)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-sculpt-study.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-sculpt-study.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print(json.dumps(report))
