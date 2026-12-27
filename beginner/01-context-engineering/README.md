# Part 1 — Claude Code in Spring Boot: Stop Repeating Prompts with CLAUDE.md and Project Rules

**Level:** Beginner | **Focus:** Context Engineering

## Learning objectives

- Understand project context versus task-specific prompts.
- Learn how to configure CLAUDE.md.
- Organize testing conventions with path-specific rules.
- Generate a focused unit test without unnecessary production changes.

## 1. What We Will Build

A Java 25 and Spring Boot REST API for creating and retrieving bookings.

```text
HTTP request -> BookingController -> BookingService -> BookingRepository
                                                               |
                                                        In-memory storage
```

| Method | Endpoint | Expected result |
| --- | --- | --- |
| POST | /api/bookings | 201, new CONFIRMED booking |
| GET | /api/bookings/{id} | 200, stored booking |
| POST | /api/bookings (blank name) | 400 |
| GET | /api/bookings/{unknown-id} | 404 |

The repository is deliberately in-memory. Dependencies are Spring Web, Validation and Spring Boot Test.

## 2. Project Structure

```text
01-context-engineering/
├── CLAUDE.md
├── .claude/rules/testing.md
├── pom.xml
├── requests.http
└── src/
    ├── main/java/com/example/booking/
    │   ├── BookingApplication.java
    │   ├── Booking.java
    │   ├── BookingController.java
    │   ├── BookingService.java
    │   ├── BookingRepository.java
    │   └── BookingNotFoundException.java
    └── test/java/com/example/booking/
        ├── BookingServiceTest.java
        └── BookingControllerTest.java
```

## 3. Run the Example

From this directory, with JDK 25 and Maven installed:

```bash
mvn clean verify
mvn spring-boot:run
```

In a separate terminal:

```bash
curl -i -X POST http://localhost:8080/api/bookings \
  -H 'Content-Type: application/json' \
  -d '{"customerName":"Ada"}'
```

Illustrative response (your UUID will differ):

```json
{
  "id": "8e723973-18c2-43af-9d4d-098a58dfe646",
  "customerName": "Ada",
  "status": "CONFIRMED"
}
```

Retrieve the booking using the ID returned by your server:

```bash
curl -i http://localhost:8080/api/bookings/REPLACE_WITH_ID
```

Alternatively use requests.http from IntelliJ IDEA.

## 4. Start Claude Code

Install and authenticate Claude Code first, following the [official setup guide](https://code.claude.com/docs/en/overview).

Run the CLI from this chapter directory:

```bash
claude
```

The location matters: starting at the repository root and starting at a chapter directory can load different configuration files.

## 5. Understand Context Engineering

Prompt engineering expresses the current task. Context engineering supplies relevant information about the codebase, architecture, constraints and workflow.

Without project context:

```text
Write some tests for the booking service.
```

With project context and a focused request:

```text
Inspect BookingServiceTest and add a unit test for a null
customer name. Preserve production code. Run the test.
```

## 6. Configure CLAUDE.md

The included [CLAUDE.md](CLAUDE.md) tells the agent which tools, architecture and conventions we use. It contains:

- Java 25 and Spring Boot 3.5.7.
- Controller-Service-Repository responsibilities.
- Constructor injection and immutable records.
- Explicit unit/HTTP testing expectations.
- The Maven verification command.
- Human approval before commit, push or deployment.

Inside Claude Code, inspect loaded instructions:

```text
/memory
```

These instructions guide the model; they are not hard security controls.

## 7. Project-Specific Testing Rules

Open [.claude/rules/testing.md](.claude/rules/testing.md):

```markdown
---
paths:
  - "src/test/**/*.java"
---
# Test conventions
- Use descriptive test names and arrange-act-assert.
- Unit tests should not load Spring context.
- HTTP tests use MockMvc and verify relevant response fields.
```

This separates specialized test guidance from general project instructions.

## 8. Hands-on Exercise

The baseline has six Java test methods. It verifies successful creation, invalid names and missing bookings.

Ask Claude:

```text
Review the BookingService and existing tests. Add exactly one
JUnit test confirming that null customer names are rejected.
Do not modify application code or dependencies.
Run the targeted test and report the actual exit status.
```

A possible new assertion is:

```java
@Test
void rejectsNullCustomer() {
    assertThrows(IllegalArgumentException.class,
            () -> service.create(null));
}
```

Verify:

```bash
mvn -Dtest=BookingServiceTest test
mvn clean verify
git diff --check
git diff
```

Expected: a focused test-only change. Do not accept claimed success without actual command results.

## 9. Completion Checklist

- [ ] Run the baseline Spring Boot application.
- [ ] Create and retrieve a booking.
- [ ] Inspect CLAUDE.md and the testing rules.
- [ ] Start Claude Code from this directory.
- [ ] Add the null-customer test.
- [ ] Review the diff and verify tests.

## References

- https://code.claude.com/docs/en/memory
- https://code.claude.com/docs/en/best-practices
- https://github.com/shanraisshan/claude-code-best-practice

Next: [Part 2 — Skills and Subagents](../02-skills-and-subagents/).
