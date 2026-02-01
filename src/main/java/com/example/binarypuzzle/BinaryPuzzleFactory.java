package com.example.binarypuzzle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.example.binarypuzzle.BinaryPuzzle.CellValue;

/**
 * Factory class for generating binary puzzles with various difficulty levels.
 * 
 * This class creates binary puzzles by first generating a complete valid
 * solution and then strategically removing cells to create puzzles of different
 * difficulties.
 */
public class BinaryPuzzleFactory {
	/**
	 * Maximum number of random generation attempts before falling back to
	 * backtracking
	 */
	private static final int MAX_RANDOM_ATTEMPTS = 1000;

	/** Ratio of cells to remove for easy difficulty puzzles */
	private static final double EASY_EMPTY_RATIO = 0.3;

	/** Ratio of cells to remove for medium difficulty puzzles */
	private static final double MEDIUM_EMPTY_RATIO = 0.5;

	/** Ratio of cells to remove for hard difficulty puzzles */
	private static final double HARD_EMPTY_RATIO = 0.7;

	/** Ratio of cells to remove for default difficulty puzzles */
	private static final double DEFAULT_EMPTY_RATIO = 0.4;

	/** Minimum empty cell ratio */
	private static final double MIN_EMPTY_RATIO = 0.0;

	/** Maximum empty cell ratio for non-empty puzzles */
	private static final double MAX_EMPTY_RATIO = 0.9;

	/** Maximum number of entries in the valid value cache */
	private static final int VALID_VALUE_CACHE_SIZE = 2000;
	/** Maximum number of entries in the uniqueness cache */
	private static final int UNIQUENESS_CACHE_SIZE = 1000;

	// Core components
	private BinaryPuzzleSolver solver;
	private Random random;

	// Logger for this class
	private static final Logger LOGGER = Logger.getLogger(BinaryPuzzleFactory.class.getName());

	/**
	 * Encapsulates a cell position with row and column coordinates.
	 * Provides a type-safe way to represent puzzle coordinates and eliminates
	 * the need for primitive arrays in method signatures.
	 */
	public static class CellPosition {
		private final int row;
		private final int col;

		/**
		 * Creates a new cell position.
		 * 
		 * @param row The row coordinate (0-based)
		 * @param col The column coordinate (0-based)
		 */
		public CellPosition(int row, int col) {
			this.row = row;
			this.col = col;
		}

		/**
		 * Gets the row coordinate.
		 * 
		 * @return The row coordinate
		 */
		public int getRow() {
			return row;
		}

		/**
		 * Gets the column coordinate.
		 * 
		 * @return The column coordinate
		 */
		public int getCol() {
			return col;
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null || getClass() != obj.getClass())
				return false;
			CellPosition that = (CellPosition) obj;
			return row == that.row && col == that.col;
		}

		@Override
		public int hashCode() {
			return row * 31 + col;
		}

