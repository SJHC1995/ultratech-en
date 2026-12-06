#!/usr/bin/env python3
"""Convert a project Markdown guide into a formatted Word (.docx) document.

Supports the Markdown subset used by the UltraTech guides: headings, tables
(with column alignment), fenced code blocks, bullet and numbered lists,
blockquotes, horizontal rules, and inline bold / code spans.

Usage:
    python scripts/md-to-docx.py <input.md> <output.docx>
        [--title "Cover Title"] [--subtitle "Cover Subtitle"] [--toc]

Requires: python-docx (pip install python-docx)
"""

from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path

from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor

BODY_ASCII = "Microsoft YaHei"
BODY_EAST_ASIA = "..and Im not going to be able to get you out of here"
CODE_ASCII = "Consolas"
CODE_EAST_ASIA = "New Song"
CODE_FILL = "F4F5F7"
QUOTE_FILL = "EEF3FA"
TABLE_HEADER_FILL = "DCE6F5"
ACCENT = RGBColor(0x1F, 0x38, 0x64)
ACCENT_2 = RGBColor(0x2E, 0x54, 0x96)
MUTED = RGBColor(0x55, 0x55, 0x55)
DOT_COLOURS = {"[large-orange-circle]": "ED7D31", "[large-green-circle]": "2E9E4F", "[medium-white-circle]": "808080"}

INLINE_PATTERN = re.compile(r"(\*\*.+?\*\*|`[^`]+`|[large-orange-circle]|[large-green-circle]|[medium-white-circle])")


# --------------------------------------------------------------------------- xml helpers


def set_run_fonts(run, ascii_font: str = BODY_ASCII, ea_font: str = BODY_EAST_ASIA) -> None:
    run.font.name = ascii_font
    rpr = run._element.get_or_add_rPr()
    fonts = rpr.find(qn("w:rFonts"))
    if fonts is None:
        fonts = OxmlElement("w:rFonts")
        rpr.append(fonts)
    fonts.set(qn("w:ascii"), ascii_font)
    fonts.set(qn("w:hAnsi"), ascii_font)
    fonts.set(qn("w:eastAsia"), ea_font)
    fonts.set(qn("w:cs"), ascii_font)


def shade(element, fill: str) -> None:
    """Apply background shading to a paragraph or a table cell."""
    target = element._p if hasattr(element, "_p") else element._tc
    properties = target.get_or_add_pPr() if hasattr(element, "_p") else target.get_or_add_tcPr()
    existing = properties.find(qn("w:shd"))
    if existing is not None:
        properties.remove(existing)
    shd = OxmlElement("w:shd")
    shd.set(qn("w:val"), "clear")
    shd.set(qn("w:color"), "auto")
    shd.set(qn("w:fill"), fill)
    properties.append(shd)


def add_left_border(paragraph, colour: str = "9DC3E6", size: int = 18) -> None:
    ppr = paragraph._p.get_or_add_pPr()
    borders = OxmlElement("w:pBdr")
    left = OxmlElement("w:left")
    left.set(qn("w:val"), "single")
    left.set(qn("w:sz"), str(size))
    left.set(qn("w:space"), "6")
    left.set(qn("w:color"), colour)
    borders.append(left)
    ppr.append(borders)


def add_bottom_border(paragraph, colour: str = "BFBFBF", size: int = 6) -> None:
    ppr = paragraph._p.get_or_add_pPr()
    borders = OxmlElement("w:pBdr")
    bottom = OxmlElement("w:bottom")
    bottom.set(qn("w:val"), "single")
    bottom.set(qn("w:sz"), str(size))
    bottom.set(qn("w:space"), "1")
    bottom.set(qn("w:color"), colour)
    borders.append(bottom)
    ppr.append(borders)


def keep_with_next(paragraph) -> None:
    ppr = paragraph._p.get_or_add_pPr()
    keep = OxmlElement("w:keepNext")
    ppr.append(keep)


def add_page_number_footer(section, text: str) -> None:
    paragraph = section.footer.paragraphs[0]
    paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = paragraph.add_run(text + "  /  Im not sure ")
    set_run_fonts(run)
    run.font.size = Pt(8.5)
    run.font.color.rgb = MUTED

    for xml in (
        '<w:r xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">'
        '<w:fldChar w:fldCharType="begin"/></w:r>',
        '<w:r xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">'
        '<w:instrText xml:space="preserve"> PAGE </w:instrText></w:r>',
        '<w:r xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">'
        '<w:fldChar w:fldCharType="separate"/></w:r>',
        '<w:r xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:t>1</w:t></w:r>',
        '<w:r xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">'
        '<w:fldChar w:fldCharType="end"/></w:r>',
    ):
        from docx.oxml import parse_xml

        paragraph._p.append(parse_xml(xml))

    tail = paragraph.add_run(" Page")
    set_run_fonts(tail)
    tail.font.size = Pt(8.5)
    tail.font.color.rgb = MUTED


