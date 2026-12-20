"""Experimental multi-pose rig and motion set for the debug cat.

Replaces the two-bone rig with a 10-bone approximation (spine chain, both
arms, both legs, tail) using segment-distance weights with zone guards, then
authors twelve review clips. The raised paw overlaps cheek/whisker geometry in
this scanned mesh, so ArmRaise is conservatively capped at 20 degrees; this is
still a skeletal approximation, not final animation. No blink or lip-sync:
the asset has no morph targets. Not a release asset.
"""
import math, os, sys, json
import bpy
from mathutils import Vector

src, out = map(os.path.abspath, sys.argv[sys.argv.index('--')+1:])
os.makedirs(os.path.dirname(out), exist_ok=True)
bpy.ops.object.select_all(action='SELECT'); bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=src)
# Drop the imported two-bone rig; keep the meshes and their transforms.
for o in list(bpy.context.scene.objects):
    if o.type == 'ARMATURE':
        bpy.data.objects.remove(o, do_unlink=True)
meshes = [o for o in bpy.context.scene.objects if o.type == 'MESH']
if not meshes: raise RuntimeError('No meshes imported')
for o in meshes:
    for m in list(o.modifiers):
        if m.type == 'ARMATURE': o.modifiers.remove(m)
    o.vertex_groups.clear()
    o.parent = None
    bpy.context.view_layer.objects.active = o
    o.select_set(True)
    bpy.ops.object.transform_apply(location=False, rotation=True, scale=True)
    o.select_set(False)
body = max(meshes, key=lambda o: len(o.data.vertices))
others = [o for o in meshes if o is not body]
print('BODY_VERTS', len(body.data.vertices), 'OTHER_MESHES', len(others), flush=True)
pts = [v.co for v in body.data.vertices]
zmin = min(p.z for p in pts); zmax = max(p.z for p in pts); h = zmax - zmin
xmid = (min(p.x for p in pts) + max(p.x for p in pts)) / 2
ymid = (min(p.y for p in pts) + max(p.y for p in pts)) / 2
def W(dx, dy, dz): return Vector((xmid + dx * h, ymid + dy * h, zmin + dz * h))
print('BOUNDS', zmin, zmax, 'h', h, flush=True)
# ---- skeleton -------------------------------------------------------------
arm = bpy.data.armatures.new('MotionCatRig')
rig = bpy.data.objects.new('MotionCatRig', arm)
bpy.context.collection.objects.link(rig)
bpy.ops.object.select_all(action='DESELECT')
rig.select_set(True); bpy.context.view_layer.objects.active = rig
bpy.ops.object.mode_set(mode='EDIT')
BONES = [
    # name, head, tail, parent
    ('Root',      (0, 0, .05), (0, 0, .42), None),
    ('Spine',     (0, 0, .42), (0, 0, .68), 'Root'),
    ('Neck',      (0, 0, .68), (0, 0, .78), 'Spine'),
    ('Head',      (0, 0, .78), (0, 0, .96), 'Neck'),
    ('ArmRaise',  (-.17, -.05, .56), (-.26, -.18, .77), 'Spine'),
    ('ArmDown',   (.16, -.05, .57), (.18, -.10, .33), 'Spine'),
    ('LegA',      (-.10, .02, .30), (-.10, .02, .02), 'Root'),
    ('LegB',      (.10, .02, .30), (.10, .02, .02), 'Root'),
    ('Tail1',     (.03, .08, .40), (.12, .12, .52), 'Root'),
    ('Tail2',     (.12, .12, .52), (.19, .14, .60), 'Tail1'),
]
edit = {}
for name, head, tail, parent in BONES:
    b = arm.edit_bones.new(name)
    b.head = W(*head); b.tail = W(*tail)
    if parent: b.parent = edit[parent]
    edit[name] = b
bpy.ops.object.mode_set(mode='OBJECT')
# ---- weights: zone mask x inverse segment distance ------------------------
def seg_dist(p, a, b):
    ab = b - a; t = max(0.0, min(1.0, (p - a).dot(ab) / max(ab.length_squared, 1e-9)))
    return (p - (a + ab * t)).length
def smooth(x, e0, e1):
    t = max(0.0, min(1.0, (x - e0) / (e1 - e0)))
    return t * t * (3 - 2 * t)
