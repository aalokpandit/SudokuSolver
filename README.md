# Sudoku Solver

Command-line Java Sudoku solver (`sudoku` package) that loads a space-separated puzzle text file (`0` for empty cells) and solves it deterministically using three rule-based logical passes without backtracking or guessing.

## Tech Stack & Status

- **Language:** Java standard library only (source-compatible with Java 5+; no Maven/Gradle, no external dependencies, no automated tests or CI workflows).
- **Build & Run (from repo root):**
  ```bash
  javac -d out src/sudoku/*.java
  java -cp out sudoku.Sudoku <puzzle.txt>              # Defaults to 9x9
  java -cp out sudoku.Sudoku <dimension> <puzzle.txt>  # Explicit perfect-square dimension (e.g., 4, 9, 16)
  ```

## Project Structure

- `src/sudoku/Sudoku.java`: CLI entry point, file parser, validation, and solver orchestration (`main`, `loadGrid`, `solveLevelOne`, `evaluateGroup`, `solveLevelTwo`, `solveLevelThree`).
- `src/sudoku/Grid.java`: Owns the `Cell[][]` board, `Group[]` rows/columns/boxes, and `printGrid()` console rendering.
- `src/sudoku/Group.java`: Represents one row, column, or box, tracking placed `values` (`TreeSet<Integer>`) and `possibleValueMap` (`HashMap<Integer, HashSet<Cell>>`).
- `src/sudoku/Cell.java`: Represents one cell (`id`, `filled`, `value`, `possibleValues`, and references to its row/column/box `Group`s).

## Command-Line Behavior & Exit Codes

- `args` length `1`: uses default `dimention = 9`, `smallDimention = 3`, reads `args[0]`.
- `args` length `>= 2`: parses `args[0]` as `dimention` (`smallDimention = (int) Math.sqrt(dimention)`), reads `args[1]`, and silently ignores `args[2+]`.
- **Exit codes:**
  - Validation or file-loading errors exit with status **`1`**.
  - Normal completion — including solved puzzles, already-complete input puzzles, and unsolved puzzles that print `Need to implement a more advanced solver` — returns normally from `main()` with exit status **`0`**.

## Input File Format

- One row per line, integers in `0..dimention` (`0` = empty cell).
- **Strict single-space splitting:** `loadGrid` splits each line with `line.split(" ")` without trimming or collapsing whitespace. Leading spaces, consecutive spaces, tabs, or blank lines cause parse/count errors (trailing spaces are ignored by `String.split(" ")`).
- Expects at least `dimention` rows and at least `dimention` numbers per row (extra values/rows are ignored; note the loader always prints `"Loaded data to initiate grid, will ignore any additional rows."` on success).
- **No Sudoku conflict validation on load:** Duplicate non-zero givens within a row, column, or box are accepted silently and deduplicated inside `Group.values`.

Example 9×9 puzzle:

```text
5 3 0 0 7 0 0 0 0
6 0 0 1 9 5 0 0 0
0 9 8 0 0 0 0 6 0
8 0 0 0 6 0 0 0 3
4 0 0 8 0 3 0 0 1
7 0 0 0 2 0 0 0 6
0 6 0 0 0 0 2 8 0
0 0 0 4 1 9 0 0 5
0 0 0 0 8 0 0 7 9
```

## Solving Strategy & Execution Flow

1. **Initialization & Eager Propagation:** `new Grid(values)` leaves empty cells with full candidates `{1..dimention}`; Level 1 pass 1 prunes against initial givens. Whenever `Cell.setValue(v)` fills a cell, it immediately notifies its box, row, and column (`Group.addValue`), which removes `v` from peer cells and **recursively fills any peer reduced to 1 candidate**.
2. **Sequential Level Loops in `main()`:**
   - **Level 1 (`solveLevelOne`):** Direct candidate elimination per unfilled cell (box → row → column). Repeats until no progress.
   - **Level 2 (`solveLevelTwo`):** Hidden single scan per `Group` (`possibleValueMap` entry with `size() == 1`). Repeats until no progress (relies on `Group.addValue` eager propagation rather than re-calling Level 1).
   - **Level 3 (`solveLevelThree`):** Hidden Pair + Shared-Group Pointing/Claiming Pair elimination. Within each `Group`, finds pairs of values whose combined candidate cell union has size `2`, removes those two cells from other values in that group's `possibleValueMap`, and if both cells share a perpendicular `Group`, restricts that shared group's `possibleValueMap` and other cells' `possibleValues`. Whenever `updated` is true, it immediately retries `solveLevelOne` and `solveLevelTwo` loops.

## Implementation Notes & Known Quirks

- **Global Mutable Static State:** `Sudoku.dimention`, `Sudoku.smallDimention`, `Sudoku.grid`, and `Sudoku.fileName` are static fields read directly by `Grid`, `Group`, and `Cell` (not thread-safe or safe for concurrent board instances).
- **Preserved Spelling:** Identifiers (`dimention`, `smallDimention`) and existing console strings (e.g., `"inititate"`, `"Incompatibe"`) are intentionally preserved.
- **Reference-Identity Invariant & Fragile Cast:** Neither `Cell` nor `Group` overrides `equals()`/`hashCode()`; `HashSet<Cell>` and shared-group equality rely on `Grid` instantiating one shared object per cell/group. `Sudoku.evaluateGroup` casts `(TreeSet<Integer>) group.getValues()`.
- **Level 3 State Desynchronization:** `solveLevelThree` removes the hidden-pair cells from other values in `Group.possibleValueMap` (with a duplicate `removeAll` statement) but does **not** remove those other candidate values from `Cell.possibleValues`. It also reads `possibleValueMap` without pre-refreshing it first, and keeps a method-scoped `updated` flag across `ROW`/`COLUMN`/`BOX`.
- **Input/CLI Edge Cases:**
  - Passing dimension `0` passes `Math.sqrt(0)` validation and exits `0` immediately on an empty `0×0` grid.
  - Passing a non-numeric `args[0]` prints a `NumberFormatException` message without exiting, then cascades into a caught `NullPointerException` in `loadGrid(null)` before exiting `1`.
  - Streams (`FileInputStream`/`BufferedReader`) are not closed in a `finally` block if loading throws.
- **Display & Contradiction Limits:** `Grid.printGrid()` prints `dimention - 1` `"----"` dashes and unpadded numbers (causing alignment issues on `1×1` and `16×16`), and the solver does not explicitly detect contradictory zero-candidate cells (it simply stalls and exits `0`). Termination is guaranteed because each pass only continues when candidates shrink or cells fill.
