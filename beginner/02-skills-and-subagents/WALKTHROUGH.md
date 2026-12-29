# Part 2 Walkthrough — Skills and Subagents with Claude Code

A step-by-step record of working through [Part 2](README.md) on Windows with the IntelliJ IDEA terminal: run the `/implement-feature` skill, review with the `booking-reviewer` subagent, ship the changes and run the app.

**You need:** JDK 25, Maven 3.9+, Git and an authenticated Claude Code CLI.

This run used the reference solution, where cancellation already exists, so the skill proposed test changes only. To build the feature yourself, follow [section 7 of the README](README.md#7-hands-on-exercise-reproduce-cancellation) first. The tests added here are now part of the chapter, so your plan and results will differ.

## 1. Start Claude Code from the chapter folder

Starting in this folder loads the chapter's `CLAUDE.md`, rules, skill and subagent.

```powershell
cd beginner\02-skills-and-subagents
```

```powershell
claude
```

![Starting Claude Code in the chapter folder](images/01-start-claude.png)

## 2. Invoke the skill

At the Claude prompt:

```text
/implement-feature Implement POST /api/bookings/{id}/cancel. Return HTTP 200 with CANCELLED for existing bookings. Repeated requests are idempotent. Unknown IDs return 404. Preserve existing contracts and add unit and HTTP tests.
```

Auto mode is on in these screenshots. Press **Shift+Tab** to change the mode.

![The implement-feature command typed at the Claude prompt](images/02-implement-feature.png)

## 3. Approve the plan

The skill inspects the code, presents a plan and waits. Here it proposed two test changes and no production code changes.

```text
yes, add those two tests and run mvn clean verify
```

![Proposed plan and the approval reply](images/03-plan.png)

## 4. Act on the review findings

After the tests, the skill has `booking-reviewer` review the work. Claude then listed the gaps and asked before fixing them.

```text
yes, add those tests, update the README count, and verify
```

![Table of review findings and the approval reply](images/04-review-findings.png)

## 5. Ask for a second review

Claude added the tests, including the new `BookingRepositoryTest`, bringing the chapter to 15 test methods. It also noted that the reviewer had not seen these additions, so run it again:

```text
Use booking-reviewer to inspect the cancellation changes. Check the HTTP contract, idempotency, concurrency, exception handling and test gaps. Report findings without editing files.
```

![Summary of added tests and the reviewer prompt](images/05-tests-added.png)

## 6. Fix what the reviewer found

The main finding: the new `BookingRepositoryTest` would stop the from-baseline exercise in the README from compiling.

```text
yes, add that line and note to the README
```

![Reviewer findings and the approval reply](images/06-reviewer-findings.png)

## 7. Commit (optional)

Steps 7 to 10 are not part of the chapter exercise. `CLAUDE.md` requires your approval before Claude commits or pushes.

Claude tried the corrected exercise steps in a scratch copy, where all 7 baseline tests passed.

```text
commit this on a new branch
```

![README fix verified and the commit request](images/07-readme-fix.png)

## 8. Push the branch and merge

The commit landed on `test/part-2-cancellation-coverage`.

```text
push the branch and merge it into main
```

![Commit summary and the push and merge request](images/08-commit.png)

## 9. Push main

Claude pushed the branch and merged it locally, then asked before pushing `main`.

```text
yes, push main to origin
```

![Branch pushed and merged, waiting for approval to push main](images/09-merge.png)

## 10. Delete the branch

```text
delete the test branch locally and on GitHub
```

![Main pushed and the branch deletion request](images/10-push-main.png)

## 11. Run the app

```text
run the app and create then cancel a booking
```

![Branch deleted and the request to run the app](images/11-delete-branch.png)

## 12. Check the responses

| Request | Result |
| --- | --- |
| Create a booking for Ada | `201`, `CONFIRMED` |
| Cancel it | `200`, `CANCELLED` |
| Cancel it again | `200`, same ID, name and status |
| Get it | `200`, `CANCELLED` |
| Cancel an unknown ID | `404` |

![HTTP results for create, cancel and get](images/12-run-app-result.png)

## Troubleshooting

If port 8080 is already in use, run on 8081 and use that port in your requests:

```powershell
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
```

Previous: [Part 1](../01-context-engineering/). Next: [Part 3](../03-hooks-mcp-github-actions/).
