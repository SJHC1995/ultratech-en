"""Read-only preflight for reloads: authored assets override generated assets.

This checks a point-in-time snapshot, not an inter-process lock. Do not run a
resource-producing Gradle task concurrently with a client resource reload.
"""
import argparse
import json
import os
from pathlib import Path
import zipfile

ROOT=Path(__file__).resolve().parents[1]
MERGED_LANGS={'assets/ultratech/lang/en_us.json','assets/ultratech/lang/zh_cn.json'}
CRITICAL_PREFIXES=('assets/ultratech/blockstates/',
    'assets/ultratech/geometry/copper_',
    'assets/ultratech/models/block/water_wheel','assets/ultratech/textures/block/water_wheel',
    'assets/ultratech/models/item/water_wheel','assets/ultratech/models/block/conduit_bundle',
    'assets/ultratech/models/item/conduit_bundle','assets/ultratech/textures/block/conduit/',
    'assets/ultratech/models/block/creative_power_shell','assets/ultratech/models/block/creative_energy_core',
    'assets/ultratech/models/item/creative_energy_core','assets/ultratech/textures/block/creative_power/')


def effective_assets(root):
    files={}
    for source in ('src/generated/resources','src/main/resources'):
        base=root/source
        for directory,_,names in os.walk(base/'assets'):
            for name in names:
                p=Path(directory)/name
                files[p.relative_to(base).as_posix()]=p
    return files


def expected_language(root,relative):
    merged={}
    for source in ('src/generated/resources','src/main/resources'):
        p=root/source/relative
        if p.exists():merged.update(json.loads(p.read_text(encoding='utf-8-sig')))
    return merged


def audit(root,jar=None,quick=False):
    expected=effective_assets(root)
    if not expected:raise ValueError('No source assets found; refusing an empty successful preflight')
    missing=[];mismatch=[];unstable=[]
    byte_checked=0;size_checked=0
    archive=zipfile.ZipFile(jar) if jar else None
    try:
        for relative,source in expected.items():
            try:
                if quick and relative not in MERGED_LANGS and not relative.startswith(CRITICAL_PREFIXES):
                    wanted_size=source.stat().st_size
                    actual_size=archive.getinfo(relative).file_size if archive else (root/'build/resources/main'/relative).stat().st_size
                    size_checked+=1
                    if actual_size!=wanted_size:mismatch.append(relative)
                    continue
                byte_checked+=1
                before=source.stat()
                wanted=source.read_bytes()
                after=source.stat()
                if (before.st_size,before.st_mtime_ns)!=(after.st_size,after.st_mtime_ns):
                    unstable.append(relative);continue
                if archive:
                    actual=archive.read(relative)
                else:
                    target=root/'build/resources/main'/relative
                    before=target.stat();actual=target.read_bytes();after=target.stat()
                    if (before.st_size,before.st_mtime_ns)!=(after.st_size,after.st_mtime_ns):
                        unstable.append(relative);continue
            except (FileNotFoundError,KeyError):
                missing.append(relative);continue
            except OSError:
                unstable.append(relative);continue
            if relative in MERGED_LANGS:
                try:matches=json.loads(actual.decode('utf-8-sig'))==expected_language(root,relative)
                except (ValueError,UnicodeError):matches=False
            else:matches=actual==wanted
            if not matches:mismatch.append(relative)
    finally:
        if archive:archive.close()
    return {'ready':not(missing or mismatch or unstable),'checked_assets':len(expected),
            'mode':'coverage/size plus critical byte comparison' if quick else 'full byte/merged-language comparison',
            'byte_checked_assets':byte_checked,'size_checked_assets':size_checked,
            'target':str(jar or root/'build/resources/main'),
            'missing':missing,'mismatch':mismatch,'unstable':unstable,
            'priority':'main overrides generated; en_us/zh_cn merge uses authored values',
            'point_in_time_only':True}


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--jar',type=Path,help='Also usable to audit a built mod archive instead of development output')
    parser.add_argument('--quick',action='store_true',help='Coverage/size for all assets; byte checks for critical models/materials and languages')
    parser.add_argument('--report',type=Path,default=ROOT/'tmp/client-resource-preflight/latest.json')
    args=parser.parse_args()
    report=audit(ROOT,args.jar,args.quick)
    args.report.parent.mkdir(parents=True,exist_ok=True)
    args.report.write_text(json.dumps(report,indent=2)+'\n',encoding='ascii')
    counts=', '.join(f'{name}={len(report[name])}' for name in ('missing','mismatch','unstable'))
    print(('PASS' if report['ready'] else 'BLOCKED')+f": {report['checked_assets']} client assets; "+counts)
    if not report['ready']:
        print('Finish runData/build before reload. See '+str(args.report))
        raise SystemExit(1)


if __name__=='__main__':main()
