"""Verify the exported original port and the real copper reference geometry."""
import base64
from collections import Counter
import hashlib
import importlib.util
import io
import json
from pathlib import Path
import unittest

from PIL import Image

ROOT=Path(__file__).resolve().parents[2]
spec=importlib.util.spec_from_file_location('port',ROOT/'scripts/build-recessed-port-blockbench-study.py')
port=importlib.util.module_from_spec(spec);spec.loader.exec_module(port)


class RecessedPortTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.closed=json.loads((port.OUT/'port.bbmodel').read_text(encoding='utf-8'))
        cls.connected=json.loads((port.OUT/'connected.bbmodel').read_text(encoding='utf-8'))
        cls.java=json.loads((port.OUT/'port.java.json').read_text(encoding='utf-8'))

    def test_legacy_java_format_and_face_count(self):
        self.assertEqual(self.closed['java_block_version'],'1.9.0')
        self.assertEqual(self.java['format_version'],'1.9.0')
        self.assertEqual(len(self.java['elements']),15)
        self.assertEqual(sum(len(e['faces']) for e in self.java['elements']),39)
        for e in self.java['elements']:
            self.assertNotIn('shade_direction_override',e)
            self.assertNotIn('light_emission',e)
            for f in e['faces'].values():
                self.assertNotEqual(f.get('texture'),'#missing')
                self.assertIn(f['texture'][1:],self.java['textures'])
                self.assertTrue(all(0<=v<=16 for v in f['uv']))

    def test_live_exported_cubes_match_original_contract(self):
        for data,closed in ((self.closed,True),(self.connected,False)):
            cubes={e['name']:e for e in data['elements'] if e['type']=='cube'}
            self.assertEqual(len(cubes),len(port.geometry(closed)))
            for part in port.geometry(closed):
                actual=cubes[part['name']]
                self.assertEqual(actual['from'],part['from'])
                self.assertEqual(actual['to'],part['to'])
                self.assertTrue(all(0<=a<b<=16 for a,b in zip(actual['from'],actual['to'])))
                self.assertEqual({s for s,f in actual['faces'].items() if f.get('texture') is not None},set(part['faces']))

    def test_closed_cap_and_connected_centerline(self):
        for closed,expected in ((True,.875),(False,1.75)):
            surfaces=[p['from'][2] for p in port.geometry(closed) if 'north' in p['faces']
                      and p['from'][0]<8<p['to'][0] and p['from'][1]<8<p['to'][1]]
            self.assertEqual(min(surfaces),expected)
        self.assertNotIn('static_dust_cap',{e['name'] for e in self.connected['elements']})
        self.assertNotIn('electrical_contact',{e['name'] for e in self.closed['elements']})

    def test_all_port_solids_are_attached(self):
        def touches(a,b):
            spans=[min(a['to'][i],b['to'][i])-max(a['from'][i],b['from'][i]) for i in range(3)]
            return min(spans)>=0 and sum(v>0 for v in spans)>=2
        for closed in (False,True):
            parts=port.geometry(closed);seen={0}
            while True:
                found={i for i,a in enumerate(parts) if any(touches(a,parts[j]) for j in seen)}
                if found<=seen:break
                seen|=found
            self.assertEqual(len(seen),len(parts))

    def test_embedded_original_textures(self):
        for texture in self.closed['textures']:
            with Image.open(io.BytesIO(base64.b64decode(texture['source'].split(',',1)[1]))) as image:
                self.assertEqual(image.size,(32,32))
                self.assertEqual(image.convert('RGBA').getextrema()[3],(255,255))

    def test_copper_source_geometry_and_mating_plane(self):
        directory=ROOT/'tmp/conduit-client-audit/game/resourcepacks/copper-shape-study-v2/assets/ultratech_cable_study/models/block'
        hashes=json.loads((port.OUT/'copper-source-hashes.json').read_text())
        expected=[];expected_faces=0;front=[]
        for filename,sha in hashes.items():
            path=directory/filename
            self.assertEqual(hashlib.sha256(path.read_bytes()).hexdigest(),sha)
            vertices=[];groups={};material=None
            for line in path.read_text(encoding='ascii').splitlines():
                f=line.split()
                if not f:continue
                if f[0]=='v':
                    p=[float(x)*16 for x in f[1:4]];p[2]-=16;vertices.append(p)
                elif f[0]=='usemtl':material=f[1]
                elif f[0]=='f':groups.setdefault(material,[]).append([int(x.split('/')[0])-1 for x in f[1:]])
            for faces in groups.values():
                used={v for face in faces for v in face}
                expected.extend(tuple(round(v,6) for v in vertices[i]) for i in used)
                expected_faces+=len(faces)
            if filename=='copper_endpoint_03.obj':front=[v for v in vertices if abs(v[2])<1e-6]
        meshes=[e for e in self.connected['elements'] if e['type']=='mesh']
        actual=[tuple(round(v,6) for v in p) for mesh in meshes for p in mesh['vertices'].values()]
        self.assertEqual(Counter(actual),Counter(expected))
        self.assertEqual(sum(len(m['faces']) for m in meshes),expected_faces)
        self.assertTrue(front)
        self.assertLess(max(max(abs(p[0]-8),abs(p[1]-8)) for p in front),2.25)
        self.assertEqual(min(p['from'][2] for p in port.geometry(False) if p['name'].startswith('receiver_seal')),0)

    def test_full_unclipped_frames_and_ascii_sources(self):
        for name in ('port-oblique.png','connected-oblique.png','connected-side.png'):
            with Image.open(port.OUT/name) as image:
                self.assertEqual(image.size,(1100,900))
                a,b,c,d=image.getbbox()
                self.assertTrue(a>20 and b>20 and c<1080 and d<880)
        for p in (ROOT/'scripts/build-recessed-port-blockbench-study.py',Path(__file__),
                  ROOT/'docs/MEKANISM_MACHINE_FORM_STUDY_1_20_1.md'):
            p.read_bytes().decode('ascii')


if __name__=='__main__':unittest.main()
