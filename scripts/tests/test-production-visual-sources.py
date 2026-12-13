"""Validate promoted authored assets without depending on any temporary study pack."""
import json
from pathlib import Path
import unittest
import numpy as np
from PIL import Image

ROOT=Path(__file__).resolve().parents[2]
ASSETS=ROOT/'src/main/resources/assets/ultratech'


class ProductionVisualSourceTests(unittest.TestCase):
    def test_electrolyzer_has_exposed_cells_and_opaque_materials(self):
        text=(ASSETS/'models/block/machines/water_electrolyzer.json').read_text(encoding='ascii')
        self.assertNotIn('_study:',text)
        model=json.loads(text)
        parts={e['name']:e for e in model['elements']}
        self.assertEqual(len(parts),len(model['elements']))
        self.assertEqual(len([n for n in parts if n.startswith('cell_')]),7)
        self.assertFalse(any(n.startswith(('bus_contact_', 'pin_')) for n in parts))
        for name in ('louver_0','louver_1'):
            self.assertEqual(parts[name]['from'][2],0)
            self.assertEqual(parts[name]['faces']['north']['texture'],'#plinth')
        self.assertEqual(parts['top_seat']['to'][1],16)
        self.assertTrue({'positive_riser','negative_fold','water_supply'} <= parts.keys())
        textures=set(model['textures'].values())
        for texture in textures:
            ns,path=texture.split(':',1);self.assertEqual(ns,'ultratech')
            resource=Path('textures')/(path+'.png')
            file=ASSETS/resource
            if not file.exists():
                file=ROOT/'src/generated/resources/assets/ultratech'/resource
            with Image.open(file) as im:
                self.assertEqual(im.size,(32,32));self.assertEqual(im.convert('RGBA').getchannel('A').getextrema(),(255,255))
        for element in model['elements']:
            self.assertTrue(all(0<=a<b<=16 for a,b in zip(element['from'],element['to'])))
            for face in element['faces'].values():self.assertIn(face['texture'].removeprefix('#'),model['textures'])

    def test_all_copper_faces_have_derived_solid_envelopes(self):
        text=(ASSETS/'geometry/copper_cable.json').read_text(encoding='ascii')
        self.assertNotIn('_study:',text)
        source=json.loads(text);self.assertEqual(source['format_version'],1)
        self.assertEqual(set(source['variants']),set(map(str,range(64))))
        for piece in [*source['variants'].values(),source['terminal_south']]:
            boxes=np.array(piece['bounds']);self.assertGreater(len(boxes),0)
            self.assertTrue(np.all(boxes[:,:3]<boxes[:,3:]))
            self.assertTrue(np.all((boxes>=0)&(boxes<=16)))
            for face in piece['faces']:
                p=np.array(face['points']);self.assertIn(len(p),(3,4))
                self.assertTrue(np.all(np.isfinite(p)) and np.all((p>=0)&(p<=16)))
                self.assertGreater(np.linalg.norm(np.cross(p[1]-p[0],p[2]-p[0])),1e-8)
                self.assertIn(face['material'],source['materials'])
                for v in p:self.assertTrue(np.any(np.all((v>=boxes[:,:3]-1e-6)&(v<=boxes[:,3:]+1e-6),axis=1)))

    def test_terminal_contacts_the_exact_neighbor_plane(self):
        source=json.loads((ASSETS/'geometry/copper_cable.json').read_text())
        points=np.concatenate([f['points'] for f in source['terminal_south']['faces']])
        self.assertEqual(points[:,2].max(),16)
        self.assertAlmostEqual(points[:,0].min()+points[:,0].max(),16)
        self.assertAlmostEqual(points[:,1].min()+points[:,1].max(),16)

    def test_production_code_has_no_study_switch_or_diagnostic_dependency(self):
        for relative in ['util/CopperCableGeometry.java','client/ConduitBundleModel.java']:
            text=(ROOT/'src/main/java/com/halfsword/ultratech'/relative).read_text()
            self.assertNotIn('gametest.',text);self.assertNotIn('copperNetworkStudy',text)


if __name__=='__main__':unittest.main()
