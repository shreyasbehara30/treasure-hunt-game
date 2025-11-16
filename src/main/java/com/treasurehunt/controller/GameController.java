package com.treasurehunt.controller;

import com.treasurehunt.model.Grid;
import com.treasurehunt.model.Level;
import com.treasurehunt.model.Player;
import com.treasurehunt.ui.GameWindow;
import com.treasurehunt.ui.RulesWindow;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class GameController {
    private GameWindow gameWindow;
    private JFrame frame;
    private JPanel gamePanel;
    private JLabel clueLabel, levelLabel, movesLabel, scoreLabel, highScoreLabel;
    private JButton[][] cells;
    private Grid grid;
    private Player player;
    private Level level;
    private int moves;
    private int currentScore;
    private int highScore;

    private static final int CELL_SIZE = 40;
    private static final Color PLAYER_COLOR = new Color(74, 144, 226);
    private static final Color EMPTY_COLOR = new Color(211, 211, 211);

    public GameController() {
        level = new Level();
        player = new Player(level.getGridSize());
        grid = new Grid(level.getGridSize(), level.getNumTreasures());
        cells = new JButton[level.getGridSize()][level.getGridSize()];
        moves = 0;
        currentScore = 0;
        highScore = 0;

        SwingUtilities.invokeLater(() -> {
            gameWindow = new GameWindow(this);
            gameWindow.setVisible(true);
        });
    }

    private void initializeUI() {
        frame = new JFrame("Treasure Hunt - Level " + level.getCurrentLevel());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.setResizable(false);

        // Top panel for game info
        JPanel topPanel = new JPanel(new GridLayout(6, 1));
        clueLabel = new JLabel("Clue will appear here", SwingConstants.CENTER);
        levelLabel = new JLabel("Level: " + level.getCurrentLevel(), SwingConstants.CENTER);
        movesLabel = new JLabel("Moves: 0/" + level.getMaxMoves(), SwingConstants.CENTER);
        scoreLabel = new JLabel("Score: " + currentScore, SwingConstants.CENTER);
        highScoreLabel = new JLabel("High Score: " + highScore, SwingConstants.CENTER);
        
        clueLabel.setFont(new Font("Arial", Font.BOLD, 16));
        levelLabel.setFont(new Font("Arial", Font.BOLD, 14));
        movesLabel.setFont(new Font("Arial", Font.BOLD, 14));
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 14));
        highScoreLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        topPanel.add(levelLabel);
        topPanel.add(clueLabel);
        topPanel.add(movesLabel);
        topPanel.add(scoreLabel);
        topPanel.add(highScoreLabel);
        // Add Rules button
        JButton rulesButton = new JButton("Rules");
        rulesButton.setFont(new Font("Arial", Font.BOLD, 14));
        rulesButton.addActionListener(e -> {
            RulesWindow rulesWindow = new RulesWindow(frame);
            rulesWindow.setVisible(true);
        });
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(rulesButton);
        topPanel.add(buttonPanel);
        
        frame.add(topPanel, BorderLayout.NORTH);

        gamePanel = new JPanel(new GridLayout(grid.getGridSize(), grid.getGridSize(), 2, 2));
        for (int y = 0; y < grid.getGridSize(); y++) {
            for (int x = 0; x < grid.getGridSize(); x++) {
                JButton cell = new JButton();
                cell.setEnabled(false);
                cell.setPreferredSize(new Dimension(CELL_SIZE, CELL_SIZE));
                cell.setBackground(EMPTY_COLOR);
                cell.setBorder(BorderFactory.createLineBorder(Color.BLACK));
                cells[y][x] = cell;
                gamePanel.add(cell);
            }
        }

        frame.add(gamePanel, BorderLayout.CENTER);

        frame.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (moves >= level.getMaxMoves()) {
                    if (currentScore > highScore) {
                        highScore = currentScore;
                        highScoreLabel.setText("High Score: " + highScore);
                    }
                    JOptionPane.showMessageDialog(frame, "Out of moves! Game Over\nFinal Score: " + currentScore + "\nHigh Score: " + highScore, "Game Over", JOptionPane.WARNING_MESSAGE);
                    // Reset to first level
                    level.reset();
                    frame.setTitle("Treasure Hunt - Level " + level.getCurrentLevel());
                    levelLabel.setText("Level: " + level.getCurrentLevel());
                    currentScore = 0;
                    scoreLabel.setText("Score: " + currentScore);
                    player = new Player(level.getGridSize());
                    grid = new Grid(level.getGridSize(), level.getNumTreasures());
                    moves = 0;
                    movesLabel.setText("Moves: " + moves + "/" + level.getMaxMoves());
                    recreateGrid();
                    return;
                }

                boolean moved = false;
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP -> moved = player.move(0, -1);
                    case KeyEvent.VK_DOWN -> moved = player.move(0, 1);
                    case KeyEvent.VK_LEFT -> moved = player.move(-1, 0);
                    case KeyEvent.VK_RIGHT -> moved = player.move(1, 0);
                }
                
                if (moved) {
                    moves++;
                    movesLabel.setText("Moves: " + moves + "/" + level.getMaxMoves());
                    updatePlayerPosition();
                }
            }
        });

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        frame.setFocusable(true);
        frame.requestFocusInWindow();
    }

    private void updatePlayerPosition() {
        for (int y = 0; y < grid.getGridSize(); y++) {
            for (int x = 0; x < grid.getGridSize(); x++) {
                cells[y][x].setBackground((player.getX() == x && player.getY() == y) ? PLAYER_COLOR : EMPTY_COLOR);
            }
        }
        updateClue();
        checkWinCondition();
    }

    private void updateClue() {
        clueLabel.setText(grid.getClue(player.getX(), player.getY()));
    }

    private void checkWinCondition() {
        if (grid.isTreasureFound(player.getX(), player.getY())) {
            if (grid.allTreasuresFound()) {
                // Show congratulations dialog with ASCII art
                try {
                    String congratsMessage = new String(getClass().getResourceAsStream("/images/congratulations.txt").readAllBytes());
                    JTextArea textArea = new JTextArea(congratsMessage);
                    textArea.setEditable(false);
                    textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
                    
                    JOptionPane.showMessageDialog(frame, textArea, 
                        "Level " + level.getCurrentLevel() + " Complete!", 
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    // Advance to next level
                    level.incrementLevel();
                    frame.setTitle("Treasure Hunt - Level " + level.getCurrentLevel());
                    levelLabel.setText("Level: " + level.getCurrentLevel());
                    
                    // Update score and reset for next level
                    int levelBonus = level.getCurrentLevel() * 100;
                    int moveBonus = (level.getMaxMoves() - moves) * 10;
                    currentScore += levelBonus + moveBonus;
                    scoreLabel.setText("Score: " + currentScore);
                    
                    if (currentScore > highScore) {
                        highScore = currentScore;
                        highScoreLabel.setText("High Score: " + highScore);
                    }
                    
                    player = new Player(level.getGridSize());
                    grid = new Grid(level.getGridSize(), level.getNumTreasures());
                    recreateGrid();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            moves = 0;
            movesLabel.setText("Moves: " + moves + "/" + level.getMaxMoves());
            updatePlayerPosition();
        }
    }

    private void recreateGrid() {
        gamePanel.removeAll();
        cells = new JButton[grid.getGridSize()][grid.getGridSize()];
        gamePanel.setLayout(new GridLayout(grid.getGridSize(), grid.getGridSize(), 2, 2));
        
        for (int y = 0; y < grid.getGridSize(); y++) {
            for (int x = 0; x < grid.getGridSize(); x++) {
                JButton cell = new JButton();
                cell.setEnabled(false);
                cell.setPreferredSize(new Dimension(CELL_SIZE, CELL_SIZE));
                cell.setBackground(EMPTY_COLOR);
                cell.setBorder(BorderFactory.createLineBorder(Color.BLACK));
                cells[y][x] = cell;
                gamePanel.add(cell);
            }
        }
        frame.pack();
        frame.setLocationRelativeTo(null);
        updatePlayerPosition();
    }
}
