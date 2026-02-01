package com.example.binarypuzzle;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import com.example.binarypuzzle.BinaryPuzzle.CellValue;
import static com.example.binarypuzzle.BinaryPuzzle.CellValue.*;

/**
 * Tool for solving a binary puzzle and validating that a puzzle follows the
 * rules.
 * 
 * A binary puzzle is a logic puzzle played on a square grid where each cell
 * must be filled with either 0 or 1, following these rules:
 * <ul>
 * <li>No more than two consecutive 0s or 1s in any row or column</li>
 * <li>Each row and column must contain an equal number of 0s and 1s</li>
 * <li>All rows must be unique, and all columns must be unique</li>
 * </ul>
 */
public class BinaryPuzzleSolver {

	// Genetic Algorithm Parameters
	private static final int POPULATION_SIZE = 100;
	private static final int MAX_GENERATIONS = 1000;
	private static final double MUTATION_RATE = 0.1;
	private static final double CROSSOVER_RATE = 0.8;
	private static final int TOURNAMENT_SIZE = 5;
	private static final int ELITE_SIZE = 10;
	private static final int STAGNATION_LIMIT = 50; // Generations without significant fitness improvement
	private static final double CONSECUTIVE_TRIPLES_WEIGHT = 0.4;
	private static final double COUNTS_WEIGHT = 0.3;
	private static final double UNIQUENESS_WEIGHT = 0.3;
	private static final double CONVERGENCE_THRESHOLD = 0.999999;
	private static final double STAGNATION_EPSILON = 0.000001;

	// Thread safety
	private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

	/**
	 * Represents an individual solution candidate in the genetic algorithm
	 */
	private static class Individual implements Comparable<Individual> {
		private final BinaryPuzzle puzzle;
		private final List<Position> mutablePositions; // Positions that can be changed by GA
		private double fitness;
		private boolean fitnessCalculated; // Flag to indicate if fitness needs recalculation

		/**
		 * Constructs a new Individual by copying an original puzzle and identifying
		 * mutable cells. Mutable cells are initialized with random binary values.
		 * 
		 * @param originalPuzzle The initial puzzle state, with some cells possibly
		 *                       empty
		 */
		public Individual(BinaryPuzzle originalPuzzle) {
			this.puzzle = new BinaryPuzzle(originalPuzzle); // Deep copy of the puzzle
			this.mutablePositions = new ArrayList<>();
			this.fitnessCalculated = false;

			// Identify and store positions that can be modified (empty cells)
			int size = originalPuzzle.getSize();
			for (int row = 0; row < size; row++) {
				for (int col = 0; col < size; col++) {
					if (originalPuzzle.isEmpty(row, col)) {
						mutablePositions.add(new Position(row, col));
					}
				}
			}

			// Initialize mutable positions with random binary values
			randomizeEmptyCells();
		}

		/**
		 * Copy constructor for creating new Individuals from existing ones.
		 * Ensures a deep copy of the puzzle and mutable positions.
		 * 
		 * @param other The Individual to copy
		 */
		public Individual(Individual other) {
			this.puzzle = new BinaryPuzzle(other.puzzle); // Deep copy of the puzzle grid
			this.mutablePositions = new ArrayList<>(other.mutablePositions); // Copy the list of positions
			this.fitness = other.fitness;
			this.fitnessCalculated = other.fitnessCalculated;
		}

		/**
		 * Fills all mutable (empty) cells in the puzzle with random 0s or 1s.
		 * Resets the fitness calculated flag.
		 */
		private void randomizeEmptyCells() {
			final Random random = ThreadLocalRandom.current();
			for (Position pos : mutablePositions) {
				CellValue value = random.nextBoolean() ? ZERO : ONE;
				puzzle.setValue(pos.row, pos.col, value);
			}
			fitnessCalculated = false;
		}

		/**
		 * Returns the fitness of this individual. If fitness has not been calculated
		 * or is stale, it will be calculated first.
		 * 
		 * @return The fitness value
		 */
		public double getFitness() {
			if (!fitnessCalculated) {
				calculateFitness();
			}
			return fitness;
		}

