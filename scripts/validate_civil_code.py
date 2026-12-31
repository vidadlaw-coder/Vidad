#!/usr/bin/env python3
"""Structural validation for the bundled Iranian Civil Code."""
import json
from pathlib import Path

path = Path("app/src/main/assets/laws/civil-code.json")
data = json.loads(path.read_text(encoding="utf-8"))
sections = data.get("sections")
assert isinstance(sections, list) and len(sections) == 20, "expected 20 legal sections"
articles = [article for section in sections for article in section.get("articles", [])]
assert len(articles) == 1336, f"expected 1336 records, found {len(articles)}"
ids = [str(article.get("number", "")).strip() for article in articles]
assert len(ids) == len(set(ids)), "duplicate article identifiers found"
expected = {str(number) for number in range(1, 1336)}
found = set(ids)
missing = sorted(expected - found, key=int)
assert not missing, "missing numbered articles: " + ", ".join(missing[:30])
assert ids.count("1328 مکرر") == 1, "article 1328 مکرر must appear exactly once"
assert all(isinstance(article.get("text"), str) and article["text"].strip() for article in articles), "empty article text found"
by_id = {str(article["number"]): article["text"] for article in articles}
assert "۱۲۸۳" in by_id["1334"], "article 1334 should refer to article 1283"
assert "قابل توکیل نیست" in by_id["1330"], "article 1330 wording check failed"
assert data.get("articleCount") == 1335, "articleCount must count the 1,335 numbered provisions"
assert data.get("articleRecordCount") == 1336, "articleRecordCount must include article 1328 مکرر"
print("Civil Code corpus: 1,335 numbered articles + article 1328 مکرر; 1,336 non-empty records across 20 sections.")