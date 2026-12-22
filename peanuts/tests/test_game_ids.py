"""Architecture P5: shared decision code must not hard-code a game or build ID."""
from __future__ import annotations

import sys
import tempfile
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(REPO / "peanuts/scripts"))
import check_game_ids  # noqa: E402


TITLE = "0100000000AB0000"
SYSTEM_TITLE = "0100000000001000"
BUILD = "1234567890abcdef1234567890abcdef"


class SharedCodeScopeTests(unittest.TestCase):
    def test_only_shared_decision_code_is_scanned(self):
        self.assertTrue(check_game_ids.is_shared("dm/host/hle_test.c"))
        self.assertTrue(check_game_ids.is_shared("dm/gfx/vk_android/example.cpp"))
        self.assertTrue(check_game_ids.is_shared("android/app/src/main/java/Example.java"))
        self.assertFalse(check_game_ids.is_shared(f"dm/games/{TITLE}/patches.py"))
        self.assertFalse(check_game_ids.is_shared("dm/tools/tests/test_example.py"))
        self.assertFalse(check_game_ids.is_shared("dm/tools/docs_patches.py"))
        self.assertFalse(check_game_ids.is_shared("dm/third_party/lib/example.c"))

    def test_comments_do_not_create_game_id_findings(self):
        lines = [
            f'const char *comment_only = "none"; // {TITLE}',
            f'/* {TITLE}',
            f'   still a comment {TITLE} */ int safe = 1;',
            f'const char *real_id = "{TITLE}";',
            f'const char *system_id = "{SYSTEM_TITLE}";',
        ]
        result = check_game_ids.ids_in(
            "dm/host/synthetic.c",
            enumerate(lines, 1),
            {},
        )
        self.assertEqual([(item[1], item[2], item[3]) for item in result], [(4, TITLE, "title")])

    def test_python_comments_and_docstrings_do_not_create_findings(self):
        stripper = check_game_ids.Stripper("peanuts/scripts/synthetic.py")
        self.assertEqual(stripper.code(f'"""historical ID {TITLE}"""'), "")
        code = stripper.code(f'GAME_ID = "{TITLE}"  # {SYSTEM_TITLE}')
        found = check_game_ids.ids_in("peanuts/scripts/synthetic.py", [(1, code)], {})
        self.assertEqual([(item[2], item[3]) for item in found], [(TITLE, "title")])

    def test_profile_build_id_maps_back_to_owning_title(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            profile = root / "dm/games" / TITLE
            profile.mkdir(parents=True)
            (profile / "game.tsv").write_text(
                f"build\\t1.0.0 main={BUILD}\\n", encoding="utf-8"
            )
            self.assertEqual(check_game_ids.build_ids(root), {BUILD: TITLE})
            findings = check_game_ids.ids_in(
                "dm/host/synthetic.c",
                [(7, f'const char *build = "{BUILD}";')],
                check_game_ids.build_ids(root),
            )
            self.assertEqual(
                [(item[2], item[3]) for item in findings],
                [(BUILD, f"build of {TITLE}")],
            )

    def test_findings_scan_only_the_requested_shared_file(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            profile = root / "dm/games" / TITLE
            profile.mkdir(parents=True)
            (profile / "game.tsv").write_text(f"build\\t1.0 main={BUILD}\\n", encoding="utf-8")
            shared = root / "dm/host/synthetic.c"
            shared.parent.mkdir(parents=True)
            shared.write_text(f'const char *id = "{TITLE}";\\n', encoding="utf-8")
            result = check_game_ids.findings(root, ["dm/host/synthetic.c"])
            self.assertTrue(any(item[2] == TITLE and item[3] == "title" for item in result))
            self.assertEqual(len(result), 1)


if __name__ == "__main__":
    unittest.main()