		/**
		 * Calculates the fitness of the current puzzle state based on how well it
		 * adheres to the binary puzzle rules. Higher fitness indicates a better
		 * solution. The fitness is a weighted sum of adherence to three main rules.
		 */
		private void calculateFitness() {
			fitness = 0.0;

			// Fitness component 1: No consecutive triples (weight: 40%)
			fitness += CONSECUTIVE_TRIPLES_WEIGHT * calculateConsecutiveTriplesFitness();

			// Fitness component 2: Equal counts of 0s and 1s (weight: 30%)
			fitness += COUNTS_WEIGHT * calculateCountsFitness();

			// Fitness component 3: Unique rows and columns (weight: 30%)
			fitness += UNIQUENESS_WEIGHT * calculateUniquenessFitness();

			fitnessCalculated = true; // Mark fitness as calculated
		}

		/**
		 * Calculates the fitness component related to the "no more than two
		 * consecutive" rule. Penalizes for every occurrence of three or more
		 * consecutive identical values.
		 * 
		 * @return A fitness score between 0.0 (many violations) and 1.0 (no
		 *         violations)
		 */
		private double calculateConsecutiveTriplesFitness() {
			int violations = 0;
			int totalPossibleTriples = 0;
			int size = puzzle.getSize();

			// Check rows for consecutive triples
			for (int row = 0; row < size; row++) {
				for (int col = 0; col <= size - 3; col++) {
					totalPossibleTriples++;
					CellValue val1 = puzzle.getValue(row, col);
					CellValue val2 = puzzle.getValue(row, col + 1);
					CellValue val3 = puzzle.getValue(row, col + 2);

					// Only count violation if all three cells are filled and identical
					if (val1 != EMPTY &&
							val2 != EMPTY &&
							val3 != EMPTY &&
							val1 == val2 && val2 == val3) {
						violations++;
					}
				}
			}

			// Check columns for consecutive triples
			for (int col = 0; col < size; col++) {
				for (int row = 0; row <= size - 3; row++) {
					totalPossibleTriples++;
					CellValue val1 = puzzle.getValue(row, col);
					CellValue val2 = puzzle.getValue(row + 1, col);
					CellValue val3 = puzzle.getValue(row + 2, col);

					// Only count violation if all three cells are filled and identical
					if (val1 != EMPTY &&
							val2 != EMPTY &&
							val3 != EMPTY &&
							val1 == val2 && val2 == val3) {
						violations++;
					}
				}
			}

			// Fitness is 1.0 minus the ratio of violations to total checks
			return 1.0 - ((double) violations / totalPossibleTriples);
		}

		/**
		 * Calculates the fitness component related to the "equal number of 0s and 1s"
		 * rule. Penalizes if counts exceed half the size for incomplete lines, or if
		 * counts are not exactly half for complete lines.
		 * 
		 * @return A fitness score between 0.0 and 1.0
		 */
		private double calculateCountsFitness() {
			int size = puzzle.getSize();
			int targetCount = size / 2; // Each row/column should ideally have this many 0s and 1s
			double totalFitness = 0.0;
			int linesCounted = 0;

			// Check rows
			for (int row = 0; row < size; row++) {
				int zeroCount = 0;
				int oneCount = 0;
				boolean isRowComplete = true;

				for (int col = 0; col < size; col++) {
					CellValue value = puzzle.getValue(row, col);
					if (value == ZERO) {
						zeroCount++;
					} else if (value == ONE) {
						oneCount++;
					} else {
						isRowComplete = false;
					}
				}

				linesCounted++;
				if (isRowComplete) {
					// For a complete row, it must have exactly targetCount of each
					totalFitness += (zeroCount == targetCount && oneCount == targetCount) ? 1.0 : 0.0;
				} else {
					// For an incomplete row, penalize if counts exceed targetCount
					int zeroViolation = Math.max(0, zeroCount - targetCount);
					int oneViolation = Math.max(0, oneCount - targetCount);

					// Penalty scales with count violations, maxing out at targetCount excess
					totalFitness += 1.0 - ((double) (zeroViolation + oneViolation) / size);
				}
			}

			// Check columns
			for (int col = 0; col < size; col++) {
				int zeroCount = 0;
				int oneCount = 0;
				boolean isColComplete = true;

				for (int row = 0; row < size; row++) {
					CellValue value = puzzle.getValue(row, col);
					if (value == ZERO) {
						zeroCount++;
					} else if (value == ONE) {
						oneCount++;
					} else {
						isColComplete = false;
					}
				}

				linesCounted++;
				if (isColComplete) {
					// For a complete column, it must have exactly targetCount of each
					totalFitness += (zeroCount == targetCount && oneCount == targetCount) ? 1.0 : 0.0;
				} else {
					// For an incomplete column, penalize if counts exceed targetCount
					int zeroViolation = Math.max(0, zeroCount - targetCount);
					int oneViolation = Math.max(0, oneCount - targetCount);

					// Penalty scales with count violations, maxing out at targetCount excess
					totalFitness += 1.0 - ((double) (zeroViolation + oneViolation) / size);
				}
			}
			// Normalize total fitness by the total number of lines (rows + columns)
			return linesCounted == 0 ? 1.0 : totalFitness / linesCounted;
		}

