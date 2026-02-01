package com.example.binarypuzzle;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.example.binarypuzzle.BinaryPuzzle.CellValue;

/**
 * Unit tests for the BinaryPuzzleSolver class.
 * 
 * Tests cover all validation methods, solving functionality,
 * and edge cases for binary puzzle rule checking.
 */
public class BinaryPuzzleSolverTest {

	private BinaryPuzzleSolver solver;

	@BeforeEach
	void setUp() {
		solver = new BinaryPuzzleSolver();
	}

	@Nested
	class ValidStateTest {
		@Test
		void testValidEmptyPuzzle() {
			/** Test that empty puzzle is considered valid */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			assertThat(solver.isValidState(puzzle)).isTrue();
		}

		@Test
		void testValidPartialPuzzle() {
			/** Test that partially filled puzzle is valid */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			puzzle.setValue(0, 0, CellValue.ONE);
			assertThat(solver.isValidState(puzzle)).isTrue();

			puzzle.setValue(0, 1, CellValue.ZERO);
			assertThat(solver.isValidState(puzzle)).isTrue();

			puzzle.setValue(1, 1, CellValue.ZERO);
			assertThat(solver.isValidState(puzzle)).isTrue();

			puzzle.setValue(2, 1, CellValue.ONE);
			assertThat(solver.isValidState(puzzle)).isTrue();
		}

		@Test
		void testValidCompletePuzzle() {
			/** Test valid complete puzzles */
			BinaryPuzzle puzzle4x4 = new BinaryPuzzle(4);
			int[][] solution4x4 = {
					{ 1, 0, 1, 0 },
					{ 0, 1, 0, 1 },
					{ 1, 0, 0, 1 },
					{ 0, 1, 1, 0 }
			};
			fillPuzzle(puzzle4x4, solution4x4);

			BinaryPuzzle puzzle6x6 = new BinaryPuzzle(6);
			int[][] solution6x6 = {
					{ 1, 0, 1, 0, 1, 0 },
					{ 0, 1, 0, 0, 1, 1 },
					{ 1, 0, 0, 1, 0, 1 },
					{ 0, 1, 1, 0, 1, 0 },
					{ 0, 0, 1, 1, 0, 1 },
					{ 1, 1, 0, 1, 0, 0 }
			};
			fillPuzzle(puzzle6x6, solution6x6);

			BinaryPuzzle puzzle8x8 = new BinaryPuzzle(8);
			int[][] solution8x8 = {
					{ 0, 1, 1, 0, 1, 0, 1, 0 },
					{ 1, 0, 0, 1, 0, 1, 0, 1 },
					{ 1, 0, 0, 1, 0, 1, 1, 0 },
					{ 0, 1, 1, 0, 1, 0, 0, 1 },
					{ 0, 0, 1, 1, 0, 1, 1, 0 },
					{ 1, 0, 0, 1, 1, 0, 1, 0 },
					{ 1, 1, 0, 0, 1, 0, 0, 1 },
					{ 0, 1, 1, 0, 0, 1, 0, 1 }
			};
			fillPuzzle(puzzle8x8, solution8x8);

			assertThat(solver.isValidState(puzzle4x4)).isTrue();
			assertThat(solver.isValidState(puzzle6x6)).isTrue();
			assertThat(solver.isValidState(puzzle8x8)).isTrue();
		}

		@Test
		void testInvalidPuzzleWithConsecutiveTripleRow() {
			/** Test puzzle with at least three consecutive values in a puzzle row */
			BinaryPuzzle puzzle = new BinaryPuzzle(8);

			// Test with ONE values
			puzzle.setValue(0, 0, CellValue.ONE);
			assertThat(solver.isValidState(puzzle)).isTrue();

			puzzle.setValue(0, 1, CellValue.ONE);
			assertThat(solver.isValidState(puzzle)).isTrue();

			// Puzzle now has three in a row
			puzzle.setValue(0, 2, CellValue.ONE);
			assertThat(solver.isValidState(puzzle)).isFalse();

			// Puzzle now has four in a row
			puzzle.setValue(0, 3, CellValue.ONE);
			assertThat(solver.isValidState(puzzle)).isFalse();

			// Reset the puzzle to test with ZERO values
			puzzle.clear();

			puzzle.setValue(0, 0, CellValue.ZERO);
			assertThat(solver.isValidState(puzzle)).isTrue();

			puzzle.setValue(0, 1, CellValue.ZERO);
			assertThat(solver.isValidState(puzzle)).isTrue();

			// Puzzle now has three in a row
			puzzle.setValue(0, 2, CellValue.ZERO);
			assertThat(solver.isValidState(puzzle)).isFalse();

			// Puzzle now has four in a row
			puzzle.setValue(0, 3, CellValue.ZERO);
			assertThat(solver.isValidState(puzzle)).isFalse();
		}

