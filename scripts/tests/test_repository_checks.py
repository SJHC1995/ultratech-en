"""Standard-library regressions for the source and locale quality gates."""
from __future__ import annotations

import importlib.util
import json
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest
from unittest.mock import patch
import zipfile

ROOT = Path(__file__).resolve().parents[2]
SPEC = importlib.util.spec_from_file_location('english_audit', ROOT / 'scripts/verify-english-text.py')
AUDIT = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(AUDIT)
PWSH = os.environ.get('ULTRATECH_PWSH') or shutil.which('pwsh')


class FixtureTest(unittest.TestCase):
    def setUp(self):
        parent = (ROOT / 'tmp/repository-check-tests').resolve()
        parent.mkdir(parents=True, exist_ok=True)
        self.directory = tempfile.TemporaryDirectory(dir=parent)
        self.root = Path(self.directory.name).resolve()
        self.assertTrue(self.root.is_relative_to(parent))
        self.addCleanup(self.directory.cleanup)


class EnglishAuditTests(FixtureTest):
    def findings(self, content, suffix='.java'):
        path = self.root / ('fixture' + suffix)
        path.write_bytes(content.encode('utf-8') if isinstance(content, str) else content)
        with patch.object(AUDIT, 'ROOT', self.root):
            return {entry['kind'] for entry in AUDIT.inspect(path)}

    def test_ascii_and_normal_line_endings_pass(self):
        self.assertEqual(self.findings('class Fixture {\r\n\tint value = 1;\r\n}\r\n'), set())

    def test_literal_fullwidth_text_is_rejected(self):
        self.assertIn('non-ascii', self.findings('label = ' + chr(0xff0c)))

    def test_lower_and_upper_unicode_escapes_are_rejected(self):
        slash = chr(92)
        for text in (slash + 'u4e2d' + slash + 'u6587', slash + 'U00004e2d', slash + 'uff0c'):
            with self.subTest(text=text):
                self.assertIn('escaped-untranslated-prose', self.findings('label="' + text + '";'))

    def test_character_range_does_not_exempt_other_prose_on_the_line(self):
        slash = chr(92)
        pattern = '[' + slash + 'u4e00-' + slash + 'u9fff]'
        self.assertEqual(self.findings('pattern="' + pattern + '";'), set())
        self.assertIn('escaped-untranslated-prose', self.findings(
            'pattern="' + pattern + '"; label="' + slash + 'u4e2d' + '";'))

    def test_json_is_checked_after_decoding(self):
        self.assertIn('decoded-non-ascii-text', self.findings(
            json.dumps({'label': chr(0x4e2d)}, ensure_ascii=True), '.json'))

    def test_html_entity_is_checked_after_decoding(self):
        self.assertIn('decoded-non-ascii-entity', self.findings('<p>&#xff0c;</p>', '.html'))

    def test_invisible_control_and_bare_cr_are_rejected(self):
        for content in (b'path=' + bytes([8]) + b'uild/', b'path=run\rworld'):
            self.assertIn('invalid-control-character', self.findings(content, '.md'))

    def test_invalid_utf8_and_invalid_json_are_rejected(self):
        self.assertIn('invalid-utf8', self.findings(b'\xff'))
        self.assertIn('invalid-json', self.findings('{bad json}', '.json'))

    def test_license_page_break_is_preserved_but_not_other_controls(self):
        path = self.root / 'LICENSE.txt'
        with patch.object(AUDIT, 'ROOT', self.root):
            path.write_bytes(b'License page 1\fLicense page 2\n')
            self.assertEqual(AUDIT.inspect(path), [])
            path.write_bytes(b'Broken path: ' + bytes([8]) + b'uild/\n')
            self.assertTrue(AUDIT.inspect(path))

    def test_generated_outputs_are_not_treated_as_dependencies(self):
        for folder in ('src/generated/resources', 'build', 'run-gametest'):
            path = self.root / folder / 'fixture.json'
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text('{}', encoding='ascii')
        paths = [p.relative_to(self.root).as_posix() for p in AUDIT.text_files(self.root)]
        self.assertEqual(paths, ['src/generated/resources/fixture.json'])


@unittest.skipUnless(PWSH, 'PowerShell 7 is needed for locale-script integration tests')
class LocaleAuditTests(FixtureTest):
    def setUp(self):
        super().setUp()
        self.english = {'item.ultratech.fixture': 'Fixture'}
        for directory in ('src/generated/resources/assets/ultratech/lang',
                          'src/main/resources/assets/ultratech/lang'):
            path = self.root / directory
            path.mkdir(parents=True)
            for locale in ('en_us', 'zh_cn'):
                (path / (locale + '.json')).write_text(json.dumps(self.english), encoding='ascii')

    def companion(self, alias=None, missing_alias=False):
        jar = self.root / 'libs/AiImageAudit-1.1.0.jar'
        jar.parent.mkdir(exist_ok=True)
        with zipfile.ZipFile(jar, 'w') as archive:
            archive.writestr('assets/aiimageaudit/lang/en_us.json', json.dumps(self.english))
            if not missing_alias:
                archive.writestr('assets/aiimageaudit/lang/zh_cn.json',
                                 json.dumps(self.english if alias is None else alias))

    def audit(self):
        return subprocess.run([PWSH, '-NoProfile', '-File', str(ROOT / 'scripts/verify-generated-zh-cn.ps1'),
                               '-Root', str(self.root)], capture_output=True, text=True,
                              encoding='utf-8', errors='replace', timeout=30)

    def test_tracked_jar_is_verified_without_companion_sources(self):
        self.companion()
        result = self.audit()
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertIn('libs/AiImageAudit-1.1.0.jar', result.stdout)

    def test_mismatched_jar_alias_is_rejected(self):
        self.companion(alias={'item.ultratech.fixture': 'Wrong'})
        self.assertNotEqual(self.audit().returncode, 0)

    def test_missing_jar_locale_is_rejected(self):
        self.companion(missing_alias=True)
        self.assertNotEqual(self.audit().returncode, 0)

    def test_missing_companion_evidence_is_not_silently_skipped(self):
        self.assertNotEqual(self.audit().returncode, 0)

    def test_partial_companion_sources_are_rejected_even_with_a_good_jar(self):
        self.companion()
        path = self.root / 'AiImageAudit/src/main/resources/assets/aiimageaudit/lang'
        path.mkdir(parents=True)
        (path / 'en_us.json').write_text(json.dumps(self.english), encoding='ascii')
        self.assertNotEqual(self.audit().returncode, 0)


if __name__ == '__main__':
    unittest.main()