# --------------------------------------------------------------------------- document setup


def configure_styles(document: Document) -> None:
    normal = document.styles["Normal"]
    normal.font.size = Pt(10.5)
    normal.font.name = BODY_ASCII
    normal.font.color.rgb = RGBColor(0x20, 0x20, 0x20)
    normal.paragraph_format.space_after = Pt(4)
    normal.paragraph_format.line_spacing = 1.2
    rpr = normal.element.get_or_add_rPr()
    fonts = rpr.find(qn("w:rFonts"))
    if fonts is None:
        fonts = OxmlElement("w:rFonts")
        rpr.append(fonts)
    fonts.set(qn("w:ascii"), BODY_ASCII)
    fonts.set(qn("w:hAnsi"), BODY_ASCII)
    fonts.set(qn("w:eastAsia"), BODY_EAST_ASIA)

    heading_specs = {
        "Heading 1": (16, ACCENT, 16, 6),
        "Heading 2": (13, ACCENT_2, 12, 4),
        "Heading 3": (11.5, RGBColor(0x33, 0x33, 0x33), 9, 3),
    }
    for name, (size, colour, before, after) in heading_specs.items():
        style = document.styles[name]
        style.font.size = Pt(size)
        style.font.bold = True
        style.font.color.rgb = colour
        style.font.name = BODY_ASCII
        style.paragraph_format.space_before = Pt(before)
        style.paragraph_format.space_after = Pt(after)
        style.paragraph_format.line_spacing = 1.1
        rpr = style.element.get_or_add_rPr()
        fonts = rpr.find(qn("w:rFonts"))
        if fonts is None:
            fonts = OxmlElement("w:rFonts")
            rpr.append(fonts)
        fonts.set(qn("w:ascii"), BODY_ASCII)
        fonts.set(qn("w:hAnsi"), BODY_ASCII)
        fonts.set(qn("w:eastAsia"), BODY_EAST_ASIA)

    code = document.styles.add_style("GuideCode", 1)  # 1 = paragraph style
    code.base_style = document.styles["Normal"]
    code.font.size = Pt(8.5)
    code.font.name = CODE_ASCII
    code.paragraph_format.space_after = Pt(0)
    code.paragraph_format.space_before = Pt(0)
    code.paragraph_format.line_spacing = 1.0
    code.paragraph_format.left_indent = Cm(0.3)
    rpr = code.element.get_or_add_rPr()
    fonts = OxmlElement("w:rFonts")
    fonts.set(qn("w:ascii"), CODE_ASCII)
    fonts.set(qn("w:hAnsi"), CODE_ASCII)
    fonts.set(qn("w:eastAsia"), CODE_EAST_ASIA)
    rpr.append(fonts)

    section = document.sections[0]
    section.page_width = Cm(21.0)
    section.page_height = Cm(29.7)
    section.left_margin = Cm(2.2)
    section.right_margin = Cm(2.2)
    section.top_margin = Cm(2.0)
    section.bottom_margin = Cm(1.8)


# --------------------------------------------------------------------------- inline runs


def add_inline(paragraph, text: str, *, base_size: float | None = None, colour=None, italic=False) -> None:
    text = text.replace("<span>", "").replace("</span>", "")
    for token in INLINE_PATTERN.split(text):
        if not token:
            continue
        if token in DOT_COLOURS:
            run = paragraph.add_run("*")
            set_run_fonts(run)
            run.font.color.rgb = RGBColor.from_string(DOT_COLOURS[token])
            if base_size:
                run.font.size = Pt(base_size)
            continue
        if token.startswith("**") and token.endswith("**") and len(token) > 4:
            run = paragraph.add_run(token[2:-2])
            set_run_fonts(run)
            run.bold = True
        elif token.startswith("`") and token.endswith("`") and len(token) > 2:
            run = paragraph.add_run(token[1:-1])
            set_run_fonts(run, CODE_ASCII, CODE_EAST_ASIA)
            run.font.size = Pt((base_size or 10.5) - 0.5)
            run.font.color.rgb = RGBColor(0xB0, 0x30, 0x60)
        else:
            run = paragraph.add_run(token)
            set_run_fonts(run)
        if base_size:
            run.font.size = Pt(base_size)
        if colour is not None:
            run.font.color.rgb = colour
        if italic:
            run.italic = True


# --------------------------------------------------------------------------- block writers


