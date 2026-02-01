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

- **Swing GUI application** for the Binary Puzzle Factory
- **Menu bar** with Difficulty and Size menus
- **Difficulty menu**: Easy, Medium, Hard, and Random (random valid empty cell ratio) options
- **Size menu**: Valid puzzle sizes from 4x4 to 18x18 (default 10x10)
- **Welcome screen**: Displays "Welcome to the Binary Puzzle Factory!" with puzzle generation buttons
- **Puzzle display**: Shows generated puzzles with size and empty cell count
- **Solve button**: Displays the solved version of the current puzzle
- **Generate Another Puzzle button**: Opens a dialog to select difficulty for new puzzle generation
- **Back to Welcome button**: Returns to the welcome screen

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

When you launch the application, you will see a welcome screen with the message "Welcome to the Binary Puzzle Factory!" and four buttons for generating puzzles of different difficulties:

- **Easy Puzzle**: Generates a puzzle with 30% empty cells
- **Medium Puzzle**: Generates a puzzle with 50% empty cells
- **Hard Puzzle**: Generates a puzzle with 70% empty cells
- **Random Puzzle**: Generates a puzzle with a random valid empty cell ratio

After clicking any of these buttons, the application will generate a puzzle of the selected difficulty and display it in the puzzle view. The puzzle display shows:
- The puzzle size (default 10x10)
- The number of empty cells
- The puzzle grid with borders

### Menu Bar

The application features a menu bar with two menus:

**Difficulty Menu**: Allows you to generate puzzles with different difficulty levels (Easy, Medium, Hard, Random) from anywhere in the application.

**Size Menu**: Allows you to select the puzzle size for the next generated puzzle. Valid sizes are 4x4, 6x6, 8x8, 10x10, 12x12, 14x14, 16x16, and 18x18. The default size is 10x10.

### Puzzle Controls

Once a puzzle is displayed, you have three options:

1. **Solve Puzzle**: Click this button to see the solved version of the current puzzle
2. **Generate Another Puzzle**: Click this button to open a dialog where you can select the difficulty for a new puzzle
3. **Back to Welcome**: Click this button to return to the welcome screen

### Already Solved Puzzles

If a generated puzzle is already solved (has no empty cells), the application will display a message "This puzzle was already solved!" along with the solved puzzle. You can then use the "Generate Another Puzzle" button to create a new puzzle.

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