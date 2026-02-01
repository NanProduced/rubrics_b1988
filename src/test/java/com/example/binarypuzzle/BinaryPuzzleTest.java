package com.example.binarypuzzle;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the BinaryPuzzle class and its nested CellValue enum.
 * 
 * Tests cover constructor validation, cell operations, state checking,
 * and all public methods including edge cases and error conditions.
 */
public class BinaryPuzzleTest {
	@Nested
	class ConstructorTest {

		@Test
		void testValid4x4PuzzleCreation() {
			/** Test creation of valid 4x4 puzzle */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			assertThat(puzzle.getSize()).isEqualTo(4);
			assertThat(puzzle.isComplete()).isFalse();
			assertThat(puzzle.getEmptyCellCount()).isEqualTo(16);
		}

		@Test
		void testValid6x6PuzzleCreation() {
			/** Test creation of valid 6x6 puzzle */
			BinaryPuzzle puzzle = new BinaryPuzzle(6);

			assertThat(puzzle.getSize()).isEqualTo(6);
			assertThat(puzzle.isComplete()).isFalse();
			assertThat(puzzle.getEmptyCellCount()).isEqualTo(36);
		}

		@Test
		void testValid8x8PuzzleCreation() {
			/** Test creation of valid 8x8 puzzle */
			BinaryPuzzle puzzle = new BinaryPuzzle(8);

			assertThat(puzzle.getSize()).isEqualTo(8);
			assertThat(puzzle.isComplete()).isFalse();
			assertThat(puzzle.getEmptyCellCount()).isEqualTo(64);
		}

		@Test
		void testValid1000x1000PuzzleCreation() {
			/** Test creation of valid 1000x1000 puzzle */
			BinaryPuzzle puzzle = new BinaryPuzzle(1000);

			assertThat(puzzle.getSize()).isEqualTo(1000);
			assertThat(puzzle.isComplete()).isFalse();
			assertThat(puzzle.getEmptyCellCount()).isEqualTo(1000000);
		}

		@Test
		void testAllCellsInitializedToEmpty() {
			/** Test that all cells are initialized to EMPTY */
			int size = 4;
			BinaryPuzzle puzzle = new BinaryPuzzle(size);

			for (int row = 0; row < size; row++) {
				for (int col = 0; col < size; col++) {
					assertThat(puzzle.getValue(row, col)).isEqualTo(BinaryPuzzle.CellValue.EMPTY);
					assertThat(puzzle.isEmpty(row, col)).isTrue();
				}
			}
		}

