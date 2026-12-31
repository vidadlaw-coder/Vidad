#!/usr/bin/env python3
"""Import the Civil Code of Iran from the official Qavanin print endpoint.

The app's current asset schema stores one complete text string per law title.
This importer preserves the source's article order and headings, validates the
presence of articles 1..1335 (including article 1328 bis), and writes that
string into app/src/main/assets/laws/texts.json.
"""
from __future__ import annotations

import json
import re
import sys
import urllib.request
from html.parser import HTMLParser
from pathlib import Path

SOURCE_URL = "https://qavanin.ir/Law/PrintText/?IDS=12021850837713548188&font="
FALLBACK_PDF_URL = "https://vakilsoal.com/wp-content/uploads/2024/08/%D9%82%D8%A7%D9%86%D9%88%D9%86-%D9%85%D8%AF%D9%86%D9%8A.pdf"
OUTPUT = Path("app/src/main/assets/laws/texts.json")
TITLE = "قانون مدنی"


class TextExtractor(HTMLParser):
    BLOCKS = {"p", "div", "br", "tr", "li", "h1", "h2", "h3", "section"}
    def __init__(self):
        super().__init__()
        self.parts: list[str] = []
    def handle_starttag(self, tag, attrs):
        if tag in self.BLOCKS:
            self.parts.append("\n")
    def handle_endtag(self, tag):
        if tag in self.BLOCKS:
            self.parts.append("\n")
    def handle_data(self, data):
        self.parts.append(data)


def normalize_digits(value: str) -> str:
    table = str.maketrans("۰۱۲۳۴۵۶۷۸۹٠١٢٣٤٥٦٧٨٩", "01234567890123456789")
    return value.translate(table)


def extract_text(payload: bytes) -> str:
    if payload.lstrip().startswith(b"%PDF"):
        try:
            import fitz  # PyMuPDF
        except ImportError as exc:
            raise SystemExit("Install PyMuPDF first: python -m pip install pymupdf") from exc
        doc = fitz.open(stream=payload, filetype="pdf")
        return "\n\n".join(page.get_text("text", sort=True) for page in doc)

    parser = TextExtractor()
    parser.feed(payload.decode("utf-8", errors="replace"))
    return "".join(parser.parts)


def main() -> None:
    payload = b""
    errors = []
    for url in (SOURCE_URL, FALLBACK_PDF_URL):
        try:
            request = urllib.request.Request(
                url,
                headers={"User-Agent": "VidadLegalCorpusImporter/1.0", "Accept": "text/html,application/pdf"},
            )
            with urllib.request.urlopen(request, timeout=90) as response:
                payload = response.read()
            if payload:
                break
        except Exception as exc:
            errors.append(f"{url}: {exc}")
    if not payload:
        raise SystemExit("Unable to retrieve Civil Code source: " + " | ".join(errors))
    text = extract_text(payload)
    text = text.replace("\r", "")
    text = re.sub(r"[ \t]+", " ", text)
    text = re.sub(r"\n[ \t]*\n[ \t]*\n+", "\n\n", text).strip()

    # Validate actual article headings, not incidental references in paragraphs.
    found: set[int] = set()
    for line in text.splitlines():
        match = re.match(r"^\s*(?:\*\*)?ماده\s*([0-9۰-۹٠-٩]+)(?:\s*(?:مکرر|مکرّر))?(?:\*\*)?(?=\s|[-–—.)]|$)", line)
        if match:
            found.add(int(normalize_digits(match.group(1))))
    expected = set(range(1, 1336))
    missing = sorted(expected - found)
    if missing:
        preview = ", ".join(map(str, missing[:30]))
        raise SystemExit(
            f"Corpus validation failed: found {len(found)}/1335 article numbers; "
            f"missing {preview}. No asset was written."
        )

    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    data = {
        "schema_version": 1,
        "texts": {TITLE: text},
        "metadata": {
            TITLE: {
                "article_count": 1335,
                "source": SOURCE_URL,
                "fallback_source": FALLBACK_PDF_URL,
                "source_label": "سامانه ملی قوانین و مقررات کشور (Qavanin.ir)",
                "verification": "article-number-presence-checked",
                "note": "مواد تاریخی و اصلاحات در متن منبع حفظ شده‌اند؛ وضعیت اعتبار هر ماده نیازمند تنقیح مستقل است."
            }
        }
    }
    OUTPUT.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"Imported {len(found)} article numbers into {OUTPUT} ({len(text)} characters).")


if __name__ == "__main__":
    main()
