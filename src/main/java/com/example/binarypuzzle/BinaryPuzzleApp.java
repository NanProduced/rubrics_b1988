package com.example.binarypuzzle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Random;

public class BinaryPuzzleApp extends JFrame {
    private static final long serialVersionUID = 1L;
    
    private static final double EASY_EMPTY_RATIO = 0.3;
    private static final double MEDIUM_EMPTY_RATIO = 0.5;
    private static final double HARD_EMPTY_RATIO = 0.7;
    private static final int DEFAULT_SIZE = 10;
    
    private int currentSize = DEFAULT_SIZE;
    private BinaryPuzzle currentPuzzle;
    private BinaryPuzzle solvedPuzzle;
    private boolean isSolved = false;
    
    private JPanel cardPanel;
    private CardLayout cardLayout;
    private JPanel welcomePanel;
    private JPanel puzzlePanel;
    private JPanel buttonPanel;
    private JLabel puzzleLabel;
    private JButton solveButton;
    private JButton newPuzzleButton;
    
    public BinaryPuzzleApp() {
        setTitle("Binary Puzzle Factory");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        createMenuBar();
        createCardPanels();
        
        setContentPane(cardPanel);
        setVisible(true);
    }
    
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        JMenu difficultyMenu = new JMenu("Difficulty");
        JMenuItem easyItem = new JMenuItem("Easy");
        JMenuItem mediumItem = new JMenuItem("Medium");
        JMenuItem hardItem = new JMenuItem("Hard");
        JMenuItem randomItem = new JMenuItem("Random");
        
        easyItem.addActionListener(e -> generatePuzzleWithDifficulty(EASY_EMPTY_RATIO));
        mediumItem.addActionListener(e -> generatePuzzleWithDifficulty(MEDIUM_EMPTY_RATIO));
        hardItem.addActionListener(e -> generatePuzzleWithDifficulty(HARD_EMPTY_RATIO));
        randomItem.addActionListener(e -> generateRandomDifficultyPuzzle());
        
        difficultyMenu.add(easyItem);
        difficultyMenu.add(mediumItem);
        difficultyMenu.add(hardItem);
        difficultyMenu.add(randomItem);
        
        JMenu sizeMenu = new JMenu("Size");
        for (int size = 4; size <= 18; size += 2) {
            final int finalSize = size;
            JMenuItem sizeItem = new JMenuItem(String.valueOf(size));
            sizeItem.addActionListener(e -> {
                currentSize = finalSize;
                updateSizeMenuLabels();
                JOptionPane.showMessageDialog(this, "Puzzle size set to " + finalSize + "x" + finalSize + 
                    ". Next generated puzzle will use this size.");
            });
            if (size == DEFAULT_SIZE) {
                sizeItem.setText(size + " (default)");
            }
            sizeItem.setName("size_" + size);
            sizeMenu.add(sizeItem);
        }
        
