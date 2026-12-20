"""Research-only alternate image-to-3D via public Stability AI demo.
Output is unrigged and not eligible for release until separate license, shape,
UV, mobile and user review. Stability AI Community License has conditions.
"""
import json,pathlib,shutil,sys
from PIL import Image,ImageFilter
from gradio_client import Client,handle_file
src=pathlib.Path(sys.argv[1]).resolve();out=pathlib.Path(sys.argv[2]).resolve();out.mkdir(parents=True,exist_ok=True)
# The demo only initializes its hidden foreground state when the input alpha
# contains transparent pixels. Use the previously prepared project mask; the
# mask is approximate and may lose thin whiskers, so this is only a comparison.
mask=src.parent/'gray-front-projection-mask.png'
if not mask.exists():raise RuntimeError('Project mask missing')
im=Image.open(src).convert('RGBA');alpha=Image.open(mask).convert('L')
if alpha.size!=im.size:raise RuntimeError('Mask dimensions mismatch')
im.putalpha(alpha.filter(ImageFilter.MaxFilter(3)));masked=out/'masked-input.png';im.save(masked)
c=Client('stabilityai/stable-fast-3d',verbose=False)
# The Space keeps foreground preparation in Gradio session state. Initialize
# that state first; raw calls to the inference button fail on an empty state.
c.predict(image=handle_file(str(masked)),fr=.85,api_name='/requires_bg_remove')
r=None
for attempt in range(2):
 r=c.predict(input_image=handle_file(str(masked)),foreground_ratio=.85,remesh_option='None',vertex_count=-1,texture_size=2048,api_name='/run_button')
 if isinstance(r,(tuple,list)) and len(r)==2 and r[1]:break
if not isinstance(r,(tuple,list)) or len(r)!=2:raise RuntimeError('Unexpected demo response')
p=r[1]
if isinstance(p,dict):p=p.get('path')
if not isinstance(p,str):raise RuntimeError('No downloadable model')
p=pathlib.Path(p)
if not p.is_file() or p.open('rb').read(4)!=b'glTF':raise RuntimeError('Output is not GLB')
shutil.copyfile(p,out/'candidate.glb')
(out/'provenance.json').write_text(json.dumps({'service':'stabilityai/stable-fast-3d','texture_size':2048,'usage':'comparison only, unrigged, unverified', 'license':'Stability AI Community License; commercial use/registration and revenue terms require review before use'},indent=2))
print('candidate bytes',p.stat().st_size)
