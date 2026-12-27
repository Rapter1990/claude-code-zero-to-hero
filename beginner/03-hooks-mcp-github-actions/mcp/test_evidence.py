import tempfile
import unittest
from pathlib import Path
from evidence import summarize

class EvidenceTest(unittest.TestCase):
    def test_missing_reports(self):
        with tempfile.TemporaryDirectory() as directory:
            result = summarize(Path(directory))
            self.assertEqual("NO_REPORTS", result["status"])
            self.assertEqual(0, result["report_count"])

    def test_successful_report(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory)
            (path / "TEST-a.xml").write_text(
                '<testsuite tests="3" failures="0" errors="0" skipped="1"/>')
            self.assertEqual(
                {"report_count": 1, "tests": 3, "failures": 0, "errors": 0,
                 "skipped": 1, "status": "NO_FAILURES_REPORTED"},
                summarize(path))

    def test_aggregates_failures(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory)
            (path / "TEST-a.xml").write_text(
                '<testsuite tests="3" failures="1" errors="0" skipped="0"/>')
            (path / "TEST-b.xml").write_text(
                '<testsuite tests="2" failures="0" errors="1" skipped="0"/>')
            result = summarize(path)
            self.assertEqual(5, result["tests"])
            self.assertEqual(1, result["failures"])
            self.assertEqual(1, result["errors"])
            self.assertEqual("FAILURES_REPORTED", result["status"])

if __name__ == "__main__":
    unittest.main()
