package com.example.binarypuzzle;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the BinaryPuzzleFactory class.
 * 
 * Tests cover puzzle generation, difficulty levels, inputs validation, and
 * randomization behavior.
 */
public class BinaryPuzzleFactoryTest {
	private BinaryPuzzleFactory factory;
	private BinaryPuzzleSolver solver;

	@BeforeEach
	void setUp() {
		factory = new BinaryPuzzleFactory();
		solver = new BinaryPuzzleSolver();
	}

	@Nested
	class ConstructorTest {
		@Test
		void testDefaultConstructor() {
			/** Test creation of factory with default constructor */
			BinaryPuzzleFactory defaultFactory = new BinaryPuzzleFactory();

			BinaryPuzzle puzzle = defaultFactory.generatePuzzle(4);
			assertThat(puzzle).isNotNull();
			assertThat(puzzle.getSize()).isEqualTo(4);
			assertThat(solver.isValidState(puzzle)).isTrue();
		}
	}

	@Nested
	class BasicGenerationTest {
		@Test
		void testGenerateBasic4x4Puzzle() {
			/** Test generation of a basic 4x4 puzzle */
			BinaryPuzzle puzzle = factory.generatePuzzle(4);

			assertThat(puzzle).isNotNull();
			assertThat(puzzle.getSize()).isEqualTo(4);
			assertThat(solver.isValidState(puzzle)).isTrue();
			assertThat(puzzle.isComplete()).isFalse();
			assertThat(puzzle.getEmptyCellCount()).isGreaterThan(0);
		}

		@Test
		void testGenerateBasic6x6Puzzle() {
			/** Test generation of a basic 6x6 puzzle */
			BinaryPuzzle puzzle = factory.generatePuzzle(6);

			assertThat(puzzle).isNotNull();
			assertThat(puzzle.getSize()).isEqualTo(6);
			assertThat(solver.isValidState(puzzle)).isTrue();
			assertThat(puzzle.isComplete()).isFalse();
			assertThat(puzzle.getEmptyCellCount()).isGreaterThan(0);
		}

		@Test
		void testGenerateBasic8x8Puzzle() {
			/** Test generation of a basic 8x8 puzzle */
			BinaryPuzzle puzzle = factory.generatePuzzle(8);

			assertThat(puzzle).isNotNull();
			assertThat(puzzle.getSize()).isEqualTo(8);
			assertThat(solver.isValidState(puzzle)).isTrue();
			assertThat(puzzle.isComplete()).isFalse();
			assertThat(puzzle.getEmptyCellCount()).isGreaterThan(0);
		}

		@Test
		void testGenerateBasic16x16Puzzle() {
			/** Test generation of a basic large 16x16 puzzle */
			BinaryPuzzle puzzle = factory.generatePuzzle(16);

			assertThat(puzzle).isNotNull();
			assertThat(puzzle.getSize()).isEqualTo(16);
			assertThat(solver.isValidState(puzzle)).isTrue();
			assertThat(puzzle.isComplete()).isFalse();
			assertThat(puzzle.getEmptyCellCount()).isGreaterThan(0);
		}

		@Test
		void testGeneratedPuzzleIsSolvable() {
			/** Test that the generated puzzle is actually solvable */
			BinaryPuzzle puzzle = factory.generatePuzzle(4);
			BinaryPuzzle solveCopy = new BinaryPuzzle(puzzle);

			boolean solved = solver.solve(solveCopy);

			assertThat(solved).isTrue();
			assertThat(solveCopy.isComplete()).isTrue();
			assertThat(solver.isValidState(solveCopy)).isTrue();
		}

		@Test
		void testGeneratedPuzzleHasReasonableEmptyCellCount() {
			/** Test that the generated puzzle has a reasonable number of empty cells */
			BinaryPuzzle puzzle = factory.generatePuzzle(4);
			int emptyCells = puzzle.getEmptyCellCount();
			int totalCells = 16;

			// Should have some empty cells but not be completely empty
			assertThat(emptyCells).isGreaterThan(0);
			assertThat(emptyCells).isLessThan(totalCells);

			// Default should be around 40% empty
			assertThat(emptyCells).isEqualTo(6); // 40% of 16 = 6.4
		}
	}

