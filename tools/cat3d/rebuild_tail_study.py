"""Reversible, isolated tail-rebuild prototype for the reference cat.

A new smooth swept surface replaces a spatially identified OUTER part of the
original tail. This is a shape/silhouette experiment, NOT finished fur or clean
retopology. Delete selection, joint, skinning and animation require careful
review. Never export to the application or release based only on this study.
"""
import bpy,bmesh,os,sys,json,math
import numpy as np
from mathutils import Vector
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src);bpy.context.view_layer.update()
body=max((o for o in bpy.context.scene.objects if o.type=='MESH'),key=lambda o:len(o.data.polygons));rigs=[o for o in bpy.context.scene.objects if o.type=='ARMATURE']
if len(rigs)!=1 or 'Root' not in rigs[0].data.bones or body.data.shape_keys:raise RuntimeError('Unexpected rig or untreated morphs')
rig=rigs[0];pts=[body.matrix_world@v.co for v in body.data.vertices];lo=Vector([min(p[i] for p in pts) for i in range(3)]);hi=Vector([max(p[i] for p in pts) for i in range(3)]);h=hi.z-lo.z;cx=(lo.x+hi.x)/2
# The preceding four-view diagnostic established that the OUTER tail occurs
# beyond x=.165 and at positive depth on this particular mesh. This cut leaves
# the existing tail root in place; it is not a watertight retopology solution.
# Estimate a 2D corridor along the old tail's visible curve; depth guard
# prevents deleting front-facing clothing. Diagnostic is still mandatory.
old_path=[(.030,.318),(.067,.287),(.11,.253),(.15,.228),(.19,.218),(.225,.23),(.247,.28),(.250,.34),(.255,.40),(.27,.458)]
def selected(p):
 x=(p.x-cx)/h;z=(p.z-lo.z)/h;y=p.y/h
 if y<.035 or not (.17<z<.50):return False
 distance=1e6
 for a,b in zip(old_path,old_path[1:]):
  vx=b[0]-a[0];vz=b[1]-a[1];t=max(0.,min(1.,((x-a[0])*vx+(z-a[1])*vz)/(vx*vx+vz*vz)))
  distance=min(distance,math.hypot(x-a[0]-t*vx,z-a[1]-t*vz))
 return distance<.070 or (x>.155 and y>.035)
bm=bmesh.new();bm.from_mesh(body.data);bm.faces.ensure_lookup_table();sel=[f for f in bm.faces if selected(body.matrix_world@f.calc_center_median())]
if not 100<len(sel)<5000:raise RuntimeError('Unexpected outer-tail selection '+str(len(sel)))
# Save a non-production magenta diagnostic BEFORE deleting anything.
mat=bpy.data.materials.new('DIAGNOSTIC ONLY tail cut');mat.diffuse_color=(1,.01,.35,1);mat.use_nodes=True;mat.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value=(1,.01,.35,1);body.data.materials.append(mat);mi=len(body.data.materials)-1
for f in sel:f.material_index=mi
bm.to_mesh(body.data);body.data.update()
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'tail-cut-diagnostic.glb'),export_format='GLB',export_animations=True,export_skins=True,export_animation_mode='NLA_TRACKS')
# Delete marked faces; the remaining material slot is removed after deletion.
bmesh.ops.delete(bm,geom=sel,context='FACES');loose=[v for v in bm.verts if not v.link_faces];bmesh.ops.delete(bm,geom=loose,context='VERTS');bm.to_mesh(body.data);bm.free();body.data.materials.pop(index=mi);body.data.update()
# Authored centerline in normalized character coordinates, interpolated by
# Catmull-Rom splines. Surface is a smooth 16-sided tube, not a fur groom.
control=[(.027,.160,.318,.018),(.065,.185,.285,.023),(.110,.198,.250,.026),(.145,.202,.228,.028),(.180,.204,.213,.029),(.222,.210,.224,.030),(.248,.210,.270,.030),(.250,.209,.335,.029),(.253,.207,.397,.030),(.267,.202,.445,.032),(.281,.197,.462,.014)]
# x relative to center, y world/height, z above lower bound; radius / height.
def interp(t):
 k=min(len(control)-2,int(t*(len(control)-1)));u=t*(len(control)-1)-k
 p0=control[max(0,k-1)];p1=control[k];p2=control[k+1];p3=control[min(len(control)-1,k+2)]
 return tuple(.5*((2*p1[j])+(-p0[j]+p2[j])*u+(2*p0[j]-5*p1[j]+4*p2[j]-p3[j])*u*u+(-p0[j]+3*p1[j]-3*p2[j]+p3[j])*u*u*u) for j in range(4))
