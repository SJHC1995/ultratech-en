"""Static contract checks for the isolated electrolyzer visual study."""
import importlib.util
import json
from pathlib import Path
import unittest
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
spec = importlib.util.spec_from_file_location('electrolyzer', ROOT/'scripts/prepare-electrolyzer-pilot.py')
gen = importlib.util.module_from_spec(spec); spec.loader.exec_module(gen)


class ElectrolyzerStudyTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.model = json.loads((gen.MODELS/'water_electrolyzer_r3.json').read_text())
        cls.elements = cls.model['elements']

    def test_budget_and_structural_identity(self):
        names = {e['name'] for e in self.elements}
        self.assertTrue({'electrolytic_cell_stack', 'left_compression_end_plate',
                         'right_compression_end_plate', 'rear_rectifier_cabinet',
                         'upper_tie_rod', 'lower_tie_rod'} <= names)
        self.assertLessEqual(sum(len(e['faces']) for e in self.elements), 80)
        self.assertNotIn('loader', self.model)
        self.assertTrue(self.model['ambientocclusion'])

    def test_bounds_textures_and_uv_density(self):
        for el in self.elements:
            self.assertTrue(all(0 <= a < b <= 16 for a, b in zip(el['from'], el['to'])))
            dx, dy, dz = [b-a for a, b in zip(el['from'], el['to'])]
            for side, face in el['faces'].items():
                self.assertTrue(all(0 <= v <= 16 for v in face['uv']))
                width, height = ((dx, dz) if side in ('up', 'down') else
                                 (dx, dy) if side in ('north', 'south') else (dz, dy))
                u0, v0, u1, v1 = face['uv']
                self.assertEqual(abs(u1-u0), width, (el['name'], side))
                self.assertEqual(abs(v1-v0), height, (el['name'], side))
                location = self.model['textures'][face['texture'][1:]]
                self.assertTrue(location.startswith('ultratech_cable_study:'))
                path = gen.ASSETS/'textures'/(location.split(':', 1)[1]+'.png')
                with Image.open(path) as image:
                    self.assertEqual(image.size, (32, 32))
                    self.assertEqual(image.getextrema()[3], (255, 255))

    def test_all_structure_attached_to_skid(self):
        # Touching solid intervals with overlap on the other two axes connects
        # physical groups. No floating cubes are permitted in this design.
        def touches(a, b):
            overlaps = [min(a['to'][i], b['to'][i])-max(a['from'][i], b['from'][i]) for i in range(3)]
            return min(overlaps) >= 0 and sum(v > 0 for v in overlaps) >= 2
        seen = {0}
        while True:
            found = {i for i, a in enumerate(self.elements) if any(touches(a, self.elements[j]) for j in seen)}
            if found <= seen:break
            seen |= found
        self.assertEqual(len(seen), len(self.elements))

    def test_four_facings_and_inventory(self):
        states = json.loads((gen.PACK/'assets/ultratech/blockstates/water_electrolyzer.json').read_text())
        for facing, angle in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
            variant = states['variants']['facing='+facing]
            self.assertEqual(variant.get('y', 0), angle)
            self.assertTrue(variant['model'].endswith('water_electrolyzer_r3'))
        item = json.loads((gen.PACK/'assets/ultratech/models/item/water_electrolyzer.json').read_text())
        self.assertEqual(item['parent'], states['variants']['facing=north']['model'])

    def test_source_ascii(self):
        for path in (ROOT/'scripts/prepare-electrolyzer-pilot.py', ROOT/'scripts/verify-electrolyzer-pilot.py', Path(__file__)):
            path.read_bytes().decode('ascii')


if __name__ == '__main__':unittest.main()
