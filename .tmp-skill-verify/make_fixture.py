#!/usr/bin/env python
"""Create a synthetic eval workspace with Chinese content for verifying the
skill-creator encoding fixes. Writes UTF-8 files only."""

import json
from pathlib import Path

root = Path(__file__).resolve().parent / "iteration-1"

meta = {
    "eval_id": 0,
    "eval_name": "中文用例-护理接口",
    "prompt": "请实现一个护理计划的增删改查接口",
    "assertions": [{"text": "返回统一响应结构", "passed": True, "evidence": "符合"}],
}

grading = {
    "summary": {"pass_rate": 1.0, "passed": 1, "failed": 0, "total": 1},
    "expectations": [{"text": "返回统一响应结构", "passed": True, "evidence": "符合预期"}],
}

timing = {"total_tokens": 84852, "duration_ms": 23332, "total_duration_seconds": 23.3}

for config, extra in (("with_skill", {"pass_rate": 1.0}), ("without_skill", {"pass_rate": 0.0})):
    run = root / "eval-0" / config / "run-1"
    (run / "outputs").mkdir(parents=True, exist_ok=True)
    g = json.loads(json.dumps(grading))
    g["summary"]["pass_rate"] = extra["pass_rate"]
    (run / "grading.json").write_text(json.dumps(g, ensure_ascii=False, indent=2), encoding="utf-8")
    (run / "timing.json").write_text(json.dumps(timing, indent=2), encoding="utf-8")
    (run / "outputs" / "result.md").write_text(
        f"# {config} 的产出\n\n护理计划接口实现完毕，✅ 全部断言通过。\n", encoding="utf-8"
    )
    (root / "eval-0" / "eval_metadata.json").write_text(
        json.dumps(meta, ensure_ascii=False, indent=2), encoding="utf-8"
    )

print("fixture created at:", root)
