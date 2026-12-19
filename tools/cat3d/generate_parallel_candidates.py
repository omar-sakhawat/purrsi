"""Generate a 3D comparison through explicitly user-requested public tools.
Never a release asset. External Space quotas, licence and reliability vary.
"""
import json,pathlib,shutil,sys
from gradio_client import Client,handle_file
service,source,out=sys.argv[1:];source=pathlib.Path(source).resolve();out=pathlib.Path(out).resolve();out.mkdir(parents=True,exist_ok=True)
if service=='comfy':
 c=Client('shaunalpha/Terellis2',verbose=False)
 result=c.predict(upload=handle_file(str(source)),api_name='/generate')
 name='shaunalpha/Terellis2';opts={'pipeline':'Comfy-Org TRELLIS.2'}
elif service=='seed':
 c=Client('Upsampler/trellis-2',verbose=False)
 result=c.predict(image=handle_file(str(source)),seed=915,resolution='1024',decimation_target=140000,texture_size=2048,api_name='/image_to_glb')
 name='Upsampler/trellis-2';opts={'seed':915,'resolution':1024,'target_faces':140000,'texture_size':2048}
else:raise SystemExit('Unknown study')
if isinstance(result,(list,tuple)):result=result[-1]
if isinstance(result,dict):result=result.get('path')
if not isinstance(result,str):raise RuntimeError('Unrecognized response')
p=pathlib.Path(result)
if not p.is_file() or p.stat().st_size<1024 or p.open('rb').read(4)!=b'glTF':raise RuntimeError('Service did not return a GLB')
shutil.copyfile(p,out/'candidate.glb')
(out/'provenance.json').write_text(json.dumps({'service':name,'settings':opts,'status':'experimental candidate, not validated; model service and dependency licensing must be reviewed before release'},indent=2))
print('GLB bytes',p.stat().st_size)
