"""Reversible, isolated tail-rebuild prototype for the reference cat.

A new smooth swept surface replaces a spatially identified OUTER part of the
original tail. This is a shape/silhouette experiment, NOT finished fur or clean
retopology. Delete selection, joint, skinning and animation require careful
review. Never export to the application or release based only on this study.
"""
import bpy,bmesh,os,sys,json,math
from mathutils import Vector
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src);bpy.context.view_layer.update()
body=max((o for o in bpy.context.scene.objects if o.type=='MESH'),key=lambda o:len(o.data.polygons));rigs=[o for o in bpy.context.scene.objects if o.type=='ARMATURE']
if len(rigs)!=1 or 'Root' not in rigs[0].data.bones or body.data.shape_keys:raise RuntimeError('Unexpected rig or untreated morphs')
rig=rigs[0];pts=[body.matrix_world@v.co for v in body.data.vertices];lo=Vector([min(p[i] for p in pts) for i in range(3)]);hi=Vector([max(p[i] for p in pts) for i in range(3)]);h=hi.z-lo.z;cx=(lo.x+hi.x)/2
# The preceding four-view diagnostic established that the OUTER tail occurs
# beyond x=.165 and at positive depth on this particular mesh. This cut leaves
# the existing tail root in place; it is not a watertight retopology solution.
def selected(p):
 return (p.x-cx)/h>.165 and p.y/h>.12 and .17<(p.z-lo.z)/h<.50
bm=bmesh.new();bm.from_mesh(body.data);bm.faces.ensure_lookup_table();sel=[f for f in bm.faces if selected(body.matrix_world@f.calc_center_median())]
if not 100<len(sel)<1500:raise RuntimeError('Unexpected outer-tail selection '+str(len(sel)))
# Save a non-production magenta diagnostic BEFORE deleting anything.
mat=bpy.data.materials.new('DIAGNOSTIC ONLY tail cut');mat.diffuse_color=(1,.01,.35,1);mat.use_nodes=True;mat.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value=(1,.01,.35,1);body.data.materials.append(mat);mi=len(body.data.materials)-1
for f in sel:f.material_index=mi
bm.to_mesh(body.data);body.data.update()
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'tail-cut-diagnostic.glb'),export_format='GLB',export_animations=True,export_skins=True,export_animation_mode='NLA_TRACKS')
# Delete marked faces; the remaining material slot is removed after deletion.
bmesh.ops.delete(bm,geom=sel,context='FACES');loose=[v for v in bm.verts if not v.link_faces];bmesh.ops.delete(bm,geom=loose,context='VERTS');bm.to_mesh(body.data);bm.free();body.data.materials.pop(index=mi);body.data.update()
# Authored centerline in normalized character coordinates, interpolated by
# Catmull-Rom splines. Surface is a smooth 16-sided tube, not a fur groom.
control=[(.145,.192,.221,.022),(.180,.204,.213,.027),(.222,.210,.224,.030),(.248,.210,.270,.030),(.250,.209,.335,.029),(.253,.207,.397,.030),(.267,.202,.445,.032),(.281,.197,.462,.014)]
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
def material(name,color,rough):
 m=bpy.data.materials.new(name);m.diffuse_color=(*color,1);m.use_nodes=True;bs=m.node_tree.nodes['Principled BSDF'];bs.inputs['Base Color'].default_value=(*color,1);bs.inputs['Roughness'].default_value=rough;return m
obj.data.materials.append(material('PROTOTYPE dark gray tail - no fur',(.115,.12,.125),.9));obj.data.materials.append(material('PROTOTYPE pale tail tip - no fur',(.54,.55,.55),.9))
for poly in obj.data.polygons:
 poly.use_smooth=True
 if poly.index < N*S and poly.index//S>=N-10:poly.material_index=1
 if poly.index==len(faces)-1:poly.material_index=1
g=obj.vertex_groups.new(name='Root');g.add(list(range(len(verts))),1.,'REPLACE');mod=obj.modifiers.new('Experimental torso binding','ARMATURE');mod.object=rig
report={'status':'exploratory geometric study only','method':'partial surface replacement with smooth sampled centerline and separately shaded tip','removed_faces':len(sel),'tail_vertices':len(verts),'new_tail_faces':len(faces),'warnings':['Root join is not welded and may intersect or leave gaps.','Solid materials are not authored fur or final reference texture.','Single Root bone; not separately animatable.','Must inspect back/side and compare actual deformation; not for release.']}
with open(os.path.join(out,'tail-rebuild-report.json'),'w') as f:json.dump(report,f,indent=2)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'tail-rebuild-study.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'tail-rebuild-study.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print('TAIL_REBUILD_REPORT',json.dumps(report))
