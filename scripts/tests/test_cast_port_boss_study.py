"""Static checks for the post-review five-part cast boss specimen."""
import base64
from collections import Counter, deque
import hashlib
import importlib.util
import io
import json
from pathlib import Path
import unittest

import numpy as np
from PIL import Image

ROOT=Path(__file__).resolve().parents[2]
spec=importlib.util.spec_from_file_location('boss',ROOT/'scripts/build-cast-port-boss-blockbench-study.py')
boss=importlib.util.module_from_spec(spec);spec.loader.exec_module(boss)


def obj(path):
    vertices=[];groups={};material=None
    for line in path.read_text(encoding='ascii').splitlines():
        f=line.split()
        if not f:continue
        if f[0]=='v':vertices.append(tuple(round(float(x)*16,6) for x in f[1:4]))
        elif f[0]=='usemtl':material=f[1]
        elif f[0]=='f':groups.setdefault(material,[]).append(tuple(vertices[int(v.split('/')[0])-1] for v in f[1:]))
    return vertices,groups


def enclosed_transparency(path):
    with Image.open(path) as im:a=np.array(im.convert('RGBA'))
    transparent=a[:,:,3]==0;h,w=transparent.shape;seen=np.zeros_like(transparent);queue=deque()
    for x in range(w):
        for y in (0,h-1):
            if transparent[y,x] and not seen[y,x]:seen[y,x]=True;queue.append((x,y))
    for y in range(h):
        for x in (0,w-1):
            if transparent[y,x] and not seen[y,x]:seen[y,x]=True;queue.append((x,y))
    while queue:
        x,y=queue.popleft()
        for xx,yy in ((x-1,y),(x+1,y),(x,y-1),(x,y+1)):
            if 0<=xx<w and 0<=yy<h and transparent[yy,xx] and not seen[yy,xx]:
                seen[yy,xx]=True;queue.append((xx,yy))
    return int((transparent & ~seen).sum())


class CastBossTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.bare=json.loads((boss.OUT/'bare.bbmodel').read_text(encoding='utf-8'))
        cls.connected=json.loads((boss.OUT/'connected.bbmodel').read_text(encoding='utf-8'))
        cls.java=json.loads((boss.OUT/'bare.java.json').read_text(encoding='utf-8'))
        cls.old_dir=ROOT/'tmp/conduit-client-audit/game/resourcepacks/copper-shape-study-v2/assets/ultratech_cable_study/models/block'

    def test_five_port_parts_plus_one_context(self):
        self.assertEqual(len(self.java['elements']),6)
        self.assertEqual(len(boss.parts()),6)
        self.assertEqual(sum(len(p['faces']) for p in boss.parts()),23)
        self.assertEqual(sum(len(p['faces']) for p in boss.parts() if p['name']!='opaque_housing_context'),17)
        self.assertEqual(self.java['format_version'],'1.9.0')
        self.assertEqual(self.bare['java_block_version'],'1.9.0')
        self.assertNotIn('static_dust_cap',{e['name'] for e in self.bare['elements']})

    def test_bounded_continuous_backing_and_native_export(self):
        actual={e['name']:e for e in self.bare['elements']}
        for p in boss.parts():
            self.assertEqual(actual[p['name']]['from'],p['from'])
            self.assertEqual(actual[p['name']]['to'],p['to'])
            self.assertTrue(all(0<=a<b<=16 for a,b in zip(p['from'],p['to'])))
            self.assertEqual({s for s,f in actual[p['name']]['faces'].items() if f.get('texture') is not None},set(p['faces']))
        wall=actual['opaque_housing_context']
        self.assertEqual(wall['from'],[0,0,1]);self.assertEqual(wall['to'],[16,16,3])
        self.assertEqual(set(wall['faces']),set(boss.SIDES))
        self.assertEqual(actual['dark_bore_floor']['from'][2],.875)
        for e in self.java['elements']:
            self.assertNotIn('shade_direction_override',e)
            for f in e['faces'].values():
                self.assertNotEqual(f['texture'],'#missing')
                self.assertIn(f['texture'][1:],self.java['textures'])

    def test_original_textures_opaque_and_hierarchy(self):
        images={}
        for t in self.bare['textures']:
            with Image.open(io.BytesIO(base64.b64decode(t['source'].split(',',1)[1]))) as im:
                self.assertEqual(im.size,(32,32))
                images[t['name']]=np.array(im.convert('RGBA'))
                self.assertEqual(im.convert('RGBA').getextrema()[3],(255,255))
        self.assertEqual(set(images),{'ut_r3_housing','ut_r3_boss','ut_r3_bore'})
        self.assertTrue(np.array_equal(images['ut_r3_housing'][15,15,:3],images['ut_r3_boss'][15,15,:3]))
        self.assertLess(int(images['ut_r3_boss'][:,:,:3].max()),160)

    def test_original_assets_not_overwritten(self):
        manifest=json.loads((ROOT/'tmp/conduit-client-audit/recessed-port-bb-study/copper-source-hashes.json').read_text())
        for filename,sha in manifest.items():
            self.assertEqual(hashlib.sha256((self.old_dir/filename).read_bytes()).hexdigest(),sha)

    def test_variant_only_changes_boot_and_its_bore(self):
        _,old=obj(self.old_dir/'copper_endpoint_03.obj')
        points,new=obj(boss.OUT/'obj/copper_endpoint_boot_r3_03.obj')
        for material in ('steel','gunmetal'):
            self.assertEqual(Counter(old[material]),Counter(new[material]))
        self.assertNotEqual(Counter(old['rubber']),Counter(new['rubber']))
        rubber=[p for f in new['rubber'] for p in f]
        self.assertAlmostEqual(min(p[2]-8 for p in rubber),4.3,places=5)
        self.assertAlmostEqual(max(p[2]-8 for p in rubber),5.85,places=5)
        self.assertAlmostEqual(5.8-4.3,1.5)
        self.assertTrue(all(0<=v<=16 for p in points for v in p))
        self.assertEqual(max(p[2] for p in points),16)

    def test_no_enclosed_transparency_in_six_views(self):
        for phase in ('bare','connected'):
            for view in ('oblique','side','front'):
                path=boss.OUT/(phase+'-'+view+'.png')
                with Image.open(path) as im:
                    self.assertEqual(im.size,(1100,900))
                    a,b,c,d=im.getbbox()
                    self.assertTrue(a>20 and b>20 and c<1080 and d<880)
                self.assertEqual(enclosed_transparency(path),0,path.name)

    def test_old_oblique_failure_is_not_silently_waived(self):
        self.assertEqual(enclosed_transparency(ROOT/'tmp/conduit-client-audit/recessed-port-material-r2/closed-oblique.png'),77)

    def test_source_ascii(self):
        for p in (Path(__file__),ROOT/'scripts/build-cast-port-boss-blockbench-study.py'):
            p.read_bytes().decode('ascii')


if __name__=='__main__':unittest.main()
