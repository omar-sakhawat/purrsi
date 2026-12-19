"""Experimental two-bone rig for TRELLIS mascot; not a final facial rig.

Weights are height-based and require visual review. No fake blink or lip-sync.
"""
import math, os, sys
import bpy
import bmesh
from mathutils import Vector

src, out = map(os.path.abspath, sys.argv[sys.argv.index('--')+1:])
bpy.ops.object.select_all(action='SELECT'); bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=src)
meshes = [o for o in bpy.context.scene.objects if o.type == 'MESH']
if len(meshes)!=1: raise RuntimeError('Expected a single candidate mesh')
obj = meshes[0]
bpy.context.view_layer.objects.active=obj; obj.select_set(True)
bpy.ops.object.transform_apply(location=False, rotation=True, scale=True)
points = [v.co for v in obj.data.vertices]
zmin=min(v.z for v in points);zmax=max(v.z for v in points);height=zmax-zmin
# The image-to-3D model hallucinated a thin ground slab connected to the feet.
# Trim only the very bottom slice; this is experimental because it also opens
# the foot soles, so preserve the original and review every angle afterwards.
bm=bmesh.new();bm.from_mesh(obj.data)
cutoff=zmin+height*.008
slab=[] if os.environ.get('PURRSI_PRESERVE_SOLES')=='1' else [f for f in bm.faces if max(v.co.z for v in f.verts)<cutoff]
print('BOTTOM_SLICE_FACES_REMOVED',len(slab))
bmesh.ops.delete(bm,geom=slab,context='FACES')
loose=[v for v in bm.verts if not v.link_faces]
bmesh.ops.delete(bm,geom=loose,context='VERTS')
bm.to_mesh(obj.data);bm.free();obj.data.update()
points=[v.co for v in obj.data.vertices]
zmin=min(v.z for v in points);zmax=max(v.z for v in points);height=zmax-zmin
xmid=(min(v.x for v in points)+max(v.x for v in points))/2
ymin=min(v.y for v in points);ymax=max(v.y for v in points);ymid=(ymin+ymax)/2
print('RIG bounds',zmin,zmax,'vertices',len(points))
arm=bpy.data.armatures.new('ExperimentalCatRig'); rig=bpy.data.objects.new('ExperimentalCatRig',arm);bpy.context.collection.objects.link(rig)
bpy.ops.object.select_all(action='DESELECT');rig.select_set(True);bpy.context.view_layer.objects.active=rig;bpy.ops.object.mode_set(mode='EDIT')
root=arm.edit_bones.new('Root');root.head=(xmid,ymid,zmin+height*.05);root.tail=(xmid,ymid,zmin+height*.62)
head=arm.edit_bones.new('Head');head.head=(xmid,ymid,zmin+height*.62);head.tail=(xmid,ymid,zmin+height*.92);head.parent=root
bpy.ops.object.mode_set(mode='OBJECT')
rootgroup=obj.vertex_groups.new(name='Root');headgroup=obj.vertex_groups.new(name='Head')
for v in obj.data.vertices:
    zn=(v.co.z-zmin)/height
    t=max(0.0,min(1.0,(zn-.64)/.10))
    # The raised paw reaches head height. At the lower head boundary, avoid
    # giving distant lateral vertices full head weight; fade out smoothly.
    lateral=abs(v.co.x-xmid)/height
    if zn < .76:
        paw_guard=max(0.0,min(1.0,(.38-lateral)/.10))
        height_fade=max(0.0,min(1.0,(zn-.70)/.06))
        t*=paw_guard+(1.0-paw_guard)*height_fade
    if t<1:rootgroup.add([v.index],1.0-t,'REPLACE')
    if t>0:headgroup.add([v.index],t,'REPLACE')
modifier=obj.modifiers.new('Experimental skin','ARMATURE');modifier.object=rig
obj.parent=rig
rig.animation_data_create()
def clip(name, poses):
    action=bpy.data.actions.new(name);rig.animation_data.action=action
    for frame, angle in poses:
        for pb in rig.pose.bones:
            pb.rotation_mode='XYZ';pb.rotation_euler=(0,0,angle if pb.name=='Head' else 0);pb.keyframe_insert(data_path='rotation_euler',frame=frame,group=pb.name)
    rig.animation_data.action=None
    track=rig.animation_data.nla_tracks.new();track.name=name;track.strips.new(name,1,action)
clip('idle',[(1,0),(30,.045),(60,0)])
clip('tap_head',[(1,0),(10,-.14),(24,0)])
clip('purr',[(1,0),(12,.06),(24,0)])
bpy.context.scene.frame_set(1)
bpy.ops.export_scene.gltf(filepath=out,export_format='GLB',export_animations=True,export_animation_mode='NLA_TRACKS',export_skins=True)
print('GLB_BYTES',os.path.getsize(out))
