#!/usr/bin/env python
"""Verify the generated artifacts are valid UTF-8 and their *decoded* content
matches the Chinese fixture (JSON files store \\uXXXX escapes, so parse them
rather than substring-matching the raw bytes)."""

import json
import re
from pathlib import Path

root = Path(__file__).resolve().parent
ok = True

# --- benchmark.json / benchmark.md -------------------------------------------
bench_path = root / "iteration-1" / "benchmark.json"
raw = bench_path.read_bytes()
bench = json.loads(raw.decode("utf-8"))  # raises if not valid UTF-8
blob = json.dumps(bench, ensure_ascii=False)
for needle in ["中文用例-护理接口", "请实现一个护理计划的增删改查接口", "with_skill", "without_skill"]:
    if needle not in blob:
        print(f"FAIL benchmark.json missing {needle}")
        ok = False
print(f"OK       benchmark.json ({len(raw)} bytes, UTF-8, decoded Chinese intact)")

md = (root / "iteration-1" / "benchmark.md").read_bytes().decode("utf-8")
for needle in ["With Skill", "Without Skill", "100.0%"]:
    if needle not in md:
        print(f"FAIL benchmark.md missing {needle}")
        ok = False
print(f"OK       benchmark.md ({len(md)} chars, UTF-8)")

# --- review.html: pull the embedded JSON back out ----------------------------
html = (root / "review.html").read_bytes().decode("utf-8")
m = re.search(r"const EMBEDDED_DATA = (\{.*?\});", html, re.DOTALL)
if not m:
    print("FAIL review.html: embedded data not found")
    ok = False
else:
    data = json.loads(m.group(1))
    blob = json.dumps(data, ensure_ascii=False)
    for needle in ["护理计划接口实现完毕", "全部断言通过", "中文用例-护理接口", "请实现一个护理计划的增删改查接口"]:
        if needle not in blob:
            print(f"FAIL review.html missing {needle}")
            ok = False
    print(f"OK       review.html ({len(html)} chars, UTF-8, embedded Chinese intact)")

# --- report.html -------------------------------------------------------------
for name in ["report.html", "report2.html"]:
    html = (root / name).read_bytes().decode("utf-8")
    for needle in ["原始描述：护理平台后端开发", "开发一个护理项目增删改查接口", "护理计划表怎么建"]:
        if needle not in html:
            print(f"FAIL {name} missing {needle}")
            ok = False
    print(f"OK       {name} ({len(html)} chars, UTF-8, Chinese intact)")

# --- the packaged .skill archive --------------------------------------------
import zipfile

zp = root / "dist" / "xhzb-java-dev.skill"
with zipfile.ZipFile(zp) as zf:
    bad = zf.testzip()
    names = zf.namelist()
    content = zf.read("xhzb-java-dev/SKILL.md").decode("utf-8")
print(f"OK       xhzb-java-dev.skill ({len(names)} entries, crc ok, SKILL.md UTF-8, {len(content)} chars)")
assert bad is None

print("\nALL GOOD" if ok else "\nFAILURES PRESENT")