        menuBar.add(difficultyMenu);
        menuBar.add(sizeMenu);
        setJMenuBar(menuBar);
    }
    
    private void updateSizeMenuLabels() {
        JMenuBar menuBar = getJMenuBar();
        if (menuBar != null) {
            JMenu sizeMenu = menuBar.getMenu(1);
            if (sizeMenu != null) {
                for (int i = 0; i < sizeMenu.getItemCount(); i++) {
                    JMenuItem item = sizeMenu.getItem(i);
                    if (item != null) {
                        String name = item.getName();
                        if (name != null && name.startsWith("size_")) {
                            int size = Integer.parseInt(name.substring(5));
                            if (size == currentSize) {
                                item.setText(size + " (current)");
                            } else {
                                item.setText(String.valueOf(size));
                            }
                        }
                    }
                }
            }
        }
    }
    
    private void createCardPanels() {
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        
        createWelcomePanel();
        createPuzzlePanel();
        
        cardPanel.add(welcomePanel, "welcome");
        cardPanel.add(puzzlePanel, "puzzle");
    }
    
    private void createWelcomePanel() {
        welcomePanel = new JPanel(new BorderLayout(20, 20));
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        
        JLabel titleLabel = new JLabel("Welcome to the Binary Puzzle Factory!", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 36));
        
        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(30, 100, 30, 100));
        
        JButton easyButton = new JButton("Generate Easy Puzzle");
        JButton mediumButton = new JButton("Generate Medium Puzzle");
        JButton hardButton = new JButton("Generate Hard Puzzle");
        JButton randomButton = new JButton("Generate Random Difficulty Puzzle");
        
        easyButton.setFont(new Font("SansSerif", Font.PLAIN, 18));
        mediumButton.setFont(new Font("SansSerif", Font.PLAIN, 18));
        hardButton.setFont(new Font("SansSerif", Font.PLAIN, 18));
        randomButton.setFont(new Font("SansSerif", Font.PLAIN, 18));
        
        easyButton.addActionListener(e -> generatePuzzleWithDifficulty(EASY_EMPTY_RATIO));
        mediumButton.addActionListener(e -> generatePuzzleWithDifficulty(MEDIUM_EMPTY_RATIO));
        hardButton.addActionListener(e -> generatePuzzleWithDifficulty(HARD_EMPTY_RATIO));
        randomButton.addActionListener(e -> generateRandomDifficultyPuzzle());
        
        buttonPanel.add(easyButton);
        buttonPanel.add(mediumButton);
        buttonPanel.add(hardButton);
        buttonPanel.add(randomButton);
        
        welcomePanel.add(titleLabel, BorderLayout.CENTER);
        welcomePanel.add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void createPuzzlePanel() {
        puzzlePanel = new JPanel(new BorderLayout(10, 10));
        puzzlePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        puzzleLabel = new JLabel("", SwingConstants.CENTER);
        puzzleLabel.setFont(new Font("Monospaced", Font.PLAIN, 14));
        
        JScrollPane scrollPane = new JScrollPane(puzzleLabel);
        scrollPane.setPreferredSize(new Dimension(600, 500));
        
        buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        solveButton = new JButton("Solve");
        solveButton.setFont(new Font("SansSerif", Font.PLAIN, 16));
        solveButton.addActionListener(e -> solvePuzzle());
        
        newPuzzleButton = new JButton("Generate New Puzzle");
        newPuzzleButton.setFont(new Font("SansSerif", Font.PLAIN, 16));
        newPuzzleButton.addActionListener(e -> showWelcomeScreen());
        
        buttonPanel.add(solveButton);
        buttonPanel.add(newPuzzleButton);
        
        puzzlePanel.add(scrollPane, BorderLayout.CENTER);
        puzzlePanel.add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void generatePuzzleWithDifficulty(double emptyRatio) {
        try {
            BinaryPuzzleFactory factory = new BinaryPuzzleFactory();
            currentPuzzle = factory.generatePuzzle(currentSize, emptyRatio);
            solvedPuzzle = new BinaryPuzzle(currentPuzzle);
            
            BinaryPuzzleSolver solver = new BinaryPuzzleSolver();
            solver.solve(solvedPuzzle);
            
            isSolved = currentPuzzle.isComplete();
            
            displayPuzzle();
            
            if (isSolved) {
                showSolvedState();
            } else {
                showUnsolvedState();
            }
            
            cardLayout.show(cardPanel, "puzzle");
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error generating puzzle: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void generateRandomDifficultyPuzzle() {
        Random random = new Random();
        double randomRatio = 0.3 + random.nextDouble() * 0.4;
        generatePuzzleWithDifficulty(randomRatio);
    }
    
    private void displayPuzzle() {
        BinaryPuzzle puzzleToDisplay = isSolved ? solvedPuzzle : currentPuzzle;
        String puzzleText = formatPuzzleForDisplay(puzzleToDisplay);
        puzzleLabel.setText("<html><pre>" + puzzleText + "</pre></html>");
    }
    
    private String formatPuzzleForDisplay(BinaryPuzzle puzzle) {
        StringBuilder sb = new StringBuilder();
        int size = puzzle.getSize();
        
        sb.append("<html><pre style='font-family: monospace; font-size: 14px;'>");
        sb.append("Puzzle (").append(size).append("x").append(size).append(")\n\n");
        
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                sb.append(puzzle.getValue(row, col).toString());
                if (col < size - 1) {
                    sb.append(" ");
                }
            }
            sb.append("\n");
        }
        
        sb.append("</pre></html>");
        return sb.toString();
    }
    
    private void solvePuzzle() {
        if (currentPuzzle != null && !isSolved) {
            isSolved = true;
            displayPuzzle();
            showSolvedState();
        }
    }
    
    private void showUnsolvedState() {
        solveButton.setVisible(true);
        newPuzzleButton.setVisible(true);
        puzzleLabel.setText(puzzleLabel.getText().replace("Solved!", ""));
    }
    
    private void showSolvedState() {
        solveButton.setVisible(false);
        newPuzzleButton.setVisible(true);
        String currentText = puzzleLabel.getText();
        if (!currentText.contains("Solved!")) {
            puzzleLabel.setText(currentText.replace("Puzzle", "Solved Puzzle"));
        }
    }
    
    private void showWelcomeScreen() {
        isSolved = false;
        currentPuzzle = null;
        solvedPuzzle = null;
        cardLayout.show(cardPanel, "welcome");
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new BinaryPuzzleApp();
        });
    }
}
