# Binary Puzzle Generator and Solver

A Java application for generating and solving binary puzzles (also known as Takuzu or Binairo puzzles) with Maven build system.

## What are Binary Puzzles?

Binary puzzles are logic puzzles played on a square grid where each cell must be filled with either 0 or 1, following these rules:
- No more than two consecutive 0s or 1s in any row or column
- Each row and column must contain an equal number of 0s and 1s
- All rows must be unique, and all columns must be unique

## Project Structure

```
├── src/
│   ├── main/java/com/example/binarypuzzle/
│   │   ├── BinaryPuzzleApp.java         # Main application entry point
│   │   ├── BinaryPuzzle.java            # Core puzzle model
│   │   ├── BinaryPuzzleFactory.java     # Puzzle generation logic
│   │   └── BinaryPuzzleSolver.java      # Validation and solving algorithms
│   └── test/java/com/example/binarypuzzle/
|       ├── BinaryPuzzleTest.java        # Unit tests for BinaryPuzzle model
|       ├── BinaryPuzzleFactoryTest.java # Unit tests for puzzle generation
|       └── BinaryPuzzleSolverTest.java  # Unit tests for solver validation
├── pom.xml                      # Maven project configuration
└── README.md                    # This file
```

## Features

- **Java 17** with Maven build system
- **Type-safe puzzle representation** using enum for cell values (EMPTY, ZERO, ONE)
- **Comprehensive validation** for all binary puzzle rules
- **JUnit** for unit testing
- **AssertJ** for fluent assertions

## Key Classes

### BinaryPuzzleApp

- Swing GUI entry point with a menu bar for difficulty and size selection
- Displays the puzzle grid, solve action, and "generate another puzzle" flow

### BinaryPuzzle

- Core puzzle model with grid representation
- `CellValue` enum for type safety (EMPTY, ZERO, ONE)
- Methods for getting/setting values, checking completion
- `toString()` method for console display

### BinaryPuzzleSolver

- **Rule validation**: `isValidState()`, `hasNoConsecutiveTriples()`, `hasValidCounts()`, `hasUniqueRows()`, `hasUniqueColumns()`
- **Solving algorithm**: puzzle solving implementation with a Genetic Algorithm and backtracking as a fallback
- **Validation helpers**: `isValidPlacement()` for testing moves

### BinaryPuzzleFactory

- Puzzle generation logic with LRU caching and constraint-based cell placement, using backtracking as a fallback
- Uses `BinaryPuzzleSolver` for validation during generation

## Quick Start

### Local Development

1. **Compile the project**:
   ```bash
   mvn compile
   ```

2. **Run the application (using the `java` or `mvn` commands)**:
   ```bash
   java -cp target/classes com.example.binarypuzzle.BinaryPuzzleApp
   ```

   ```bash
   mvn exec:java
   ```

3. **Run tests**:
   ```bash
   mvn test
   ```

## Example Usage

1. Launch the app with `java -cp target/classes com.example.binarypuzzle.BinaryPuzzleApp` or `mvn exec:java`.
2. Use the welcome screen buttons or the "Difficulty" menu to generate a puzzle.
3. Set the next puzzle size from the "Size" menu (default is 10x10).
4. Click "Solve Puzzle" to reveal the solution, then use "Generate Another Puzzle" for a new game.

## Example Output

```plaintext
Empty 6x6 Binary Puzzle:
+-----------+
|· · · · · ·|
|· · · · · ·|
|· · · · · ·|
|· · · · · ·|
|· · · · · ·|
|· · · · · ·|
+-----------+

Partially filled 6x6 Binary Puzzle:
+-----------+
|1 · 0 · 1 ·|
|· 0 · 1 · 0|
|0 · 1 · 0 ·|
|· 1 · 0 · 1|
|1 · 0 · 1 ·|
|· 0 · 1 · 0|
+-----------+
```

## Testing

The project includes comprehensive unit tests for:
- Puzzle model operations and validation
- Rule checking algorithms
- Solver functionality
- Edge cases and invalid states

Run tests with:

```bash
mvn test
```

## Dependencies

- **Java 17+**
- **Maven 3.8+**
- **JUnit 5** for testing
- **AssertJ** for fluent assertions
