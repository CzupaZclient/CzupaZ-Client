import os,subprocess as sp,hashlib,zipfile,concurrent.futures as cf,re
from pathlib import Path
ls=[]
for f in ['downloads','libraries','mods']:
 for line in open('proto/'+f+'.txt'):
  a=line.strip().split('|')
  if a[0]!='1.21.11':continue
  url,h=a[-2:];n=url.split('/')[-1]
  if n.startswith(('netty-buffer-','netty-common-','fabric-loader','sponge-mixin','fabric-api-','joml-','lwjgl-glfw-','lwjgl-3','gson-','brigadier-','authlib-','datafixerupper-','guava-','slf4j-api','fastutil-','asm-')) and 'natives' not in n:ls.append((n,url,h))
ls.insert(0,('client.jar','https://piston-data.mojang.com/v1/objects/ba2df812c2d12e0219c489c4cd9a5e1f0760f5bd/client.jar','1473c9489ac50fda3c435049a76a70d61a10b8610db27f5ba9d8756b686cd3bd'))
ls.append(('yarn.jar','https://maven.fabricmc.net/net/fabricmc/yarn/1.21.11+build.4/yarn-1.21.11+build.4-v2.jar','6c83c43ccc56c1264deca4d61326eb97879f3131459dffd4618c948e449ace1a'))
def get(t):
 n,u,h=t;p=Path('lib/'+n)
 if not p.exists():sp.run(['curl','-fsSL','--retry','1',u,'-o',str(p)])
 if not p.exists() or h and hashlib.new({40:'sha1',64:'sha256',128:'sha512'}[len(h)],p.read_bytes()).hexdigest()!=h:raise ValueError(n)
 if n.startswith('fabric-api-'):
  z=zipfile.ZipFile(p)
  for m in z.namelist():
   if 'fabric-networking-api-' in m or 'fabric-api-base-' in m or 'fabric-rendering-v1-' in m:Path('lib/'+m.split('/')[-1]).write_bytes(z.read(m))
 if n=='client.jar':
  Path('lib/inter.tiny').write_bytes(zipfile.ZipFile('lib/mappings.jar').read('mappings/mappings.tiny'))
  sp.run(['java','-Xmx1500m','-jar','lib/remap.jar',str(p),'lib/mc.jar','lib/inter.tiny','official','intermediary','--ignoreConflicts'],check=True)
with cf.ThreadPoolExecutor(12) as pool:list(pool.map(get,ls))