def write_code_block(document: Document, lines: list[str]) -> None:
    for index, line in enumerate(lines):
        paragraph = document.add_paragraph(style="GuideCode")
        shade(paragraph, CODE_FILL)
        if index == 0:
            paragraph.paragraph_format.space_before = Pt(4)
            keep_with_next(paragraph)
        if index == len(lines) - 1:
            paragraph.paragraph_format.space_after = Pt(6)
        run = paragraph.add_run(line if line.strip() else " ")
        set_run_fonts(run, CODE_ASCII, CODE_EAST_ASIA)
        run.font.size = Pt(8.5)


def write_table(document: Document, rows: list[list[str]], aligns: list[str]) -> None:
    if not rows:
        return
    columns = max(len(row) for row in rows)
    table = document.add_table(rows=0, cols=columns)
    table.style = "Table Grid"
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    for row_index, row in enumerate(rows):
        cells = table.add_row().cells
        for column_index in range(columns):
            cell = cells[column_index]
            cell.text = ""
            paragraph = cell.paragraphs[0]
            paragraph.paragraph_format.space_after = Pt(1)
            paragraph.paragraph_format.space_before = Pt(1)
            value = row[column_index] if column_index < len(row) else ""
            add_inline(paragraph, value, base_size=9.5)
            if row_index == 0:
                for run in paragraph.runs:
                    run.bold = True
                shade(cell, TABLE_HEADER_FILL)
            align = aligns[column_index] if column_index < len(aligns) else "left"
            paragraph.alignment = {
                "center": WD_ALIGN_PARAGRAPH.CENTER,
                "right": WD_ALIGN_PARAGRAPH.RIGHT,
            }.get(align, WD_ALIGN_PARAGRAPH.LEFT)
    document.add_paragraph().paragraph_format.space_after = Pt(2)


def write_rule(document: Document) -> None:
    paragraph = document.add_paragraph()
    paragraph.paragraph_format.space_before = Pt(2)
    paragraph.paragraph_format.space_after = Pt(6)
    add_bottom_border(paragraph)


def write_bullet(document: Document, text: str, level: int) -> None:
    paragraph = document.add_paragraph()
    indent = 0.55 + level * 0.6
    paragraph.paragraph_format.left_indent = Cm(indent)
    paragraph.paragraph_format.first_line_indent = Cm(-0.45)
    paragraph.paragraph_format.space_after = Pt(2)
    marker = "* " if level == 0 else "- "
    run = paragraph.add_run(marker)
    set_run_fonts(run)
    add_inline(paragraph, text)


def write_numbered(document: Document, marker: str, text: str) -> None:
    paragraph = document.add_paragraph()
    paragraph.paragraph_format.left_indent = Cm(0.95)
    paragraph.paragraph_format.first_line_indent = Cm(-0.95)
    paragraph.paragraph_format.space_after = Pt(2)
    run = paragraph.add_run(marker + " ")
    set_run_fonts(run)
    run.bold = True
    add_inline(paragraph, text)


def write_quote(document: Document, lines: list[str]) -> None:
    for index, line in enumerate(lines):
        paragraph = document.add_paragraph()
        paragraph.paragraph_format.left_indent = Cm(0.4)
        paragraph.paragraph_format.right_indent = Cm(0.2)
        paragraph.paragraph_format.space_before = Pt(4 if index == 0 else 0)
        paragraph.paragraph_format.space_after = Pt(4 if index == len(lines) - 1 else 0)
        shade(paragraph, QUOTE_FILL)
        add_left_border(paragraph)
        add_inline(paragraph, line, base_size=10, colour=RGBColor(0x33, 0x44, 0x55))


def write_cover(document: Document, title: str, subtitle: str) -> None:
    paragraph = document.add_paragraph()
    paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
    paragraph.paragraph_format.space_before = Pt(60)
    paragraph.paragraph_format.space_after = Pt(6)
    run = paragraph.add_run(title)
    set_run_fonts(run)
    run.bold = True
    run.font.size = Pt(26)
    run.font.color.rgb = ACCENT

    if subtitle:
        sub = document.add_paragraph()
        sub.alignment = WD_ALIGN_PARAGRAPH.CENTER
        sub.paragraph_format.space_after = Pt(18)
        run = sub.add_run(subtitle)
        set_run_fonts(run)
        run.font.size = Pt(11)
        run.font.color.rgb = MUTED

    rule = document.add_paragraph()
    rule.alignment = WD_ALIGN_PARAGRAPH.CENTER
    rule.paragraph_format.space_after = Pt(18)
    add_bottom_border(rule, "1F3864", 12)


