package com.example.binarypuzzle;

import java.util.Arrays;
import java.util.Objects;

/**
 * Represents a binary puzzle (also known as Takuzu or Binairo).
 * 
 * A binary puzzle is a logic puzzle played on a square grid where each cell
 * must be filled with either 0 or 1, following these rules:
 * <ul>
 * <li>No more than two consecutive 0s or 1s in any row or column</li>
 * <li>Each row and column must contain an equal number of 0s and 1s</li>
 * <li>All rows must be unique, and all columns must be unique</li>
 * </ul>
 * 
 * The puzzle grid size must be even and at least 4x4.
 */
public class BinaryPuzzle {
	private CellValue[][] grid;
	private int size;

	/**
	 * Represents the possible values for a cell in a binary puzzle.
	 * 
	 * Each cell can be in one of three states:
	 * <ul>
	 * <li>EMPTY - The cell has not been filled yet (represented as -1)</li>
	 * <li>ZERO - The cell contains a 0 (represented as 0)</li>
	 * <li>ONE - The cell contains a 1 (represented as 1)</li>
	 * </ul>
	 */
	public enum CellValue {
		/** Represents an empty cell that has not been filled yet */
		EMPTY(-1),
		/** Represents a cell containing the value 0 */
		ZERO(0),
		/** Represents a cell containing the value 1 */
		ONE(1);

		private final int value;

		/**
		 * Creates a CellValue with the specified integer representation
		 * 
		 * @param value The integer value (-1 for EMPTY, 0 for ZERO, 1 for ONE)
		 */
		CellValue(int value) {
			this.value = value;
		}

		/**
		 * Gets the integer representation of this cell value
		 * 
		 * @return The integer value (-1, 0, or 1)
		 */
		public int getValue() {
			return value;
		}

		/**
		 * Returns a string representation of the cell value for display purposes
		 * 
		 * @return "." for EMPTY, "0" for ZERO, "1" for ONE
		 */
		@Override
		public String toString() {
			return switch (this) {
				case EMPTY -> ".";
				case ZERO -> "0";
				case ONE -> "1";
			};
		}

		/**
		 * Converts an integer value to the corresponding CellValue enum
		 * 
		 * @param value The integer value to convert
		 * @return The corresponding CellValue
		 * @throws IllegalArgumentException if the value is not -1, 0, or 1
		 */
		public static CellValue fromInt(int value) {
			return switch (value) {
				case -1 -> EMPTY;
				case 0 -> ZERO;
				case 1 -> ONE;
				default -> throw new IllegalArgumentException("Invalid value: " + value);
			};
		}
	}

	/**
	 * Creates a new binary puzzle with the given size
	 * 
	 * @param size The size of the puzzle (must be even and >= 4)
	 * @throws IllegalArgumentException if the size of the puzzle is not even or
	 *                                  less than 4
	 */
	public BinaryPuzzle(int size) {
		if (size < 4 || size % 2 != 0) {
			throw new IllegalArgumentException("Size must be even and at least 4");
		}

		this.size = size;
		this.grid = new CellValue[size][size];

		for (int row = 0; row < size; row++) {
			for (int col = 0; col < size; col++) {
				grid[row][col] = CellValue.EMPTY;
			}
		}
	}

	/**
	 * Creates a copy of another binary puzzle
	 * 
	 * @param other The binary puzzle to copy
	 */
	public BinaryPuzzle(BinaryPuzzle other) {
		this.size = other.size;
		this.grid = new CellValue[size][size];
		for (int row = 0; row < size; row++) {
			for (int col = 0; col < size; col++) {
				this.grid[row][col] = other.grid[row][col];
			}
		}
	}

	/**
	 * Gets the size of the puzzle
	 * 
	 * @return The size of the puzzle (number of rows and columns)
	 */
	public int getSize() {
		return size;
	}

	/**
	 * Gets a copy of the entire grid as CellValue array
	 * 
	 * @return A deep copy of the puzzle grid
	 */
	public CellValue[][] getGrid() {
		CellValue[][] copy = new CellValue[size][size];
		for (int row = 0; row < size; row++) {
			for (int col = 0; col < size; col++) {
				copy[row][col] = grid[row][col];
			}
		}

		return copy;
	}

	/**
	 * Gets a copy of the entire grid as integer array
	 * 
	 * @return A deep copy of the puzzle grid with integer values (-1, 0, 1)
	 */
	public int[][] getIntGrid() {
		int[][] copy = new int[size][size];
		for (int row = 0; row < size; row++) {
			for (int col = 0; col < size; col++) {
				copy[row][col] = grid[row][col].getValue();
			}
		}

		return copy;
	}

	/**
	 * Retrieves the value at the specified position
	 * 
	 * @param row The row index (0-based)
	 * @param col The column index (0-based)
	 * @return The cell value at the specific position
	 * @throws IndexOutOfBoundsException if the row or column is out of bounds
	 */
	public CellValue getValue(int row, int col) {
		if (row < 0 || row >= size || col < 0 || col >= size) {
			throw new IndexOutOfBoundsException("Invalid position: (" + row + ", " + col + ")");
		}
		return grid[row][col];
	}

