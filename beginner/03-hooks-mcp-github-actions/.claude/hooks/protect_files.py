"""Demonstration guard for Claude's Edit/Write calls, not a security sandbox."""
import json
import os
import sys
from pathlib import Path

def main():
    event = json.load(sys.stdin)
    raw_path = event.get("tool_input", {}).get("file_path")
    if not raw_path:
        return 0
    module = Path(__file__).resolve().parents[2]
    repository = module.parents[1]
    cwd = Path(event.get("cwd") or os.getcwd())
    path = (cwd / raw_path).resolve()
    is_pom = path.name == "pom.xml" and path.is_relative_to(repository)
    is_workflow = path.is_relative_to(repository / ".github" / "workflows")
    if is_pom or is_workflow:
        print("Blocked: build or CI configuration requires separate human review.", file=sys.stderr)
        return 2
    return 0

if __name__ == "__main__":
    sys.exit(main())
