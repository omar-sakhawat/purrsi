"""Reversible mesh-conforming experimental shirt decal; debug use only.

Covers the inaccurate generated logo with a soft-edged dark fabric patch and a
procedural paw. It does not remove the underlying 3D relief or change the cat.
The decal is weighted to Root; inspect movement, alpha and seams on Android.
"""
import bpy,os,sys,json,numpy as np
from mathutils import Vector
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src)
body=max((o for o in bpy.context.scene.objects if o.type=='MESH'),key=lambda o:len(o.data.polygons));rigs=[o for o in bpy.context.scene.objects if o.type=='ARMATURE']
if len(rigs)!=1 or 'Root' not in rigs[0].data.bones:raise RuntimeError('Expected experimental Root rig')
rig=rigs[0];bpy.context.view_layer.update();pts=[body.matrix_world@v.co for v in body.data.vertices];lo=Vector([min(p[i] for p in pts) for i in range(3)]);hi=Vector([max(p[i] for p in pts) for i in range(3)]);h=hi.z-lo.z;cx=(lo.x+hi.x)/2-h*.022;cz=lo.z+h*.535
# Optional localized shallow surface correction before decal projection. This
# does not change vertex counts, UVs, weights or bones and is review-only.
flat_count=0;flat_max=0.0
if os.environ.get('PURRSI_FLATTEN_SHIRT')=='1':
 if body.data.shape_keys:raise RuntimeError('Cannot flatten with untreated shape keys')
 def fade(a,b,t):
  t=max(0.,min(1.,(t-a)/(b-a)));return t*t*(3-2*t)
 inv=body.matrix_world.inverted()
 for i,p in enumerate(pts):
  dx=abs((p.x-cx)/h);dz=abs((p.z-cz)/h)
  weight=(1-fade(.040,.067,dx))*(1-fade(.060,.090,dz))*fade(.10,.13,-p.y/h)
  if weight<.001:continue
  target=-.160*h+.12*(p.z-cz)
  delta=max(-.012*h,min(.012*h,target-p.y))*weight
  if abs(delta)>1e-7:
   q=p.copy();q.y+=delta;body.data.vertices[i].co=inv@q;flat_count+=1;flat_max=max(flat_max,abs(delta))
 body.data.update();bpy.context.view_layer.update()
W=512;grid=(np.arange(W,dtype=np.float32)+.5)/W;X,Y=np.meshgrid(grid,grid);x=(X-.5)*.14;z=(Y-.5)*.18
def smooth(v):
 t=np.clip(v,0,1);return t*t*(3-2*t)
def ellipse(xc,zc,rx,rz):return smooth((1-np.sqrt(((x-xc)/rx)**2+((z-zc)/rz)**2))/.12)
paw=ellipse(0,-.019,.030,.022)
paw=np.maximum(paw,ellipse(-.014,-.029,.016,.013));paw=np.maximum(paw,ellipse(.014,-.029,.016,.013))
for xx,zz in [(-.034,.014),(-.012,.032),(.012,.032),(.034,.014)]:paw=np.maximum(paw,ellipse(xx,zz,.0088,.014))
alpha=smooth(np.minimum.reduce([X,1-X,Y,1-Y])/.15);pix=np.zeros((W,W,4),dtype=np.float32);dark=np.array([.035,.038,.041],dtype=np.float32);ivory=np.array([.58,.58,.55],dtype=np.float32);pix[:,:,:3]=dark[None,None,:]*(1-paw[:,:,None])+ivory[None,None,:]*paw[:,:,None];pix[:,:,3]=alpha
image=bpy.data.images.new('Experimental paw decal',width=W,height=W,alpha=True);image.pixels.foreach_set(pix.ravel());image.filepath_raw=os.path.join(out,'paw-decal.png');image.file_format='PNG';image.save();image.pack()
material=bpy.data.materials.new('EXPERIMENT | feathered shirt paw decal');material.use_nodes=True;material.diffuse_color=(.04,.04,.04,1);material.surface_render_method='DITHERED';nodes=material.node_tree.nodes;links=material.node_tree.links;bs=nodes.get('Principled BSDF');bs.inputs['Roughness'].default_value=.88;tex=nodes.new('ShaderNodeTexImage');tex.image=image;links.new(tex.outputs['Color'],bs.inputs['Base Color']);links.new(tex.outputs['Alpha'],bs.inputs['Alpha'])
N=64;verts=[];inv=body.matrix_world.inverted();direction=(inv.to_3x3()@Vector((0,1,0))).normalized()
for j in range(N+1):
 for i in range(N+1):
  px=cx+h*.14*(i/N-.5);pz=cz+h*.18*(j/N-.5);origin=Vector((px,lo.y-h,pz));hit,loc,normal,idx=body.ray_cast(inv@origin,direction)
  if not hit:raise RuntimeError('Shirt decal projection ray missed')
  p=body.matrix_world@loc+Vector((0,-h*.010,0));verts.append(p)
faces=[]
for j in range(N):
 for i in range(N):
  a=j*(N+1)+i;faces.append((a,a+1,a+N+2,a+N+1))
mesh=bpy.data.meshes.new('Experimental conforming shirt decal');mesh.from_pydata(verts,[],faces);mesh.update();obj=bpy.data.objects.new('Experimental shirt paw decal',mesh);bpy.context.collection.objects.link(obj);obj.data.materials.append(material);uv=mesh.uv_layers.new(name='Decal UV')
for poly in mesh.polygons:
 poly.use_smooth=True
 for li in poly.loop_indices:
  vi=mesh.loops[li].vertex_index;uv.data[li].uv=((vi%(N+1))/N,(vi//(N+1))/N)
g=obj.vertex_groups.new(name='Root');g.add(list(range(len(verts))),1,'REPLACE');mod=obj.modifiers.new('Follow torso','ARMATURE');mod.object=rig
report={'flattened_vertices':flat_count,'max_flatten_fraction_height':flat_max/h,'decal_vertices':len(verts),'decal_triangles':len(faces)*2,'method':'ray-projected feathered alpha decal and procedural paw','limitations':'Old raised emblem remains underneath; evaluate seams, alpha sorting, touch and motion.'}
with open(os.path.join(out,'decal-report.json'),'w') as f:json.dump(report,f,indent=2)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-shirt-decal.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-shirt-decal.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print('DECAL_REPORT',json.dumps(report))