		@Override
		public String toString() {
			return "(" + row + ", " + col + ")";
		}
	}

	// Caching for performance - LRU cache with size limit
	private final Map<Long, List<CellValue>> validValueCache = new LinkedHashMap<Long, List<CellValue>>(
			VALID_VALUE_CACHE_SIZE, 0.75f, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, List<CellValue>> eldest) {
			return size() > VALID_VALUE_CACHE_SIZE;
		}
	};

	private final Map<Integer, Boolean> uniquenessCache = new LinkedHashMap<Integer, Boolean>(
			UNIQUENESS_CACHE_SIZE, 0.75f, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Integer, Boolean> eldest) {
			return size() > UNIQUENESS_CACHE_SIZE;
		}
	};

	// Object reuse buffer
	private final List<CellPosition> positionBuffer = new ArrayList<>();

	// Pre-allocated immutable lists for common cases
	private static final List<CellValue> ZERO_LIST = List.of(CellValue.ZERO);
	private static final List<CellValue> ONE_LIST = List.of(CellValue.ONE);
	private static final List<CellValue> BOTH_LIST = List.of(CellValue.ZERO, CellValue.ONE);
	private static final List<CellValue> EMPTY_LIST = List.of();

	/**
	 * Creates a new BinaryPuzzleFactory with default random seed
	 */
	public BinaryPuzzleFactory() {
		this.solver = new BinaryPuzzleSolver();
		this.random = new Random();
	}

	/**
	 * Creates a new BinaryPuzzleFactory with the specified random seed for
	 * reproducible results
	 * 
	 * @param seed Random seed for puzzle generation
	 */
	public BinaryPuzzleFactory(long seed) {
		this.solver = new BinaryPuzzleSolver();
		this.random = new Random(seed);
	}

	/**
	 * Creates a binary puzzle with the specified size
	 * 
	 * @param size The size of the puzzle (must be even and >= 4)
	 * @return A valid binary puzzle with some cells removed
	 * @throws IllegalArgumentException if size is invalid
	 */
	public BinaryPuzzle generatePuzzle(int size) {
		return generatePuzzle(size, DEFAULT_EMPTY_RATIO);
	}

	/**
	 * Creates a binary puzzle with the specified size
	 * 
	 * @param size           The size of the puzzle (must be even and >= 4)
	 * @param emptyCellRatio The ratio of cells to remove (0.0 = no cells removed,
	 *                       0.8 = 80% cells removed)
	 * @return A valid binary puzzle with specified number of cells ratio
	 * @throws IllegalArgumentException if size is invalid or emptyCellRatio is out
	 *                                  of range
	 */
	public BinaryPuzzle generatePuzzle(int size, double emptyCellRatio) {
		validateSize(size);
		validateEmptyRatio(emptyCellRatio);
		clearCaches();

		BinaryPuzzle completeSolution = generateCompleteSolution(size);
		return removeCellsFromSolution(completeSolution, emptyCellRatio);
	}

	/**
	 * Generates a puzzle with specified number of given cells
	 * 
	 * @param size       Size of the puzzle
	 * @param givenCells Number of cells that should remain filled
	 * @return A puzzle with the specified number of given cells
	 * @throws IllegalArgumentException if size is invalid or the given cell conut
	 *                                  is out of range
	 */
	public BinaryPuzzle generatePuzzleWithGivenCells(int size, int givenCells) {
		int totalCells = size * size;
		if (givenCells < 0 || givenCells > totalCells) {
			throw new IllegalArgumentException("Given cells must be between 0 and " + totalCells);
		}

		if (givenCells == 0) {
			BinaryPuzzle puzzle = new BinaryPuzzle(size);
			return puzzle;
		}

		double emptyCellRatio = 1.0 - ((double) givenCells / totalCells);
		return generatePuzzle(size, emptyCellRatio);
	}

	/**
	 * Creates an easy puzzle (fewer empty cells)
	 * 
	 * @param size The size of the puzzle
	 * @return A binary puzzle with 30% of cells removed
	 * @throws IllegalArgumentException if size is invalid
	 */
	public BinaryPuzzle generateEasyPuzzle(int size) {
		return generatePuzzle(size, EASY_EMPTY_RATIO);
	}

	/**
	 * Creates a medium difficulty puzzle
	 * 
	 * @param size The size of the puzzle
	 * @return A binary puzzle with 50% of cells removed
	 * @throws IllegalArgumentException if size is invalid
	 */
	public BinaryPuzzle generateMediumPuzzle(int size) {
		return generatePuzzle(size, MEDIUM_EMPTY_RATIO);
	}

	/**
	 * Creates a hard puzzle (more empty cells)
	 * 
	 * @param size The size of the puzzle
	 * @return A binary puzzle with 70% of cells removed
	 * @throws IllegalArgumentException if size is invalid
	 */
	public BinaryPuzzle generateHardPuzzle(int size) {
		return generatePuzzle(size, HARD_EMPTY_RATIO);
	}

	/**
	 * Creates a complete valid binary puzzle solution
	 * 
	 * @param size The size of the binary puzzle
	 * @return A valid binary puzzle solution
	 * @throws IllegalArgumentException if size is invalid
	 */
	private BinaryPuzzle generateCompleteSolution(int size) {
		int attempts = 0;

		while (attempts < MAX_RANDOM_ATTEMPTS) {
			attempts++;
			BinaryPuzzle puzzle = new BinaryPuzzle(size);

			// Try to fill the puzzle with constraint-aware random placement
			if (fillPuzzleWithConstraints(puzzle)) {
				if (solver.isValidState(puzzle)) {
					LOGGER.info("Generated complete solution in " + attempts + " attempts");
					return puzzle;
				}
			}

			// Clear caches if an attempt fails
			clearCaches();
		}

		// If random generation fails, use backtracking as fallback
		LOGGER.info("Constraint-aware generation failed after " + MAX_RANDOM_ATTEMPTS
				+ " attempts, using backtracking as fallback");
		return generateWithBacktracking(size);
	}

	/**
	 * Attempts to fill a puzzle using constraint-aware random placement
	 * 
	 * @param puzzle The puzzle to fill
	 * @return true if the puzzle is successfully filled, false otherwise
	 */
	private boolean fillPuzzleWithConstraints(BinaryPuzzle puzzle) {
		int size = puzzle.getSize();

		for (int row = 0; row < size; row++) {
			for (int col = 0; col < size; col++) {
				// Get valid values for this position
				List<CellValue> validValues = getValidValues(puzzle, row, col);

				if (validValues.isEmpty()) {
					return false; // No valid options
				}

				// Randomly choose from valid options
				BinaryPuzzle.CellValue value = validValues.get(random.nextInt(validValues.size()));
				puzzle.setValue(row, col, value);
			}
		}

		return true;
	}

	/**
	 * Gets valid values that can be placed at a specific position
	 * Uses incremental constraint checking instead of full puzzle validation
	 * 
	 * @param puzzle The puzzle
	 * @param row    The row position
	 * @param col    The column position
	 * @return List of valid cell values that can be placed
	 */
	private List<CellValue> getValidValues(BinaryPuzzle puzzle, int row, int col) {
		long key = ((long) puzzle.hashCode() << 32) | (row << 16) | col;
		return validValueCache.computeIfAbsent(key, k -> computeValidValues(puzzle, row, col));
	}

	/**
	 * Computes valid values - optimized with pre-allocated immutable lists
	 * 
	 * @param puzzle The binary puzzle to validate against (must not be null)
	 * @param row    The row position to check (must be >= 0 and < puzzle.getSize())
	 * @param col    The column position to check (must be >= 0 and <
	 *               puzzle.getSize())
	 * @return An immutable list containing valid CellValue options:
	 *         - BOTH_LIST if both ZERO and ONE are valid placements
	 *         - ZERO_LIST if only ZERO is a valid placement
	 *         - ONE_LIST if only ONE is a valid placement
	 *         - EMPTY_LIST if no valid placements exist (constraint violation)
	 */
	private List<CellValue> computeValidValues(BinaryPuzzle puzzle, int row, int col) {
		boolean zeroValid = solver.isValidPlacement(puzzle, row, col, CellValue.ZERO);
		boolean oneValid = solver.isValidPlacement(puzzle, row, col, CellValue.ONE);

		// Use pre-allocated immutable lists
		if (zeroValid && oneValid)
			return BOTH_LIST;
		if (zeroValid)
			return ZERO_LIST;
		if (oneValid)
			return ONE_LIST;
		return EMPTY_LIST;
	}

	/**
	 * Finds the most constrained empty cell (fewest valid options)
	 * Uses reusable buffer to avoid allocation
	 * 
	 * @param puzzle The puzzle
	 * @return CellPosition of the most constrained cell, or null if no empty cells
	 *         exist
	 */
	private CellPosition findMostConstrainedCell(BinaryPuzzle puzzle) {
		int size = puzzle.getSize();
		int minOptions = 3; // More than possible (0, 1, or 2 options max)
		CellPosition bestCell = null;

		for (int row = 0; row < size; row++) {
			for (int col = 0; col < size; col++) {
				if (puzzle.isEmpty(row, col)) {
					List<CellValue> validValues = getValidValues(puzzle, row, col);
					int optionCount = validValues.size();

					if (optionCount < minOptions) {
						bestCell = new CellPosition(row, col);

						if (optionCount == 0 || optionCount == 1) {
							// No valid options or only one option (forced move)
							return bestCell;
						}
					}
				}
			}
		}

		return bestCell;
	}

	/**
	 * Fallback method using backtracking to generate a complete solution
	 * 
	 * @param size The size of the puzzle
	 * @return A valid filled binary puzzle
	 * @throws IllegalArgumentException if size is invalid
	 * @throws RuntimeException         if puzzle generation fails
	 */
	private BinaryPuzzle generateWithBacktracking(int size) {
		BinaryPuzzle puzzle = new BinaryPuzzle(size);
		clearCaches(); // Clear caches before starting backtracking as states will change rapidly

		if (fillWithBacktracking(puzzle)) {
			return puzzle;
		}

		throw new RuntimeException("Unable to generate a valid puzzle of size " + size);
	}

	/**
	 * Recursive backtracking to fill the puzzle
	 * Uses most-constrained-first heuristic and incremental validation
	 * 
	 * @param puzzle The puzzle to fill
	 * @return true if the puzzle can be filled, false otherwise
	 */
	private boolean fillWithBacktracking(BinaryPuzzle puzzle) {
		// Find the most constrained cell
		CellPosition cellPos = findMostConstrainedCell(puzzle);

		if (cellPos == null) {
			// No empty cells - puzzle is complete
			return true;
		}

		int row = cellPos.getRow();
		int col = cellPos.getCol();

		// Get valid values for this position
		List<CellValue> validValues = getValidValues(puzzle, row, col);
		if (validValues.isEmpty()) {
			return false; // No valid moves - backtrack
		}

		// Shuffle for randomness
		List<CellValue> shuffledValues = new ArrayList<>(validValues);
		Collections.shuffle(shuffledValues, random);

		// Try each valid value
		for (CellValue value : shuffledValues) {
			puzzle.setValue(row, col, value);

			if (fillWithBacktracking(puzzle)) {
				return true;
			}

			// Backtrack
			puzzle.clearCell(row, col);
		}

		return false;
	}

	/**
	 * Remove cells from a complete solution to create a puzzle
	 * 
	 * @param completeSolution The complete solution to remove cells from
	 * @param emptyCellRatio   The ratio of cells to remove
	 * @return A valid binary puzzle with the specified number of cells removed
	 */
	private BinaryPuzzle removeCellsFromSolution(BinaryPuzzle completeSolution, double emptyCellRatio) {
		BinaryPuzzle puzzle = new BinaryPuzzle(completeSolution);
		int totalCells = puzzle.getSize() * puzzle.getSize();
		int cellsToRemove = (int) (totalCells * emptyCellRatio);

		// Prepare position buffer
		preparePositionBuffer(puzzle.getSize());

		int removed = 0;
		for (int i = 0; i < positionBuffer.size() && removed < cellsToRemove; i++) {
			CellPosition position = positionBuffer.get(i);
			int row = position.getRow();
			int col = position.getCol();

			// Store original value
			CellValue originalValue = puzzle.getValue(row, col);

			// Remove the cell
			puzzle.clearCell(row, col);

			// Check if puzzle still has unique solution
			if (hasUniqueSolution(puzzle)) {
				removed++;
			} else {
				// Restore the cell if removing it makes solution non-unique
				puzzle.setValue(row, col, originalValue);
			}
		}

		LOGGER.log(Level.INFO, "Removed {0} cells out of {1} target", new Object[] { removed, cellsToRemove });
		return puzzle;
	}

	/**
	 * Prepares and shuffles the position buffer for cell removal
	 * 
	 * @param size The size of the puzzle grid (both width and height).
	 *             Must be > 0. Creates size² coordinate pairs total.
	 * @throws IllegalArgumentException implicitly if size <= 0 (would cause empty
	 *                                  buffer)
	 */
	private void preparePositionBuffer(int size) {
		positionBuffer.clear();

		// Create position arrays
		for (int row = 0; row < size; row++) {
			for (int col = 0; col < size; col++) {
				positionBuffer.add(new CellPosition(row, col));
			}
		}

		// Shuffle positions for random removal
		Collections.shuffle(positionBuffer, random);
	}

	/**
	 * Checks if a puzzle has a unique solution with caching
	 *
	 * @param puzzle The puzzle to check
	 * @return true if the puzzle has a unique solution, false otherwise
	 */
	private boolean hasUniqueSolution(BinaryPuzzle puzzle) {
		int puzzleHash = puzzle.hashCode();
		return uniquenessCache.computeIfAbsent(puzzleHash, k -> {
			BinaryPuzzle testPuzzle = new BinaryPuzzle(puzzle);
			return solver.solve(testPuzzle);
		});
	}

	/**
	 * Validates that the puzzle size meets the requirements for binary puzzles.
	 * 
	 * @param size The size to validate
	 * @throws IllegalArgumentException if size is less than 4 or not even
	 */
	private void validateSize(int size) {
		if (size < 4 || size % 2 != 0) {
			throw new IllegalArgumentException("Size must be even and at least 4");
		}
	}

	/**
	 * Validates that the empty cell ratio is within acceptable bounds.
	 * 
	 * @param emptyCellRatio The ratio to validate (between 0.0 and 1.0)
	 * @throws IllegalArgumentException if ratio is outside valid range
	 */
	private void validateEmptyRatio(double emptyCellRatio) {
		if (emptyCellRatio < MIN_EMPTY_RATIO || emptyCellRatio > MAX_EMPTY_RATIO) {
			throw new IllegalArgumentException(
					"Empty cell ratio must be between " + MIN_EMPTY_RATIO + " and " + MAX_EMPTY_RATIO);
		}
	}

	/**
	 * Clears all internal caches to free memory and ensure fresh generation state.
	 */
	private void clearCaches() {
		validValueCache.clear();
		uniquenessCache.clear();
	}
}