		/**
		 * Calculates the combined fitness for uniqueness of rows and columns
		 * 
		 * @return Average of row uniqueness fitness and column uniqueness fitness
		 */
		private double calculateUniquenessFitness() {
			double rowFitness = calculateRowUniquenessFitness();
			double colFitness = calculateColumnUniquenessFitness();
			return (rowFitness + colFitness) / 2.0;
		}

		/**
		 * Calculates the fitness component related to the "all rows must be unique"
		 * rule. Only considers completed rows for uniqueness.
		 * 
		 * @return A fitness score between 0.0 and 1.0
		 */
		private double calculateRowUniquenessFitness() {
			int size = puzzle.getSize();
			Set<String> seenRows = new HashSet<>();
			int completeRows = 0;
			int duplicateRows = 0;

			for (int row = 0; row < size; row++) {
				StringBuilder rowString = new StringBuilder(size); // Pre-allocate capacity
				boolean isComplete = true;

				for (int col = 0; col < size; col++) {
					CellValue value = puzzle.getValue(row, col);
					if (value == EMPTY) {
						isComplete = false;
						break;
					}
					rowString.append(value.getValue()); // Append '0' or '1'
				}

				if (isComplete) {
					completeRows++;
					String rowStr = rowString.toString();
					if (seenRows.contains(rowStr)) {
						duplicateRows++;
					} else {
						seenRows.add(rowStr);
					}
				}
			}
			// Fitness is 1.0 if no complete rows or no duplicates, otherwise penalized by
			// duplicate ratio
			return completeRows == 0 ? 1.0 : 1.0 - ((double) duplicateRows / completeRows);
		}

		/**
		 * Calculates the fitness component related to the "all columns must be unique"
		 * rule. Only considers completed columns for uniqueness.
		 * 
		 * @return A fitness score between 0.0 and 1.0
		 */
		private double calculateColumnUniquenessFitness() {
			int size = puzzle.getSize();
			Set<String> seenColumns = new HashSet<>();
			int completeColumns = 0;
			int duplicateColumns = 0;

			for (int col = 0; col < size; col++) {
				StringBuilder colString = new StringBuilder(size); // Pre-allocate capacity
				boolean isComplete = true;

				for (int row = 0; row < size; row++) {
					CellValue value = puzzle.getValue(row, col);
					if (value == EMPTY) {
						isComplete = false;
						break;
					}
					colString.append(value.getValue()); // Append '0' or '1'
				}

				if (isComplete) {
					completeColumns++;
					String colStr = colString.toString();
					if (seenColumns.contains(colStr)) {
						duplicateColumns++;
					} else {
						seenColumns.add(colStr);
					}
				}
			}
			// Fitness is 1.0 if no complete columns or no duplicates, otherwise penalized
			// by duplicate ratio
			return completeColumns == 0 ? 1.0 : 1.0 - ((double) duplicateColumns / completeColumns);
		}

		/**
		 * Mutates the individual's puzzle by flipping a random mutable cell with a
		 * certain probability. Resets the fitness calculated flag.
		 */
		public void mutate() {
			final Random random = ThreadLocalRandom.current();

			// Mutate only if random check passes and there are mutable positions
			if (random.nextDouble() < MUTATION_RATE && !mutablePositions.isEmpty()) {
				// Select a random mutable position
				Position pos = mutablePositions.get(random.nextInt(mutablePositions.size()));
				CellValue currentValue = puzzle.getValue(pos.row, pos.col);

				// Flip the value (0 to 1, or 1 to 0)
				CellValue newValue = (currentValue == ZERO) ? ONE : ZERO;

				puzzle.setValue(pos.row, pos.col, newValue);
				fitnessCalculated = false;
			}
		}

