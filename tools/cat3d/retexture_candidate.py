"""Use a public image-guided retexturing Space on the existing unrigged mesh.

The output is an isolated, unrigged comparison, never a release asset. External
service terms and quotas apply. Inspect geometry, UVs, textures and all angles;
the service can change topology/materials and does not preserve the rig.
"""
import json,os,pathlib,shutil,sys
from gradio_client import Client,handle_file
mesh=pathlib.Path(sys.argv[1]).resolve();image=pathlib.Path(sys.argv[2]).resolve();out=pathlib.Path(sys.argv[3]).resolve();out.mkdir(parents=True,exist_ok=True)
if not mesh.is_file() or not image.is_file():raise SystemExit('Missing input mesh or image')
c=Client('Upsampler/trellis-2',verbose=False)
seed=int(os.environ.get('PURRSI_RETEXTURE_SEED','152'))
r=c.predict(mesh_file=handle_file(str(mesh)),image=handle_file(str(image)),seed=seed,resolution='1024',texture_size=2048,api_name='/texture_mesh')
if isinstance(r,dict):r=r.get('path')
if isinstance(r,(tuple,list)) and len(r)==1:r=r[0]
if not isinstance(r,str):raise RuntimeError('Unexpected retexturing output')
p=pathlib.Path(r)
if not p.is_file() or p.stat().st_size<1000 or p.open('rb').read(4)!=b'glTF':raise RuntimeError('No valid GLB returned')
shutil.copyfile(p,out/'candidate-retextured.glb')
(out/'provenance.json').write_text(json.dumps({'service':'Upsampler/trellis-2 third-party public Space','method':'image-guided retexturing','seed':seed,'texture_size':2048,'resolution':'1024','rig_preservation':'not expected','usage':'comparison only; not validated'},indent=2))
print('Candidate saved bytes:',p.stat().st_size)
