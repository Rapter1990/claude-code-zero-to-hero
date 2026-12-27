# Part 1 Walkthrough — Context Engineering with Claude Code

A step-by-step record of completing the [Part 1 exercise](README.md) on Windows with the IntelliJ IDEA terminal: add one test with Claude Code, verify it, ship it and run the app.

**You need:** JDK 25, Maven 3.9+, Git and an authenticated Claude Code CLI.

## 1. Start Claude Code from the chapter folder

Starting in this folder loads the chapter's `CLAUDE.md` and rules.

```powershell
cd beginner\01-context-engineering
```

```powershell
claude
```

![Starting Claude Code in the chapter folder](images/01-start-claude.png)

## 2. Check the loaded instructions

At the Claude prompt:

```text
/memory
```

`Project instructions` should point at `./CLAUDE.md`. Press **Esc** to close the screen.

![Memory screen listing user and project instructions](images/02-memory.png)

## 3. Give Claude the exercise

```text
Review the BookingService and existing tests. Add exactly one JUnit test confirming that null customer names are rejected. Do not modify application code or dependencies. Run the targeted test and report the actual exit status.
```

Auto mode is on in these screenshots, so Claude edits files and runs commands with fewer prompts. Press **Shift+Tab** to change the mode. The red text above the prompt comes from the claude-mem plugin, not from this project.

![Exercise typed at the Claude prompt](images/03-exercise-prompt.png)

## 4. Claude adds the test

Claude loads `.claude\rules\testing.md` when it works with the test files, then adds `rejectsNullCustomer` to `BookingServiceTest`.

![Diff adding the rejectsNullCustomer test](images/04-test-added.png)

## 5. Read the report

The targeted test passed with exit status 0. Claude also lists what it did not run, so ask for the full build next:

```text
run mvn clean verify
```

![Report for the targeted test](images/05-test-result.png)

## 6. Run the full build

All 7 tests passed: 3 in `BookingControllerTest` and 4 in `BookingServiceTest`.

![Successful mvn clean verify summary](images/06-clean-verify.png)

## 7. Commit (optional)

Steps 7 to 9 are not part of the chapter exercise. `CLAUDE.md` requires your approval before Claude commits or pushes.

```text
commit the new test
```

Because the checkout was on `main`, Claude committed on a new branch.

![Commit created on a new branch](images/07-commit.png)

## 8. Merge into main

```text
merge it into main
```

![Fast-forward merge into main](images/08-merge.png)

## 9. Delete the branch and push

```text
delete the branch and push main
```

![Branch deleted and main pushed](images/09-push.png)

## 10. Run the app

```text
Start the app with mvn spring-boot:run in the background. Create a booking for Ada with POST /api/bookings, retrieve it by its ID, and show me both responses. Then stop the app you started.
```

![Prompt asking Claude to run and exercise the app](images/10-run-app-prompt.png)

## 11. Check the responses

`POST` returned `201` and `GET` returned `200` for the same booking, with status `CONFIRMED`.

![POST and GET responses for the booking](images/11-run-app-result.png)

## Troubleshooting

| Problem | Cause | Fix |
| --- | --- | --- |
| Port 8080 is already in use | Another program, here Docker Desktop, is listening on it | Run on 8081 with the command below, and use 8081 in your requests |
| `400` when sending JSON with `curl.exe` | Windows PowerShell 5.1 strips the double quotes | Use `Invoke-RestMethod`, or send the body from a file |

```powershell
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
```

Next: [Part 2 — Skills and Subagents](../02-skills-and-subagents/).