		/**
		 * Performs a single-point crossover with another individual to produce a child.
		 * The child inherits parts of its puzzle from each parent. Resets the fitness
		 * calculated flag for the child.
		 * 
		 * @param other The other parent individual for crossover
		 * @return A new Individual representing the child
		 */
		public Individual crossover(Individual other) {
			final Random random = ThreadLocalRandom.current();
			Individual child = new Individual(this); // Start with a copy of 'this' parent

			// Perform crossover only if random check passes and there are mutable positions
			if (random.nextDouble() < CROSSOVER_RATE && !mutablePositions.isEmpty()) {
				// Choose a random crossover point among the mutable positions
				int crossoverPoint = random.nextInt(mutablePositions.size());

				// For mutable positions after the crossover point, inherit values from the
				// 'other' parent
				for (int i = crossoverPoint; i < mutablePositions.size(); i++) {
					Position pos = mutablePositions.get(i);
					CellValue otherValue = other.puzzle.getValue(pos.row, pos.col);
					child.puzzle.setValue(pos.row, pos.col, otherValue);
				}
				child.fitnessCalculated = false; // Child's fitness needs recalculation
			}
			return child;
		}

		/**
		 * Compares this Individual to another based on fitness. Used for sorting the
		 * population (higher fitness comes first).
		 * 
		 * @param other The other Individual to compare to
		 * @return A negative integer, zero, or a positive integer as this object's
		 *         fitness is greater than, equal to, or less than the specified
		 *         object's fitness
		 */
		@Override
		public int compareTo(Individual other) {
			// Sort in descending order of fitness (higher fitness first)
			return Double.compare(other.getFitness(), this.getFitness());
		}

		/**
		 * Returns a deep copy of the puzzle associated with this individual
		 * 
		 * @return A new BinaryPuzzle instance
		 */
		public BinaryPuzzle getPuzzle() {
			return new BinaryPuzzle(puzzle);
		}
	}

	/**
	 * Helper record for storing 2D coordinates (row and column).
	 */
	private record Position(int row, int col) {
	}

