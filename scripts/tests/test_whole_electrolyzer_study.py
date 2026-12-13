"""Artifact checks for the editor-only whole electrolyzer palette study."""
import base64
import hashlib
import importlib.util
import io
import json
from pathlib import Path
import unittest

from PIL import Image, ImageColor

ROOT = Path(__file__).resolve().parents[2]
spec = importlib.util.spec_from_file_location(
    'whole', ROOT / 'scripts/build-whole-electrolyzer-blockbench-study.py')
whole = importlib.util.module_from_spec(spec)
spec.loader.exec_module(whole)


def read(name):
    return json.loads((whole.OUT / name).read_text(encoding='utf-8'))


class WholeElectrolyzerTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.bare = read('bare.bbmodel')
        cls.connected = read('connected.bbmodel')
        cls.java = read('water_electrolyzer.java.json')

    def test_geometry_and_legacy_codec(self):
        expected = whole.structure()
        self.assertEqual(len(expected), 38)
        self.assertEqual(sum(len(p['faces']) for p in expected), 151)
        self.assertEqual(self.bare['java_block_version'], '1.9.0')
        self.assertEqual(self.java['format_version'], '1.9.0')
        for model in (self.bare, self.connected, self.java):
            actual = {e['name']: e for e in model['elements']}
            for part in expected:
                e = actual[part['name']]
                self.assertEqual(e['from'], part['from'])
                self.assertEqual(e['to'], part['to'])
                self.assertTrue(all(0 <= a < b <= 16
                                    for a, b in zip(e['from'], e['to'])))
                self.assertEqual({s for s, f in e['faces'].items()
                                  if f.get('texture') is not None}, set(part['faces']))

    def test_palette_and_embedded_textures(self):
        for model in (self.bare, self.connected):
            textures = {t['name']: t for t in model['textures']}
            for name, color in whole.COLORS.items():
                t = textures['ut_whole_' + name]
                raw = base64.b64decode(t['source'].split(',', 1)[1])
                with Image.open(io.BytesIO(raw)) as im:
                    self.assertEqual(im.size, (32, 32))
                    self.assertEqual(im.convert('RGBA').getextrema()[3], (255, 255))
                    self.assertEqual(im.convert('RGB').getpixel((15, 15)),
                                     ImageColor.getrgb(color))
        for e in self.java['elements']:
            for f in e['faces'].values():
                self.assertIn(f['texture'][1:], self.java['textures'])

    def test_repaint_does_not_redesign_geometry(self):
        old = read('blue-palette-R0/bare.bbmodel')
        before = {e['name']: e for e in old['elements']}
        self.assertEqual(len(before), len(self.bare['elements']))
        for e in self.bare['elements']:
            previous = before[e['name']]
            self.assertEqual(e['from'], previous['from'])
            if e['name'] == 'rear_dc_collector':
                self.assertEqual(previous['to'], [11, 14, 15])
                self.assertEqual(e['to'], [11, 14.125, 15.125])
            else:
                self.assertEqual(e['to'], previous['to'])
            self.assertEqual(set(e['faces']), set(previous['faces']))
        self.assertTrue(read('bare-report.json')['palette_only_geometry_check'])

    def test_four_side_fixture_sources_and_explicit_limits(self):
        source = read('fixture-sources.json')
        self.assertEqual({p['direction'] for p in source['placements']},
                         {'north', 'south', 'east', 'west'})
        for path, sha in source['hashes'].items():
            self.assertEqual(hashlib.sha256((ROOT / path).read_bytes()).hexdigest(), sha)
        self.assertEqual(len(self.connected['elements']), 59)
        for stem in ('bare', 'connected'):
            report = read(stem + '-report.json')
            self.assertEqual(report['unrepresented_capability_faces'], ['up', 'down'])
            self.assertIn('Not a production', report['scope'])

    def test_capture_framing_and_closed_lower_front(self):
        for stem in ('bare', 'connected'):
            for view in ('front', 'front-quarter', 'rear-quarter'):
                with Image.open(whole.OUT / (stem + '-' + view + '.png')) as im:
                    self.assertEqual(im.size, (1200, 1000))
                    alpha = im.convert('RGBA').getchannel('A')
                    left, top, right, bottom = alpha.getbbox()
                    self.assertTrue(left > 20 and top > 20 and right < 1180 and bottom < 980)
        # Inspect only the closed lower enclosure, not intentional upper pipe gaps.
        with Image.open(whole.OUT / 'bare-front.png') as im:
            alpha = im.convert('RGBA').getchannel('A')
            left, top, right, bottom = alpha.getbbox()
            width, height = right - left, bottom - top
            roi = (int(left + width * .10), int(top + height * .35),
                   int(right - width * .10), int(top + height * .85))
            self.assertEqual(alpha.crop(roi).getextrema(), (255, 255))

    def test_source_ascii_and_python_syntax(self):
        for path in (Path(__file__), ROOT / 'scripts/build-whole-electrolyzer-blockbench-study.py',
                     ROOT / 'scripts/prepare-whole-electrolyzer-client-study.py',
                     ROOT / 'scripts/capture-whole-electrolyzer-client-study.py'):
            text = path.read_bytes().decode('ascii')
            compile(text, str(path), 'exec')

    def test_client_pack_preserves_native_geometry_and_pngs(self):
        pack = ROOT / 'tmp/conduit-client-audit/game/resourcepacks/electrolyzer-whole-r1'
        model = json.loads((pack / 'assets/ultratech_whole_study/models/block/water_electrolyzer.json').read_text())
        self.assertEqual(model['elements'], self.java['elements'])
        self.assertEqual(model['ambientocclusion'], self.bare['ambientocclusion'])
        for t in self.bare['textures']:
            expected = base64.b64decode(t['source'].split(',', 1)[1])
            actual = pack / ('assets/ultratech_whole_study/textures/block/' + t['name'] + '.png')
            self.assertEqual(actual.read_bytes(), expected)
        manifest = read('client-pack-manifest.json')
        for name, sha in manifest['files'].items():
            self.assertNotIn('/gui/', name)
            self.assertEqual(hashlib.sha256((pack / name).read_bytes()).hexdigest(), sha)

    def test_six_boot_rotations_preserve_topology_and_normals(self):
        spec = importlib.util.spec_from_file_location(
            'prepare', ROOT / 'scripts/prepare-whole-electrolyzer-client-study.py')
        prepare = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(prepare)
        source = ROOT / 'tmp/conduit-client-audit/cast-port-boss-r3/obj/copper_endpoint_boot_r3_03.obj'
        before = source.read_text(encoding='ascii').splitlines()
        for direction in range(6):
            path = prepare.PACK / f'assets/ultratech_cable_study/models/block/copper_endpoint_{direction:02d}.obj'
            after = path.read_text(encoding='ascii').splitlines()
            self.assertEqual(len(before), len(after))
            for old, new in zip(before, after):
                f = old.split()
                if f and f[0] in ('v', 'vn'):
                    offset = .5 if f[0] == 'v' else 0
                    expected = prepare.rotate([float(x)-offset for x in f[1:4]], direction)
                    for actual, value in zip(new.split()[1:4], expected):
                        self.assertAlmostEqual(float(actual), value+offset, places=8)
                else:
                    self.assertEqual(old, new)

    def test_real_client_smoke_evidence_not_full_acceptance(self):
        connected = read('client/connected-evidence.json')
        self.assertEqual(connected['energy_before'], 0)
        self.assertGreater(connected['energy_after'], 0)
        facings = read('client/rotate-evidence.json')
        self.assertEqual([f['machine']['properties']['facing'] for f in facings['frames']],
                         ['north', 'east', 'south', 'west'])
        links = read('client/links-evidence.json')
        opposite = {'down':'up','up':'down','north':'south','south':'north','west':'east','east':'west'}
        self.assertEqual(len(links['links']), 6)
        for link in links['links']:
            self.assertEqual(link['observed']['properties'][opposite[link['face']]], 'true')
        captures = read('client/capture-manifest.json')
        correction = read('client/adjacency-correction-evidence.json')
        self.assertEqual(correction['corrected_neighbor'], [71, 64, 14])
        self.assertEqual(correction['after']['properties']['west'], 'true')
        self.assertEqual(captures['png_count'], 22)
        for name, sha in captures['sha256'].items():
            path = whole.OUT / 'client' / name
            self.assertEqual(hashlib.sha256(path.read_bytes()).hexdigest(), sha)
            with Image.open(path) as im:
                self.assertEqual(im.size, (1920, 1080))


if __name__ == '__main__':
    unittest.main()
