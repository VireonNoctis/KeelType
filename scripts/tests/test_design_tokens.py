from __future__ import annotations

import re
import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "scripts"))
import generate_design


class DesignTokenTests(unittest.TestCase):
    def test_generated_files_match_canonical_tokens(self) -> None:
        outputs = generate_design.render(generate_design.load())
        for path, expected in outputs.items():
            with self.subTest(path=path.relative_to(ROOT)):
                self.assertTrue(path.is_file())
                self.assertEqual(path.read_text(encoding="utf-8"), expected)

    def test_android_resource_names_are_valid(self) -> None:
        data = generate_design.load()
        for name in data["color"]:
            resource_name = "kt_" + generate_design.android_name(name)
            self.assertRegex(resource_name, re.compile(r"^[a-z][a-z0-9_]*$"))

    def test_css_names_are_kebab_case(self) -> None:
        self.assertEqual(generate_design.css_name("inkMuted"), "ink-muted")
        self.assertEqual(generate_design.css_name("surfaceRaised"), "surface-raised")


if __name__ == "__main__":
    unittest.main()