		@Test
		void testInvalidPuzzleWithConsecutiveTripleColumn() {
			/** Test puzzle with at least three consecutive values in a puzzle column */
			BinaryPuzzle puzzle = new BinaryPuzzle(8);

			// Test with ONE values
			puzzle.setValue(0, 0, CellValue.ONE);
			assertThat(solver.isValidState(puzzle)).isTrue();

			puzzle.setValue(1, 0, CellValue.ONE);
			assertThat(solver.isValidState(puzzle)).isTrue();

			// Puzzle now has three in a row
			puzzle.setValue(2, 0, CellValue.ONE);
			assertThat(solver.isValidState(puzzle)).isFalse();

			// Puzzle now has four in a row
			puzzle.setValue(3, 0, CellValue.ONE);
			assertThat(solver.isValidState(puzzle)).isFalse();

			// Reset the puzzle to test with ZERO values
			puzzle.clear();

			puzzle.setValue(0, 0, CellValue.ZERO);
			assertThat(solver.isValidState(puzzle)).isTrue();

			puzzle.setValue(1, 0, CellValue.ZERO);
			assertThat(solver.isValidState(puzzle)).isTrue();

			// Puzzle now has three in a row
			puzzle.setValue(2, 0, CellValue.ZERO);
			assertThat(solver.isValidState(puzzle)).isFalse();

			// Puzzle now has four in a row
			puzzle.setValue(3, 0, CellValue.ZERO);
			assertThat(solver.isValidState(puzzle)).isFalse();
		}

		@Test
		void testInvalidPuzzleWithTooManySameValuesRow() {
			/** Test invalid puzzle with too many of the same value in puzzle row */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// Test with ONE values
			puzzle.setValue(0, 0, CellValue.ONE);
			assertThat(solver.isValidState(puzzle)).isTrue();

			puzzle.setValue(0, 1, CellValue.ONE);
			assertThat(solver.isValidState(puzzle)).isTrue();

			// Puzzle now has three in the row
			puzzle.setValue(0, 3, CellValue.ONE);
			assertThat(solver.isValidState(puzzle)).isFalse();

			// Reset puzzle to test with ZERO values
			puzzle.clear();

			puzzle.setValue(0, 0, CellValue.ZERO);
			assertThat(solver.isValidState(puzzle)).isTrue();

			puzzle.setValue(0, 1, CellValue.ZERO);
			assertThat(solver.isValidState(puzzle)).isTrue();

			// Puzzle now has three in the row
			puzzle.setValue(0, 3, CellValue.ZERO);
			assertThat(solver.isValidState(puzzle)).isFalse();
		}

		@Test
		void testInvalidPuzzleWithTooManySameValuesColumn() {
			/** Test invalid puzzle with too many of the same value in puzzle column */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// Test with ONE values
			puzzle.setValue(0, 0, CellValue.ONE);
			assertThat(solver.isValidState(puzzle)).isTrue();

			puzzle.setValue(1, 0, CellValue.ONE);
			assertThat(solver.isValidState(puzzle)).isTrue();

			// Puzzle now has three in the row
			puzzle.setValue(3, 0, CellValue.ONE);
			assertThat(solver.isValidState(puzzle)).isFalse();

			// Reset puzzle to test with ZERO values
			puzzle.clear();

			puzzle.setValue(0, 0, CellValue.ZERO);
			assertThat(solver.isValidState(puzzle)).isTrue();

			puzzle.setValue(1, 0, CellValue.ZERO);
			assertThat(solver.isValidState(puzzle)).isTrue();

			// Puzzle now has three in the row
			puzzle.setValue(3, 0, CellValue.ZERO);
			assertThat(solver.isValidState(puzzle)).isFalse();
		}

