# Initial quality baseline

This baseline measures the starter version of The Halls of 7800 at commit `69cf3e0edefb7112b1f6e01d15332d2a47c4d2e2`. The reports came from the separate, clean `HallsOf7800-baseline` worktree. Surefire recorded Windows 11 and Java 21.0.12.1. The Maven wrapper specifies Maven 3.9.16, and the project targets Java 17. Use the same runtime and tool settings for the final comparison, or record any differences.

## Automated results

| Check | Starter result | Report under `target/` |
| --- | --- | --- |
| Build and JUnit | JAR produced. 14 tests passed, with 0 failures, 0 errors, and 0 skipped. | `halls7800-1.0-SNAPSHOT.jar` and `surefire-reports/TEST-*.xml` |
| JaCoCo 0.8.12 line coverage | 30.5% (1,847 of 6,056 lines) | `site/jacoco/jacoco.xml` |
| JaCoCo 0.8.12 branch coverage | 20.6% (665 of 3,228 branches) | `site/jacoco/jacoco.xml` |
| SpotBugs 4.10.4 | 48 findings, all priority 2. The most common categories were constructor warnings (24) and exposing internal representation (18 across two categories). | `spotbugsXml.xml` |
| PIT 1.30.1 mutation coverage | 9% (442 of 5,196 mutants), as displayed by PIT | `pit-reports/index.html` |
| PIT 1.30.1 test strength | 40% (442 of 1,115), as displayed by PIT | `pit-reports/index.html` |

The terminal confirmed that PIT completed with Maven `BUILD SUCCESS` in 2 minutes and 2 seconds. PIT reported 4,081 mutations with no test coverage. Its detailed output also recorded timeouts, including six for the negate-conditionals mutator. Keep timeout counts with the final results when comparing runs.

SpotBugs counts are tool findings and require triage before assigning defect status. Use JaCoCo for the before-and-after line and branch figures. PIT reports 29% line coverage (1,749 of 6,005) for its mutation scope.

## Risks and priorities

- **Save and Continue.** The starter replay test passes, but persistence covers only 47 of 236 lines (19.9%) and 13 of 92 branches (14.1%). The reported Continue mismatch threatens player progress. Prioritize a deterministic reproduction that compares saved and restored state after a snare.
- **Inventory and quests.** Item code covers 38 of 176 branches (21.6%), and quest code covers 10 of 133 (7.5%). The Conover and Archivist reports make failed purchase transactions and stacked quantities good targets for regression tests.
- **Combat and progression.** The shield and guardian reports describe broken gameplay rules. Exercise full shield absorption and alternate descent paths with fixed setups. The overall PIT score also supports adding tests that assert the resulting game state.
- **UI evidence.** JaCoCo recorded zero covered lines in the `ui` package. Record a manual smoke test for launch, movement, and the final HUD. A starter gameplay smoke-test result is not available in the automated reports.

The five beta-user reports are investigation inputs. Their reproduction and resolution should be recorded in the individual issues. [Beta reports](../BUGS.md)

## Reproduce and compare

Run these commands from the starter worktree in PowerShell:

```powershell
git rev-parse HEAD
java -version
.\mvnw.cmd -B clean verify
.\mvnw.cmd -B spotbugs:spotbugs
.\mvnw.cmd -B test-compile pitest:mutationCoverage
```

Repeat the checks at the final commit and record the test counts, coverage numerators and denominators, SpotBugs findings, and PIT results. Keep the reports or CI artifact links with the commit that produced them.
