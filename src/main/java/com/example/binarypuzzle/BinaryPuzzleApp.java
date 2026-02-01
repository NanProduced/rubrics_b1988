package com.example.binarypuzzle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

public class BinaryPuzzleApp extends JFrame {
	private static final int DEFAULT_SIZE = 10;
	private int currentSize = DEFAULT_SIZE;
	private BinaryPuzzle currentPuzzle;
	private BinaryPuzzle solvedPuzzle;
	private BinaryPuzzleFactory factory;
	private BinaryPuzzleSolver solver;
	private Random random;
	private JTextArea puzzleDisplay;
	private JPanel mainPanel;
	private CardLayout cardLayout;

	public enum Difficulty {
		EASY(0.3), MEDIUM(0.5), HARD(0.7), RANDOM(-1);

		private final double emptyRatio;

		Difficulty(double emptyRatio) {
			this.emptyRatio = emptyRatio;
		}

		public double getEmptyRatio() {
			return emptyRatio;
		}

		public double getActualRatio(Random random) {
			if (this == RANDOM) {
				return 0.1 + (0.8 * random.nextDouble());
			}
			return emptyRatio;
		}
	}

	public BinaryPuzzleApp() {
		this.factory = new BinaryPuzzleFactory();
		this.solver = new BinaryPuzzleSolver();
		this.random = new Random();
		initializeUI();
	}

	private void initializeUI() {
		setTitle("Binary Puzzle Factory");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(800, 600);

		JMenuBar menuBar = createMenuBar();
		setJMenuBar(menuBar);

		cardLayout = new CardLayout();
		mainPanel = new JPanel(cardLayout);

		JPanel welcomePanel = createWelcomePanel();
		JPanel puzzlePanel = createPuzzlePanel();

		mainPanel.add(welcomePanel, "welcome");
		mainPanel.add(puzzlePanel, "puzzle");

		add(mainPanel);
		setLocationRelativeTo(null);
	}

	private JMenuBar createMenuBar() {
		JMenuBar menuBar = new JMenuBar();

		JMenu difficultyMenu = new JMenu("Difficulty");
		JMenuItem easyItem = new JMenuItem("Easy");
		JMenuItem mediumItem = new JMenuItem("Medium");
		JMenuItem hardItem = new JMenuItem("Hard");
		JMenuItem randomItem = new JMenuItem("Random");

		easyItem.addActionListener(e -> generatePuzzle(Difficulty.EASY));
		mediumItem.addActionListener(e -> generatePuzzle(Difficulty.MEDIUM));
		hardItem.addActionListener(e -> generatePuzzle(Difficulty.HARD));
		randomItem.addActionListener(e -> generatePuzzle(Difficulty.RANDOM));

		difficultyMenu.add(easyItem);
		difficultyMenu.add(mediumItem);
		difficultyMenu.add(hardItem);
		difficultyMenu.add(randomItem);

		JMenu sizeMenu = new JMenu("Size");
		for (int size = 4; size <= 18; size += 2) {
			JMenuItem sizeItem = new JMenuItem(size + "x" + size);
			final int finalSize = size;
			sizeItem.addActionListener(e -> {
				currentSize = finalSize;
				JOptionPane.showMessageDialog(this, "Puzzle size set to " + finalSize + "x" + finalSize);
			});
			sizeMenu.add(sizeItem);
		}

		menuBar.add(difficultyMenu);
		menuBar.add(sizeMenu);

		return menuBar;
	}

	private JPanel createWelcomePanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

		JLabel welcomeLabel = new JLabel("Welcome to the Binary Puzzle Factory!", SwingConstants.CENTER);
		welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
		panel.add(welcomeLabel, BorderLayout.NORTH);

		JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 10, 10));
		buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));

		JButton easyButton = new JButton("Easy Puzzle");
		JButton mediumButton = new JButton("Medium Puzzle");
		JButton hardButton = new JButton("Hard Puzzle");
		JButton randomButton = new JButton("Random Puzzle");

		easyButton.addActionListener(e -> generatePuzzle(Difficulty.EASY));
		mediumButton.addActionListener(e -> generatePuzzle(Difficulty.MEDIUM));
		hardButton.addActionListener(e -> generatePuzzle(Difficulty.HARD));
		randomButton.addActionListener(e -> generatePuzzle(Difficulty.RANDOM));

		buttonPanel.add(easyButton);
		buttonPanel.add(mediumButton);
		buttonPanel.add(hardButton);
		buttonPanel.add(randomButton);

		panel.add(buttonPanel, BorderLayout.CENTER);

		return panel;
	}

	private JPanel createPuzzlePanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		puzzleDisplay = new JTextArea();
		puzzleDisplay.setFont(new Font("Monospaced", Font.PLAIN, 14));
		puzzleDisplay.setEditable(false);
		JScrollPane scrollPane = new JScrollPane(puzzleDisplay);
		panel.add(scrollPane, BorderLayout.CENTER);

		JPanel buttonPanel = new JPanel(new FlowLayout());

		JButton solveButton = new JButton("Solve Puzzle");
		JButton generateButton = new JButton("Generate Another Puzzle");
		JButton backButton = new JButton("Back to Welcome");

		solveButton.addActionListener(e -> solvePuzzle());
		generateButton.addActionListener(e -> showGenerateDialog());
		backButton.addActionListener(e -> cardLayout.show(mainPanel, "welcome"));

		buttonPanel.add(solveButton);
		buttonPanel.add(generateButton);
		buttonPanel.add(backButton);

		panel.add(buttonPanel, BorderLayout.SOUTH);

		return panel;
	}

	private void generatePuzzle(Difficulty difficulty) {
		currentPuzzle = factory.generatePuzzle(currentSize, difficulty.getActualRatio(random));
		solvedPuzzle = new BinaryPuzzle(currentPuzzle);
		solver.solve(solvedPuzzle);

		if (currentPuzzle.isComplete()) {
			displaySolvedPuzzle();
		} else {
			displayPuzzle();
		}

		cardLayout.show(mainPanel, "puzzle");
	}

	private void displayPuzzle() {
		StringBuilder sb = new StringBuilder();
		sb.append("Puzzle Size: ").append(currentSize).append("x").append(currentSize).append("\n");
		sb.append("Empty Cells: ").append(currentPuzzle.getEmptyCellCount()).append("\n\n");
		sb.append(currentPuzzle.toString());
		puzzleDisplay.setText(sb.toString());
	}

	private void displaySolvedPuzzle() {
		StringBuilder sb = new StringBuilder();
		sb.append("Puzzle Size: ").append(currentSize).append("x").append(currentSize).append("\n");
		sb.append("This puzzle was already solved!\n\n");
		sb.append(solvedPuzzle.toString());
		puzzleDisplay.setText(sb.toString());
	}

	private void solvePuzzle() {
		if (solvedPuzzle != null) {
			StringBuilder sb = new StringBuilder();
			sb.append("Puzzle Size: ").append(currentSize).append("x").append(currentSize).append("\n");
			sb.append("Solved Puzzle:\n\n");
			sb.append(solvedPuzzle.toString());
			puzzleDisplay.setText(sb.toString());
		}
	}

	private void showGenerateDialog() {
		JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
		JLabel label = new JLabel("Select difficulty:");
		panel.add(label);

		JButton easyButton = new JButton("Easy");
		JButton mediumButton = new JButton("Medium");
		JButton hardButton = new JButton("Hard");
		JButton randomButton = new JButton("Random");

		easyButton.addActionListener(e -> {
			generatePuzzle(Difficulty.EASY);
			SwingUtilities.getWindowAncestor(panel).dispose();
		});
		mediumButton.addActionListener(e -> {
			generatePuzzle(Difficulty.MEDIUM);
			SwingUtilities.getWindowAncestor(panel).dispose();
		});
		hardButton.addActionListener(e -> {
			generatePuzzle(Difficulty.HARD);
			SwingUtilities.getWindowAncestor(panel).dispose();
		});
		randomButton.addActionListener(e -> {
			generatePuzzle(Difficulty.RANDOM);
			SwingUtilities.getWindowAncestor(panel).dispose();
		});

		panel.add(easyButton);
		panel.add(mediumButton);
		panel.add(hardButton);
		panel.add(randomButton);

		JOptionPane.showMessageDialog(this, panel, "Generate New Puzzle", JOptionPane.PLAIN_MESSAGE);
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			BinaryPuzzleApp app = new BinaryPuzzleApp();
			app.setVisible(true);
		});
	}
}