	/**
	 * Gets the integer value at the specified position
	 * 
	 * @param row The row index (0-based)
	 * @param col The column index (0-based)
	 * @return The integer value at the specified position (-1, 0, or 1)
	 * @throws IndexOutOfBoundsException if the row or column is out of bounds
	 */
	public int getIntValue(int row, int col) {
		return getValue(row, col).getValue();
	}

	/**
	 * Sets the value at the specified position
	 * 
	 * @param row   The row index (0-based)
	 * @param col   The column index (0-based)
	 * @param value The cell value to set
	 * @throws IndexOutOfBoundsException if the row or column is out of bounds
	 * @throws IllegalArgumentException  if the value is null
	 */
	public void setValue(int row, int col, CellValue value) {
		if (row < 0 || row >= size || col < 0 || col >= size) {
			throw new IndexOutOfBoundsException("Invalid position: (" + row + ", " + col + ")");
		}
		if (value == null) {
			throw new IllegalArgumentException("Value cannot be null");
		}
		grid[row][col] = value;
	}

	/**
	 * Sets the value at the specified position
	 * 
	 * @param row   The row index (0-based)
	 * @param col   The column index (0-based)
	 * @param value The integer value to set (-1 for EMPTY, 0 for ZERO, 1 for ONE)
	 * @throws IndexOutOfBoundsException if the row or column is out of bounds
	 * @throws IllegalArgumentException  if the value is not -1, 0, or 1
	 */
	public void setValue(int row, int col, int value) {
		setValue(row, col, CellValue.fromInt(value));
	}

	/**
	 * Clears the cell at the specified position (sets to EMPTY)
	 * 
	 * @param row The row index (0-based)
	 * @param col The column index (0-based)
	 * @throws IndexOutOfBoundsException if the row or column is out of bounds
	 */
	public void clearCell(int row, int col) {
		setValue(row, col, CellValue.EMPTY);
	}

	/**
	 * Clears the entire puzzle (sets all cells to empty)
	 */
	public void clear() {
		for (int row = 0; row < size; row++) {
			for (int col = 0; col < size; col++) {
				grid[row][col] = CellValue.EMPTY;
			}
		}
	}

	/**
	 * Checks if the cell at the specified position is empty
	 * 
	 * @param row The row index (0-based)
	 * @param col The column index (0-based)
	 * @return true if the cell is empty, false otherwise
	 * @throws IndexOutOfBoundsException if the row or column is out of bounds
	 */
	public boolean isEmpty(int row, int col) {
		return getValue(row, col) == CellValue.EMPTY;
	}

	/**
	 * Checks if the puzzle is completely filled (no empty cells)
	 * 
	 * @return true if all cells are filled, false if any cell is empty
	 */
	public boolean isComplete() {
		for (int row = 0; row < size; row++) {
			for (int col = 0; col < size; col++) {
				if (grid[row][col] == CellValue.EMPTY) {
					return false;
				}
			}
		}

		return true;
	}

	/**
	 * Counts the number of empty cells
	 * 
	 * @return The number of empty cells in the puzzle
	 */
	public int getEmptyCellCount() {
		int count = 0;
		for (int row = 0; row < size; row++) {
			for (int col = 0; col < size; col++) {
				if (grid[row][col] == CellValue.EMPTY) {
					count++;
				}
			}
		}

		return count;
	}

	/**
	 * Creates a string representation of the puzzle with borders
	 * 
	 * @return A formatted string representation of the puzzle
	 */
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();

		// Top border
		sb.append("+");
		for (int col = 0; col < size; col++) {
			sb.append("-");
			if (col < size - 1)
				sb.append("-");
		}
		sb.append("+\n");

		// Grid rows
		for (int row = 0; row < size; row++) {
			sb.append("|");
			for (int col = 0; col < size; col++) {
				sb.append(grid[row][col].toString());
				if (col < size - 1)
					sb.append(" ");
			}
			sb.append("|\n");
		}

		// Bottom border
		sb.append("+");
		for (int col = 0; col < size; col++) {
			sb.append("-");
			if (col < size - 1)
				sb.append("-");
		}
		sb.append("+");

		return sb.toString();
	}

	/**
	 * Checks if two puzzles are equal (same size and same cell values)
	 * 
	 * @param obj The object to compare with
	 * @return true if the puzzles are equal, false otherwise
	 */
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null || getClass() != obj.getClass())
			return false;

		BinaryPuzzle other = (BinaryPuzzle) obj;
		if (size != other.size)
			return false;

		return Arrays.deepEquals(grid, other.grid);
	}

	/**
	 * Generates a hash code for the puzzle
	 * 
	 * @return The hash code based on the grid contents and size
	 */
	@Override
	public int hashCode() {
		return Arrays.deepHashCode(grid) + Objects.hash(size);
	}
}