SEGS = {n: (W(*h0), W(*t0)) for n, h0, t0, _ in BONES}
TUBES = {'ArmRaise': (.07, .13), 'ArmDown': (.07, .15), 'LegA': (.07, .14), 'LegB': (.07, .14), 'Tail1': (.06, .13), 'Tail2': (.06, .13)}
def zone(name, co, dist):
    zn = (co.z - zmin) / h
    xr = (co.x - xmid) / h
    yr = (co.y - ymid) / h
    if name in TUBES:
        r0, r1 = TUBES[name]
        if dist > r1 * h: return 0.0
        if dist > r0 * h: zone_tube = 1 - smooth(dist, r0 * h, r1 * h)
        else: zone_tube = 1.0
    else: zone_tube = 1.0
    if name == 'Root': return zone_tube
    if name == 'Spine': return smooth(zn, .30, .42) * (1 - smooth(zn, .68, .76))
    if name == 'Neck': return smooth(zn, .62, .70) * (1 - smooth(zn, .78, .84))
    if name == 'Head': return smooth(zn, .74, .82) * (1 - smooth(abs(xr), .22, .32)) * (1 - smooth(yr, .12, .22))
    if name == 'ArmRaise':
        band = smooth(-xr, .14, .20) if zn > .70 else 1.0
        return zone_tube * smooth(-xr, .10, .17) * smooth(zn, .20, .30) * band
    if name == 'ArmDown': return zone_tube * smooth(xr, .10, .17) * smooth(zn, .20, .30)
    if name == 'LegA': return zone_tube * smooth(-xr, .04, .10) * smooth(xr, -.34, -.24) * (1 - smooth(zn, .28, .38))
    if name == 'LegB': return zone_tube * smooth(xr, .04, .10) * smooth(-xr, -.34, -.24) * (1 - smooth(zn, .28, .38))
    if name == 'Tail1': return zone_tube * smooth(yr, .03, .09) * smooth(zn, .08, .18)
    if name == 'Tail2': return zone_tube * smooth(yr, .03, .09) * smooth(zn, .08, .18)
    return 0.0
eps = .03 * h
groups = {}
for name, _, _, _ in BONES:
    groups[name] = body.vertex_groups.new(name=name)
assign = {}
for v in body.data.vertices:
    raw = {}
    for name, (a, b) in SEGS.items():
        d = seg_dist(v.co, SEGS[name][0], SEGS[name][1])
        m = zone(name, v.co, d)
        if m <= 0.0: continue
        raw[name] = m / (d + eps) ** 3
    if not raw: raw['Root'] = 1.0
    total = sum(raw.values())
    top = sorted(raw.items(), key=lambda kv: -kv[1])[:3]
    s = sum(w for _, w in top)
    assign[v.index] = [(n, w / s) for n, w in top]
for v in body.data.vertices:
    for n, w in assign[v.index]:
        groups[n].add([v.index], w, 'REPLACE')
mod = body.modifiers.new('Motion skin', 'ARMATURE'); mod.object = rig
body.parent = rig
# Secondary meshes follow the torso with height blend only.
for o in others:
    pts2 = [v.co for v in o.data.vertices]
    z2min = min(p.z for p in pts2); z2max = max(p.z for p in pts2); h2 = max(z2max - z2min, 1e-6)
    gs = {n: o.vertex_groups.new(name=n) for n in ('Root', 'Spine', 'Head')}
    for v in o.data.vertices:
        zn = (v.co.z - z2min) / h2
        t_head = smooth(zn, .78, .92)
        t_spine = smooth(zn, .30, .55) * (1 - t_head)
        gs['Head'].add([v.index], t_head, 'REPLACE')
        gs['Spine'].add([v.index], t_spine, 'REPLACE')
        gs['Root'].add([v.index], 1 - t_head - t_spine, 'REPLACE')
    m2 = o.modifiers.new('Motion skin', 'ARMATURE'); m2.object = rig
    o.parent = rig
