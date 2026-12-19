"""Bounded, reversible tail-surface smoothing study on a copy of the cat.

Not retopology, fur sculpt, hole repair or a final character. Vertices, UVs,
indices, skin weights, rig and animation clips remain unchanged. A separate
bright mask is exported so selection errors can be reviewed before adoption.
"""
import os,sys,json,bpy
from mathutils import Vector
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src)
body=max((o for o in bpy.context.scene.objects if o.type=='MESH'),key=lambda o:len(o.data.polygons));bpy.context.view_layer.update()
if body.data.shape_keys:raise RuntimeError('Unexpected body shape keys: do not alter morphs')
rigs=[o for o in bpy.context.scene.objects if o.type=='ARMATURE']
if len(rigs)!=1:raise RuntimeError('Expected exactly one armature')
pts=[body.matrix_world@Vector(c) for c in body.bound_box];lo=Vector([min(p[i] for p in pts) for i in range(3)]);hi=Vector([max(p[i] for p in pts) for i in range(3)]);h=hi.z-lo.z;cx=(lo.x+hi.x)/2
world=[body.matrix_world@v.co for v in body.data.vertices]
def smooth(a,b,x):
 t=max(0.,min(1.,(x-a)/(b-a)));return t*t*(3.-2.*t)
# Weight fades to zero at boundaries: protects body, waving arm, tip and root.
weights=[]
for p in world:
 x=(p.x-cx)/h;z=(p.z-lo.z)/h;y=p.y/h
 weights.append(smooth(.16,.23,x)*smooth(.025,.065,y)*smooth(.16,.23,z)*(1.-smooth(.48,.56,z)))
adj=[set() for _ in world]
for e in body.data.edges:
 a,b=e.vertices;adj[a].add(b);adj[b].add(a)
selected=[i for i,w in enumerate(weights) if w>.25]
if not 30<len(selected)<len(world)*.25:raise RuntimeError('Unexpected selection size '+str(len(selected)))
# The first spatial test also caught part of the jacket sleeve. Keep only the
# connected region containing the furthest right selected point, rather than
# smoothing every disconnected object within the bounding box.
remaining=set(selected);components=[]
while remaining:
 seed=remaining.pop();stack=[seed];component={seed}
 while stack:
  i=stack.pop();near=adj[i]&remaining
  remaining.difference_update(near);component.update(near);stack.extend(near)
 components.append(component)
large=[c for c in components if len(c)>=30]
if not large:raise RuntimeError('No sufficiently large connected candidate for tail')
selected=sorted(max(large,key=lambda c:sum(world[i].x for i in c)/len(c)));selset=set(selected)
weights=[w if i in selset else 0.0 for i,w in enumerate(weights)]
if len(selected)<30:raise RuntimeError('Selected tail component unexpectedly small')
print('COMPONENTS',len(components),'SELECTED',len(selected),'LARGEST',sorted((len(c) for c in components),reverse=True)[:8])
# Taubin-style opposing steps reduce shrinkage. Neighbours are read from a
# consistent snapshot on each pass, and mask fades gently at boundaries.
orig=[p.copy() for p in world];v=[p.copy() for p in world]
for k in (.33,-.34,.33,-.34,.25,-.26):
 prev=[p.copy() for p in v]
 for i in selected:
  ns=adj[i]
  if ns:
   mean=sum((prev[j] for j in ns),Vector())/len(ns)
   v[i]=prev[i]+(mean-prev[i])*(k*weights[i])
inv=body.matrix_world.inverted()
for i in selected:body.data.vertices[i].co=inv@v[i]
body.data.update()
disp=[(v[i]-orig[i]).length for i in selected]
report={'method':'bounded weighted Taubin-style smoothing; no topology or fur changes','component_count':len(components),'selected_vertices':len(selected),'total_vertices':len(world),'max_displacement_relative_to_height':max(disp)/h,'average_displacement_relative_to_height':sum(disp)/len(disp)/h,'warnings':['Heuristic region may include non-tail surfaces; inspect diagnostic selection at all angles.','Does not repair holes, re-sculpt fur or prove animation correctness.']}
with open(os.path.join(out,'tail-report.json'),'w') as f:json.dump(report,f,indent=2)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-tail-smoothing.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-tail-smoothing.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
# The diagnostic is not a deliverable for Android: identify affected faces.
m=bpy.data.materials.new('DIAGNOSTIC ONLY | tail smoothing region');m.diffuse_color=(.8,.1,.8,1);m.use_nodes=True;m.node_tree.nodes.get('Principled BSDF').inputs['Base Color'].default_value=(.8,.1,.8,1);body.data.materials.append(m);mi=len(body.data.materials)-1
for f in body.data.polygons:
 if sum(weights[i] for i in f.vertices)/len(f.vertices)>.25:f.material_index=mi
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-tail-selection.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print('TAIL_REPORT',json.dumps(report))
