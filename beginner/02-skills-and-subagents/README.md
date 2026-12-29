# Part 2 — Claude Code in Spring Boot: Build a Reusable AI Development Workflow with Skills and Subagents

**Level:** Beginner | **Focus:** Agentic Engineering

## Learning objectives

- Create a user-invoked Claude Code Skill.
- Configure a dedicated read-only review subagent.
- Follow a plan, approval, test, implementation and review loop.
- Implement an idempotent REST operation.

## 1. What We Will Build

This chapter is a complete reference solution extending Part 1 with cancellation.

| Method | Endpoint | Result |
| --- | --- | --- |
| POST | /api/bookings | 201, CONFIRMED booking |
| GET | /api/bookings/{id} | 200, stored booking |
| POST | /api/bookings/{id}/cancel | 200, CANCELLED booking |
| POST | /api/bookings/{unknown-id}/cancel | 404 |

Repeated cancellation returns the same booking identity and status.

```text
Developer -> /implement-feature -> inspect and plan
                     -> approval -> tests -> implement -> Maven
                     -> booking-reviewer -> correct valid findings
                     -> Maven -> developer review
```

## 2. Project Structure

```text
02-skills-and-subagents/
├── CLAUDE.md
├── .claude/
│   ├── rules/testing.md
│   ├── agents/booking-reviewer.md
│   └── skills/implement-feature/SKILL.md
├── pom.xml
├── requests.http
└── src/
    ├── main/
    └── test/
```

This Maven project runs independently of Part 1.

## 3. Run the Reference Solution

```bash
mvn clean verify
mvn spring-boot:run
```

Create a booking, copy the returned ID, and cancel it:

```bash
curl -X POST http://localhost:8080/api/bookings \
  -H 'Content-Type: application/json' \
  -d '{"customerName":"Ada"}'

curl -i -X POST http://localhost:8080/api/bookings/REPLACE_WITH_ID/cancel
curl -i -X POST http://localhost:8080/api/bookings/REPLACE_WITH_ID/cancel
```

Both cancellation requests should return HTTP 200 with status CANCELLED. GET should return the same cancelled booking. IntelliJ IDEA users can run requests.http in order.

## 4. Understand the Implementation

BookingService owns the state transition:

```java
public Booking cancel(UUID id) {
    return repository.update(id, current -> {
        if (current.status() == Booking.Status.CANCELLED) {
            return current;
        }
        return new Booking(current.id(), current.customerName(),
                Booking.Status.CANCELLED);
    });
}
```

The in-memory repository executes the transition atomically for the booking ID using ConcurrentMap.compute. In a database-backed service this would require an appropriate transaction/concurrency strategy.

The controller exposes POST /api/bookings/{id}/cancel.

## 5. Create a Custom Subagent

Open [.claude/agents/booking-reviewer.md](.claude/agents/booking-reviewer.md).

```yaml
---
name: booking-reviewer
description: Read-only reviewer for booking changes.
tools: Read, Grep, Glob
model: inherit
---
```

The subagent reviews validation, API contracts, state transitions, concurrency and missing tests. It cannot edit source files or execute Maven using these tools. The main agent provides changed file paths.

## 6. Create a Custom Skill

Open [.claude/skills/implement-feature/SKILL.md](.claude/skills/implement-feature/SKILL.md).

The skill uses disable-model-invocation so the developer initiates it with /implement-feature. The feature request is passed via $ARGUMENTS.

Its procedure is:

1. Inspect source and tests.
2. Define acceptance criteria and present a plan.
3. Wait for approval.
4. Add focused tests and implement the smallest change.
5. Run Maven verification.
6. Delegate a read-only review.
7. Resolve valid findings and run verification again.
8. Report actual results and unresolved issues.

Normal Claude tool permissions still apply.

## 7. Hands-on Exercise: Reproduce Cancellation

The reference cancellation is already implemented here so you can study and execute it immediately.

To implement it independently, start from a clean Git working tree. Create an exercise branch in the repository, then in this chapter restore the baseline Java sources by copying Part 1's source tree over the same file paths:

```bash
git switch -c lab/part-2-cancellation
cp -R ../01-context-engineering/src/. src/
rm src/test/java/com/example/booking/BookingRepositoryTest.java
mvn clean verify
claude
```

This intentionally replaces this chapter's cancellation-specific Java files and tests with the earlier baseline. The original solution remains on your original branch. No Claude configs need to be copied.

The copy does not delete files that exist only in this chapter, so the `rm` line removes `BookingRepositoryTest.java`. It tests the repository's `update` method, which the Part 1 baseline does not have.

Invoke:

```text
/implement-feature Implement POST /api/bookings/{id}/cancel.
Return HTTP 200 with CANCELLED for existing bookings.
Repeated requests are idempotent. Unknown IDs return 404.
Preserve existing contracts and add unit and HTTP tests.
```

Check the plan and approve only appropriate changes. Review the resulting implementation against the supplied reference solution.

If you prefer not to replace any existing files, use the reference solution as-is and ask the skill to add a concurrency-focused cancellation test instead.

## 8. Verify the Feature and Review

The reference solution contains fifteen Java test methods, including seven cancellation tests.

```bash
mvn clean verify
git diff --check
git diff
```

Ask Claude:

```text
Use booking-reviewer to inspect the cancellation changes.
Check the HTTP contract, idempotency, concurrency, exception
handling and test gaps. Report findings without editing files.
```

A separate AI review complements, but does not replace, developer review or successful tests.

## 9. Completion Checklist

- [ ] Create and cancel a booking with HTTP requests.
- [ ] Verify repeated cancellation and missing-booking behavior.
- [ ] Understand the skill frontmatter and its workflow.
- [ ] Invoke the feature skill from this chapter.
- [ ] Delegate a review to the subagent.
- [ ] Review the diff and run Maven verification.

## References

- https://code.claude.com/docs/en/skills
- https://code.claude.com/docs/en/sub-agents
- https://github.com/shanraisshan/claude-code-best-practice

Previous: [Part 1](../01-context-engineering/). Next: [Part 3](../03-hooks-mcp-github-actions/).
