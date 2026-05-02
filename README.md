# Sudoku Solver

This project is a command-line Java Sudoku solver. It reads a puzzle from a text file, builds an in-memory model of the grid, and applies a small set of deterministic solving strategies in increasing order of complexity.

## Current Status

The source files compile successfully with:

```bash
javac -d out src/sudoku/*.java
```

The solver code is unchanged; only project layout has been reorganized to a standard Java source path.

## Project Structure

- `src/sudoku/Sudoku.java`: Program entry point, file loading, solve loop, and strategy orchestration.
- `src/sudoku/Grid.java`: Owns the 2D cell array plus the row, column, and box groups.
- `src/sudoku/Group.java`: Represents one row, column, or box and tracks known values plus candidate locations.
- `src/sudoku/Cell.java`: Represents a single square, including its current value and remaining candidates.

All classes are declared in the `sudoku` package.

## What The Program Does

At a high level, the solver:

1. Parses command-line arguments.
2. Loads a Sudoku puzzle from a space-separated text file.
3. Builds a `Grid` of `Cell` objects.
4. Connects every cell to its row, column, and box `Group`.
5. Repeatedly applies solving passes until the puzzle is solved or no further progress is possible.

If the implemented strategies cannot finish the puzzle, the program prints:

```text
Need to implement a more advanced solver
```

## Supported Grid Sizes

The solver is written to support any square dimension whose square root is an integer, for example:

- `1`
- `4`
- `9`
- `16`

If no dimension is provided, it defaults to `9`.

Internally:

- `dimention` is the full grid width/height.
- `smallDimention` is the box width/height.

For a normal Sudoku, these are `9` and `3`.

## Command-Line Usage

### Default 9x9 mode

```bash
java -cp out sudoku.Sudoku puzzle.txt
```

### Explicit dimension

```bash
java -cp out sudoku.Sudoku 9 puzzle.txt
```

For a 4x4 puzzle:

```bash
java -cp out sudoku.Sudoku 4 puzzle.txt
```

## Input File Format

The input file must contain one row per line, with values separated by spaces.

- Use `0` for an empty cell.
- Values must be between `0` and the selected dimension.
- The loader expects at least `dimention` rows.
- Each row must contain at least `dimention` numbers.
- Extra numbers in a row are ignored.
- Extra rows after the required number are ignored.

Example 9x9 puzzle:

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

## Internal Model

### Cell

Each `Cell` stores:

- an identifier like `[row_column]`
- the current value
- whether it is filled
- a sorted set of possible values
- references to its row, column, and box groups

When a cell is assigned a value, it immediately notifies its related row, column, and box so they can remove that value from other cells' candidates.

### Group

A `Group` is one of:

- a row
- a column
- a box

Each group tracks:

- its member cells
- the values already placed in the group
- a `possibleValueMap` from candidate value to the set of cells that could still hold that value

This map is central to the level 2 and level 3 solving logic.

### Grid

`Grid` contains:

- a 2D array of cells
- arrays of row groups, column groups, and box groups
- console printing logic for displaying the board with box separators

## Solving Strategy

The solver works in three levels.

### Level 1: Basic candidate elimination

For every unfilled cell, the solver checks its:

- box
- row
- column

It removes any values already present in those groups from the cell's candidate set.

If only one candidate remains, the cell is filled immediately.

This is the basic "single remaining candidate" rule.

### Level 2: Single location in a group

For every row, column, and box, the solver examines `possibleValueMap`.

If a value can appear in exactly one cell within that group, the solver fills that cell with the value.

This is the "hidden single" style rule.

### Level 3: Pair-based elimination

For every row, column, and box, the solver:

1. Looks at pairs of candidate values.
2. Unions the cells that could contain either value.
3. If exactly two cells can hold those two values, it treats them as a locked pair.

From there it performs two kinds of elimination:

- It removes those two cells from the candidate mapping of other values in the same group.
- If the two cells also share another group type, it removes the pair values from other cells in that shared group.

After any level 3 update, the solver retries level 1 and level 2 to capitalize on the reduced candidate sets.

## Program Output

The program prints progress to the console, including:

- argument handling messages
- grid load status
- the initial board
- intermediate boards after solve attempts
- cell assignments and candidate updates
- whether each solve level succeeded

The output is fairly verbose and appears designed for debugging as much as for end-user interaction.

## Validation And Error Handling

The loader checks for:

- missing arguments
- invalid dimension values
- non-square dimensions
- missing files
- non-numeric input
- too few rows
- too few values in a row
- values outside the allowed range

If validation fails, the program prints an error and exits.

## Limitations

- The solver is deterministic only; there is no guessing or backtracking.
- It may fail on puzzles that require more advanced techniques.
- Input uses plain integers, so larger dimensions such as `16x16` would need numeric values rather than symbolic digits/letters.
- The console output is debug-heavy.

## Summary

This codebase is a classic rule-based Sudoku solver. It models the puzzle with cells and groups, propagates constraints as soon as values are assigned, and applies three increasingly stronger logical passes:

1. eliminate impossible candidates
2. place values that have only one legal location in a group
3. use pair-based candidate elimination across related groups

For standard puzzles that can be solved with these rules, it should work as a straightforward CLI solver.