"""Read only local Surefire report summaries; no shell or network access."""
from pathlib import Path
import xml.etree.ElementTree as ET

def summarize(directory: Path) -> dict:
    reports = sorted(directory.glob("TEST-*.xml"))
    result = {"report_count": len(reports), "tests": 0,
              "failures": 0, "errors": 0, "skipped": 0}
    for report in reports:
        suite = ET.parse(report).getroot()
        if suite.tag != "testsuite":
            raise ValueError(f"Unexpected report format: {report.name}")
        for key in ("tests", "failures", "errors", "skipped"):
            result[key] += int(suite.get(key, "0"))
    result["status"] = ("NO_REPORTS" if not reports else
                        "FAILURES_REPORTED" if result["failures"] or result["errors"]
                        else "NO_FAILURES_REPORTED")
    return result
