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
# glTF duplicates vertices along UV/material seams. Average displacement on
# coincident vertices as a group so smoothing does not tear those seams apart.
groups={}
for i,p in enumerate(pts):groups.setdefault(tuple(round(float(c),6) for c in p),[]).append(i)
components=list(groups.values());group_for=[0]*len(pts)
for gi,ids in enumerate(components):
 for i in ids:group_for[i]=gi
pos=[sum((pts[i] for i in ids),Vector())/len(ids) for ids in components]
gw=[sum(w[i] for i in ids)/len(ids) for ids in components];adj=[set() for _ in components]
for e in body.data.edges:
 a,b=map(lambda i:group_for[i],e.vertices)
 if a!=b:adj[a].add(b);adj[b].add(a)
selection=[i for i,x in enumerate(gw) if x>.01]
if not 30<len(selection)<len(components)*.12:raise RuntimeError('Selection outside expected range: '+str(len(selection)))
orig=[p.copy() for p in pos];v=[p.copy() for p in pos]
for k in (.32,-.33)*5:
 before=[p.copy() for p in v]
 for i in selection:
  ns=adj[i]
  if ns:
   avg=sum((before[j] for j in ns),Vector())/len(ns)
   v[i]=before[i]+(avg-before[i])*(k*gw[i])
clamped=0
for i in selection:
 delta=v[i]-orig[i]
 if delta.length>.004*h:
  v[i]=orig[i]+delta.normalized()*(.004*h);clamped+=1
# Apply identical offset (not identical position) to preserve pre-existing tiny
# differences between coincident seam vertices.
newpts=[p.copy() for p in pts]
for gi in selection:
 delta=v[gi]-orig[gi]
 for i in components[gi]:newpts[i]=pts[i]+delta
inv=body.matrix_world.inverted()
for gi in selection:
 for i in components[gi]:body.data.vertices[i].co=inv@newpts[i]
body.data.update();dis=[(v[i]-orig[i]).length/h for i in selection]
if max(dis)>.012:raise RuntimeError('Displacement exceeded safety bound')
report={'method':'weighted alternating Laplacian passes in previously diagnosed tail region; no remesh','selected_groups':len(selection),'selected_vertices':sum(len(components[i]) for i in selection),'clamped_vertices':clamped,'max_relative_displacement':max(dis),'mean_relative_displacement':sum(dis)/len(dis),'warning':'Experimental sculpt, must inspect UV, silhouette, seam and deformation; does not create fur.'}
with open(os.path.join(out,'sculpt-report.json'),'w') as f:json.dump(report,f,indent=2)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-sculpt-study.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-sculpt-study.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print(json.dumps(report))
