"""Add a local SRG-to-Parchment refmap to the pinned MC Pilot dev artifact.

The upstream v0.20.2 Forge 1.20.1 jar declares mct.refmap.json but omits it.
No class bytecode is changed. Never redistribute this local compatibility jar.
"""
from __future__ import annotations

import hashlib
import json
from pathlib import Path
import re
import struct
import zipfile


ROOT = Path(__file__).resolve().parents[1]
AUDIT = ROOT / 'tmp/conduit-client-audit'
EXPECTED = 'c4fbd56e3b3e1edfd41752228c8742303291dfe04ab673f57d27ccf627268e8f'


def utf8_constants(data):
    if data[:4] != b'\xca\xfe\xba\xbe':
        raise ValueError('Not a JVM class')
    count = struct.unpack_from('>H', data, 8)[0]
    offset, index = 10, 1
    while index < count:
        tag = data[offset]
        offset += 1
        if tag == 1:
            size = struct.unpack_from('>H', data, offset)[0]
            offset += 2
            yield data[offset:offset + size].decode('utf-8', errors='replace')
            offset += size
        elif tag in (3, 4):
            offset += 4
        elif tag in (5, 6):
            offset += 8
            index += 1
        elif tag in (7, 8, 16, 19, 20):
            offset += 2
        elif tag in (9, 10, 11, 12, 17, 18):
            offset += 4
        elif tag == 15:
            offset += 3
        else:
            raise ValueError('Unknown JVM constant pool tag ' + str(tag))
        index += 1


def main():
    source = AUDIT / 'mct-client-mod-forge-1.20.1.jar'
    original = source.read_bytes()
    if hashlib.sha256(original).hexdigest() != EXPECTED:
        raise ValueError('Upstream artifact checksum mismatch')
    names = {}
    for line in (ROOT / 'build/createSrgToMcp/output.srg').read_text(encoding='ascii').splitlines():
        tokens = line.split()
        if tokens[0] in ('MD:', 'FD:'):
            before = tokens[1].rsplit('/', 1)[-1]
            after = tokens[3 if tokens[0] == 'MD:' else 2].rsplit('/', 1)[-1]
            names[before] = after
    pattern = re.compile(r'\b[mf]_\d+_\b')
    mappings, unresolved = {}, set()
    destination = ROOT / 'libs/mct-client-mod-forge-1.20.1-0.10.1-userdev1.jar'
    with zipfile.ZipFile(source) as z:
        if 'mct.refmap.json' in z.namelist():
            raise ValueError('Source changed: investigate its existing refmap instead')
        for name in z.namelist():
            if not name.startswith('com/mct/mixin/') or not name.endswith('.class'):
                continue
            entries = {}
            for text in utf8_constants(z.read(name)):
                symbols = pattern.findall(text)
                if not symbols:
                    continue
                unresolved.update(s for s in symbols if s not in names)
                mapped = pattern.sub(lambda match: names.get(match.group(), match.group()), text)
                if text != mapped:
                    entries[text] = mapped
            if entries:
                owner = name[:-6]
                mappings[owner] = entries
                mappings[owner.replace('/', '.')] = entries
        if unresolved:
            raise ValueError('Unknown SRG selectors: ' + ', '.join(sorted(unresolved)))
        assert mappings['com/mct/mixin/MinecraftClientTickMixin']['m_91398_()V'] == 'tick()V'
        refmap = {'mappings': mappings, 'data': {'searge': mappings}}
        with zipfile.ZipFile(destination, 'w', zipfile.ZIP_DEFLATED) as target:
            for entry in z.infolist():
                target.writestr(entry, z.read(entry.filename))
            target.writestr('mct.refmap.json', json.dumps(refmap, indent=2) + '\n')
    # Verify that only the missing metadata resource was added, without silently
    # patching any third-party implementation or changing its license/manifest.
    with zipfile.ZipFile(source) as before, zipfile.ZipFile(destination) as after:
        assert set(after.namelist()) - set(before.namelist()) == {'mct.refmap.json'}
        assert all(before.read(name) == after.read(name) for name in before.namelist())
    exclude = ROOT / '.git/info/exclude'
    relative = '/' + destination.relative_to(ROOT).as_posix()
    text = exclude.read_text(encoding='utf-8')
    if relative not in text.splitlines():
        exclude.write_text(text.rstrip() + '\n' + relative + '\n', encoding='utf-8')
    report = {'source_sha256': EXPECTED, 'derived_sha256': hashlib.sha256(destination.read_bytes()).hexdigest(),
              'added_resource': 'mct.refmap.json', 'changed_original_entries': 0,
              'mixin_classes': len(mappings) // 2, 'unresolved_selectors': sorted(unresolved)}
    (AUDIT / 'userdev-refmap-report.json').write_text(json.dumps(report, indent=2) + '\n', encoding='ascii')
    print(json.dumps(report, indent=2))


if __name__ == '__main__':
    main()
