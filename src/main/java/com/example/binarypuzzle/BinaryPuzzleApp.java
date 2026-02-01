package com.example.binarypuzzle;

public class BinaryPuzzleApp {
	public static void main(String[] args) {
		// Create a 6x6 binary puzzle
		BinaryPuzzle puzzle = new BinaryPuzzle(6);

		System.out.println("Empty 6x6 Binary Puzzle:");
		System.out.println(puzzle);

		// Create a partially filled puzzle with a typical pattern
		puzzle.setValue(0, 0, BinaryPuzzle.CellValue.ONE);
		puzzle.setValue(0, 2, BinaryPuzzle.CellValue.ZERO);
		puzzle.setValue(0, 4, BinaryPuzzle.CellValue.ONE);

		puzzle.setValue(1, 1, BinaryPuzzle.CellValue.ZERO);
		puzzle.setValue(1, 3, BinaryPuzzle.CellValue.ONE);
		puzzle.setValue(1, 5, BinaryPuzzle.CellValue.ZERO);

		puzzle.setValue(2, 0, BinaryPuzzle.CellValue.ZERO);
		puzzle.setValue(2, 2, BinaryPuzzle.CellValue.ONE);
		puzzle.setValue(2, 4, BinaryPuzzle.CellValue.ZERO);

		puzzle.setValue(3, 1, BinaryPuzzle.CellValue.ONE);
		puzzle.setValue(3, 3, BinaryPuzzle.CellValue.ZERO);
		puzzle.setValue(3, 5, BinaryPuzzle.CellValue.ONE);

		puzzle.setValue(4, 0, BinaryPuzzle.CellValue.ONE);
		puzzle.setValue(4, 2, BinaryPuzzle.CellValue.ZERO);
		puzzle.setValue(4, 4, BinaryPuzzle.CellValue.ONE);

		puzzle.setValue(5, 1, BinaryPuzzle.CellValue.ZERO);
		puzzle.setValue(5, 3, BinaryPuzzle.CellValue.ONE);
		puzzle.setValue(5, 5, BinaryPuzzle.CellValue.ZERO);

		System.out.println("\nPartially filled 6x6 Binary Puzzle:");
		System.out.println(puzzle);

		// Test with int values too
		System.out.println("\nTesting int setValue method:");
		puzzle.setValue(0, 1, 0); // Using int
		puzzle.setValue(1, 0, 1); // Using int
		System.out.println(puzzle);

		// Show puzzle info
		System.out.println("\nPuzzle Info:");
		System.out.println("Size: " + puzzle.getSize());
		System.out.println("Empty cells: " + puzzle.getEmptyCellCount());
		System.out.println("Is complete: " + puzzle.isComplete());

		// Create a complete puzzle
		BinaryPuzzle completePuzzle = new BinaryPuzzle(4);
		// Fill a simple 4x4 pattern
		int[][] pattern = {
				{ 1, 0, 1, 0 },
				{ 0, 1, 0, 1 },
				{ 1, 0, 1, 0 },
				{ 0, 1, 0, 1 }
		};

		for (int i = 0; i < 4; i++) {
			for (int j = 0; j < 4; j++) {
				completePuzzle.setValue(i, j, pattern[i][j]);
			}
		}

		System.out.println("\nComplete 4x4 Binary Puzzle:");
		System.out.println(completePuzzle);
		System.out.println("Is complete: " + completePuzzle.isComplete());

		BinaryPuzzleSolver solver = new BinaryPuzzleSolver();
		System.out.println("Is valid: " + solver.isValidState(completePuzzle));

		System.out.println("\nNow generating a puzzle...");
		BinaryPuzzle generatedPuzzle = new BinaryPuzzleFactory().generateMediumPuzzle(6);

		System.out.println(generatedPuzzle);

		System.out.println("\nSolved puzzle");

		solver.solve(generatedPuzzle);

		System.out.println(generatedPuzzle);
	}
}