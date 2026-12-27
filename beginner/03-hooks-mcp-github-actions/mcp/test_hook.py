import json
from pathlib import Path
import subprocess
import sys
import unittest

MODULE = Path(__file__).resolve().parents[1]
SCRIPT = MODULE / ".claude" / "hooks" / "protect_files.py"

class HookTest(unittest.TestCase):
    def invoke(self, path):
        return subprocess.run(
            [sys.executable, str(SCRIPT)],
            input=json.dumps({"cwd": str(MODULE), "tool_input": {"file_path": str(path)}}),
            text=True, capture_output=True, cwd=MODULE)

    def test_blocks_module_pom(self):
        self.assertEqual(2, self.invoke("pom.xml").returncode)

    def test_blocks_repository_workflow(self):
        self.assertEqual(2, self.invoke("../../.github/workflows/ci.yml").returncode)

    def test_blocks_sibling_pom(self):
        self.assertEqual(2, self.invoke("../01-context-engineering/pom.xml").returncode)

    def test_allows_source(self):
        self.assertEqual(0, self.invoke("src/main/java/com/example/booking/Booking.java").returncode)
