# Seed 109 route to the Hollow Registrar

Start a new game as **Adventurer**, on **Freshman**, with seed **109**. This route was verified headlessly against commit `dc04f559af59f61b42f0419fcc5d20a0e04b9400` using the game's normal commands and replay engine.

## Driving the game window

Read [seed-109-inputs.csv](seed-109-inputs.csv) in step order. Send the keys in the second column from left to right. For example, `u e` means press U, then E. `Next` is Page Down. The four perk digits already reflect the choices shown at those steps.

The last five columns describe the state after each command. Check depth, turn, position, and HP at the checkpoints below. When resuming an interrupted run, locate the last completed step and start with the next row. Several rows can have the same turn because some actions do not advance it.

| Destination depth | Step | Turn | Position | HP |
| --- | ---: | ---: | --- | ---: |
| 1 | 58 | 58 | (9, 18) | 40 |
| 2 | 140 | 140 | (16, 28) | 38 |
| 3 | 220 | 220 | (23, 11) | 43 |
| 4 | 298 | 297 | (61, 20) | 48 |
| 5 | 498 | 496 | (22, 29) | 69 |
| 6 | 700 | 698 | (31, 30) | 69 |
| 7 | 908 | 905 | (16, 21) | 67 |
| 8 | 989 | 986 | (56, 11) | 90 |
| 9 | 1129 | 1126 | (23, 34) | 90 |
| 10 | 1652 | 1648 | (19, 16) | 79 |

For a stop five turns before entering the Sanctum, stop after **step 1647**, at turn **1643**, depth 9, position **(54, 26)** with **77 HP**. At the final checkpoint the Registrar is awake at **(19, 9)**, with **180 HP** and phase **0**. The route ends before the player attacks the Registrar. The Easter egg roll occurs later, during a phase shift.

The complete route contains **1,652 commands** and **1,732 key presses** after starting the run. The key list was derived from JavaFX input mappings and verified at the engine level. Live UI playback is still unverified.

## Replay without the game window

From the Maven project directory after compiling, run the built-in replay tool with the saved [run record](seed-109-run.txt).

```powershell
java -cp target/classes edu.towson.cosc442.halls7800.app.ReplayTool docs/registrar-route/seed-109-run.txt --map
```
