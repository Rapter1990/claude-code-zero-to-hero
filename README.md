# Claude Code: From Vibe Coding to Agentic Engineering

A hands-on learning repository for developers who want to learn Claude Code step by step through practical Java 25 and Spring Boot examples.

Rather than collecting unrelated configurations, this repository uses a single evolving Booking Management API to demonstrate how project context, reusable workflows, and engineering automation work together.

## Learning Roadmap

### Beginner — Fundamentals & Context Engineering

| Part | Tutorial | What you will learn |
| --- | --- | --- |
| 01 | [Claude Code in Spring Boot: Stop Repeating Prompts with CLAUDE.md and Project Rules](beginner/01-context-engineering/) | Context engineering, project instructions, path-specific rules |
| 02 | [Claude Code in Spring Boot: Build a Reusable AI Development Workflow with Skills and Subagents](beginner/02-skills-and-subagents/) | Custom skills, slash invocation, a read-only reviewer, feature delivery |
| 03 | [Claude Code in Spring Boot: Add Engineering Guardrails with Hooks, MCP and GitHub Actions](beginner/03-hooks-mcp-github-actions/) | Event-driven guards, local MCP tools, CI verification |

Further levels (Intermediate, Advanced, Expert) can be added as independent chapter folders. This release contains the three Beginner chapters only.

## Repository Structure

```text
claude-code-zero-to-hero/
├── README.md
├── .github/workflows/ci.yml
└── beginner/
    ├── 01-context-engineering/
    │   ├── README.md
    │   ├── CLAUDE.md
    │   ├── .claude/rules/
    │   ├── requests.http
    │   ├── pom.xml
    │   └── src/
    ├── 02-skills-and-subagents/
    │   ├── README.md
    │   ├── CLAUDE.md
    │   ├── .claude/agents/
    │   ├── .claude/skills/
    │   ├── .claude/rules/
    │   ├── requests.http
    │   ├── pom.xml
    │   └── src/
    └── 03-hooks-mcp-github-actions/
        ├── README.md
        ├── CLAUDE.md
        ├── .claude/
        ├── mcp/
        ├── requests.http
        ├── pom.xml
        └── src/
```

Each chapter is an independent Maven project, not a Maven submodule. Open the chapter's pom.xml in IntelliJ IDEA, or launch Claude Code directly from that chapter's directory. This also scopes Claude's project settings to the chapter you are studying.

## Technology Stack

- Java 25 and Spring Boot 3.5.7
- Maven 3.9+, JUnit 5, MockMvc
- Git, IntelliJ IDEA (optional)
- Claude Code CLI (installed and authenticated separately)
- Python 3.10+ (Part 3 only)
- Python MCP SDK 1.x (optional MCP exercise in Part 3)
- GitHub Actions

No database, paid MCP service or external SaaS integration is required for the three examples. Claude Code access itself may require a subscription or usage credits.

## Quick Start

From the root of this repository:

```bash
cd beginner/01-context-engineering
java -version
mvn -version
mvn clean verify
mvn spring-boot:run
```

Use JDK 25 locally and in your IDE's Maven runner. In another terminal, try the API requests documented in the chapter README. Stop the application before starting another chapter (all use port 8080).

Then, from that same chapter's directory:

```bash
claude
```

Review repository configuration before approving workspace trust and tool execution. Repeat the process for Parts 2 and 3.

## How the application evolves

| Feature | Part 1 | Part 2 | Part 3 |
| --- | --- | --- | --- |
| Create/retrieve bookings | Yes | Yes | Yes |
| Cancel bookings | — | Yes | Yes |
| CLAUDE.md and project rules | Yes | Yes | Yes |
| Custom skill and reviewer | — | Yes | Yes |
| Configuration guard | — | — | Yes |
| MCP test report tool | — | — | Yes |
| Maven CI verification | Yes | Yes | Yes |

The snapshots already include reference implementations; the chapter guides explain how to reproduce exercises. The API uses temporary in-memory storage and resets on restart.

## Continuous Integration

GitHub Actions workflow files belong in the repository-level .github/workflows directory. The included matrix checks the three Maven projects separately and runs the Part 3 Python helper tests. Push or open a pull request in your own repository to trigger the workflow.

## Validation status

The Python parser and file guard can be checked using the included unit tests. Java 25/Maven and a live Claude Code session must be verified in your own environment; illustrative response examples in this repository are not captured execution logs.

## Inspiration and References

- [Claude Code Best Practice](https://github.com/shanraisshan/claude-code-best-practice)
- [Claude Code Documentation](https://code.claude.com/docs/en/overview)
- [Claude Code in large codebases](https://code.claude.com/docs/en/large-codebases)
- [Model Context Protocol Python SDK](https://github.com/modelcontextprotocol/python-sdk)

This is an original educational example inspired by the concepts in the referenced project, not a production booking platform.

## Publishing

Suggested repository name: claude-code-zero-to-hero.

Create an empty repository in your GitHub account, then initialize and push this directory:

```bash
git init -b main
git add .
git commit -m "Add Claude Code beginner labs"
git remote add origin https://github.com/YOUR_USERNAME/claude-code-zero-to-hero.git
git push -u origin main
```

Replace YOUR_USERNAME with your own GitHub username.
