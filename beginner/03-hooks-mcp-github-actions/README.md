# Part 3 — Claude Code in Spring Boot: Add Engineering Guardrails with Hooks, MCP and GitHub Actions

**Level:** Beginner | **Focus:** Engineering Automation

## Learning objectives

- Understand command-based Claude Code hooks.
- Protect selected build and CI configuration files from Edit/Write calls.
- Build a read-only local MCP server.
- Query Maven test evidence through MCP.
- Verify each chapter independently in GitHub Actions.

## 1. What We Will Build

The application includes the full Part 2 Booking API. It adds the following automation layers:

```text
Claude Code -> PreToolUse hook -> selected edits allowed/blocked
       |
       +----> MCP tool -> local Maven Surefire XML reports

Developer review -> GitHub pull request -> independent Maven CI checks
```

## 2. Project Structure

```text
03-hooks-mcp-github-actions/
├── CLAUDE.md
├── README.md
├── .claude/
│   ├── agents/booking-reviewer.md
│   ├── skills/implement-feature/SKILL.md
│   ├── rules/testing.md
│   ├── hooks/protect_files.py
│   └── settings.json
├── mcp/
│   ├── evidence.py
│   ├── server.py
│   ├── requirements.txt
│   ├── test_evidence.py
│   ├── test_hook.py
│   └── .mcp.json.example
├── requests.http
├── pom.xml
└── src/
```

The active GitHub Actions workflow is at [repository root](../../.github/workflows/ci.yml), because GitHub searches .github/workflows there rather than inside chapter subdirectories.

## 3. Run the Spring Boot Example

```bash
mvn clean verify
mvn spring-boot:run
```

Use requests.http to create, retrieve and cancel a booking, or follow the Part 2 curl examples. Stop the server before the verification exercises.

## 4. Configure a PreToolUse Hook

Open [.claude/settings.json](.claude/settings.json).

```json
{
  "hooks": {
    "PreToolUse": [
      {
        "matcher": "Edit|Write",
        "hooks": [
          {
            "type": "command",
            "command": "python \"$CLAUDE_PROJECT_DIR/.claude/hooks/protect_files.py\""
          }
        ]
      }
    ]
  }
}
```

The script blocks Maven POM files across this tutorial repository and workflow files under the root .github/workflows directory.

Start Claude Code from this exact chapter directory, not the repository root, so the chapter settings and hook are in scope. Python must be on PATH as python.

The included hook reads the event's JSON, resolves the file path, and returns exit 2 for protected files. Other matching calls return exit 0 and remain subject to ordinary tool permissions.

## 5. Test the Hook

From this directory, in Bash:

```bash
echo '{"tool_input":{"file_path":"pom.xml"}}' |
  python .claude/hooks/protect_files.py
echo $?

echo '{"tool_input":{"file_path":"../../.github/workflows/ci.yml"}}' |
  python .claude/hooks/protect_files.py
echo $?

echo '{"tool_input":{"file_path":"src/main/java/Example.java"}}' |
  python .claude/hooks/protect_files.py
echo $?
```

Expected exit codes: 2, 2, 0.

Start Claude Code and inspect /hooks. With ordinary permissions enabled, ask for a harmless Edit to pom.xml as a demonstration and verify it is blocked. Do not request an alternative way of changing it.

This is only a guard against selected Claude Edit/Write operations; shell writes, other tools and external programs are outside its scope. It is not a security sandbox or a substitute for human review and branch protection.

## 6. Build a Custom MCP Server

MCP allows Claude Code to invoke tools through a common interface. The local server exposes one tool: get_test_summary.

Maven Surefire produces XML reports in target/surefire-reports. The parser aggregates the number of reports, tests, failures, errors and skipped tests.

```python
@server.tool()
def get_test_summary() -> dict:
    """Summarize existing test reports. Does not run tests."""
    return summarize(REPORTS)
```

See [mcp/server.py](mcp/server.py) and [mcp/evidence.py](mcp/evidence.py).

The tool is read-only and requires no third-party SaaS token. It cannot prove report freshness or complete Maven success.

## 7. Install and Register the MCP Server

Use Python 3.10+ and the Python MCP SDK 1.x interface. From this chapter, in Bash (Git Bash on Windows is suitable):

```bash
python -m venv .venv
source .venv/bin/activate
python -m pip install -r mcp/requirements.txt

claude mcp add --transport stdio --scope local booking-build-evidence -- \
  "$(command -v python)" "$PWD/mcp/server.py"

claude mcp list
```

PowerShell users can activate their virtual environment with .venv\Scripts\Activate.ps1. Use the absolute interpreter and server paths when registering from PowerShell, or adapt the supplied .mcp.json.example.

Review and approve only MCP configurations you trust. If this server name is already registered locally, inspect or update the existing entry rather than adding a duplicate.

## 8. Query Test Evidence

Run:

```bash
mvn clean verify
claude
```

Use /mcp to inspect the connection, then prompt:

```text
Use booking-build-evidence to call get_test_summary.
Report the test count, failures, errors, skipped tests
and whether reports were found.
Do not claim that Maven verify passed based on reports alone.
```

Illustrative response for the unmodified Part 3 application:

```json
{
  "report_count": 2,
  "tests": 11,
  "failures": 0,
  "errors": 0,
  "skipped": 0,
  "status": "NO_FAILURES_REPORTED"
}
```

The actual count is determined by local files. If there are no reports, the tool returns NO_REPORTS. A compilation or packaging failure can still occur independently of the report contents.

## 9. Test the Python Helpers

```bash
python -m unittest discover -s mcp -p 'test_*.py' -v
```

The tests cover missing reports, successful and unsuccessful report summaries, module/sibling POM protection, root workflow protection and an allowed source-file edit.

## 10. Independent CI Verification

The root CI workflow uses a matrix with one Java 25 Maven job per chapter and a separate Python helper job. It runs on pushes and pull requests with read-only repository permissions and no Claude/API credentials.

After publishing the repository, open the Actions tab and inspect each matrix job's actual status. Configure required successful checks and human reviews for the main branch if your repository settings permit it.

## 11. Hands-on Exercise

Run the feature skill from Part 2 to add a test for cancellation of bookings with surrounding whitespace in the original customer name. Ask for scoped changes, use the MCP tool after Maven runs, and inspect the report status independently of Maven's exit status.

Verify the actual Git diff, then run:

```bash
mvn clean verify
python -m unittest discover -s mcp -p 'test_*.py' -v
git diff --check
```

No commit, push or deployment should happen without a separate developer decision.

## 12. Completion Checklist

- [ ] Run the reference Spring Boot application.
- [ ] Test allowed and blocked hook inputs.
- [ ] Inspect the hook in Claude Code.
- [ ] Register the MCP server and inspect /mcp.
- [ ] Query test summaries after a fresh Maven build.
- [ ] Run Python helper tests.
- [ ] Review GitHub Actions jobs after publishing.

## References

- https://code.claude.com/docs/en/hooks-guide
- https://code.claude.com/docs/en/mcp
- https://github.com/modelcontextprotocol/python-sdk
- https://docs.github.com/en/actions

Previous: [Part 2](../02-skills-and-subagents/). Return to the [repository learning roadmap](../../README.md).