# ---- clips ---------------------------------------------------------------
scene = bpy.context.scene
rig.animation_data_create()
report_clips = {}
from mathutils import Euler, Matrix
MAX_ARM_RAISE_DEG = 20.0
def world_rot_local(bone_name, rx, ry, rz):
    if bone_name == 'ArmRaise':
        rx, ry, rz = (max(-MAX_ARM_RAISE_DEG, min(MAX_ARM_RAISE_DEG, v)) for v in (rx, ry, rz))
    rest = rig.data.bones[bone_name].matrix_local.to_3x3()
    delta = Euler(tuple(math.radians(a) for a in (rx, ry, rz)), 'XYZ').to_matrix()
    return (rest.inverted() @ delta @ rest).to_quaternion()
def world_loc_local(bone_name, dx, dy, dz):
    rest = rig.data.bones[bone_name].matrix_local.to_3x3()
    off = Vector((dx * h, dy * h, dz * h))
    return rest.inverted() @ off
def clip(name, length, keys):
    """keys: (frame, {bone: world-euler-deg}, {bone: world-offset-in-h})"""
    action = bpy.data.actions.new(name)
    rig.animation_data.action = action
    for pb in rig.pose.bones:
        pb.rotation_mode = 'QUATERNION'
        # The source mesh's bind pose has one paw parked beside the face. Keep
        # non-gesture clips in a modest lowered rest pose instead of repeating it.
        pb.rotation_quaternion = world_rot_local('ArmRaise', 0, -18, 0) if pb.name == 'ArmRaise' else (1, 0, 0, 0)
        pb.location = (0, 0, 0)
    for frame, rots, locs in keys:
        for pb in rig.pose.bones:
            if pb.name in rots:
                pb.rotation_quaternion = world_rot_local(pb.name, *rots[pb.name])
            if pb.name in locs:
                pb.location = world_loc_local(pb.name, *locs[pb.name])
            pb.keyframe_insert(data_path='rotation_quaternion', frame=frame, group=pb.name)
            pb.keyframe_insert(data_path='location', frame=frame, group=pb.name)
    rig.animation_data.action = None
    track = rig.animation_data.nla_tracks.new(); track.name = name
    track.strips.new(name, 1, action)
    report_clips[name] = length