	/**
	 * Checks if the current puzzle state is valid according to all binary puzzle
	 * rules
	 *
	 * @param puzzle The puzzle to validate
	 * @return true if valid, false otherwise
	 */
	public boolean isValidState(BinaryPuzzle puzzle) {
		lock.readLock().lock();
		try {
			// All four rules must be satisfied for a state to be valid.
			return hasNoConsecutiveTriples(puzzle) && hasValidCounts(puzzle) && hasUniqueRows(puzzle)
					&& hasUniqueColumns(puzzle);
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * Checks if the puzzle has no more than two consecutive identical values in any
	 * row or column. This applies only to filled cells.
	 *
	 * @param puzzle The puzzle to check
	 * @return true if no consecutive triple values exist among filled cells, false
	 *         otherwise
	 */
	public boolean hasNoConsecutiveTriples(BinaryPuzzle puzzle) {
		lock.readLock().lock();
		try {
			int size = puzzle.getSize();

			// Check rows for consecutive triples (000 or 111)
			for (int row = 0; row < size; row++) {
				for (int col = 0; col <= size - 3; col++) { // Iterate up to size-3 to allow for 3 cells
					CellValue val1 = puzzle.getValue(row, col);
					CellValue val2 = puzzle.getValue(row, col + 1);
					CellValue val3 = puzzle.getValue(row, col + 2);

					// A violation only occurs if all three cells are filled and identical.
					// If any cell is EMPTY, it's not a triple yet.
					if (val1 != EMPTY &&
							val2 != EMPTY &&
							val3 != EMPTY &&
							val1 == val2 && val2 == val3) {
						return false; // Found a triple, invalid state
					}
				}
			}

			// Check columns for consecutive triples
			for (int col = 0; col < size; col++) {
				for (int row = 0; row <= size - 3; row++) { // Iterate up to size-3 to allow for 3 cells
					CellValue val1 = puzzle.getValue(row, col);
					CellValue val2 = puzzle.getValue(row + 1, col);
					CellValue val3 = puzzle.getValue(row + 2, col);

					// A violation only occurs if all three cells are filled and identical.
					if (val1 != EMPTY &&
							val2 != EMPTY &&
							val3 != EMPTY &&
							val1 == val2 && val2 == val3) {
						return false; // Found a triple, invalid state
					}
				}
			}
			return true; // No consecutive triples found
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * Checks if each row and column has valid counts of 0s and 1s.
	 * For complete rows/columns, counts must be exactly size/2.
	 * For incomplete rows/columns, counts must not exceed size/2.
	 *
	 * @param puzzle The puzzle to check
	 * @return true if counts are valid for all rows and columns, false otherwise
	 */
	public boolean hasValidCounts(BinaryPuzzle puzzle) {
		lock.readLock().lock();
		try {
			int size = puzzle.getSize();
			int maxAllowedCount = size / 2; // Target count for 0s and 1s in a complete line

			// Check row counts
			for (int row = 0; row < size; row++) {
				int zeroCount = 0;
				int oneCount = 0;
				boolean isRowComplete = true; // Assume complete until an empty cell is found

				for (int col = 0; col < size; col++) {
					CellValue value = puzzle.getValue(row, col);
					if (value == ZERO) {
						zeroCount++;
					} else if (value == ONE) {
						oneCount++;
					} else {
						isRowComplete = false;
					}
				}

				if (isRowComplete) {
					// If row is complete, must have exactly maxAllowedCount of zeros and ones
					if (zeroCount != maxAllowedCount || oneCount != maxAllowedCount) {
						return false;
					}
				} else {
					// If row is incomplete, cannot exceed maxAllowedCount for either zero or one
					if (zeroCount > maxAllowedCount || oneCount > maxAllowedCount) {
						return false;
					}
				}
			}

			// Check column counts (similar logic as for rows)
			for (int col = 0; col < size; col++) {
				int zeroCount = 0;
				int oneCount = 0;
				boolean isColComplete = true; // Assume complete until an empty cell is found

				for (int row = 0; row < size; row++) {
					CellValue value = puzzle.getValue(row, col);
					if (value == ZERO) {
						zeroCount++;
					} else if (value == ONE) {
						oneCount++;
					} else {
						isColComplete = false;
					}
				}

				if (isColComplete) {
					if (zeroCount != maxAllowedCount || oneCount != maxAllowedCount) {
						return false;
					}
				} else {
					if (zeroCount > maxAllowedCount || oneCount > maxAllowedCount) {
						return false;
					}
				}
			}
			return true; // All counts are valid
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * Checks if all completed rows in the puzzle are unique
	 *
	 * @param puzzle The puzzle to check
	 * @return true if no duplicate complete rows exist, false otherwise
	 */
	public boolean hasUniqueRows(BinaryPuzzle puzzle) {
		lock.readLock().lock();
		try {
			int size = puzzle.getSize();
			Set<String> seenRows = new HashSet<>(); // Using String for uniqueness check

			for (int row = 0; row < size; row++) {
				StringBuilder rowString = new StringBuilder(size); // Pre-allocate capacity
				boolean isComplete = true; // Assume row is complete

				for (int col = 0; col < size; col++) {
					CellValue value = puzzle.getValue(row, col);
					if (value == EMPTY) {
						isComplete = false; // Found an empty cell, row is not complete
						break; // No need to build the string further for incomplete rows
					}
					rowString.append(value.getValue()); // Append '0' or '1'
				}

				// Only check uniqueness for complete rows
				if (isComplete) {
					String rowStr = rowString.toString();
					if (seenRows.contains(rowStr)) {
						return false; // Duplicate complete row found
					}
					seenRows.add(rowStr);
				}
			}
			return true; // All complete rows are unique
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * Checks if all completed columns in the puzzle are unique
	 *
	 * @param puzzle The puzzle to check
	 * @return true if no duplicate complete columns exist, false otherwise
	 */
	public boolean hasUniqueColumns(BinaryPuzzle puzzle) {
		lock.readLock().lock();
		try {
			int size = puzzle.getSize();
			Set<String> seenColumns = new HashSet<>(); // Using String for uniqueness check

			for (int col = 0; col < size; col++) {
				StringBuilder colString = new StringBuilder(size); // Pre-allocate capacity
				boolean isComplete = true; // Assume column is complete

				for (int row = 0; row < size; row++) {
					CellValue value = puzzle.getValue(row, col);
					if (value == EMPTY) {
						isComplete = false; // Found an empty cell, column is not complete
						break; // No need to build the string further for incomplete columns
					}
					colString.append(value.getValue()); // Append '0' or '1'
				}

				// Only check uniqueness for complete columns
				if (isComplete) {
					String colStr = colString.toString();
					if (seenColumns.contains(colStr)) {
						return false; // Duplicate complete column found
					}
					seenColumns.add(colStr);
				}
			}
			return true; // All complete columns are unique
		} finally {
			lock.readLock().unlock();
		}
	}

	/**
	 * Attempts to solve the puzzle using a genetic algorithm. If the genetic
	 * algorithm fails to find a perfect solution within {@code MAX_GENERATIONS}
	 * or stagnates, it falls back to a recursive backtracking algorithm.
	 *
	 * @param puzzle The puzzle to solve
	 * @return true if solved successfully, false if no solution exists
	 */
	public boolean solve(BinaryPuzzle puzzle) {
		lock.writeLock().lock(); // Acquire write lock as the puzzle state might be modified
		try {
			// Try genetic algorithm first
			BinaryPuzzle solution = solveWithGeneticAlgorithm(puzzle);
			if (solution != null) {
				// If GA found a solution, copy it back to the original puzzle object
				copyPuzzleState(solution, puzzle);
				return true;
			}

			// Fall back to backtracking if GA did not find a perfect solution
			// (or if puzzle was initially too constrained for GA to start effectively)
			return solveRecursive(puzzle);
		} finally {
			lock.writeLock().unlock(); // Release write lock
		}
	}

	/**
	 * Solves the puzzle using a genetic algorithm approach
	 *
	 * @param originalPuzzle The puzzle to solve
	 * @return A solved BinaryPuzzle instance if a perfect solution is found,
	 *         otherwise null
	 */
	private BinaryPuzzle solveWithGeneticAlgorithm(BinaryPuzzle originalPuzzle) {
		// If the initial puzzle is already complete and valid, no GA needed
		if (originalPuzzle.getEmptyCellCount() == 0) {
			return isValidState(originalPuzzle) ? new BinaryPuzzle(originalPuzzle) : null;
		}

		// Initialize the population of individuals
		List<Individual> population = initializePopulation(originalPuzzle);

		double bestFitness = 0.0;
		int stagnationCounter = 0;

		for (int generation = 0; generation < MAX_GENERATIONS; generation++) {
			// Sort population by fitness in descending order (best first)
			Collections.sort(population);

			Individual currentBestIndividual = population.get(0);
			double currentBestFitness = currentBestIndividual.getFitness();

			// Check for convergence: if the best individual's fitness is very close to 1.0,
			// and it passes all strict validation rules
			if (currentBestFitness >= CONVERGENCE_THRESHOLD) {
				BinaryPuzzle candidate = currentBestIndividual.getPuzzle();
				// Perform a strict validation of the best candidate
				if (isValidState(candidate)) {
					return candidate; // Found a valid solution
				}
			}

			// Check for stagnation: if fitness hasn't improved significantly over several
			// generations
			if (Math.abs(currentBestFitness - bestFitness) < STAGNATION_EPSILON) {
				stagnationCounter++;
				if (stagnationCounter >= STAGNATION_LIMIT) {
					// GA has stagnated, break out of the loop
					break;
				}
			} else {
				bestFitness = currentBestFitness;
				stagnationCounter = 0; // Reset stagnation counter on improvement
			}

			// Create the next generation of individuals
			population = createNextGeneration(population);
		}

		// No valid solution found after max generations or stagnation
		return null;
	}

	/**
	 * Initializes the first generation of individuals for the genetic algorithm.
	 * Each individual is a randomly filled version of the original puzzle's empty
	 * cells.
	 *
	 * @param originalPuzzle The initial puzzle state
	 * @return A list representing the initial population
	 */
	private List<Individual> initializePopulation(BinaryPuzzle originalPuzzle) {
		List<Individual> population = new ArrayList<>(POPULATION_SIZE);
		for (int i = 0; i < POPULATION_SIZE; i++) {
			population.add(new Individual(originalPuzzle));
		}
		return population;
	}

	/**
	 * Creates the next generation of individuals through selection, crossover, and
	 * mutation. This includes applying elitism by carrying over the best
	 * individuals
	 * directly.
	 *
	 * @param currentPopulation The list of individuals from the current generation
	 * @return A new list representing the next generation
	 */
	private List<Individual> createNextGeneration(List<Individual> currentPopulation) {
		List<Individual> nextGeneration = new ArrayList<>(POPULATION_SIZE);

		// Elitism: Add a certain number of the best individuals from the current
		// generation directly to the next generation without modification.
		for (int i = 0; i < ELITE_SIZE && i < currentPopulation.size(); i++) {
			nextGeneration.add(new Individual(currentPopulation.get(i))); // Add a copy to avoid aliasing issues
		}

		// Fill the rest of the next generation through crossover and mutation
		while (nextGeneration.size() < POPULATION_SIZE) {
			// Select two parents using tournament selection
			Individual parent1 = tournamentSelection(currentPopulation);
			Individual parent2 = tournamentSelection(currentPopulation);

			// Perform crossover to create a child
			Individual child = parent1.crossover(parent2);
			// Mutate the child
			child.mutate();

			nextGeneration.add(child);
		}
		return nextGeneration;
	}

	/**
	 * Selects an individual from the population using tournament selection.
	 * Randomly selects a few individuals and returns the fittest among them.
	 *
	 * @param population The current population of individuals
	 * @return The fittest individual from the tournament
	 */
	private Individual tournamentSelection(List<Individual> population) {
		final Random random = ThreadLocalRandom.current();
		Individual bestCandidate = null;

		for (int i = 0; i < TOURNAMENT_SIZE; i++) {
			// Pick a random individual from the population
			Individual candidate = population.get(random.nextInt(population.size()));

			// Keep track of the best candidate found in this tournament
			if (bestCandidate == null || candidate.getFitness() > bestCandidate.getFitness()) {
				bestCandidate = candidate;
			}
		}
		return bestCandidate;
	}

	/**
	 * Copies the cell values from a source puzzle to a target puzzle
	 *
	 * @param source The puzzle to copy values from
	 * @param target The puzzle to copy values to
	 */
	private void copyPuzzleState(BinaryPuzzle source, BinaryPuzzle target) {
		int size = source.getSize();
		for (int row = 0; row < size; row++) {
			for (int col = 0; col < size; col++) {
				target.setValue(row, col, source.getValue(row, col));
			}
		}
	}

	/**
	 * Recursive backtracking solver. This is used as a fallback mechanism if
	 * the genetic algorithm does not find a solution.
	 *
	 * @param puzzle The puzzle instance to try and solve
	 * @return true if a solution is found and the puzzle is filled correctly, false
	 *         otherwise
	 */
	private boolean solveRecursive(BinaryPuzzle puzzle) {
		// Iterate through all cells to find the first empty one
		for (int row = 0; row < puzzle.getSize(); row++) {
			for (int col = 0; col < puzzle.getSize(); col++) {
				if (puzzle.isEmpty(row, col)) {
					// Found an empty cell, try placing 0 then 1
					for (CellValue value : new CellValue[] { ZERO, ONE }) {
						puzzle.setValue(row, col, value); // Place the value

						// Check if this partial placement is valid according to rules
						if (isValidState(puzzle)) {
							// If valid, recursively try to solve the rest of the puzzle
							if (solveRecursive(puzzle)) {
								return true; // If recursive call finds a solution, propagate true
							}
						}
						// Backtrack: if the current placement (value) did not lead to a solution,
						// or made the state invalid, clear the cell and try the next value (or return
						// false)
						puzzle.clearCell(row, col);
					}
					// If neither 0 nor 1 at (row, col) leads to a solution, this path is a dead end
					return false; // Backtrack to previous decision point
				}
			}
		}
		// If no empty cells are found after checking all cells, the puzzle is complete
		// Perform a final validation to ensure it's a correct solution
		return isValidState(puzzle);
	}

	/**
	 * Checks if placing a specific value at a given position would result in a
	 * valid puzzle state
	 *
	 * @param puzzle The original puzzle
	 * @param row    The row index for the proposed placement
	 * @param col    The column index for the proposed placement
	 * @param value  The CellValue (0 or 1) to be placed
	 * @return true if the placement is valid, false otherwise
	 */
	public boolean isValidPlacement(BinaryPuzzle puzzle, int row, int col, CellValue value) {
		lock.readLock().lock(); // Acquire read lock for validation
		try {
			// Create a copy of the puzzle to avoid modifying the original
			BinaryPuzzle testPuzzle = new BinaryPuzzle(puzzle);
			testPuzzle.setValue(row, col, value); // Set the proposed value

			// Check if the state with the new placement is valid
			return isValidState(testPuzzle);
		} finally {
			lock.readLock().unlock(); // Release read lock
		}
	}
}