"""Transcode embedded EXT_texture_webp images into core glTF PNG for review.

Used only in GitHub CI. The original GLB remains unchanged. Geometry and UV
buffers are copied verbatim. Not a general glTF rewriting library.
"""
import io,json,struct,sys
from PIL import Image
raw=open(sys.argv[1],'rb').read();magic,version,total=struct.unpack_from('<4sII',raw,0)
if magic!=b'glTF' or version!=2 or total!=len(raw):raise ValueError('Invalid GLB')
pos=12;chunks=[]
while pos<len(raw):
 n,t=struct.unpack_from('<II',raw,pos);pos+=8;chunks.append((t,raw[pos:pos+n]));pos+=n
if len(chunks)!=2 or chunks[0][0]!=0x4e4f534a or chunks[1][0]!=0x004e4942:raise ValueError('Unsupported GLB chunks')
j=json.loads(chunks[0][1]);binary=bytearray(chunks[1][1]);assert len(j['buffers'])==1
converted=0
for image in j.get('images',[]):
 if image.get('mimeType')!='image/webp':continue
 view=j['bufferViews'][image['bufferView']]
 if view.get('buffer',0)!=0:raise ValueError('External buffer')
 start=view.get('byteOffset',0);end=start+view['byteLength'];im=Image.open(io.BytesIO(binary[start:end]));p=io.BytesIO();im.save(p,format='PNG');data=p.getvalue()
 while len(binary)%4:binary.append(0)
 image['bufferView']=len(j['bufferViews']);j['bufferViews'].append({'buffer':0,'byteOffset':len(binary),'byteLength':len(data)});binary.extend(data);image['mimeType']='image/png';converted+=1
for texture in j.get('textures',[]):
 ex=texture.get('extensions',{});webp=ex.pop('EXT_texture_webp',None)
 if webp is not None:texture['source']=webp['source']
 if not ex:texture.pop('extensions',None)
for key in ['extensionsUsed','extensionsRequired']:
 if key in j:
  j[key]=[x for x in j[key] if x!='EXT_texture_webp']
  if not j[key]:del j[key]
j['buffers'][0]['byteLength']=len(binary)
while len(binary)%4:binary.append(0)
js=json.dumps(j,separators=(',',':')).encode()
while len(js)%4:js+=b' '
length=12+8+len(js)+8+len(binary)
with open(sys.argv[2],'wb') as f:f.write(struct.pack('<4sII',b'glTF',2,length));f.write(struct.pack('<II',len(js),0x4e4f534a));f.write(js);f.write(struct.pack('<II',len(binary),0x004e4942));f.write(binary)
print('Converted embedded WebP images:',converted,'bytes:',length)
if converted==0:raise RuntimeError('No WebP images converted')
