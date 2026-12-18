"""Create a review-only decimated copy; preserves material and UV when possible."""
import os, sys, bpy
source, output = map(os.path.abspath, sys.argv[sys.argv.index('--') + 1:])
bpy.ops.object.select_all(action='SELECT'); bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=source)
objs=[o for o in bpy.context.scene.objects if o.type=='MESH']
if len(objs)!=1: raise RuntimeError('Expected one mesh')
obj=objs[0]; bpy.ops.object.select_all(action='DESELECT');obj.select_set(True);bpy.context.view_layer.objects.active=obj
print('BEFORE',len(obj.data.polygons))
mod=obj.modifiers.new('Decimation for review','DECIMATE');mod.ratio=min(1, 22500/max(1,len(obj.data.polygons)))
bpy.ops.object.modifier_apply(modifier=mod.name)
print('AFTER',len(obj.data.polygons))
if len(obj.data.polygons)>25000:raise RuntimeError('Triangle limit exceeded')
bpy.ops.export_scene.gltf(filepath=output,export_format='GLB')
print('BYTES',os.path.getsize(output))
