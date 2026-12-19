"""Non-final tail tint study via glTF vertex-color multiplier.
Mask based on reviewed diagnostic on this mesh; inspect all views for leakage.
Does not change geometry, repair fur, or assert animation correctness.
"""
import os,sys,json,bpy
from mathutils import Vector
src,out=map(os.path.abspath,sys.argv[sys.argv.index('--')+1:]);os.makedirs(out,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False);bpy.ops.import_scene.gltf(filepath=src);bpy.context.view_layer.update()
body=max((o for o in bpy.context.scene.objects if o.type=='MESH'),key=lambda o:len(o.data.polygons));pts=[body.matrix_world@v.co for v in body.data.vertices]
lo=Vector([min(p[i] for p in pts) for i in range(3)]);hi=Vector([max(p[i] for p in pts) for i in range(3)]);h=hi.z-lo.z;cx=(lo.x+hi.x)/2
if len(body.data.materials)!=1 or body.data.color_attributes:raise RuntimeError('Unexpected materials/vertex colours; abort')
def smooth(a,b,x):
 t=max(0.,min(1.,(x-a)/(b-a)));return t*t*(3-2*t)
attr=body.data.color_attributes.new(name='tail_tint',type='FLOAT_COLOR',domain='CORNER');changed=0
for poly in body.data.polygons:
 for i in poly.loop_indices:
  p=pts[body.data.loops[i].vertex_index];x=(p.x-cx)/h;y=p.y/h;z=(p.z-lo.z)/h
  w=smooth(.12,.18,x)*smooth(.11,.15,y)*smooth(.16,.20,z)*(1-smooth(.39,.46,z))
  # Linear multiplier preserves texture and avoids changing shared UVs.
  value=1-.50*w;attr.data[i].color=(value,value,value,1)
  if w>.1:changed+=1
mat=body.data.materials[0];nodes=mat.node_tree.nodes;links=mat.node_tree.links;bs=next(n for n in nodes if n.type=='BSDF_PRINCIPLED');ins=bs.inputs['Base Color']
if len(ins.links)!=1 or ins.links[0].from_node.type!='TEX_IMAGE':raise RuntimeError('Unexpected material graph')
tex=ins.links[0].from_socket;links.remove(ins.links[0]);vc=nodes.new('ShaderNodeVertexColor');vc.layer_name=attr.name;mix=nodes.new('ShaderNodeMixRGB');mix.blend_type='MULTIPLY';mix.inputs[0].default_value=1.;links.new(tex,mix.inputs[1]);links.new(vc.outputs['Color'],mix.inputs[2]);links.new(mix.outputs['Color'],ins)
if changed<50:raise RuntimeError('Tail tint mask unexpectedly small')
report={'method':'per-corner vertex-color multiplier faded by position; white tip protected','changed_corners':changed,'warning':'Approximate spatial tail mask; inspect material export, all views, animation and device rendering.'}
with open(os.path.join(out,'tail-color-report.json'),'w') as f:json.dump(report,f,indent=2)
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out,'cat-tail-tint.blend'))
bpy.ops.export_scene.gltf(filepath=os.path.join(out,'cat-tail-tint.glb'),export_format='GLB',export_animations=True,export_skins=True,export_morph=True,export_animation_mode='NLA_TRACKS')
print(json.dumps(report))
