from pathlib import Path
import tempfile, os, shutil, subprocess
root=Path(__file__).resolve().parents[1]
mod=root/'bitwig-liquid-glass'
deps=os.pathsep.join(str(p) for p in (root/'deps').glob('*.jar'))
if not deps: raise SystemExit('See BUILD.md for the required local dependencies.')
def run(*args,**kw):
    subprocess.run(list(map(str,args)),check=True,**kw)
with tempfile.TemporaryDirectory() as work:
    tmp=Path(work)
    classes=tmp/'classes'
    classes.mkdir()
    run('java','-m','jdk.compiler/com.sun.tools.javac.Main','-source','21','-target','21','-encoding','UTF-8','-cp',deps,'-d',classes,*sorted((mod/'src').rglob('*.java')))
    (classes/'liquid-glass').mkdir()
    shutil.copyfile(mod/'theme/liquid-glass-theme.bte',classes/'liquid-glass/theme.bte')
    cp=str(classes)+os.pathsep+deps
    run('java','-m','jdk.compiler/com.sun.tools.javac.Main','-source','21','-target','21','-encoding','UTF-8','-cp',cp,'-d',tmp,*sorted((root/'tests').glob('*.java')))
    for name in ['Beta5Test','Beta1Rc4Test']:
        run('java','-cp',str(tmp)+os.pathsep+cp,name,env=dict(os.environ,LOCALAPPDATA=str(tmp/name)))
    run('java','-m','jdk.jartool/sun.tools.jar.Main','--create','--file',tmp/'helper.jar','-C',classes,'.')
    shutil.copyfile(tmp/'helper.jar',mod/'helper.jar')