	@Nested
	class InputValidationTest {
		@Test
		void testInvalidSizeRejection() {
			/** Test rejection of invalid puzzle sizes */

			// Odd sizes
			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> factory.generatePuzzle(5))
					.withMessage("Size must be even and at least 4");

			// Too small
			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> factory.generatePuzzle(2))
					.withMessage("Size must be even and at least 4");

			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> factory.generatePuzzle(0))
					.withMessage("Size must be even and at least 4");

			// Negative
			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> factory.generatePuzzle(-4))
					.withMessage("Size must be even and at least 4");
		}

		@Test
		void testInvalidEmptyCellRatioRejection() {
			/** Test rejection of invalid empty cell ratios */

			// Negative ratios
			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> factory.generatePuzzle(4, -0.1))
					.withMessage("Empty cell ratio must be between 0.0 and 0.9");

			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> factory.generatePuzzle(4, -0.000000001))
					.withMessage("Empty cell ratio must be between 0.0 and 0.9");

			// Too high ratios
			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> factory.generatePuzzle(4, 0.900001))
					.withMessage("Empty cell ratio must be between 0.0 and 0.9");

			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> factory.generatePuzzle(4, 1.5))
					.withMessage("Empty cell ratio must be between 0.0 and 0.9");
		}

		@Test
		void testInvalidGivenCellsRejection() {
			/** Test rejection of invalid given cells count */

			// Negative given cells
			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> factory.generatePuzzleWithGivenCells(4, -1))
					.withMessage("Given cells must be between 0 and 16");

			// Too many given cells
			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> factory.generatePuzzleWithGivenCells(4, 17))
					.withMessage("Given cells must be between 0 and 16");
		}

		@Test
		void testValidBoundaryValues() {
			/** Test acceptance of valid boundary values */

			// Minimum valid size
			BinaryPuzzle puzzle1 = factory.generatePuzzle(4);
			assertThat(puzzle1.getSize()).isEqualTo(4);

			// Minimum empty ratio
			BinaryPuzzle puzzle2 = factory.generatePuzzle(4, 0.0);
			assertThat(puzzle2.getEmptyCellCount()).isEqualTo(0);

			// Maximum empty ratio
			BinaryPuzzle puzzle3 = factory.generatePuzzle(4, 0.9);
			assertThat(puzzle3.getEmptyCellCount()).isEqualTo(14); // 90% of 16 = 14.4

			// Minimum given cells
			BinaryPuzzle puzzle4 = factory.generatePuzzleWithGivenCells(4, 0);
			assertThat(puzzle4.getEmptyCellCount()).isEqualTo(16);

			// Maximum given cells
			BinaryPuzzle puzzle5 = factory.generatePuzzleWithGivenCells(4, 16);
			assertThat(puzzle5.getEmptyCellCount()).isEqualTo(0);
		}
	}

	@Nested
	class CustomEmptyRatioTest {
		@Test
		void testZeroEmptyRatio() {
			/** Test puzzle generation with zero empty cells (complete puzzle) */
			BinaryPuzzle puzzle = factory.generatePuzzle(4, 0.0);

			assertThat(puzzle.getEmptyCellCount()).isEqualTo(0);
			assertThat(puzzle.isComplete()).isTrue();
			assertThat(solver.isValidState(puzzle)).isTrue();
		}

		@Test
		void testLowEmptyRatio() {
			/** Test generation with low empty cell ratio */
			BinaryPuzzle puzzle1 = factory.generatePuzzle(4, 0.2); // 20% empty
			assertThat(puzzle1.getEmptyCellCount()).isEqualTo(3); // 20% of 16 = 3.2
			assertThat(solver.isValidState(puzzle1)).isTrue();

			BinaryPuzzle puzzle2 = factory.generatePuzzle(6, 0.2); // 20% empty
			assertThat(puzzle2.getEmptyCellCount()).isEqualTo(7); // 20% of 36 = 7.2
			assertThat(solver.isValidState(puzzle2)).isTrue();

			BinaryPuzzle puzzle3 = factory.generatePuzzle(8, 0.2); // 20% empty
			assertThat(puzzle3.getEmptyCellCount()).isEqualTo(12); // 20% of 64 = 12.8
			assertThat(solver.isValidState(puzzle3)).isTrue();

			BinaryPuzzle puzzle4 = factory.generatePuzzle(10, 0.2); // 20% empty
			assertThat(puzzle4.getEmptyCellCount()).isEqualTo(20); // 20% of 100 = 20
			assertThat(solver.isValidState(puzzle4)).isTrue();
		}

		@Test
		void testMediumEmptyRatio() {
			/** Test generation with medium empty cell ratio */
			BinaryPuzzle puzzle1 = factory.generatePuzzle(4, 0.5); // 50% empty
			assertThat(puzzle1.getEmptyCellCount()).isEqualTo(8); // 50% of 16 = 8
			assertThat(solver.isValidState(puzzle1)).isTrue();

			BinaryPuzzle puzzle2 = factory.generatePuzzle(6, 0.5); // 50% empty
			assertThat(puzzle2.getEmptyCellCount()).isEqualTo(18); // 50% of 36 = 18
			assertThat(solver.isValidState(puzzle2)).isTrue();

			BinaryPuzzle puzzle3 = factory.generatePuzzle(8, 0.5); // 50% empty
			assertThat(puzzle3.getEmptyCellCount()).isEqualTo(32); // 50% of 64 = 32
			assertThat(solver.isValidState(puzzle3)).isTrue();

			BinaryPuzzle puzzle4 = factory.generatePuzzle(10, 0.5); // 50% empty
			assertThat(puzzle4.getEmptyCellCount()).isEqualTo(50); // 50% of 100 = 50
			assertThat(solver.isValidState(puzzle4)).isTrue();
		}

		@Test
		void testHighEmptyRatio() {
			/** Test generation with high empty cell ratio */
			BinaryPuzzle puzzle1 = factory.generatePuzzle(4, 0.8); // 80% empty
			assertThat(puzzle1.getEmptyCellCount()).isEqualTo(12); // 80% of 16 = 12.8
			assertThat(solver.isValidState(puzzle1)).isTrue();

			BinaryPuzzle puzzle2 = factory.generatePuzzle(6, 0.8); // 80% empty
			assertThat(puzzle2.getEmptyCellCount()).isEqualTo(28); // 80% of 36 = 28.8
			assertThat(solver.isValidState(puzzle2)).isTrue();

			BinaryPuzzle puzzle3 = factory.generatePuzzle(8, 0.8); // 80% empty
			assertThat(puzzle3.getEmptyCellCount()).isEqualTo(51); // 80% of 64 = 51.2
			assertThat(solver.isValidState(puzzle3)).isTrue();

			BinaryPuzzle puzzle4 = factory.generatePuzzle(10, 0.8); // 80% empty
			assertThat(puzzle4.getEmptyCellCount()).isEqualTo(80); // 80% of 100 = 80
			assertThat(solver.isValidState(puzzle4)).isTrue();
		}

		@Test
		void testMaximumEmptyRatio() {
			/** Test generation with maximum empty cell ratio */
			BinaryPuzzle puzzle1 = factory.generatePuzzle(4, 0.9); // 90% empty
			assertThat(puzzle1.getEmptyCellCount()).isEqualTo(14); // 90% of 16 = 14.4
			assertThat(solver.isValidState(puzzle1)).isTrue();

			BinaryPuzzle puzzle2 = factory.generatePuzzle(6, 0.9); // 90% empty
			assertThat(puzzle2.getEmptyCellCount()).isEqualTo(32); // 90% of 36 = 32.4
			assertThat(solver.isValidState(puzzle2)).isTrue();

			BinaryPuzzle puzzle3 = factory.generatePuzzle(8, 0.9); // 90% empty
			assertThat(puzzle3.getEmptyCellCount()).isEqualTo(57); // 90% of 64 = 57.6
			assertThat(solver.isValidState(puzzle3)).isTrue();

			BinaryPuzzle puzzle4 = factory.generatePuzzle(10, 0.9); // 90% empty
			assertThat(puzzle4.getEmptyCellCount()).isEqualTo(90); // 90% of 100 = 90
			assertThat(solver.isValidState(puzzle4)).isTrue();
		}

		@Test
		void testEmptyRatioConsistency() {
			/** Test that empty cell ratios produce consistent results */
			for (double ratio = 0.1; ratio <= 0.9; ratio += 0.1) {
				BinaryPuzzle puzzle = factory.generatePuzzle(6, ratio);
				int expectedEmpty = (int) (36 * ratio);

				assertThat(puzzle.getEmptyCellCount()).isEqualTo(expectedEmpty);
				assertThat(solver.isValidState(puzzle)).isTrue();
			}
		}
	}

	@Nested
	class GivenCellsTest {
		@Test
		void testGenerateWithSpecificGivenCells() {
			/** Test generation with specific number of given cells */
			BinaryPuzzle puzzle = factory.generatePuzzleWithGivenCells(4, 10);

			assertThat(puzzle.getEmptyCellCount()).isEqualTo(6);
			assertThat(solver.isValidState(puzzle)).isTrue();
		}

		@Test
		void testGenerateWithAllCellsGiven() {
			/** Test generation with all cells given (complete puzzle) */
			BinaryPuzzle puzzle = factory.generatePuzzleWithGivenCells(4, 16);

			assertThat(puzzle.getEmptyCellCount()).isEqualTo(0);
			assertThat(puzzle.isComplete()).isTrue();
			assertThat(solver.isValidState(puzzle)).isTrue();
		}

		@Test
		void testGenerateWithNoCellsGiven() {
			/** Test generation with no cells given (empty puzzle) */
			BinaryPuzzle puzzle = factory.generatePuzzleWithGivenCells(4, 0);

			assertThat(puzzle.getEmptyCellCount()).isEqualTo(16);
			assertThat(puzzle.isComplete()).isFalse();
			assertThat(solver.isValidState(puzzle)).isTrue();
		}

		@Test
		void testGivenCellsVariousSizes() {
			/** Test given cells calculation for various puzzle sizes */

			// 6x6 puzzle
			BinaryPuzzle puzzle6 = factory.generatePuzzleWithGivenCells(6, 9); // 25% filled
			assertThat(puzzle6.getEmptyCellCount()).isEqualTo(27); // 36 - 9 = 27

			// 8x8 puzzle
			BinaryPuzzle puzzle8 = factory.generatePuzzleWithGivenCells(8, 32); // 50% filled
			assertThat(puzzle8.getEmptyCellCount()).isEqualTo(32); // 64 - 32 = 32

			// 10x10 puzzle
			BinaryPuzzle puzzle10 = factory.generatePuzzleWithGivenCells(10, 75); // 75% filled
			assertThat(puzzle10.getEmptyCellCount()).isEqualTo(25); // 100 -75 = 25
		}
	}

	@Nested
	class DifficultyLevelsTest {
		@Test
		void testEasyPuzzleGeneration() {
			/** Test generation of easy difficulty puzzles */
			BinaryPuzzle puzzle4 = factory.generateEasyPuzzle(4);
			assertThat(puzzle4.getSize()).isEqualTo(4);
			assertThat(solver.isValidState(puzzle4)).isTrue();
			assertThat(puzzle4.getEmptyCellCount()).isEqualTo(4); // 30% of 16 = 4.8

			BinaryPuzzle puzzle6 = factory.generateEasyPuzzle(6);
			assertThat(puzzle6.getSize()).isEqualTo(6);
			assertThat(solver.isValidState(puzzle6)).isTrue();
			assertThat(puzzle6.getEmptyCellCount()).isEqualTo(10); // 30% of 36 = 10.8

			BinaryPuzzle puzzle8 = factory.generateEasyPuzzle((8));
			assertThat(puzzle8.getSize()).isEqualTo(8);
			assertThat(solver.isValidState(puzzle8)).isTrue();
			assertThat(puzzle8.getEmptyCellCount()).isEqualTo(19); // 30% of 64 = 19.2
		}

		@Test
		void testMediumPuzzleGeneration() {
			/** Test generation of medium difficulty puzzles */
			BinaryPuzzle puzzle4 = factory.generateMediumPuzzle(4);
			assertThat(puzzle4.getSize()).isEqualTo(4);
			assertThat(solver.isValidState(puzzle4)).isTrue();
			assertThat(puzzle4.getEmptyCellCount()).isEqualTo(8); // 50% of 16 = 8

			BinaryPuzzle puzzle6 = factory.generateMediumPuzzle(6);
			assertThat(puzzle6.getSize()).isEqualTo(6);
			assertThat(solver.isValidState(puzzle6)).isTrue();
			assertThat(puzzle6.getEmptyCellCount()).isEqualTo(18); // 50% of 36 = 18

			BinaryPuzzle puzzle8 = factory.generateMediumPuzzle((8));
			assertThat(puzzle8.getSize()).isEqualTo(8);
			assertThat(solver.isValidState(puzzle8)).isTrue();
			assertThat(puzzle8.getEmptyCellCount()).isEqualTo(32); // 50% of 64 = 32
		}

		@Test
		void testHardPuzzleGeneration() {
			/** Test generation of hard difficulty puzzles */
			BinaryPuzzle puzzle4 = factory.generateHardPuzzle(4);
			assertThat(puzzle4.getSize()).isEqualTo(4);
			assertThat(solver.isValidState(puzzle4)).isTrue();
			assertThat(puzzle4.getEmptyCellCount()).isEqualTo(11); // 70% of 16 = 11

			BinaryPuzzle puzzle6 = factory.generateHardPuzzle(6);
			assertThat(puzzle6.getSize()).isEqualTo(6);
			assertThat(solver.isValidState(puzzle6)).isTrue();
			assertThat(puzzle6.getEmptyCellCount()).isEqualTo(25); // 70% of 36 = 25.2

			BinaryPuzzle puzzle8 = factory.generateHardPuzzle((8));
			assertThat(puzzle8.getSize()).isEqualTo(8);
			assertThat(solver.isValidState(puzzle8)).isTrue();
			assertThat(puzzle8.getEmptyCellCount()).isEqualTo(44); // 70% of 64 = 44.8
		}

		@Test
		void testDifficultyProgression() {
			/** Test that difficulty levels have increasing empty cells */
			BinaryPuzzle easy = factory.generateEasyPuzzle(6);
			BinaryPuzzle medium = factory.generateMediumPuzzle(6);
			BinaryPuzzle hard = factory.generateHardPuzzle(6);

			int easyEmpty = easy.getEmptyCellCount();
			int mediumEmpty = medium.getEmptyCellCount();
			int hardEmpty = hard.getEmptyCellCount();

			assertThat(easyEmpty).isLessThan(mediumEmpty);
			assertThat(mediumEmpty).isLessThan(hardEmpty);
		}

		@Test
		void testDifficultyLevelsAreSolvable() {
			/** Test that all difficulty levels produce solvable puzzles */
			BinaryPuzzle easy = factory.generateEasyPuzzle(4);
			BinaryPuzzle medium = factory.generateMediumPuzzle(4);
			BinaryPuzzle hard = factory.generateHardPuzzle(4);

			// Test easy puzzle
			BinaryPuzzle easyCopy = new BinaryPuzzle(easy);
			assertThat(solver.solve(easyCopy)).isTrue();

			// Test medium puzzle
			BinaryPuzzle mediumCopy = new BinaryPuzzle(medium);
			assertThat(solver.solve(mediumCopy)).isTrue();

			// Test hard puzzle
			BinaryPuzzle hardCopy = new BinaryPuzzle(hard);
			assertThat(solver.solve(hardCopy)).isTrue();
		}

		@Test
		void testDifficultyLevelsInvalidSizesRejected() {
			/** Test that all difficulty levels with invalid size are rejected */

			// Odd sizes
			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> factory.generateEasyPuzzle(5))
					.withMessage("Size must be even and at least 4");

			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> factory.generateMediumPuzzle(5))
					.withMessage("Size must be even and at least 4");

			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> factory.generateHardPuzzle(5))
					.withMessage("Size must be even and at least 4");

			// Negative sizes
			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> factory.generateEasyPuzzle(-4))
					.withMessage("Size must be even and at least 4");

			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> factory.generateMediumPuzzle(-4))
					.withMessage("Size must be even and at least 4");

			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> factory.generateHardPuzzle(-4))
					.withMessage("Size must be even and at least 4");

			// Sizes less than 4
			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> factory.generateEasyPuzzle(2))
					.withMessage("Size must be even and at least 4");

			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> factory.generateMediumPuzzle(2))
					.withMessage("Size must be even and at least 4");

			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> factory.generateHardPuzzle(2))
					.withMessage("Size must be even and at least 4");
		}
	}

	@Nested
	class ConsistencyTest {
		@Test
		void testMultipleGenerationsAreValid() {
			/** Test that multiple puzzle generations are all valid */
			for (int i = 0; i < 10; i++) {
				BinaryPuzzle puzzle = factory.generatePuzzle(4);

				assertThat(puzzle.getSize()).isEqualTo(4);
				assertThat(solver.isValidState(puzzle)).isTrue();
				assertThat(puzzle.getEmptyCellCount()).isGreaterThan(0);
			}
		}

		@Test
		void testGenerationsProduceDifferentPuzzles() {
			/** Test that multiple generations produce different puzzles */
			BinaryPuzzle puzzle1 = factory.generatePuzzle(4);
			BinaryPuzzle puzzle2 = factory.generatePuzzle(4);
			BinaryPuzzle puzzle3 = factory.generatePuzzle(4);

			// Very unlikely for all to be identical
			boolean allSame = puzzle1.equals(puzzle2) && puzzle2.equals(puzzle3);
			assertThat(allSame).isFalse();
		}

		@Test
		void testLargerPuzzleGeneration() {
			/** Test generation of larger puzzles */
			BinaryPuzzle puzzle10 = factory.generatePuzzle(10);
			assertThat(puzzle10.getSize()).isEqualTo(10);
			assertThat(solver.isValidState(puzzle10)).isTrue();

			BinaryPuzzle puzzle12 = factory.generatePuzzle(12);
			assertThat(puzzle12.getSize()).isEqualTo(12);
			assertThat(solver.isValidState(puzzle12)).isTrue();
		}

		@Test
		void testFactoryStateIndependence() {
			/** Test that factory can generate multiple puzzles without state issues */
			BinaryPuzzle puzzle1 = factory.generatePuzzle(4);
			BinaryPuzzle puzzle2 = factory.generatePuzzle(6);
			BinaryPuzzle puzzle3 = factory.generatePuzzle(4);

			assertThat(puzzle1.getSize()).isEqualTo(4);
			assertThat(puzzle2.getSize()).isEqualTo(6);
			assertThat(puzzle3.getSize()).isEqualTo(4);

			assertThat(solver.isValidState(puzzle1)).isTrue();
			assertThat(solver.isValidState(puzzle2)).isTrue();
			assertThat(solver.isValidState(puzzle3)).isTrue();
		}
	}
}