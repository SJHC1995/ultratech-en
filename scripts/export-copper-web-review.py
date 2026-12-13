"""Export a self-contained, read-only source snapshot for a browser-based reviewer.

Does not compile, launch Minecraft, edit mod sources, or claim diagnostic tests.
The TXT file is the primary web upload; ZIP preserves separate attachments.
"""
from __future__ import annotations

import hashlib
import json
from pathlib import Path
import shutil
import subprocess
import zipfile


ROOT = Path(__file__).resolve().parents[1]
AUDIT = ROOT / 'tmp/conduit-client-audit'
OUT = ROOT / 'tmp/claude-copper-web-review'
MODELS = AUDIT / 'game/resourcepacks/copper-shape-study-v2/assets/ultratech_cable_study/models/block'


def clean(text):
    return text.replace('\r\n', '\n').replace('\r', '\n')


def excerpt(source, label, anchor, before=5, after=22):
    lines = clean(source).splitlines()
    index = next(i for i, line in enumerate(lines) if anchor in line)
    start, end = max(0, index - before), min(len(lines), index + after)
    return f'--- {label}, lines {start + 1}-{end} (excerpt) ---\n' + '\n'.join(lines[start:end]) + '\n'


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    sources = {
        '01_vertical_bend.obj.txt': MODELS / 'copper_network_06.obj',
        '02_preview_wrapper.java.txt': ROOT / 'src/main/java/com/halfsword/ultratech/gametest/CopperNetworkStudyClient.java',
        '03_vertical_bend_model.json.txt': MODELS / 'copper_network_06.json',
        '05_materials.mtl.txt': MODELS / 'materials.mtl',
        '06_original_conduit_model.java.txt': ROOT / 'src/main/java/com/halfsword/ultratech/client/ConduitBundleModel.java',
        '07_original_model.json.txt': ROOT / 'src/generated/resources/assets/ultratech/models/block/conduit_bundle.json',
        '08_network_generator.py.txt': ROOT / 'scripts/prepare-copper-network-study.py',
    }
    records = []
    for target, source in sources.items():
        data = source.read_bytes()
        data.decode('ascii')
        (OUT / target).write_bytes(data)
        records.append({'attachment': target, 'source': source.relative_to(ROOT).as_posix(),
                        'sha256': hashlib.sha256(data).hexdigest(), 'bytes': len(data)})

    mapped_root = Path.home() / '.gradle/caches/forge_gradle/minecraft_user_repo'
    mapped = next(mapped_root.rglob('forge-1.20.1-47.4.4_mapped_parchment_2023.06.26-1.20.1-sources.jar'))
    requests = [
        ('net/minecraftforge/client/model/lighting/QuadLighter.java', 'var shade =', 8, 15),
        ('net/minecraftforge/client/model/lighting/QuadLighter.java', 'public static float calculateShade', 1, 9),
        ('net/minecraftforge/client/model/lighting/ForgeModelBlockRenderer.java', 'public void tesselateWithoutAO', 2, 32),
        ('net/minecraft/client/renderer/block/ModelBlockRenderer.java', 'boolean flag = Minecraft.useAmbientOcclusion()', 2, 15),
        ('net/minecraft/client/multiplayer/ClientLevel.java', 'public float getShade(Direction', 0, 29),
        ('net/minecraft/client/multiplayer/ClientLevel.java', 'getShade(float normalX', 0, 12),
        ('net/minecraftforge/client/model/BakedModelWrapper.java', 'public boolean useAmbientOcclusion()', 1, 23),
        ('net/minecraft/client/renderer/block/model/BlockModel.java', 'public boolean hasAmbientOcclusion()', 0, 9),
        ('net/minecraftforge/client/model/obj/ObjModel.java', 'quadBaker.setShade', 6, 18),
        ('net/minecraftforge/client/model/obj/ObjModel.java', 'quadBaker.setDirection', 4, 6),
        ('net/minecraftforge/client/ForgeHooksClient.java', 'public static Direction getNearestStable', 0, 23),
    ]
    sections = ['FORGE 47.4.4 / MINECRAFT 1.20.1 SOURCE EXCERPTS\n'
                'Taken from the locally resolved Parchment 2023.06.26-1.20.1 source archive.\n'
                'Forge portions: Copyright (c) Forge Development LLC and contributors.\n'
                'SPDX-License-Identifier: LGPL-2.1-only. These are excerpts, not full files.\n']
    with zipfile.ZipFile(mapped) as archive:
        for filename, anchor, before, after in requests:
            text = archive.read(filename).decode('utf-8')
            sections.append(excerpt(text, filename, anchor, before, after))
    sections.append('--- Actual isolated client configuration (selected lines) ---\n')
    for filename, keys in [('forge-client.toml', ['experimentalForgeLightPipelineEnabled', 'stabilizeDirectionGetNearest', 'calculateAllNormals'])]:
        for line in (AUDIT / 'game/config' / filename).read_text(encoding='utf-8').splitlines():
            if any(key in line for key in keys): sections.append(line.strip() + '\n')
    evidence = '\n'.join(sections)
    evidence.encode('ascii')
    (OUT / '04_forge_lighting_and_AO_excerpts.txt').write_text(evidence, encoding='ascii')

    cover = '''BROWSER REVIEW FOLLOW-UP: COPPER CABLE LIGHTING

This upload supplies the four evidence groups requested in your previous answer.
Treat this as a current local worktree snapshot, not the old repository commit.
No implementation or game test was performed by this export operation.

IMPORTANT CORRECTIONS / QUESTIONS

1. AO is NOT established as disabled at runtime. The selected OBJ JSON says
   ambientocclusion=false, but the outer StudyModel inherits BakedModelWrapper's
   AO methods, which delegate to the ORIGINAL conduit model. That original
   model's builder uses context.useAmbientOcclusion(); its JSON has no explicit
   AO override. BlockModel defaults/inherits AO. Please trace the OUTER model
   and actual renderer before asserting the non-AO path is active. Inner OBJ
   JSON variants alone may not change that outer decision.

2. Current source already contains a native/unshaded A/B switch named
   ultratech.copperShadingMode and an unshaded quad cache. The file is included
   exactly as found. Its test outcome is not established by this package.
   This switch is NOT a completed normal-based diffuse shading correction.
   It preserves quad.hasAmbientOcclusion(), so shade=false is not AO isolation.

3. The client config currently enables stabilizeDirectionGetNearest. The
   mapped Forge helper is supplied. A naive nearest-axis implementation may
   not reproduce the effective Forge selector/tie behavior. Verify the baked
   directions rather than assuming a Python argmax is authoritative.

4. Port equality and planarity alone do not rule out internal cracks, reversed
   winding, or stored/geometric normal mismatch. No new E0 normal audit has
   been run for this export. Distinguish these checks in your response.

5. The octagonal generator already uses pi/8 for vertex phase. Derive its
   actual facet normals before recommending a further 22.5-degree rotation.

6. The small copper-tipped object in the background is an earlier separate
   static shape sample in the same disposable world, not evidence of an
   attached reducer or machine connection. The main network uses real
   ultratech:conduit_bundle blocks.

7. The proposed under-one-pixel collision deviation and the 0.08 / 3-percent
   brightness thresholds are not measured acceptance results. Please justify
   or revise them rather than treating estimates as established facts.

REQUEST

Please re-evaluate your diagnosis using these exact files. Prioritize the
actual outer AO path and baked normals/directions. Recommend the smallest E0
and in-client E1/E2 experiment, including how to isolate AO independently.
Do not start a wholesale renderer rewrite or prescribe a baked-color fix
until the experiment distinguishes the causes. Explain which prior claims
you retain, revise, or withdraw. Request additional source only if necessary.

FILE MAP

01: UP|NORTH mask = (1<<1)|(1<<2) = 6; exact generated OBJ.
02: Entire current preview wrapper, including getQuads and its cache.
03: Exact model JSON selecting that OBJ.
04: Mapped local Forge lighting/AO source excerpts and current config.
05-08: Supporting materials, original wrapper target/JSON, and generator.

The TXT suffix lets browser chat upload the original source as plain text.
The combined TXT repeats these files in numbered sections. The ZIP is only
an archival convenience; upload the combined TXT if ZIP extraction is absent.
Two actual in-game PNG screenshots are supplied separately without edits.
'''
    (OUT / '00_README.txt').write_text(cover, encoding='ascii')
    combined = [cover]
    for file in sorted(OUT.glob('0[1-8]_*.txt')):
        combined.append('\n' + '=' * 76 + '\nFILE: ' + file.name + '\n' + '=' * 76 + '\n')
        combined.append(clean(file.read_text(encoding='ascii')))
    (OUT / 'CLAUDE_WEB_REVIEW_ALL_IN_ONE.txt').write_text('\n'.join(combined), encoding='ascii')
    for name in ['network-overview-detail.png', 'network-vertical.png']:
        shutil.copyfile(AUDIT / name, OUT / name)
    manifest = {'purpose': 'Source evidence only; no mod behavior changed',
                'base_commit': subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=ROOT, text=True).strip(),
                'local_worktree_snapshot': True, 'inputs': records,
                'files': {p.name: hashlib.sha256(p.read_bytes()).hexdigest() for p in sorted(OUT.iterdir()) if p.is_file() and p.name != 'manifest.json'}}
    (OUT / 'manifest.json').write_text(json.dumps(manifest, indent=2) + '\n', encoding='ascii')
    target = OUT.with_suffix('.zip')
    with zipfile.ZipFile(target, 'w', zipfile.ZIP_DEFLATED) as archive:
        for file in sorted(OUT.iterdir()):
            if file.is_file(): archive.write(file, file.name)
    with zipfile.ZipFile(target) as archive:
        assert archive.testzip() is None
    for item in records:
        assert hashlib.sha256((ROOT / item['source']).read_bytes()).hexdigest() == item['sha256'], 'Source changed during export; retry'
    print('Created:', OUT / 'CLAUDE_WEB_REVIEW_ALL_IN_ONE.txt')
    print('Archive:', target)
    print('PASS: archive CRC, ASCII text, unchanged source hashes')


if __name__ == '__main__':
    main()
