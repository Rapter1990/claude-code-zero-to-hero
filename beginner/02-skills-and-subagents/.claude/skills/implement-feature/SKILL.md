---
name: implement-feature
description: Implement an approved booking feature using planning, focused changes, tests and independent review.
disable-model-invocation: true
---
Feature request: $ARGUMENTS

1. Inspect relevant source and tests; identify assumptions and list acceptance criteria.
2. Present a short implementation plan. Stop and ask for user approval before editing.
3. After approval, add or update focused tests. Run them and report the actual outcome.
4. Implement the smallest change that satisfies the criteria.
5. Run mvn clean verify and report real outputs and failures.
6. Delegate review to booking-reviewer with changed file paths and acceptance criteria.
7. Address valid findings and rerun verification.
8. Summarize changed files, test results, unresolved risks and suggested next actions.
Never commit or push unless separately requested.
