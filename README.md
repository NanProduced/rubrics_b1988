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

- Main application entry point with Swing GUI
- Menu bar with "Difficulty" and "Size" menus
- Welcome screen with difficulty buttons
- Puzzle display with solve and generate new puzzle buttons
- Supports puzzle sizes 4x4 to 18x18 (even sizes only)
- Default size is 10x10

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

The application provides an interactive GUI for generating and solving binary puzzles.

### GUI Controls

**Menu Options:**
- **Difficulty Menu**: Select Easy (30% empty), Medium (50% empty), Hard (70% empty), or Random difficulty
- **Size Menu**: Choose puzzle sizes from 4x4 to 18x18 (even sizes only). Default is 10x10

**Welcome Screen:**
Upon launching, the application displays "Welcome to the Binary Puzzle Factory!" with four buttons:
- Generate Easy Puzzle
- Generate Medium Puzzle
- Generate Hard Puzzle
- Generate Random Difficulty Puzzle

**Puzzle Screen:**
After generating a puzzle:
- View the puzzle grid with empty cells shown as dots (.)
- Click **Solve** to see the completed puzzle solution
- Click **Generate New Puzzle** to return to the welcome screen

If a generated puzzle is already complete, it will be displayed in solved state immediately.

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