		@Test
		void testInvalidPuzzleNotUniqueRows() {
			/**
			 * Test that a partially filled puzzle with at least two identical rows is
			 * invalid
			 */
			BinaryPuzzle puzzle = new BinaryPuzzle(6);

			// Row 0: 0, 1, 0, 1, 0, 1
			puzzle.setValue(0, 0, CellValue.ZERO);
			puzzle.setValue(0, 1, CellValue.ONE);
			puzzle.setValue(0, 2, CellValue.ZERO);
			puzzle.setValue(0, 3, CellValue.ONE);
			puzzle.setValue(0, 4, CellValue.ZERO);
			puzzle.setValue(0, 5, CellValue.ONE);

			assertThat(solver.isValidState(puzzle)).isTrue();

			// Row 2: 0, 1, 0, 1, 0, 1 (same pattern)
			puzzle.setValue(2, 0, CellValue.ZERO);
			puzzle.setValue(2, 1, CellValue.ONE);
			puzzle.setValue(2, 2, CellValue.ZERO);
			puzzle.setValue(2, 3, CellValue.ONE);
			puzzle.setValue(2, 4, CellValue.ZERO);
			puzzle.setValue(2, 5, CellValue.ONE);

			assertThat(solver.isValidState(puzzle)).isFalse();

			// Row 3: 0, 1, 0, 1, 0, 1 (same pattern)
			puzzle.setValue(3, 0, CellValue.ZERO);
			puzzle.setValue(3, 1, CellValue.ONE);
			puzzle.setValue(3, 2, CellValue.ZERO);
			puzzle.setValue(3, 3, CellValue.ONE);
			puzzle.setValue(3, 4, CellValue.ZERO);
			puzzle.setValue(3, 5, CellValue.ONE);

			assertThat(solver.isValidState(puzzle)).isFalse();
		}

		@Test
		void testInvalidPuzzleNotUniqueColumns() {
			/** Test that a puzzle with at least two identical columns is invalid */
			BinaryPuzzle puzzle = new BinaryPuzzle(6);

			// Column 0: 0, 1, 0, 1
			puzzle.setValue(0, 0, CellValue.ZERO);
			puzzle.setValue(1, 0, CellValue.ONE);
			puzzle.setValue(2, 0, CellValue.ZERO);
			puzzle.setValue(3, 0, CellValue.ONE);
			puzzle.setValue(4, 0, CellValue.ZERO);
			puzzle.setValue(5, 0, CellValue.ONE);

			assertThat(solver.isValidState(puzzle)).isTrue();

			// Column 2: 0, 1, 0, 1 (same pattern)
			puzzle.setValue(0, 2, CellValue.ZERO);
			puzzle.setValue(1, 2, CellValue.ONE);
			puzzle.setValue(2, 2, CellValue.ZERO);
			puzzle.setValue(3, 2, CellValue.ONE);
			puzzle.setValue(4, 2, CellValue.ZERO);
			puzzle.setValue(5, 2, CellValue.ONE);

			assertThat(solver.isValidState(puzzle)).isFalse();

			// Column 3: 0, 1, 0, 1 (same pattern)
			puzzle.setValue(0, 3, CellValue.ZERO);
			puzzle.setValue(1, 3, CellValue.ONE);
			puzzle.setValue(2, 3, CellValue.ZERO);
			puzzle.setValue(3, 3, CellValue.ONE);
			puzzle.setValue(4, 3, CellValue.ZERO);
			puzzle.setValue(5, 3, CellValue.ONE);

			assertThat(solver.isValidState(puzzle)).isFalse();
		}
	}

	@Nested
	class ConsecutiveTriplesTest {
		@Test
		void testNoTriplesInEmptyPuzzle() {
			/** Test that an empty puzzle has no consecutive triples */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			assertThat(solver.hasNoConsecutiveTriples(puzzle)).isTrue();
		}

		@Test
		void testNoTriplesWithValidPattern() {
			/** Test valid pattern with no consecutive triples */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);
			puzzle.setValue(0, 0, CellValue.ONE);
			puzzle.setValue(0, 1, CellValue.ZERO);
			puzzle.setValue(0, 2, CellValue.ONE);
			puzzle.setValue(0, 3, CellValue.ZERO);

			assertThat(solver.hasNoConsecutiveTriples(puzzle)).isTrue();
		}

