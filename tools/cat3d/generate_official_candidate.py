"""Experimental new image-to-3D candidate through Microsoft's public Space.

Runs in GitHub Actions only. No credentials or paid endpoint are used.
Result is an unrigged, high-poly alternative, not a replacement or a release.
Space availability, quota, model dependency licences and output quality vary.
"""
import json,os,pathlib,shutil,sys
from gradio_client import Client,handle_file
source=pathlib.Path(sys.argv[1]).resolve();out=pathlib.Path(sys.argv[2]).resolve();out.mkdir(parents=True,exist_ok=True)
if not source.is_file():raise SystemExit('Reference missing')
client=Client('microsoft/TRELLIS.2',verbose=False)
result=client.predict(image=handle_file(str(source)),seed=47,pipeline_type='1024',ss_guidance_strength=7.5,ss_guidance_rescale=.7,ss_sampling_steps=12,ss_rescale_t=5.0,shape_slat_guidance_strength=7.5,shape_slat_guidance_rescale=.5,shape_slat_sampling_steps=12,shape_slat_rescale_t=3.0,tex_slat_guidance_strength=1.0,tex_slat_guidance_rescale=0.0,tex_slat_sampling_steps=12,tex_slat_rescale_t=3.0,decimation_target=100000,texture_size=2048,api_name='/generate_glb')
if isinstance(result,dict):result=result.get('path')
if isinstance(result,(tuple,list)) and len(result)==1:result=result[0]
if not isinstance(result,str):raise RuntimeError('Unexpected Space output type')
p=pathlib.Path(result)
if not p.is_file() or p.stat().st_size<1000 or p.open('rb').read(4)!=b'glTF':raise RuntimeError('Space did not return a GLB file')
shutil.copyfile(p,out/'official-trellis-candidate.glb')
(out/'candidate.json').write_text(json.dumps({'source':'microsoft/TRELLIS.2 public Space','seed':47,'resolution':1024,'requested_face_budget':100000,'requested_texture':2048,'status':'unrigged candidate; requires multi-view visual and mobile review before selection'},indent=2))
print('Candidate GLB saved, bytes:',p.stat().st_size)