		@Test
		void testOddSizeRejection() {
			/** Test rejection of odd puzzle sizes */
			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> new BinaryPuzzle(5))
					.withMessage("Size must be even and at least 4");

			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> new BinaryPuzzle(7))
					.withMessage("Size must be even and at least 4");

			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> new BinaryPuzzle(Integer.MAX_VALUE))
					.withMessage("Size must be even and at least 4");
		}

		@Test
		void testSizeLessThan4Rejection() {
			/** Test rejection of sizes less than 4 */
			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> new BinaryPuzzle(2))
					.withMessage("Size must be even and at least 4");

			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> new BinaryPuzzle(0))
					.withMessage("Size must be even and at least 4");
		}

		@Test
		void testNegativeSizeRejection() {
			/** Test rejection of negative sizes */
			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> new BinaryPuzzle(-2))
					.withMessage("Size must be even and at least 4");

			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> new BinaryPuzzle(-4))
					.withMessage("Size must be even and at least 4");

			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> new BinaryPuzzle(Integer.MIN_VALUE))
					.withMessage("Size must be even and at least 4");
		}
	}

	@Nested
	class CopyConstructorTest {
		@Test
		void testExactCopyCreation() {
			/** Test creation of exact copy of puzzle */
			BinaryPuzzle original = new BinaryPuzzle(4);
			original.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			original.setValue(1, 1, BinaryPuzzle.CellValue.ZERO);

			BinaryPuzzle copy = new BinaryPuzzle(original);

			assertThat(copy.getSize()).isEqualTo(original.getSize());
			assertThat(copy.getValue(0, 0)).isEqualTo(BinaryPuzzle.CellValue.ONE);
			assertThat(copy.getValue(1, 1)).isEqualTo(BinaryPuzzle.CellValue.ZERO);
			assertThat(copy.getEmptyCellCount()).isEqualTo(original.getEmptyCellCount());
		}

		@Test
		void testIndependentCopyCreation() {
			/** Test that copy is independent of original */
			BinaryPuzzle original = new BinaryPuzzle(4);
			original.setValue(0, 0, BinaryPuzzle.CellValue.ONE);

			BinaryPuzzle copy = new BinaryPuzzle(original);
			copy.setValue(0, 0, BinaryPuzzle.CellValue.ZERO);

			assertThat(original.getValue(0, 0)).isEqualTo(BinaryPuzzle.CellValue.ONE);
			assertThat(copy.getValue(0, 0)).isEqualTo(BinaryPuzzle.CellValue.ZERO);
		}
	}

	@Nested
	class CellValueOperationsTest {
		private BinaryPuzzle puzzle;

		@BeforeEach
		void setUp() {
			puzzle = new BinaryPuzzle(4);
		}

		@Test
		void testSetAndGetZeroValue() {
			/** Test setting and getting ZERO value */
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ZERO);

			assertThat(puzzle.getValue(0, 0)).isEqualTo(BinaryPuzzle.CellValue.ZERO);
			assertThat(puzzle.getIntValue(0, 0)).isEqualTo(0);
			assertThat(puzzle.isEmpty(0, 0)).isFalse();
		}

		@Test
		void testSetAndGetOneValue() {
			/** Test setting and getting ONE value */
			puzzle.setValue(1, 1, BinaryPuzzle.CellValue.ONE);

			assertThat(puzzle.getValue(1, 1)).isEqualTo(BinaryPuzzle.CellValue.ONE);
			assertThat(puzzle.getIntValue(1, 1)).isEqualTo(1);
			assertThat(puzzle.isEmpty(1, 1)).isFalse();
		}

		@Test
		void testSetAndGetEmptyValue() {
			/** Test setting and getting EMPTY value */
			puzzle.setValue(1, 1, BinaryPuzzle.CellValue.EMPTY);

			assertThat(puzzle.getValue(1, 1)).isEqualTo(BinaryPuzzle.CellValue.EMPTY);
			assertThat(puzzle.getIntValue(1, 1)).isEqualTo(-1);
			assertThat(puzzle.isEmpty(1, 1)).isTrue();
		}

		@Test
		void testSetValueUsingInteger() {
			/** Test setting value using integer parameter */
			puzzle.setValue(2, 2, 0);
			puzzle.setValue(3, 3, 1);

			assertThat(puzzle.getValue(2, 2)).isEqualTo(BinaryPuzzle.CellValue.ZERO);
			assertThat(puzzle.getValue(3, 3)).isEqualTo(BinaryPuzzle.CellValue.ONE);
		}

		@Test
		void testGetValueEmptyPuzzle() {
			/** Test getting EMPTY value */
			int size = puzzle.getSize();

			for (int row = 0; row < size; row++) {
				for (int col = 0; col < size; col++) {
					assertThat(puzzle.getValue(row, col)).isEqualTo(BinaryPuzzle.CellValue.EMPTY);
				}
			}
		}

		@Test
		void testClearCell() {
			/** Test clearing a cell */
			puzzle.setValue(1, 1, BinaryPuzzle.CellValue.ONE);
			puzzle.clearCell(1, 1);

			assertThat(puzzle.getValue(1, 1)).isEqualTo(BinaryPuzzle.CellValue.EMPTY);
			assertThat(puzzle.isEmpty(1, 1)).isTrue();
		}

		@Test
		void testNullValueRejection() {
			/** Test rejection of null values */
			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> puzzle.setValue(0, 0, null))
					.withMessage("Value cannot be null");
		}

		@Test
		void testInvalidIntegerValueRejection() {
			/** Test rejection of invalid integer values */

			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> puzzle.setValue(0, 0, 2))
					.withMessage("Invalid value: 2");

			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> puzzle.setValue(0, 0, -2))
					.withMessage("Invalid value: -2");
		}
	}

	@Nested
	class BoundsCheckingTest {
		private BinaryPuzzle puzzle;

		@BeforeEach
		void setUp() {
			puzzle = new BinaryPuzzle(4);
		}

		@Test
		void testNegativeRowIndexRejection() {
			/** Test rejection of negative row indices */
			assertThatExceptionOfType(IndexOutOfBoundsException.class)
					.isThrownBy(() -> puzzle.setValue(-1, 0, 1))
					.withMessage("Invalid position: (-1, 0)");

			assertThatExceptionOfType(IndexOutOfBoundsException.class)
					.isThrownBy(() -> puzzle.setValue(-2, 0, 1))
					.withMessage("Invalid position: (-2, 0)");

			assertThatExceptionOfType(IndexOutOfBoundsException.class)
					.isThrownBy(() -> puzzle.getValue(-1, 0))
					.withMessage("Invalid position: (-1, 0)");

			assertThatExceptionOfType(IndexOutOfBoundsException.class)
					.isThrownBy(() -> puzzle.getValue(-2, 0))
					.withMessage("Invalid position: (-2, 0)");
		}

		@Test
		void testNegativeColumnIndexRejection() {
			/** Test rejection of negative column indices */
			assertThatExceptionOfType(IndexOutOfBoundsException.class)
					.isThrownBy(() -> puzzle.setValue(0, -1, 1))
					.withMessage("Invalid position: (0, -1)");

			assertThatExceptionOfType(IndexOutOfBoundsException.class)
					.isThrownBy(() -> puzzle.setValue(0, -2, 1))
					.withMessage("Invalid position: (0, -2)");

			assertThatExceptionOfType(IndexOutOfBoundsException.class)
					.isThrownBy(() -> puzzle.getValue(0, -1))
					.withMessage("Invalid position: (0, -1)");

			assertThatExceptionOfType(IndexOutOfBoundsException.class)
					.isThrownBy(() -> puzzle.getValue(0, -2))
					.withMessage("Invalid position: (0, -2)");
		}

		@Test
		void testRowIndexOutOfBoundsRejection() {
			/** Test rejection of row index greater than or equal to size */
			assertThatExceptionOfType(IndexOutOfBoundsException.class)
					.isThrownBy(() -> puzzle.setValue(4, 0, 0))
					.withMessage("Invalid position: (4, 0)");

			assertThatExceptionOfType(IndexOutOfBoundsException.class)
					.isThrownBy(() -> puzzle.setValue(5, 0, 0))
					.withMessage("Invalid position: (5, 0)");

			assertThatExceptionOfType(IndexOutOfBoundsException.class)
					.isThrownBy(() -> puzzle.getValue(4, 0))
					.withMessage("Invalid position: (4, 0)");

			assertThatExceptionOfType(IndexOutOfBoundsException.class)
					.isThrownBy(() -> puzzle.getValue(5, 0))
					.withMessage("Invalid position: (5, 0)");
		}

		@Test
		void testColumnIndexOutOfBoundsRejection() {
			/** Test rejection of column index greater than or equal to size */
			assertThatExceptionOfType(IndexOutOfBoundsException.class)
					.isThrownBy(() -> puzzle.setValue(0, 4, 1))
					.withMessage("Invalid position: (0, 4)");

			assertThatExceptionOfType(IndexOutOfBoundsException.class)
					.isThrownBy(() -> puzzle.setValue(0, 5, 1))
					.withMessage("Invalid position: (0, 5)");

			assertThatExceptionOfType(IndexOutOfBoundsException.class)
					.isThrownBy(() -> puzzle.getValue(0, 4))
					.withMessage("Invalid position: (0, 4)");

			assertThatExceptionOfType(IndexOutOfBoundsException.class)
					.isThrownBy(() -> puzzle.getValue(0, 5))
					.withMessage("Invalid position: (0, 5)");
		}

		@Test
		void testValidBoundaryPositions() {
			/** Test acceptance of valid boundary positions */
			assertDoesNotThrow(() -> {
				puzzle.getValue(0, 0); // top-left
				puzzle.getValue(0, 3); // top-right
				puzzle.getValue(3, 0); // bottom-left
				puzzle.getValue(3, 3); // bottom-right
			});
		}
	}

	@Nested
	class PuzzleStateOperationTest {
		private BinaryPuzzle puzzle;

		@BeforeEach
		void setUp() {
			puzzle = new BinaryPuzzle(4);
		}

		@Test
		void testEmptyCellCounting() {
			/** Test correct counting of empty cells */
			assertThat(puzzle.getEmptyCellCount()).isEqualTo(16);

			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			assertThat(puzzle.getEmptyCellCount()).isEqualTo(15);

			puzzle.setValue(1, 1, BinaryPuzzle.CellValue.ZERO);
			assertThat(puzzle.getEmptyCellCount()).isEqualTo(14);
		}

		@Test
		void testIncompletePuzzleDetection() {
			/** Test detection of incomplete puzzles */
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);

			assertThat(puzzle.isComplete()).isFalse();
		}

		@Test
		void testCompletePuzzleDetection() {
			/** Test detection of complete puzzles */
			int size = puzzle.getSize();
			for (int row = 0; row < size; row++) {
				for (int col = 0; col < size; col++) {
					puzzle.setValue(row, col, BinaryPuzzle.CellValue.ZERO);
				}
			}

			assertThat(puzzle.isComplete()).isTrue();
			assertThat(puzzle.getEmptyCellCount()).isEqualTo(0);
		}

		@Test
		void testClearCells() {
			/** Test clearing some cells */

			// Fill some cells
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(1, 1, BinaryPuzzle.CellValue.ZERO);

			assertThat(puzzle.getEmptyCellCount()).isEqualTo(14);

			puzzle.clearCell(0, 0);
			assertThat(puzzle.isEmpty(0, 0)).isTrue();
			assertThat(puzzle.getEmptyCellCount()).isEqualTo(15);

			puzzle.clearCell(1, 1);
			assertThat(puzzle.isEmpty(1, 1)).isTrue();
			assertThat(puzzle.getEmptyCellCount()).isEqualTo(16);
		}

		@Test
		void testClearEntirePuzzle() {
			/** Test clearing the entire puzzle */

			// Fill some cells
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(1, 1, BinaryPuzzle.CellValue.ZERO);

			puzzle.clear();

			assertThat(puzzle.getEmptyCellCount()).isEqualTo(16);
			assertThat(puzzle.isComplete()).isFalse();

			for (int row = 0; row < 4; row++) {
				for (int col = 0; col < 4; col++) {
					assertThat(puzzle.isEmpty(row, col)).isTrue();
				}
			}
		}
	}

	@Nested
	class GridOperationsTest {
		private BinaryPuzzle puzzle;

		@BeforeEach
		void setUp() {
			puzzle = new BinaryPuzzle(4);
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(1, 1, BinaryPuzzle.CellValue.ZERO);
		}

		@Test
		void testCorrectGridCopy() {
			/** Test getting the grid properly copies the grid */
			BinaryPuzzle.CellValue[][] grid = puzzle.getGrid();

			assertThat(grid.length).isEqualTo(4);
			assertThat(grid[0].length).isEqualTo(4);
			assertThat(grid[0][0]).isEqualTo(BinaryPuzzle.CellValue.ONE);
			assertThat(grid[1][1]).isEqualTo(BinaryPuzzle.CellValue.ZERO);
		}

		@Test
		void testIndependentGridCopy() {
			/** Test that returned grid copy is independent */
			BinaryPuzzle.CellValue[][] grid = puzzle.getGrid();
			grid[2][2] = BinaryPuzzle.CellValue.ONE;

			// Original puzzle should be unchanged
			assertThat(puzzle.getValue(2, 2)).isEqualTo(BinaryPuzzle.CellValue.EMPTY);
		}

		@Test
		void testCorrectIntegerGrid() {
			/** Test returning correct integer grid */
			int[][] intGrid = puzzle.getIntGrid();

			assertThat(intGrid.length).isEqualTo(4);
			assertThat(intGrid[0].length).isEqualTo(4);
			assertThat(intGrid[0][0]).isEqualTo(1);
			assertThat(intGrid[1][1]).isEqualTo(0);
			assertThat(intGrid[2][2]).isEqualTo(-1);
		}
	}

	@Nested
	class EqualsAndHashCodeTest {

		@Test
		void testEqualityWithItself() {
			/** Test that puzzle is equal to itself */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			assertThat(puzzle).isEqualTo(puzzle);
			assertThat(puzzle.hashCode()).isEqualTo(puzzle.hashCode());
		}

		@Test
		void testEqualityWithIdenticalPuzzle() {
			/** Test equality with identical puzzle */
			BinaryPuzzle puzzle1 = new BinaryPuzzle(4);
			BinaryPuzzle puzzle2 = new BinaryPuzzle(4);

			puzzle1.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle2.setValue(0, 0, BinaryPuzzle.CellValue.ONE);

			assertThat(puzzle1).isEqualTo(puzzle2);
			assertThat(puzzle1.hashCode()).isEqualTo(puzzle2.hashCode());
		}

		@Test
		void testInequalityWithDifferentValues() {
			/** Test inequality with puzzles having different values */
			BinaryPuzzle puzzle1 = new BinaryPuzzle(4);
			BinaryPuzzle puzzle2 = new BinaryPuzzle(4);

			puzzle1.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle2.setValue(0, 0, BinaryPuzzle.CellValue.ZERO);

			assertThat(puzzle1).isNotEqualTo(puzzle2);
		}

		@Test
		void testInequalityWithDifferentSize() {
			/** Test inequality with puzzles of different sizes */
			BinaryPuzzle puzzle1 = new BinaryPuzzle(4);
			BinaryPuzzle puzzle2 = new BinaryPuzzle(6);

			assertThat(puzzle1).isNotEqualTo(puzzle2);
		}

		@Test
		void testInequalityWithNull() {
			/** Test inequality with null */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			assertThat(puzzle).isNotEqualTo(null);
		}

		@Test
		void testInequalityWithDifferentClass() {
			/** Test inequality with different class */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);

			assertThat(puzzle).isNotEqualTo("not a puzzle");
		}
	}

	@Nested
	class StringRepresentationTest {

		@Test
		void testEmptyPuzzleStringFormat() {
			/** Test proper string format for empty puzzle */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);
			String str = puzzle.toString();

			assertThat(str).contains("+-------+");
			assertThat(str).contains("|. . . .|");
			assertThat(str).doesNotContain("0");
			assertThat(str).doesNotContain("1");
		}

		@Test
		void testValuesInStringRepresentation() {
			/** Test that values are shown in string representation */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);
			puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
			puzzle.setValue(0, 1, BinaryPuzzle.CellValue.ZERO);

			String str = puzzle.toString();

			assertThat(str).contains("1 0");
		}

		@Test
		void testStringNotNullOrEmpty() {
			/** Test that string representation is not null or empty */
			BinaryPuzzle puzzle = new BinaryPuzzle(4);
			String str = puzzle.toString();

			assertThat(str).isNotNull();
			assertThat(str).isNotEmpty();
		}
	}

	@Nested
	class CellValueEnumTest {

		@Test
		void testCorrectIntegerValues() {
			/** Test that enum values have correct integer representations */
			assertThat(BinaryPuzzle.CellValue.EMPTY.getValue()).isEqualTo(-1);
			assertThat(BinaryPuzzle.CellValue.ZERO.getValue()).isEqualTo(0);
			assertThat(BinaryPuzzle.CellValue.ONE.getValue()).isEqualTo(1);
		}

		@Test
		void testCorrectStringRepresentations() {
			/** Test that enum values have correct string representations */
			assertThat(BinaryPuzzle.CellValue.EMPTY.toString()).isEqualTo(".");
			assertThat(BinaryPuzzle.CellValue.ZERO.toString()).isEqualTo("0");
			assertThat(BinaryPuzzle.CellValue.ONE.toString()).isEqualTo("1");
		}

		@Test
		void testIntegerConversion() {
			/** Test conversion from integer to enum values */
			assertThat(BinaryPuzzle.CellValue.fromInt(-1)).isEqualTo(BinaryPuzzle.CellValue.EMPTY);
			assertThat(BinaryPuzzle.CellValue.fromInt(0)).isEqualTo(BinaryPuzzle.CellValue.ZERO);
			assertThat(BinaryPuzzle.CellValue.fromInt(1)).isEqualTo(BinaryPuzzle.CellValue.ONE);
		}

		@Test
		void testInvalidIntegerConversionRejection() {
			/** Test rejection of invalid integer values for conversion */
			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> BinaryPuzzle.CellValue.fromInt(2))
					.withMessage("Invalid value: 2");

			assertThatExceptionOfType(IllegalArgumentException.class)
					.isThrownBy(() -> BinaryPuzzle.CellValue.fromInt(-2))
					.withMessage("Invalid value: -2");
		}
	}
}