#!/usr/bin/env python3
"""Validate the shape and basic integrity of Vidad's bundled legal corpus.

This deliberately does not claim that a legal text is authoritative. Source
verification remains a human/legal editorial responsibility.
"""
from __future__ import annotations

import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ERRORS: list[str] = []
WARNINGS: list[str] = []


def load_json(relative: str):
    path = ROOT / relative
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except FileNotFoundError:
        ERRORS.append(f"{relative}: file not found")
    except (UnicodeDecodeError, json.JSONDecodeError) as exc:
        ERRORS.append(f"{relative}: invalid UTF-8/JSON: {exc}")
    return None


def check_law_texts() -> None:
    path = "app/src/main/assets/laws/texts.json"
    data = load_json(path)
    if data is None:
        return
    if data.get("schema_version") != 1 or not isinstance(data.get("texts"), dict):
        ERRORS.append(f"{path}: expected schema_version=1 and an object named texts")
        return
    for title, body in data["texts"].items():
        if not isinstance(title, str) or not title.strip():
            ERRORS.append(f"{path}: law title must be a non-empty string")
        if not isinstance(body, str) or not body.strip():
            ERRORS.append(f"{path}: {title!r} has empty/non-string text")
        elif len(body.strip()) < 80:
            WARNINGS.append(f"{path}: {title!r} is unusually short ({len(body.strip())} chars)")
    if not data["texts"]:
        WARNINGS.append(f"{path}: no ordinary-law texts are bundled yet")


def check_rulings() -> None:
    path = "app/src/main/assets/caselaw/supreme_court_unity_precedents.json"
    data = load_json(path)
    if data is None:
        return
    records = data.get("records")
    if data.get("schema_version") != 1 or not isinstance(records, list):
        ERRORS.append(f"{path}: expected schema_version=1 and records array")
        return
    seen: set[tuple[str, str, str]] = set()
    for index, record in enumerate(records):
        where = f"{path}: records[{index}]"
        for field in ("number", "date", "subject", "text", "source_url", "verification_status"):
            if field not in record or record[field] in (None, ""):
                ERRORS.append(f"{where}: missing required field {field}")
        if not isinstance(record.get("number"), int):
            ERRORS.append(f"{where}: number must be an integer")
        if not isinstance(record.get("text"), str) or len(record["text"].strip()) < 80:
            ERRORS.append(f"{where}: text is empty or implausibly short")
        url = record.get("source_url", "")
        if url and not str(url).startswith("https://"):
            ERRORS.append(f"{where}: source_url must use HTTPS")
        key = (str(record.get("number")), str(record.get("date")), str(record.get("authority", data.get("authority", ""))))
        if key in seen:
            ERRORS.append(f"{where}: duplicate ruling identity {key}")
        seen.add(key)
        text = record.get("text", "")
        # Detect obvious consecutive duplicate OCR lines without treating repeated
        # legal phrases elsewhere in a judgment as corruption.
        lines = [re.sub(r"\s+", " ", x).strip() for x in text.splitlines() if x.strip()]
        for left, right in zip(lines, lines[1:]):
            if left == right and len(left) > 30:
                ERRORS.append(f"{where}: consecutive duplicate text line (possible OCR corruption)")
                break
        status = record.get("verification_status")
        if status != "verified_official_text":
            WARNINGS.append(f"{where}: source status is {status!r}; do not label as officially verified")


def main() -> int:
    check_law_texts()
    check_rulings()
    for warning in WARNINGS:
        print(f"WARNING: {warning}")
    for error in ERRORS:
        print(f"ERROR: {error}", file=sys.stderr)
    print(f"Legal corpus validation: {len(ERRORS)} error(s), {len(WARNINGS)} warning(s)")
    return 1 if ERRORS else 0


if __name__ == "__main__":
    raise SystemExit(main())
