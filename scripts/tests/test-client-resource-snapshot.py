"""Regression tests use a disposable fixture, never the real build output."""
import importlib.util
import json
from pathlib import Path
import tempfile
import unittest
import zipfile

ROOT=Path(__file__).resolve().parents[2]
spec=importlib.util.spec_from_file_location('snapshot',ROOT/'scripts/check-client-resource-snapshot.py')
snapshot=importlib.util.module_from_spec(spec);spec.loader.exec_module(snapshot)


class ResourceSnapshotTests(unittest.TestCase):
    def setUp(self):
        base=ROOT/'tmp';base.mkdir(exist_ok=True)
        self.temp=tempfile.TemporaryDirectory(prefix='resource-snapshot-test-',dir=base)
        self.root=Path(self.temp.name)
        assert self.root.resolve().is_relative_to(base.resolve())

    def tearDown(self):self.temp.cleanup()

    def write(self,path,data):
        p=self.root/path;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(data)

    def test_missing_output_blocks_reload(self):
        self.write('src/main/resources/assets/test/models/a.json',b'{}')
        result=snapshot.audit(self.root)
        self.assertFalse(result['ready']);self.assertEqual(len(result['missing']),1)

    def test_changed_output_blocks_reload(self):
        self.write('src/main/resources/assets/test/models/a.json',b'{}')
        self.write('build/resources/main/assets/test/models/a.json',b'bad')
        self.assertFalse(snapshot.audit(self.root)['ready'])

    def test_authored_resource_overrides_generated(self):
        path='assets/test/textures/a.png'
        self.write('src/main/resources/'+path,b'authored')
        self.write('src/generated/resources/'+path,b'generated')
        self.write('build/resources/main/'+path,b'authored')
        self.assertTrue(snapshot.audit(self.root)['ready'])

    def test_language_merge_retains_authored_values(self):
        path='assets/ultratech/lang/en_us.json'
        self.write('src/main/resources/'+path,b'{"shared":"authored"}')
        self.write('src/generated/resources/'+path,b'{"shared":"generated","extra":"present"}')
        self.write('build/resources/main/'+path,b'{"extra":"present","shared":"authored"}')
        self.assertTrue(snapshot.audit(self.root)['ready'])

    def test_jar_uses_the_same_precedence(self):
        path='assets/test/models/a.json';self.write('src/main/resources/'+path,b'{}')
        archive=self.root/'sample.jar'
        with zipfile.ZipFile(archive,'w') as z:z.writestr(path,b'{}')
        self.assertTrue(snapshot.audit(self.root,archive)['ready'])

    def test_empty_source_is_not_success(self):
        with self.assertRaises(ValueError):snapshot.audit(self.root)

    def test_quick_mode_still_checks_critical_bytes(self):
        path='assets/ultratech/models/block/conduit_bundle.json'
        self.write('src/main/resources/'+path,b'{}')
        self.write('build/resources/main/'+path,b'[]')
        self.assertFalse(snapshot.audit(self.root,quick=True)['ready'])

    def test_quick_mode_is_not_a_full_content_guarantee(self):
        path='assets/test/models/a.json'
        self.write('src/main/resources/'+path,b'{}')
        self.write('build/resources/main/'+path,b'[]')
        self.assertTrue(snapshot.audit(self.root,quick=True)['ready'])
        self.assertFalse(snapshot.audit(self.root)['ready'])


if __name__=='__main__':unittest.main()
