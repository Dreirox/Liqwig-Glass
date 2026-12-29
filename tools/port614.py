"""Build the separate Windows 6.1.4 helper from the Beta 1 source and BML 0.36.0-dev.17 SDK files."""
import re,json,zipfile,sys,tempfile,subprocess,shutil,gzip,os
from pathlib import Path
src=Path(__file__).resolve().parents[1]
mod=src/'bitwig-liquid-glass'
dest=Path(sys.argv[2]).resolve()
if dest.exists():raise SystemExit('Choose a new port output directory')
sdk=zipfile.ZipFile(sys.argv[1])
def sdkfile(suffix):
 name,=[n for n in sdk.namelist() if n.endswith('/'+suffix)]
 return sdk.read(name)
def javac(*args):
 subprocess.run(['java','-m','jdk.compiler/com.sun.tools.javac.Main','-encoding','UTF-8','-source','21','-target','21',*map(str,args)],check=True)
with tempfile.TemporaryDirectory() as td:
 tmp=Path(td)
 data=json.loads((mod/'mod.json').read_text())
 targets={}
 for k,v in data['targets'].items():
  targets.setdefault((v['owner'].replace('.','/'),v['name'],v['descriptor']),[]).append(k)
 C={}; fields={}; seen=set()
 with gzip.open(__import__('io').BytesIO(sdkfile('maps/windows-6.1-map1/remap/windows-6.1.4__windows-6.1.tsv.gz')),'rt') as lines, (tmp/'port.tsv').open('w',encoding='utf-8',newline='\n') as out:
  for line in lines:
   a=line.rstrip('\n').split('\t')
   if a[0]=='C':
    if a[2] in seen:raise ValueError(a)
    seen.add(a[2]);C[a[1]]=a[2];v=['C',a[2],a[1]]
   elif a[0]=='H':v=['H',C.get(a[1],a[1]),C.get(a[2],a[2])]
   else:
    v=a[:1]+a[4:]+a[1:4]
    if a[0]=='F' and a[4] in ['dpz','dpA']:fields[tuple(a[4:])]=a[2]
    if a[0]=='M' and tuple(a[4:]) in targets:
     for k in targets.pop(tuple(a[4:])):
      data['targets'][k].update(owner=a[1].replace('/','.'),name=a[2],descriptor=a[3])
   print(*v,sep='\t',file=out)
 assert not targets,targets
 reverse={b:a for a,b in C.items()}
 for h in data['hooks']:
  b=h['bridge']
  b['descriptor']=re.sub(r'L([^;]+);',lambda m:'L'+reverse.get(m[1],m[1])+';',b['descriptor'])
 data['built_against']['bitwig_version']='6.1.4'
 data['mod']['version']='0.6.0-beta.2.0.2.614'
 # Keep path comparisons in 6.1 vocabulary, including string switches and compound paths.
 # Only include aliases needed by the mod. Translate the two reflected gradient fields explicitly.
 stage=tmp/'src';shutil.copytree(mod/'src',stage)
 source='\n'.join(f.read_text(encoding='utf8') for f in stage.rglob('*.java'))
 words=set(re.findall(r'[A-Za-z0-9_$]+',source))
 aliases=[]
 for target,old in C.items():
  if target==old or old.split('/')[-1] not in words:continue
  if '/' in old and not old.startswith('com/bitwig/flt/widget/core/'):continue
  aliases.append('case "'+target.replace('/','.')+'" -> "'+old.replace('/','.')+'";')
 p=stage/'GlassProbe.java'
 s=p.read_text(encoding='utf8').replace('gradientField(c,"qKA")','gradientField(c,"'+fields['dpz','qKA','Ljava/util/List;']+'")').replace('gradientField(c,"TUp")','gradientField(c,"'+fields['dpA','TUp','LIeo;']+'")')
 s=re.sub(r'(\w+(?:\.xxo\(\))?)\.getClass\(\)\.getName\(\)',r'WidgetAlias.name(\1)',s)
 p.write_text(s,encoding='utf8')
 (stage/'WidgetAlias.java').write_text('final class WidgetAlias { private static final ClassValue<String> NAMES=new ClassValue<>(){protected String computeValue(Class<?> c){String n=c.getName();return switch(n){'+'\n'.join(aliases)+'default -> n;};}};static String name(Object o){return NAMES.get(o.getClass());}}')
 classes=tmp/'classes';classes.mkdir()
 javac('-cp',os.pathsep.join(map(str,(src/'deps').glob('*.jar'))),'-d',classes,*stage.rglob('*.java'))
 with zipfile.ZipFile(tmp/'input.jar','w') as z:
  for f in classes.rglob('*.class'):z.write(f,f.relative_to(classes))
  z.write(mod/'theme/liquid-glass-theme.bte','liquid-glass/theme.bte')
 # The port already handles reflection and aliases. Use the SDK's type/member translation
 # locally without embedding a second reflection bridge or a copy of the map.
 code=sdkfile('loader/tools/src/HelperBytecodeRemapper.java').decode()
 assert code.count('patchReflectionCalls(mapping,bridge);')==1
 (tmp/'HelperBytecodeRemapper.java').write_text(code.replace('patchReflectionCalls(mapping,bridge);',''),encoding='utf8')
 javac('-d',tmp,tmp/'HelperBytecodeRemapper.java')
 subprocess.run(['java','-Xmx1200m','-cp',str(tmp),'HelperBytecodeRemapper',str(tmp/'input.jar'),str(tmp/'helper.jar'),str(tmp/'port.tsv'),str(tmp/'none'),str(tmp/'report.txt'),'bitwig-liquid-glass'],check=True)
 assert 'warnings=0' in (tmp/'report.txt').read_text()
 shutil.copytree(mod,dest,ignore=shutil.ignore_patterns('src','build.json'))
 (dest/'mod.json').write_text(json.dumps(data,indent=2,ensure_ascii=False)+'\n',encoding='utf8')
 shutil.copyfile(tmp/'helper.jar',dest/'helper.jar')
 print(len(aliases),'class aliases')