# Raised paw sits around head height; ArmRaise rotates about Y to lower/raise.
clip('idle', 60, [
    (1, {'Root': (0, 0, 0)}, {}),
    (18, {'Root': (0, 0, 2), 'Spine': (1, 0, 0), 'Head': (-1, 0, 2)}, {'Root': (0, 0, .006)}),
    (38, {'Root': (0, 0, -2), 'Spine': (-1, 0, 0), 'Head': (1, 0, -2)}, {}),
    (60, {'Root': (0, 0, 0)}, {}),
])
clip('purr', 48, [
    (1, {'Head': (0, 0, 0), 'Spine': (0, 0, 0)}, {}),
    (13, {'Head': (3, 0, 7), 'Spine': (0, 0, -2)}, {'Root': (0, 0, .004)}),
    (30, {'Head': (-2, 0, -5), 'Spine': (0, 0, 2)}, {}),
    (48, {'Head': (0, 0, 0)}, {}),
])
clip('tap_head', 42, [
    (1, {'Head': (0, 0, 0)}, {}),
    (9, {'Head': (14, 0, 4), 'Neck': (6, 0, 0)}, {}),
    (22, {'Head': (-6, 0, -3), 'Neck': (-3, 0, 0)}, {}),
    (42, {'Head': (0, 0, 0)}, {}),
])
clip('wave', 48, [
    (1, {'ArmRaise': (0, -10, 0), 'Head': (0, 0, -6)}, {}),
    (13, {'ArmRaise': (0, -38, 0), 'Head': (0, 0, -12)}, {}),
    (25, {'ArmRaise': (0, -8, 0), 'Head': (0, 0, -6)}, {}),
    (37, {'ArmRaise': (0, -38, 0), 'Head': (0, 0, -12)}, {}),
    (48, {'ArmRaise': (0, -10, 0), 'Head': (0, 0, -6)}, {}),
])
clip('relax', 54, [
    (1, {'ArmRaise': (0, 0, 0), 'Spine': (0, 0, 0)}, {}),
    (16, {'ArmRaise': (0, -38, 0), 'ArmDown': (0, 0, -6), 'Spine': (0, 0, 3)}, {}),
    (38, {'ArmRaise': (0, -30, 0), 'ArmDown': (0, 0, -4), 'Spine': (0, 0, -3)}, {}),
    (54, {'ArmRaise': (0, -38, 0), 'ArmDown': (0, 0, -6), 'Spine': (0, 0, 3)}, {}),
])
clip('walk', 48, [
    (1, {'LegA': (-16, 0, 0), 'LegB': (16, 0, 0), 'Root': (0, 0, 0), 'ArmRaise': (0, -20, 0), 'ArmDown': (8, 0, 0)}, {'Root': (0, 0, 0)}),
    (12, {'LegA': (14, 0, 0), 'LegB': (-14, 0, 0), 'Spine': (0, 4, 0), 'ArmRaise': (0, -34, 0), 'ArmDown': (-8, 0, 0)}, {'Root': (0, 0, .012)}),
    (24, {'LegA': (-16, 0, 0), 'LegB': (16, 0, 0), 'Spine': (0, -4, 0), 'ArmRaise': (0, -20, 0), 'ArmDown': (8, 0, 0)}, {'Root': (0, 0, 0)}),
    (36, {'LegA': (14, 0, 0), 'LegB': (-14, 0, 0), 'Spine': (0, 4, 0), 'ArmRaise': (0, -34, 0), 'ArmDown': (-8, 0, 0)}, {'Root': (0, 0, .012)}),
    (48, {'LegA': (-16, 0, 0), 'LegB': (16, 0, 0), 'Spine': (0, -4, 0), 'ArmRaise': (0, -20, 0), 'ArmDown': (8, 0, 0)}, {'Root': (0, 0, 0)}),
])
clip('sit', 54, [
    (1, {'Root': (0, 0, 0), 'LegA': (0, 0, 0), 'LegB': (0, 0, 0)}, {}),
    (18, {'Root': (-8, 0, 0), 'Spine': (-6, 0, 0), 'LegA': (34, 0, 0), 'LegB': (34, 0, 0), 'Head': (6, 0, 0), 'ArmRaise': (0, -28, 0)}, {'Root': (0, 0, -.055)}),
    (54, {'Root': (-8, 0, 0), 'Spine': (-6, 0, 0), 'LegA': (34, 0, 0), 'LegB': (34, 0, 0), 'Head': (6, 0, 0), 'ArmRaise': (0, -28, 0)}, {'Root': (0, 0, -.055)}),
])
clip('talk', 42, [
    (1, {'Head': (0, 0, 0)}, {}),
    (8, {'Head': (7, 0, 0), 'Neck': (3, 0, 0)}, {}),
    (16, {'Head': (-3, 0, 4), 'Neck': (-1, 0, 0)}, {}),
    (24, {'Head': (8, 0, -3), 'Neck': (3, 0, 0)}, {}),
    (32, {'Head': (-2, 0, 0)}, {}),
    (42, {'Head': (0, 0, 0)}, {}),
])
clip('look_around', 66, [
    (1, {'Head': (0, 0, 0)}, {}),
    (14, {'Head': (2, -8, -26), 'Neck': (0, -3, -8)}, {}),
    (30, {'Head': (2, 6, 24), 'Neck': (0, 3, 8)}, {}),
    (46, {'Head': (-3, 0, -10), 'Neck': (0, 0, -3)}, {}),
    (66, {'Head': (0, 0, 0)}, {}),
])
clip('tap_belly', 48, [
    (1, {'ArmRaise': (0, -18, 0), 'Head': (0, 0, 0)}, {}),
    (12, {'ArmRaise': (8, -30, 0), 'Head': (12, 0, 6), 'Neck': (5, 0, 0)}, {}),
    (24, {'ArmRaise': (4, -24, 0), 'Head': (10, 0, 5)}, {}),
    (36, {'ArmRaise': (8, -30, 0), 'Head': (12, 0, 6)}, {}),
    (48, {'ArmRaise': (0, -18, 0), 'Head': (0, 0, 0)}, {}),
])
clip('tap_paw', 48, [
    (1, {'ArmRaise': (0, -18, 0), 'Head': (0, 0, 0)}, {}),
    (14, {'ArmRaise': (12, -34, 0), 'Head': (10, 0, 8), 'Neck': (4, 0, 2)}, {}),
    (28, {'ArmRaise': (8, -28, 0), 'Head': (8, 0, 6)}, {}),
    (48, {'ArmRaise': (0, -18, 0), 'Head': (0, 0, 0)}, {}),
])
clip('stretch', 54, [
    (1, {'Spine': (0, 0, 0), 'Head': (0, 0, 0), 'ArmRaise': (0, 0, 0)}, {}),
    (16, {'Spine': (12, 0, 0), 'Head': (-12, 0, 0), 'Neck': (-5, 0, 0), 'ArmRaise': (0, 12, 0), 'ArmDown': (0, 0, 8)}, {'Root': (0, 0, .014)}),
    (36, {'Spine': (12, 0, 0), 'Head': (-12, 0, 0), 'Neck': (-5, 0, 0), 'ArmRaise': (0, 12, 0), 'ArmDown': (0, 0, 8)}, {'Root': (0, 0, .014)}),
    (54, {'Spine': (0, 0, 0), 'Head': (0, 0, 0), 'ArmRaise': (0, 0, 0)}, {}),
])
scene.frame_start = 1; scene.frame_end = 66; scene.render.fps = 12
scene.frame_set(1)
# ---- export ---------------------------------------------------------------
bpy.ops.object.select_all(action='SELECT')
bpy.ops.export_scene.gltf(filepath=out, export_format='GLB', export_animations=True, export_animation_mode='NLA_TRACKS', export_skins=True)
# ---- pose review stills ---------------------------------------------------
scene.render.engine = 'CYCLES'; scene.cycles.samples = 8; scene.cycles.use_denoising = True
scene.render.resolution_x = 480; scene.render.resolution_y = 720; scene.render.resolution_percentage = 100
scene.render.image_settings.file_format = 'PNG'
scene.world.color = (.055, .055, .075)
def lamp(name, pos, target, energy):
    d = bpy.data.lights.new(name, 'AREA'); d.energy = energy; d.size = 2.2
    o = bpy.data.objects.new(name, d); scene.collection.objects.link(o)
    o.location = pos; o.rotation_euler = (Vector(target) - Vector(pos)).to_track_quat('-Z', 'Y').to_euler()