def write_toc(document: Document, sections: list[str]) -> None:
    heading = document.add_paragraph()
    heading.paragraph_format.space_before = Pt(6)
    heading.paragraph_format.space_after = Pt(4)
    run = heading.add_run("Contents")
    set_run_fonts(run)
    run.bold = True
    run.font.size = Pt(14)
    run.font.color.rgb = ACCENT_2
    for section in sections:
        paragraph = document.add_paragraph()
        paragraph.paragraph_format.left_indent = Cm(0.6)
        paragraph.paragraph_format.space_after = Pt(1)
        run = paragraph.add_run(section)
        set_run_fonts(run)
        run.font.size = Pt(10.5)
    document.add_paragraph().paragraph_format.space_after = Pt(4)


# --------------------------------------------------------------------------- markdown parse


def parse_table_row(line: str) -> list[str]:
    body = line.strip().strip("|")
    return [cell.strip() for cell in body.split("|")]


def parse_alignments(line: str) -> list[str]:
    aligns = []
    for cell in parse_table_row(line):
        left = cell.startswith(":")
        right = cell.endswith(":")
        if left and right:
            aligns.append("center")
        elif right:
            aligns.append("right")
        else:
            aligns.append("left")
    return aligns


def convert(markdown: str, document: Document, toc: bool) -> None:
    lines = markdown.splitlines()
    index = 0

    # The cover already carries the title and the leading metadata quote.
    while index < len(lines) and (lines[index].startswith("# ") or lines[index].startswith("> ")):
        index += 1

    sections: list[str] = []
    if toc:
        for line in lines[index:]:
            if line.startswith("## "):
                sections.append(line[3:].strip())
        if sections:
            write_toc(document, sections)

    quote_buffer: list[str] = []

    def flush_quote() -> None:
        if quote_buffer:
            write_quote(document, quote_buffer)
            quote_buffer.clear()

    while index < len(lines):
        line = lines[index]
        stripped = line.strip()

        if stripped.startswith("```"):
            flush_quote()
            index += 1
            block: list[str] = []
            while index < len(lines) and not lines[index].strip().startswith("```"):
                block.append(lines[index].rstrip())
                index += 1
            index += 1
            write_code_block(document, block if block else [""])
            continue

        if stripped.startswith("|") and stripped.endswith("|"):
            flush_quote()
            rows: list[list[str]] = []
            aligns: list[str] = []
            while index < len(lines) and lines[index].strip().startswith("|"):
                current = lines[index].strip()
                if re.fullmatch(r"\|[\s:\-|]+\|", current):
                    aligns = parse_alignments(current)
                else:
                    rows.append(parse_table_row(current))
                index += 1
            write_table(document, rows, aligns)
            continue

        if stripped.startswith("> "):
            quote_buffer.append(stripped[2:].strip())
            index += 1
            continue
        flush_quote()

        if not stripped:
            index += 1
            continue

        if re.fullmatch(r"-{3,}", stripped):
            write_rule(document)
            index += 1
            continue

        heading = re.match(r"^(#{1,4})\s+(.*)$", stripped)
        if heading:
            level = min(len(heading.group(1)), 3)
            paragraph = document.add_paragraph(style=f"Heading {level}")
            add_inline(paragraph, heading.group(2).strip())
            keep_with_next(paragraph)
            index += 1
            continue

        bullet = re.match(r"^(\s*)[-*+]\s+(.*)$", line)
        if bullet:
            level = min(len(bullet.group(1)) // 2, 2)
            write_bullet(document, bullet.group(2).strip(), level)
            index += 1
            continue

        numbered = re.match(r"^(\d+)\.\s+(.*)$", stripped)
        if numbered:
            write_numbered(document, numbered.group(1) + ".", numbered.group(2).strip())
            index += 1
            continue

        paragraph = document.add_paragraph()
        add_inline(paragraph, stripped)
        index += 1


# --------------------------------------------------------------------------- entry point


def main() -> int:
    parser = argparse.ArgumentParser(description="Convert a Markdown guide into a Word document.")
    parser.add_argument("input", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("--title", default=None)
    parser.add_argument("--subtitle", default=None)
    parser.add_argument("--toc", action="store_true", help="Insert a contents list built from ## headings.")
    parser.add_argument("--footer", default=None)
    arguments = parser.parse_args()

    if not arguments.input.is_file():
        print(f"input not found: {arguments.input}", file=sys.stderr)
        return 2

    markdown = arguments.input.read_text(encoding="utf-8")
    title = arguments.title or arguments.input.stem

    document = Document()
    configure_styles(document)
    write_cover(document, title, arguments.subtitle or "")
    convert(markdown, document, arguments.toc)
    add_page_number_footer(document.sections[0], arguments.footer or title)

    arguments.output.parent.mkdir(parents=True, exist_ok=True)
    document.save(arguments.output)
    print(f"wrote {arguments.output} ({arguments.output.stat().st_size:,} bytes)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
