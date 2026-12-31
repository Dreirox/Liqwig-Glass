"""Package the helper and, for the Windows release, its native backdrop."""
from pathlib import Path
import argparse, hashlib, io, json, struct, zipfile

root=Path(__file__).resolve().parents[1]
mod=root/'source/bitwig-liquid-glass'
parser=argparse.ArgumentParser()
parser.add_argument('--existing-native', action='store_true')
parser.add_argument('--port614',action='store_true')
args=parser.parse_args()
if args.port614:mod=root/'bitwig-liquid-glass'
version='6.1.4' if args.port614 else '6.1'
name='existing-native' if args.existing_native else 'windows-x64'
number='0.6.5'
# The Patchbay Launcher only finds <mod-id>-<version>.zip.
out=root/'dist'/(mod.name+'-'+number+('' if args.port614 and not args.existing_native else '-bitwig-'+version+'-'+name)+'.zip')
out.parent.mkdir(exist_ok=True)
manifest=json.loads((mod/'mod.json').read_text(encoding='utf-8'))
assert manifest['mod']['id']==mod.name and manifest['mod']['version']==number
assert manifest['built_against']['bitwig_version']==version
assert manifest['mod']['name'].startswith(manifest['mod']['area']+': ') # otherwise Patchbay shows two categories
parts={k:(mod/k).read_bytes() for k in ('README.md','helper.jar','actions.properties','preferences.properties','theme/liquid-glass-theme.bte')}
parts['LICENSE']=(root/'LICENSE').read_bytes()
parts['README.md']=parts['README.md'].replace(b'Bitwig Studio 6.1 and Patchbay',('Bitwig Studio '+version+' and Patchbay').encode())
with zipfile.ZipFile(io.BytesIO(parts['helper.jar'])) as jar:
    assert jar.testzip() is None
    assert {'LiquidGlassNativeProbe.class','GlassProbe.class','dev/dreirox/glass/GlassState.class'}<=set(jar.namelist())
    assert all(not x.startswith(('com/bitwig/','bml/')) for x in jar.namelist())
    assert b'glass_theme_map_v39' not in jar.read('dev/dreirox/glass/GlassPrefs.class')
if not args.existing_native:
    dll=(root/'build/liqwig-glass.dll').read_bytes()
    assert dll[:2]==b'MZ'
    offset=struct.unpack_from('<I',dll,60)[0]
    assert dll[offset:offset+6]==b'PE\x00\x00\x64\x86'
    assert struct.unpack_from('<H',dll,offset+22)[0]&0x2000
    assert b'Java_LiquidGlassNativeProbe_snapshot\x00' in dll
    key='native/liqwig-glass.dll'
    parts[key]=dll
    manifest['resources']['windows-backdrop']={'kind':'file','path':key,'media_type':'application/octet-stream'}
parts['mod.json']=(json.dumps(manifest,ensure_ascii=False,indent=2)+'\n').encode()
if args.port614 and not args.existing_native:
    (mod/'mod.json').write_bytes(parts['mod.json']) # the copy in the repository has to match the one in the ZIP
with zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED) as z:
    for k,data in sorted(parts.items()):
        z.writestr(mod.name+'/'+k,data)
with zipfile.ZipFile(out) as z:
    assert z.testzip() is None
    assert all(mod.name+'/'+r['path'] in z.namelist() for r in manifest['resources'].values())
out.with_suffix('.zip.sha256').write_text(hashlib.sha256(out.read_bytes()).hexdigest()+'  '+out.name+'\n')
print(out)
