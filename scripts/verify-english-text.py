"""Reject non-ASCII first-party project text and escaped untranslated prose.

Build outputs, installed dependencies, signed releases, local user data, binary
assets, and translation-model packages are not editable source. This audit does
not claim to inspect pixels inside images or strings embedded in executable jars.
"""
from __future__ import annotations

import argparse
import html
import json
import os
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parent.parent
TEXT_SUFFIXES = {
    '.java', '.py', '.ps1', '.js', '.ts', '.html', '.md', '.txt', '.json',
    '.csv', '.toml', '.yml', '.yaml', '.svg', '.iss', '.properties', '.css',
    '.xml', '.jsonl', '.gradle', '.sh', '.bat', '.cfg', '.mcmeta', '.snbt',
    '.zs', '.lang', '.spec', '.ini', '.in',
}
EXCLUDED = {
    '.git', '.gradle', '.idea', '.agents', '.codex', '.cache', '.release-cache',
    '__pycache__', 'node_modules', 'site-packages', 'vendor', 'runtime',
    'build', 'dist', 'out', 'bin', 'tmp', 'logs', 'libs', 'release-manifests',
    'extension-dist', 'patch-dist', 'texture_audit', '.venv', 'venv',
    'installer-build', 'deliverables',
}
HAN = re.compile(r'[\u3400-\u9fff\uf900-\ufaff]')
FULLWIDTH = re.compile(r'[\u3000-\u303f\uff01-\uff60\uffe0-\uffe6]')
ESCAPED_UNICODE = re.compile(r'(?:\\u[0-9a-fA-F]{4}|\\U[0-9a-fA-F]{8})+')


def excluded(name: str) -> bool:
    return name in EXCLUDED or name == 'run' or name.startswith(('run-', 'dist-', 'build-'))


def text_files(root: Path = ROOT):
    """Enumerate source, not ignored executable distributions or user saves."""
    for directory, folders, files in os.walk(root):
        folders[:] = sorted(name for name in folders if not excluded(name))
        for name in sorted(files):
            path = Path(directory) / name
            if path.suffix.lower() in TEXT_SUFFIXES or name in ('AGENTS.md', 'CLAUDE.md'):
                yield path


def inspect(path: Path) -> list[dict]:
    path = path.resolve()
    data = path.read_bytes()
    findings = []
    try:
        text = data.decode('utf-8')
    except UnicodeDecodeError as exc:
        return [{'path': path.relative_to(ROOT).as_posix(), 'line': 0,
                 'kind': 'invalid-utf8', 'detail': str(exc)}]
    rel = path.relative_to(ROOT).as_posix()
    # ASCII also contains invisible controls. In particular, an accidentally
    # interpreted backslash-b or bare CR can corrupt a path while passing a
    # non-ASCII-only scan. Ordinary tabs and CRLF/LF line endings remain valid.
    for match in re.finditer(r'[\x00-\x08\x0b\x0c\x0e-\x1f\x7f]|\r(?!\n)', text):
        if match[0] == '\x0c' and path.name.lower() in {'license', 'license.txt', 'license.md'}:
            # Preserve conventional page breaks in verbatim license documents.
            continue
        findings.append({'path': rel, 'line': text.count('\n', 0, match.start()) + 1,
                         'kind': 'invalid-control-character',
                         'detail': f'U+{ord(match[0]):04X}'})
    for line_no, line in enumerate(text.splitlines(), 1):
        bad = sorted({ord(char) for char in line if ord(char) > 127})
        if bad:
            findings.append({'path': rel, 'line': line_no, 'kind': 'non-ascii',
                             'detail': ' '.join(f'U+{code:04X}' for code in bad)})
        if path.suffix.lower() in ('.html', '.svg', '.xml'):
            decoded_entities = html.unescape(line)
            if decoded_entities != line and not decoded_entities.isascii():
                findings.append({'path': rel, 'line': line_no,
                                 'kind': 'decoded-non-ascii-entity',
                                 'detail': 'Non-ASCII text encoded as an HTML/XML entity'})
        # A character-range regex is executable input recognition. Consecutive
        # CJK escapes representing words are not a legitimate prose exception.
        for match in ESCAPED_UNICODE.finditer(line):
            # Exempt only actual range endpoints, not every string on a line
            # that happens to contain an executable character-range regex.
            display_escape = False
            for escape in re.finditer(r'\\(?:u([0-9a-fA-F]{4})|U([0-9a-fA-F]{8}))', match[0]):
                point = int(escape[1] or escape[2], 16)
                char = chr(point) if point <= 0x10ffff else ''
                if not (HAN.search(char) or FULLWIDTH.search(char)):
                    continue
                start, end = match.start() + escape.start(), match.start() + escape.end()
                if not ((start > 0 and line[start - 1] == '-') or
                        (end < len(line) and line[end] == '-')):
                    display_escape = True
            if display_escape:
                findings.append({'path': rel, 'line': line_no,
                                 'kind': 'escaped-untranslated-prose',
                                 'detail': match[0][:100]})
    if path.suffix.lower() == '.json':
        try:
            parsed = json.loads(text)
        except ValueError as exc:
            findings.append({'path': rel, 'line': 0, 'kind': 'invalid-json', 'detail': str(exc)})
        else:
            def walk(value, location='$'):
                if isinstance(value, str) and not value.isascii():
                    findings.append({'path': rel, 'line': 0,
                                     'kind': 'decoded-non-ascii-text', 'detail': location})
                elif isinstance(value, dict):
                    for key, child in value.items():
                        walk(key, location + '.<key>')
                        walk(child, location + '.' + key)
                elif isinstance(value, list):
                    for index, child in enumerate(value):
                        walk(child, location + f'[{index}]')
            walk(parsed)
    return findings


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--report', type=Path)
    parser.add_argument('--list-files', action='store_true')
    args = parser.parse_args()
    files = list(text_files())
    if args.list_files:
        for path in files:
            print(path.relative_to(ROOT).as_posix())
        return 0
    findings = []
    for path in files:
        findings.extend(inspect(path))
    report = {'files_checked': len(files), 'finding_count': len(findings), 'findings': findings}
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(report, ensure_ascii=True, indent=2) + '\n', encoding='ascii')
    print(f'English/ASCII audit: {len(files)} files, {len(findings)} findings')
    for finding in findings[:25]:
        print(f"{finding['path']}:{finding['line']}: {finding['kind']}: {finding['detail']}")
    return 1 if findings else 0


if __name__ == '__main__':
    sys.exit(main())
