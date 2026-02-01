package com.example.binarypuzzle;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Random;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

public class BinaryPuzzleApp {
	private static final int DEFAULT_SIZE = 10;
	private static final int MAX_SIZE = 18;
	private static final double RANDOM_EMPTY_RATIO_MIN = 0.0;
	private static final double RANDOM_EMPTY_RATIO_MAX = 0.9;

	private final BinaryPuzzleFactory factory = new BinaryPuzzleFactory();
	private final BinaryPuzzleSolver solver = new BinaryPuzzleSolver();
	private final Random random = new Random();

	private JFrame frame;
	private JPanel contentPanel;
	private JPanel controlPanel;

	private Action easyAction;
	private Action mediumAction;
	private Action hardAction;
	private Action randomAction;

	private int selectedSize = DEFAULT_SIZE;
	private BinaryPuzzle currentPuzzle;
	private String currentDifficultyLabel = "Easy";

	private enum Difficulty {
		EASY("Easy"),
		MEDIUM("Medium"),
		HARD("Hard"),
		RANDOM("Random");

		private final String label;

		Difficulty(String label) {
			this.label = label;
		}

		public String getLabel() {
			return label;
		}
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new BinaryPuzzleApp().createAndShowGui());
	}

	private void createAndShowGui() {
		initActions();

		frame = new JFrame("Binary Puzzle Factory");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setJMenuBar(createMenuBar());

		contentPanel = new JPanel(new BorderLayout());
		contentPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

		controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));

		frame.getContentPane().setLayout(new BorderLayout(12, 12));
		frame.getContentPane().add(contentPanel, BorderLayout.CENTER);
		frame.getContentPane().add(controlPanel, BorderLayout.SOUTH);

		showWelcome();

		frame.setMinimumSize(new Dimension(520, 520));
		frame.pack();
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
	}

	private void initActions() {
		easyAction = createDifficultyAction(Difficulty.EASY);
		mediumAction = createDifficultyAction(Difficulty.MEDIUM);
		hardAction = createDifficultyAction(Difficulty.HARD);
		randomAction = createDifficultyAction(Difficulty.RANDOM);
	}

	private Action createDifficultyAction(Difficulty difficulty) {
		return new AbstractAction(difficulty.getLabel()) {
			@Override
			public void actionPerformed(java.awt.event.ActionEvent e) {
				generatePuzzle(difficulty);
			}
		};
	}

	private JMenuBar createMenuBar() {
		JMenuBar menuBar = new JMenuBar();

		JMenu difficultyMenu = new JMenu("Difficulty");
		difficultyMenu.add(new JMenuItem(easyAction));
		difficultyMenu.add(new JMenuItem(mediumAction));
		difficultyMenu.add(new JMenuItem(hardAction));
		difficultyMenu.add(new JMenuItem(randomAction));

		JMenu sizeMenu = new JMenu("Size");
		javax.swing.ButtonGroup sizeGroup = new javax.swing.ButtonGroup();
		for (int size = 4; size <= MAX_SIZE; size += 2) {
			JRadioButtonMenuItem sizeItem = new JRadioButtonMenuItem(size + "x" + size);
			if (size == selectedSize) {
				sizeItem.setSelected(true);
			}
			int selected = size;
			sizeItem.addActionListener(e -> selectedSize = selected);
			sizeGroup.add(sizeItem);
			sizeMenu.add(sizeItem);
		}

		menuBar.add(difficultyMenu);
		menuBar.add(sizeMenu);

		return menuBar;
	}

	private void showWelcome() {
		JPanel welcomePanel = new JPanel();
		welcomePanel.setLayout(new BoxLayout(welcomePanel, BoxLayout.Y_AXIS));

		JLabel title = new JLabel("Welcome to the Binary Puzzle Factory!");
		title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
		title.setAlignmentX(Component.CENTER_ALIGNMENT);

		JPanel buttonRow = createDifficultyButtonRow();
		buttonRow.setAlignmentX(Component.CENTER_ALIGNMENT);

		welcomePanel.add(Box.createVerticalGlue());
		welcomePanel.add(title);
		welcomePanel.add(Box.createVerticalStrut(12));
		welcomePanel.add(buttonRow);
		welcomePanel.add(Box.createVerticalGlue());

		setContent(welcomePanel);
		controlPanel.removeAll();
		refreshLayout();
	}

	private void generatePuzzle(Difficulty difficulty) {
		currentDifficultyLabel = difficulty.getLabel();
		BinaryPuzzle puzzle;
		switch (difficulty) {
			case EASY -> puzzle = factory.generateEasyPuzzle(selectedSize);
			case MEDIUM -> puzzle = factory.generateMediumPuzzle(selectedSize);
			case HARD -> puzzle = factory.generateHardPuzzle(selectedSize);
			case RANDOM -> puzzle = factory.generatePuzzle(selectedSize, randomEmptyRatio());
			default -> throw new IllegalStateException("Unhandled difficulty: " + difficulty);
		}

		currentPuzzle = puzzle;

		if (puzzle.isComplete()) {
			showSolvedPuzzle(puzzle);
		} else {
			showPuzzle(puzzle);
		}
	}

	private double randomEmptyRatio() {
		double range = RANDOM_EMPTY_RATIO_MAX - RANDOM_EMPTY_RATIO_MIN;
		return RANDOM_EMPTY_RATIO_MIN + (random.nextDouble() * range);
	}

	private void showPuzzle(BinaryPuzzle puzzle) {
		JComponent panel = createPuzzleView(puzzle, "Puzzle (" + currentDifficultyLabel + ", " + puzzle.getSize() + "x"
				+ puzzle.getSize() + ")");
		setContent(panel);

		controlPanel.removeAll();
		JButton solveButton = new JButton("Solve Puzzle");
		solveButton.addActionListener(e -> solveCurrentPuzzle());
		controlPanel.add(solveButton);

		refreshLayout();
	}

	private void solveCurrentPuzzle() {
		if (currentPuzzle == null) {
			return;
		}

		BinaryPuzzle solved = new BinaryPuzzle(currentPuzzle);
		boolean solvedSuccessfully = solver.solve(solved);
		if (solvedSuccessfully) {
			showSolvedPuzzle(solved);
		} else {
			showPuzzle(solved);
		}
	}

	private void showSolvedPuzzle(BinaryPuzzle puzzle) {
		JComponent panel = createPuzzleView(puzzle,
				"Solved Puzzle (" + currentDifficultyLabel + ", " + puzzle.getSize() + "x" + puzzle.getSize() + ")");
		setContent(panel);

		controlPanel.removeAll();
		controlPanel.add(createGenerateAnotherButton());

		refreshLayout();
	}

	private JButton createGenerateAnotherButton() {
		JButton button = new JButton("Generate Another Puzzle");
		JPopupMenu popupMenu = new JPopupMenu();
		popupMenu.add(new JMenuItem(easyAction));
		popupMenu.add(new JMenuItem(mediumAction));
		popupMenu.add(new JMenuItem(hardAction));
		popupMenu.add(new JMenuItem(randomAction));

		button.addActionListener(e -> popupMenu.show(button, 0, button.getHeight()));
		return button;
	}

	private JPanel createDifficultyButtonRow() {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
		panel.add(new JButton(easyAction));
		panel.add(new JButton(mediumAction));
		panel.add(new JButton(hardAction));
		panel.add(new JButton(randomAction));
		return panel;
	}

	private JComponent createPuzzleView(BinaryPuzzle puzzle, String title) {
		JPanel container = new JPanel(new BorderLayout(12, 12));

		JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
		titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 18f));
		container.add(titleLabel, BorderLayout.NORTH);

		JPanel gridPanel = new JPanel(new GridLayout(puzzle.getSize(), puzzle.getSize(), 2, 2));
		gridPanel.setBackground(Color.DARK_GRAY);
		Font cellFont = new Font("Monospaced", Font.BOLD, 18);

		for (int row = 0; row < puzzle.getSize(); row++) {
			for (int col = 0; col < puzzle.getSize(); col++) {
				BinaryPuzzle.CellValue value = puzzle.getValue(row, col);
				JLabel cell = new JLabel(value == BinaryPuzzle.CellValue.EMPTY ? "." : value.toString(),
						SwingConstants.CENTER);
				cell.setFont(cellFont);
				cell.setOpaque(true);
				cell.setBackground(Color.WHITE);
				cell.setForeground(value == BinaryPuzzle.CellValue.EMPTY ? Color.GRAY : Color.BLACK);
				cell.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
				cell.setPreferredSize(new Dimension(32, 32));
				gridPanel.add(cell);
			}
		}

		JScrollPane scrollPane = new JScrollPane(gridPanel);
		scrollPane.setBorder(BorderFactory.createEmptyBorder());
		scrollPane.getVerticalScrollBar().setUnitIncrement(16);
		scrollPane.getHorizontalScrollBar().setUnitIncrement(16);

		container.add(scrollPane, BorderLayout.CENTER);

		return container;
	}

	private void setContent(JComponent component) {
		contentPanel.removeAll();
		contentPanel.add(component, BorderLayout.CENTER);
	}

	private void refreshLayout() {
		contentPanel.revalidate();
		contentPanel.repaint();
		controlPanel.revalidate();
		controlPanel.repaint();
		frame.pack();
	}
}