def centre(t):
 a,b,c,r=interp(max(0,min(1,t)));return Vector((cx+a*h,b*h,lo.z+c*h)),r*h
N=80;S=20;verts=[];faces=[]
for i in range(N+1):
 t=i/N;p,r=centre(t);before=centre(max(0,t-.002))[0];after=centre(min(1,t+.002))[0];tangent=(after-before).normalized();side=tangent.cross(Vector((0,1,0))).normalized();up=side.cross(tangent).normalized()
 for j in range(S):
  a=2*math.pi*j/S;v=p+r*(math.cos(a)*side+math.sin(a)*up);verts.append(tuple(v))
for i in range(N):
 for j in range(S):
  a=i*S+j;b=i*S+(j+1)%S;faces.append((a,b,b+S,a+S))
faces.append(tuple(reversed(tuple(range(S)))));faces.append(tuple(N*S+j for j in range(S)))
mesh=bpy.data.meshes.new('Experimental hand-shaped tail surface');mesh.from_pydata(verts,[],faces);mesh.update();obj=bpy.data.objects.new('Experimental replacement tail',mesh);bpy.context.collection.objects.link(obj)
# Original procedural, packed color texture: subdued grey fibers following the
# length, with an off-white tip. This is a preliminary shader study, not a
# hand-painted/groomed 2K asset.
W,H=1024,1024;rng=np.random.default_rng(27)
x=(np.arange(W,dtype=np.float32)+.5)/W;y=(np.arange(H,dtype=np.float32)+.5)/H;X,Y=np.meshgrid(x,y)
base=(.07*np.sin(2*np.pi*(X*83+0.17*np.sin(Y*14)))+.025*np.sin(2*np.pi*(X*167+Y*1.5))+.018*rng.standard_normal((H,W)))
base=np.clip(base,-.15,.15);tip=np.clip((Y-.84)/.13,0,1);tip=tip*tip*(3-2*tip)
col=np.empty((H,W,4),np.float32)
for c,(dark,light) in enumerate(((.105,.60),(.112,.60),(.118,.59))):col[:,:,c]=np.clip((dark+base*.12)*(1-tip)+(light+base*.20)*tip,0,1)
col[:,:,3]=1
image=bpy.data.images.new('Tail preliminary directional fiber color',width=W,height=H,alpha=True);image.pixels.foreach_set(col.ravel());image.filepath_raw=os.path.join(out,'tail-fiber-study.png');image.file_format='PNG';image.save();image.pack()
mat=bpy.data.materials.new('PROTOTYPE tail directional fiber study');mat.use_nodes=True;bs=mat.node_tree.nodes['Principled BSDF'];bs.inputs['Roughness'].default_value=.92;tex=mat.node_tree.nodes.new('ShaderNodeTexImage');tex.image=image;mat.node_tree.links.new(tex.outputs['Color'],bs.inputs['Base Color']);obj.data.materials.append(mat)
uv=mesh.uv_layers.new(name='Tail UV')
for poly in mesh.polygons:
 poly.use_smooth=True
 for li in poly.loop_indices:
  vi=mesh.loops[li].vertex_index;ring=vi//S;seg=vi%S;u=seg/S
  if poly.index < N*S and poly.index%S==S-1 and seg==0:u=1.
  uv.data[li].uv=(u,ring/N)
g=obj.vertex_groups.new(name='Root');g.add(list(range(len(verts))),1.,'REPLACE');mod=obj.modifiers.new('Experimental torso binding','ARMATURE');mod.object=rig
report={'status':'exploratory geometric study only','method':'corridor-based tail replacement with smooth sampled centerline and preliminary directional color texture','removed_faces':len(sel),'tail_vertices':len(verts),'new_tail_faces':len(faces),'warnings':['Root join is not welded and may intersect or leave gaps.','Procedural directional color is not a fur groom or hand-authored final texture.','Single Root bone; not separately animatable.','Must inspect back/side and compare actual deformation; not for release.']}
with open(os.path.join(out,'tail-rebuild-report.json'),'w') as f:json.dump(report,f,indent=2)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'tail-rebuild-study.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'tail-rebuild-study.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print('TAIL_REBUILD_REPORT',json.dumps(report))