		@Test
		void testTripleConsecutiveOnesInRow() {
			/** Test detection of three consecutive ones in row */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);
			puzzle.setValue(0, 0, CellValue.ONE);
			puzzle.setValue(0, 1, CellValue.ONE);
			puzzle.setValue(0, 2, CellValue.ONE);

			assertThat(solver.hasNoConsecutiveTriples(puzzle)).isFalse();
		}

		@Test
		void testTripleConsecutiveZerosInRow() {
			/** Test detection of three consecutive zeros in row */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);
			puzzle.setValue(0, 0, CellValue.ZERO);
			puzzle.setValue(0, 1, CellValue.ZERO);
			puzzle.setValue(0, 2, CellValue.ZERO);

			assertThat(solver.hasNoConsecutiveTriples(puzzle)).isFalse();
		}

		@Test
		void testTripleConsecutiveOnesInColumn() {
			/** Test detection of three consecutive ones in column */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);
			puzzle.setValue(0, 0, CellValue.ONE);
			puzzle.setValue(1, 0, CellValue.ONE);
			puzzle.setValue(2, 0, CellValue.ONE);

			assertThat(solver.hasNoConsecutiveTriples(puzzle)).isFalse();
		}

		@Test
		void testTripleConsecutiveZerosInColumn() {
			/** Test detection of three consecutive zeros in column */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);
			puzzle.setValue(0, 0, CellValue.ZERO);
			puzzle.setValue(1, 0, CellValue.ZERO);
			puzzle.setValue(2, 0, CellValue.ZERO);

			assertThat(solver.hasNoConsecutiveTriples(puzzle)).isFalse();
		}

		@Test
		void testFourConsecutiveIsInvalid() {
			/** Test that four consecutive values are detected as invalid */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);
			puzzle.setValue(0, 0, CellValue.ONE);
			puzzle.setValue(0, 1, CellValue.ONE);
			puzzle.setValue(0, 2, CellValue.ONE);
			puzzle.setValue(0, 3, CellValue.ONE);

			assertThat(solver.hasNoConsecutiveTriples(puzzle)).isFalse();
		}

		@Test
		void testTwoConsecutiveIsValid() {
			/** Test that two consecutive values are valid */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// Two in a row in row
			puzzle.setValue(0, 0, CellValue.ONE);
			puzzle.setValue(0, 1, CellValue.ONE);

			assertThat(solver.hasNoConsecutiveTriples(puzzle)).isTrue();

			// Two in a row in column
			puzzle.setValue(2, 0, CellValue.ZERO);
			puzzle.setValue(2, 1, CellValue.ZERO);
			assertThat(solver.hasNoConsecutiveTriples(puzzle)).isTrue();
		}

		@Test
		void testEmptyCellsIgnored() {
			/** Test that empty cells don't affect consecutive checking */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);
			puzzle.setValue(0, 0, CellValue.ONE);
			puzzle.setValue(0, 1, CellValue.ONE);
			puzzle.setValue(0, 3, CellValue.ONE);

			assertThat(solver.hasNoConsecutiveTriples(puzzle)).isTrue();

			puzzle.setValue(0, 2, CellValue.ZERO);
			puzzle.setValue(1, 2, CellValue.ZERO);
			puzzle.setValue(3, 2, CellValue.ZERO);

			assertThat(solver.hasNoConsecutiveTriples(puzzle)).isTrue();
		}
	}

	@Nested
	class ValidCountsTest {
		@Test
		void testEmptyPuzzleHasValidCounts() {
			/** Test that empty puzzle has valid counts */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			assertThat(solver.hasValidCounts(puzzle)).isTrue();
		}

		@Test
		void testValidPartialCounts() {
			/* Test valid partial puzzle with balanced counts */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(0, 1, BinaryPuzzle.CellValue.ZERO);

			assertThat(solver.hasValidCounts(puzzle)).isTrue();
		}

		@Test
		void testValidMaximumCounts() {
			/** Test valid puzzle at maximum allowed counts */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// Fill row with maximum allowed (2 ones, 2 zeros)
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(0, 1, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(0, 2, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(0, 3, BinaryPuzzle.CellValue.ZERO);

			assertThat(solver.hasValidCounts(puzzle)).isTrue();
		}

		@Test
		void testTooManyOnesInRow() {
			/** Test invalid puzzle with too many ones in a row */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// 3 ones in 4-cell row (max should be 2)
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(0, 1, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(0, 2, BinaryPuzzle.CellValue.ONE);

			assertThat(solver.hasValidCounts(puzzle)).isFalse();
		}

		@Test
		void testTooManyOnesInColumn() {
			/** Test invalid puzzle with too many ones in a column */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// 3 ones in 4-cell column (max should be 2)
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(1, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(2, 0, BinaryPuzzle.CellValue.ONE);

			assertThat(solver.hasValidCounts(puzzle)).isFalse();
		}

		@Test
		void testTooManyZerosInRow() {
			/** Test invalid puzzle with too many zeros in a row */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// 3 zeros in 4-cell row (max should be 2)
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(0, 1, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(0, 2, BinaryPuzzle.CellValue.ZERO);

			assertThat(solver.hasValidCounts(puzzle)).isFalse();
		}

		@Test
		void testTooManyZerosInColumn() {
			/** Test invalid puzzle with too many zeros in a column */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// 3 zeros in 4-cell column (max should be 2)
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(1, 0, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(2, 0, BinaryPuzzle.CellValue.ZERO);

			assertThat(solver.hasValidCounts(puzzle)).isFalse();
		}

		@Test
		void testValidCountsIn6x6Puzzle() {
			/** Test valid counts in larger puzzle */
			BinaryPuzzle puzzle = new BinaryPuzzle(6);

			// Fill with valid counts (max 3 each)
			for (int i = 0; i < 3; i++) {
				puzzle.setValue(0, i, BinaryPuzzle.CellValue.ONE);
				puzzle.setValue(0, i + 3, BinaryPuzzle.CellValue.ZERO);
			}

			assertThat(solver.hasValidCounts(puzzle)).isTrue();
		}

		@Test
		void testValidCountsIn1000x1000Puzzle() {
			/** Test valid counts in large puzzle */
			BinaryPuzzle puzzle = new BinaryPuzzle(1000);

			// Fill with valid counts (max 500 each)
			for (int i = 0; i < 500; i++) {
				puzzle.setValue(0, i, BinaryPuzzle.CellValue.ONE);
				puzzle.setValue(0, i + 500, BinaryPuzzle.CellValue.ZERO);
			}

			assertThat(solver.hasValidCounts(puzzle)).isTrue();
		}
	}

	@Nested
	class UniqueRowsTest {
		@Test
		void testEmptyPuzzleHasUniqueRows() {
			/** Test that empty puzzle has unique rows */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			assertThat(solver.hasUniqueRows(puzzle)).isTrue();
		}

		@Test
		void testPartialPuzzleWithUniqueRows() {
			/** Test partial puzzle with unique completed rows */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// Fill one complete row
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(0, 1, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(0, 2, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(0, 3, BinaryPuzzle.CellValue.ZERO);

			assertThat(solver.hasUniqueRows(puzzle)).isTrue();
		}

		@Test
		void testMultipleUniqueCompleteRows() {
			/** Test multiple unique complete rows */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// Row 0: 1,0,1,0
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(0, 1, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(0, 2, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(0, 3, BinaryPuzzle.CellValue.ZERO);

			// Row 1: 0,1,0,1 (different pattern)
			puzzle.setValue(1, 0, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(1, 1, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(1, 2, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(1, 3, BinaryPuzzle.CellValue.ONE);

			assertThat(solver.hasUniqueRows(puzzle)).isTrue();
		}

		@Test
		void testDuplicateCompleteRows() {
			/** Test detection of duplicate complete rows */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// Row 0: 1,0,1,0
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(0, 1, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(0, 2, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(0, 3, BinaryPuzzle.CellValue.ZERO);

			// Row 2: 1,0,1,0 (same pattern)
			puzzle.setValue(2, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(2, 1, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(2, 2, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(2, 3, BinaryPuzzle.CellValue.ZERO);

			assertThat(solver.hasUniqueRows(puzzle)).isFalse();

			// Row 3: 1,0,1,0 (same pattern)
			puzzle.setValue(3, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(3, 1, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(3, 2, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(3, 3, BinaryPuzzle.CellValue.ZERO);

			assertThat(solver.hasUniqueRows(puzzle)).isFalse();
		}

		@Test
		void testIncompleteRowsIgnored() {
			/** Test that incomplete rows are ignored in uniqueness check */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// Partial row 0: 1,0,_,_
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(0, 1, BinaryPuzzle.CellValue.ZERO);

			// Partial row 1: 1,0,_,_ (same start but incomplete)
			puzzle.setValue(1, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(1, 1, BinaryPuzzle.CellValue.ZERO);

			assertThat(solver.hasUniqueRows(puzzle)).isTrue();
		}
	}

	@Nested
	class UniqueColumnsTest {
		@Test
		void testEmptyPuzzleHasUniqueColumns() {
			/** Test that empty puzzle has unique columns */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			assertThat(solver.hasUniqueColumns(puzzle)).isTrue();
		}

		@Test
		void testPartialPuzzleWithUniqueColumns() {
			/** Test partial puzzle with unique completed columns */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// Fill one complete column
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(1, 0, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(2, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(3, 0, BinaryPuzzle.CellValue.ZERO);

			assertThat(solver.hasUniqueColumns(puzzle)).isTrue();
		}

		@Test
		void testMultipleUniqueCompleteColumns() {
			/** Test multiple unique complete columns */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// Column 0: 1,0,1,0
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(1, 0, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(2, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(3, 0, BinaryPuzzle.CellValue.ZERO);

			// Column 1: 0,1,0,1 (different pattern)
			puzzle.setValue(0, 1, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(1, 1, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(2, 1, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(3, 1, BinaryPuzzle.CellValue.ONE);

			assertThat(solver.hasUniqueColumns(puzzle)).isTrue();
		}

		@Test
		void testDuplicateCompleteColumns() {
			/** Test detection of duplicate complete columns */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// Column 0: 1,0,1,0
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(1, 0, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(2, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(3, 0, BinaryPuzzle.CellValue.ZERO);

			// Column 2: 1,0,1,0 (same pattern)
			puzzle.setValue(0, 2, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(1, 2, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(2, 2, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(3, 2, BinaryPuzzle.CellValue.ZERO);

			assertThat(solver.hasUniqueColumns(puzzle)).isFalse();

			// Column 3: 1,0,1,0 (same pattern)
			puzzle.setValue(0, 3, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(1, 3, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(2, 3, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(3, 3, BinaryPuzzle.CellValue.ZERO);

			assertThat(solver.hasUniqueColumns(puzzle)).isFalse();
		}

		@Test
		void testIncompleteColumnsIgnored() {
			/** Test that incomplete columns are ignored in uniqueness check */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// Partial column 0: 1,0,_,_
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(1, 0, BinaryPuzzle.CellValue.ZERO);

			// Partial column 1: 1,0,_,_ (same start but incomplete)
			puzzle.setValue(0, 1, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(1, 1, BinaryPuzzle.CellValue.ZERO);

			assertThat(solver.hasUniqueColumns(puzzle)).isTrue();
		}
	}

	@Nested
	class SolveTest {
		@Test
		void testSolveEmptySmallPuzzle() {
			/** Test solving empty 4x4 puzzle */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			boolean solved = solver.solve(puzzle);

			assertThat(solved).isTrue();
			assertThat(puzzle.isComplete()).isTrue();
			assertThat(solver.isValidState(puzzle)).isTrue();
		}

		@Test
		void testSolvePartialPuzzle() {
			/** Test solving partially filled puzzle */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// Add some initial values
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(1, 1, BinaryPuzzle.CellValue.ZERO);

			boolean solved = solver.solve(puzzle);

			assertThat(solved).isTrue();
			assertThat(puzzle.isComplete()).isTrue();
			assertThat(solver.isValidState(puzzle)).isTrue();
		}

		@Test
		void testSolveAlreadyCompletePuzzle() {
			/** Test solving already complete valid puzzle */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// Create valid complete solution
			int[][] solution = {
					{ 1, 0, 1, 0 },
					{ 0, 1, 0, 1 },
					{ 1, 0, 0, 1 },
					{ 0, 1, 1, 0 }
			};
			fillPuzzle(puzzle, solution);

			boolean solved = solver.solve(puzzle);

			assertThat(solved).isTrue();
			assertThat(puzzle.isComplete()).isTrue();
			assertThat(solver.isValidState(puzzle)).isTrue();
		}

		@Test
		void testSolveUnsolvablePuzzle() {
			/** Test attempting to solve unsolvable puzzle */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// Create impossible situation (3 ones in a row)
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(0, 1, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(0, 2, BinaryPuzzle.CellValue.ONE);

			boolean solved = solver.solve(puzzle);

			assertThat(solved).isFalse();
		}

		@Test
		void testSolvePreservesGivenValues() {
			/** Test that solving preserves initially given values */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(2, 2, BinaryPuzzle.CellValue.ZERO);

			boolean solved = solver.solve(puzzle);

			assertThat(solved).isTrue();
			assertThat(puzzle.getValue(0, 0)).isEqualTo(BinaryPuzzle.CellValue.ONE);
			assertThat(puzzle.getValue(2, 2)).isEqualTo(BinaryPuzzle.CellValue.ZERO);
		}
	}

	@Nested
	class ValidPlacementTest {
		@Test
		void testValidPlacementInEmptyPuzzle() {
			/** Test valid placement in empty puzzle */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			boolean valid = solver.isValidPlacement(puzzle, 0, 0, BinaryPuzzle.CellValue.ONE);

			assertThat(valid).isTrue();
		}

		@Test
		void testValidPlacementWithExistingValues() {
			/** Test valid placement that doesn't violate rules */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);

			boolean valid = solver.isValidPlacement(puzzle, 0, 1, BinaryPuzzle.CellValue.ZERO);

			assertThat(valid).isTrue();
		}

		@Test
		void testInvalidPlacementCreatesTriple() {
			/** Test invalid placement that creates triple consecutive */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(0, 1, BinaryPuzzle.CellValue.ONE);

			boolean valid = solver.isValidPlacement(puzzle, 0, 2, BinaryPuzzle.CellValue.ONE);

			assertThat(valid).isFalse();
		}

		@Test
		void testInvalidPlacementExceedsCount() {
			/** Test invalid placement that exceeds maximum count */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// Fill row with maximum ones already
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(0, 1, BinaryPuzzle.CellValue.ONE);

			boolean valid = solver.isValidPlacement(puzzle, 0, 2, BinaryPuzzle.CellValue.ONE);

			assertThat(valid).isFalse();
		}

		@Test
		void testInvalidPlacementCreatesDuplicateRow() {
			/** Test invalid placement that creates duplicate row */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// Fill row 0 completely
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(0, 1, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(0, 2, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(0, 3, BinaryPuzzle.CellValue.ZERO);

			// Fill row 1 to match row 0 except last cell
			puzzle.setValue(1, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(1, 1, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(1, 2, BinaryPuzzle.CellValue.ONE);

			// This placement would make row 1 identical to row 0
			boolean valid = solver.isValidPlacement(puzzle, 1, 3, BinaryPuzzle.CellValue.ZERO);

			assertThat(valid).isFalse();
		}

		@Test
		void testInvalidPlacementCreatesDuplicateColumn() {
			/** Test invalid placement that creates duplicate column */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			// Fill column 0 completely
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(1, 0, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(2, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(3, 0, BinaryPuzzle.CellValue.ZERO);

			// Fill column 1 to match column 0 except last cell
			puzzle.setValue(0, 1, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(1, 1, BinaryPuzzle.CellValue.ZERO);
			puzzle.setValue(2, 1, BinaryPuzzle.CellValue.ONE);

			// This placement would make column 1 identical to column 0
			boolean valid = solver.isValidPlacement(puzzle, 3, 1, BinaryPuzzle.CellValue.ZERO);

			assertThat(valid).isFalse();
		}

		@Test
		void testValidPlacementWithEmptyValue() {
			/** Test valid placement of empty value (clearing cell) */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);

			boolean valid = solver.isValidPlacement(puzzle, 0, 0, BinaryPuzzle.CellValue.EMPTY);

			assertThat(valid).isTrue();
		}
	}

	/**
	 * Helper method to fill puzzle with int array
	 * 
	 * @param puzzle The binary puzzle to fill
	 * @param values The 2D array of integer values
	 */
	private void fillPuzzle(BinaryPuzzle puzzle, int[][] values) {
		for (int row = 0; row < values.length; row++) {
			for (int col = 0; col < values[row].length; col++) {
				puzzle.setValue(row, col, values[row][col]);
			}
		}
	}
}