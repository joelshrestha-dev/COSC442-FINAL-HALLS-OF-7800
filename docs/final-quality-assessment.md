# Final quality assessment

Measured on December 4, 2026. The starter revision is `69cf3e0edefb7112b1f6e01d15332d2a47c4d2e2`. The final software revision is `8bf8b2cc281fa59a74c9951698f07fd1a6648bf5`. Both assessments used Windows 11, Temurin 21.0.12.1, and Maven Wrapper 3.9.16. The project compiles for Java 17. The Maven quality-tool versions are the same across both revisions. [Initial baseline](quality-baseline.md)

## Before and after

The Maven build passed in both revisions. JUnit passed 14 starter tests and 68 final tests, with zero failures, errors, or skips in either run.

The coverage comparison uses the 13 production source files that have a corresponding JUnit test file in the final revision. Both columns use the same source-file selection. The starter already contained ThrowCommand.java and gained a dedicated test for it during the project. Coverage reflects execution by the full suite, including calls from other tests.

| Measure across the 13 files | Starter | Final |
| --- | --- | --- |
| JaCoCo line coverage | 45.8% (438/957) | 61.8% (609/986) |
| JaCoCo branch coverage | 33.4% (192/575) | 51.5% (311/604) |
| PIT mutation coverage | 24.5% (175/714) | 46.9% (345/736) |
| PIT test strength | 53.4% (175/328) | 72.8% (345/474) |
| SpotBugs findings | 11 | 11 |

## Coverage by source file

Each cell reads starter to final. Coverage denominators can change with the source. In the clean final run, PIT credited 345 detections across these files. Tests killed 343 mutants and two timed out. N/A indicates that PIT recorded zero covered mutants for the test-strength calculation.

| Source file | JaCoCo lines | JaCoCo branches | PIT mutations detected | PIT test strength |
| --- | --- | --- | --- | --- |
| `CombatResolver.java` | 20/28 to 28/28 | 12/30 to 23/30 | 14/35 to 25/35 | 14/26 to 25/34 |
| `DungeonGenerator.java` | 21/44 to 21/44 | 5/14 to 5/14 | 2/29 to 9/29 | 2/11 to 9/11 |
| `EffectManager.java` | 43/86 to 62/86 | 20/51 to 35/51 | 16/53 to 32/53 | 16/27 to 32/43 |
| `FieldOfView.java` | 44/49 to 47/49 | 30/36 to 34/36 | 31/57 to 38/57 | 31/50 to 38/56 |
| `GameSession.java` | 128/321 to 170/321 | 34/172 to 57/172 | 33/231 to 67/231 | 33/83 to 67/121 |
| `HighScoreTable.java` | 12/35 to 32/35 | 2/18 to 13/18 | 5/22 to 21/22 | 5/7 to 21/22 |
| `Inventory.java` | 38/52 to 46/56 | 21/42 to 29/48 | 23/52 to 36/57 | 23/33 to 36/41 |
| `Pathfinder.java` | 70/77 to 71/77 | 41/50 to 42/50 | 19/38 to 29/38 | 19/36 to 29/36 |
| `Position.java` | 5/19 to 8/19 | 0/6 to 0/6 | 4/24 to 15/24 | 4/13 to 15/19 |
| `ReplayRunner.java` | 6/6 to 6/6 | 2/2 to 2/2 | 5/5 to 5/5 | 5/5 to 5/5 |
| `ThrowCommand.java` | 0/31 to 56/56 | 0/20 to 40/43 | 0/21 to 38/38 | N/A to 38/38 |
| `TurnScheduler.java` | 31/51 to 35/51 | 19/34 to 20/34 | 17/42 to 21/42 | 17/27 to 21/33 |
| `UseItemCommand.java` | 20/158 to 27/158 | 6/100 to 11/100 | 6/105 to 9/105 | 6/10 to 9/15 |

## What improved

- **Regression protection.** The suite exercises shield and poison interactions, status-effect expiry, inventory capacity, reachable stairs across fixed seeds, and recording an input that spends a turn while the player is stunned. The deterministic replay tests compare state and exercise the save and load path.
- **Feature verification.** Tests cover all ten potion kinds, targeting, range, blocked flight, grass ignition, resistance, wet targets, stacking, identification, and dart recovery. A disk-backed round-trip verifies Continue after a seeded potion throw. Tests killed all 38 mutations in `ThrowCommand` in the clean final run.
- **Broader quality work.** The hunger display makes current and maximum satiety visible in the HUD. The inventory metamorphic test checks quantity preservation across two insertion orders. GitHub Actions runs the Java 17 build and publishes test, coverage, static-analysis, and mutation reports. [Metamorphic testing](metamorphic-testing.md) · [Quality workflow](../.github/workflows/quality.yml)
- **Easter egg.** A controlled JavaFX check exercised the actual seeded Registrar phase roll with fixture seed `1658`. Dismissing the “Reenrolling...” dialog restarted the session in the Atrium at turn 0 and preserved the seed, player name, and difficulty. On the final revision, a controlled first-phase check on the Sanctum map reproduced haste with seed `109` and the restart request with seed `1522`. Both recorded Freshman runs also replayed from turn 0 to depth 10, ending at turns 1648 and 1476 respectively, before the boss fight. [Recorded routes](registrar-route/README.md)

## Remaining risks and readiness

- The deferred teleport-trap report on seed `277058516` describes a possible progression blocker. Confirm the original difficulty and route before assessing its frequency.
- The Registrar restart has targeted runtime evidence. Broad UI and full-game playthrough evidence remains limited. The automatic restart can repeat if a player follows the same inputs on the same seed.
- The final replay check covers a newly created run. A wider compatibility check for saves created before the gameplay changes remains open.

**Recommendation.** Use this build for continued beta testing. The improved regression suite and targeted runtime checks support that use. Before general release, investigate the progression blocker, verify compatibility with existing saves, and expand gameplay and JavaFX smoke coverage.

## Reproduce the measurements

Run from the final checkout in PowerShell with the Maven wrapper dependencies available locally.

```powershell
git rev-parse HEAD
java -version
.\mvnw.cmd -o -B clean verify spotbugs:spotbugs
$classes = rg --files src/test -g '*Test.java' | ForEach-Object {
    ($_ -replace '^src[\\/]test[\\/]java[\\/]', '' -replace 'Test\.java$', '*') -replace '[\\/]', '.'
}
.\mvnw.cmd -o -B test-compile pitest:mutationCoverage "-DtargetClasses=$($classes -join ',')" "-DreportsDirectory=target/pit-final-assessment"
```

Read JUnit results in `target/surefire-reports/`, JaCoCo in `target/site/jacoco/`, SpotBugs in `target/spotbugsXml.xml`, and PIT in `target/pit-final-assessment/index.html`. The coverage comparison uses the JaCoCo package source-file counters and the PIT package report rows for the 13 files above. The SpotBugs count uses each finding's primary class, including nested classes in the selected files.