lamp('key', (xmid - 1.6 * h, ymid - 2.4 * h, zmin + 1.6 * h), (xmid, ymid, zmin + .45 * h), 900)
lamp('fill', (xmid + 1.8 * h, ymid - 1.6 * h, zmin + 1.1 * h), (xmid, ymid, zmin + .45 * h), 350)
camd = bpy.data.cameras.new('Pose camera'); cam = bpy.data.objects.new('Pose camera', camd)
scene.collection.objects.link(cam); scene.camera = cam
camd.type = 'ORTHO'; camd.ortho_scale = 1.55 * h
cam.location = (xmid - .9 * h, ymid - 2.6 * h, zmin + .95 * h)
cam.rotation_euler = (Vector((xmid, ymid, zmin + .46 * h)) - cam.location).to_track_quat('-Z', 'Y').to_euler()
outdir = os.path.dirname(out)
SIG = {'idle': 18, 'purr': 13, 'tap_head': 9, 'wave': 13, 'relax': 16, 'walk': 12, 'sit': 18, 'talk': 8, 'look_around': 14, 'tap_belly': 12, 'tap_paw': 14, 'stretch': 16}
for name, frame in SIG.items():
    for tr in rig.animation_data.nla_tracks:
        tr.mute = (tr.name != name)
    scene.frame_set(frame)
    scene.render.filepath = os.path.join(outdir, 'pose-%s.png' % name)
    bpy.ops.render.render(write_still=True)
for tr in rig.animation_data.nla_tracks:
    tr.mute = False
with open(os.path.join(outdir, 'motion-report.json'), 'w') as f:
    json.dump({'status': 'experiment', 'bones': [b[0] for b in BONES], 'clips': report_clips,
               'weighting': 'zone-masked inverse segment distance, top-3 normalized',
               'blink': 'omitted: no morph targets on this mesh',
               'lip_sync': False, 'android_tested': False,
               'arm_raise_safe_angle_limit_deg': MAX_ARM_RAISE_DEG,
               'limitations': ['Raised-paw source geometry overlaps the cheek/whiskers; ArmRaise range is deliberately conservative.']}, f, indent=2)
print('GLB_BYTES', os.path.getsize(out), flush=True)
