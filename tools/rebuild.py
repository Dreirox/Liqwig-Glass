from pathlib import Path
import tempfile, os, shutil, subprocess
# Rc17Test uses Bitwig 6.1.4 class names, so it only compiles against the 6.1.4 port.
root=Path(__file__).resolve().parents[1]
mod=root/'source/bitwig-liquid-glass'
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
    run('java','-m','jdk.compiler/com.sun.tools.javac.Main','-source','21','-target','21','-encoding','UTF-8','-cp',cp,'-d',tmp,*sorted(t for t in (root/'tests').glob('*.java') if t.name!='Rc17Test.java'))
    for name in ['Beta5Test','Beta1Rc4Test','Rc5Test','Rc7Test','Rc8Test','Rc9Test']:
        run('java','-cp',str(tmp)+os.pathsep+cp,name,env=dict(os.environ,LOCALAPPDATA=str(tmp/name)))
    run('java','-m','jdk.jartool/sun.tools.jar.Main','--create','--file',tmp/'helper.jar','-C',classes,'.')
    for name in ['Beta5Test','Rc5Test']:
        run('java','-cp',str(tmp)+os.pathsep+cp,name,'reload',env=dict(os.environ,LOCALAPPDATA=str(tmp/name)))
    shutil.copyfile(tmp/'helper.jar',mod/'helper.jar')
