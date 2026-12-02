Put this in `AGENTS.md` at the root of your `HallsOf7800` repository, next to `pom.xml`.

```markdown
# Agent instructions for The Halls of 7800

This is a Java 17 game built with Maven. Production code lives in
`src/main/java` and JUnit 5 tests live in `src/test/java`.

## Work from a GitHub Issue

- Read the issue and its expected behavior before editing. For a beta report,
  check `BUGS.md` for the original description and any seed or difficulty.
- Reproduce the bug before fixing it where possible. Record the seed,
  difficulty, and actions when they affect the result.
- Trace the behavior to the code that owns it. Keep changes focused on the
  issue and preserve unrelated gameplay.

## Test changes

- For a bug fix, add a regression test that fails before the fix and passes
  after it. For a feature, test the new behavior and the existing behavior
  it affects.
- Prefer a small fixed map or scripted randomness when it makes a gameplay
  test repeatable. Use the reported seed when the bug depends on generation
  or replay.
- On Windows, run `.\mvnw.cmd "-Dtest=ClassNameTest" test` for a focused check,
  then `.\mvnw.cmd verify` for the full build. On macOS or Linux, use `./mvnw`.
- For UI changes, also describe what you checked in the running game.

## Record evidence for review

- Summarize the root cause, the change, and the verification results.
  List any checks that could not be run.
- Reference the GitHub Issue in the commit or pull request where practical.
  Record verification in the issue before closing it.
- Leave final review and acceptance of AI-generated changes to the project
  owner. Update these instructions when the project gains a repeatable
  testing practice or a new quality check.
```