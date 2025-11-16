package com.treasurehunt.ui;

import com.treasurehunt.controller.GameController;
import com.treasurehunt.model.Grid;
import com.treasurehunt.model.Level;
import com.treasurehunt.model.Player;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

public class GameWindow extends JFrame {
    private static final Color BACKGROUND_COLOR = new Color(240, 240, 245);
    private static final Color GRID_COLOR = new Color(255, 255, 255);
    private static final Color PLAYER_COLOR = new Color(65, 105, 225);
    private static final Color TREASURE_COLOR = new Color(255, 215, 0);
    private static final Color HOT_COLOR = new Color(255, 69, 0);
    private static final Color WARM_COLOR = new Color(255, 140, 0);
    private static final Color COLD_COLOR = new Color(135, 206, 235);
    private static final Color FREEZING_COLOR = new Color(176, 224, 230);
    private static final Color GRID_LINE_COLOR = new Color(200, 200, 200);
    
    private final GameController gameController;
    private final JPanel gamePanel;
    private final JPanel infoPanel;
    private JLabel clueLabel;
    private JLabel levelLabel;
    private JLabel movesLabel;
    private JLabel scoreLabel;
    private JLabel highScoreLabel;
    private JButton[][] cells;
    private Grid grid;
    private Player player;
    private final Level level;
    
    private int moves;
    private int currentScore;
    private int highScore;
    private static final int MIN_CELL_SIZE = 40;
    private static final int MAX_CELL_SIZE = 60;
    private static final int GRID_PADDING = 10;
    private static final int CORNER_RADIUS = 15;
    private static final int GRID_LINE_WIDTH = 1;
    private int currentCellSize;
    private boolean isFullScreen = false;
    private GraphicsDevice device;
    private JButton fullScreenButton;

    public GameWindow(GameController gameController) {
        this.gameController = gameController;
        this.level = new Level();
        this.player = new Player(level.getGridSize());
        this.grid = new Grid(level.getGridSize(), level.getNumTreasures());
        this.cells = new JButton[level.getGridSize()][level.getGridSize()];
        this.moves = 0;
        this.currentScore = 0;
        this.highScore = 0;
        
        // Get the graphics device for full-screen mode
        device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();

        setTitle("Treasure Hunt");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBackground(BACKGROUND_COLOR);
        
        // Calculate appropriate cell size based on screen dimensions
        calculateCellSize();
        
        // Create main panel with custom background
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(BACKGROUND_COLOR);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Create info panel with modern styling
        infoPanel = createInfoPanel();
        mainPanel.add(infoPanel, BorderLayout.NORTH);
        
        // Create game panel with modern styling
        gamePanel = createGamePanel();
        mainPanel.add(gamePanel, BorderLayout.CENTER);
        
        add(mainPanel);
        setupKeyBindings();
        
        // Make window resizable
        setResizable(true);
        
        // Set minimum size to prevent window from becoming too small
        int minWidth = (level.getGridSize() * MIN_CELL_SIZE) + 100;
        int minHeight = (level.getGridSize() * MIN_CELL_SIZE) + 200;
        setMinimumSize(new Dimension(minWidth, minHeight));
        
        // Add component listener to handle window resizing
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                if (!isFullScreen) {
                    calculateCellSize();
                    recreateGrid();
                }
            }
        });
        
        pack();
        centerWindow();
    }

    private void calculateCellSize() {
        // Get screen dimensions
        Dimension screenSize;
        if (isFullScreen) {
            DisplayMode mode = device.getDisplayMode();
            screenSize = new Dimension(mode.getWidth(), mode.getHeight());
        } else {
            screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        }
        
        int screenWidth = screenSize.width;
        int screenHeight = screenSize.height;
        
        // Calculate available space (90% of screen size in full screen, 80% in windowed mode)
        double scaleFactor = isFullScreen ? 0.9 : 0.8;
        int availableWidth = (int) (screenWidth * scaleFactor);
        int availableHeight = (int) (screenHeight * scaleFactor);
        
        // Calculate cell size based on grid size and available space
        // Account for info panel height and padding
        int infoPanelHeight = isFullScreen ? 200 : 150;
        int widthBasedSize = (availableWidth - 100) / level.getGridSize();
        int heightBasedSize = (availableHeight - infoPanelHeight) / level.getGridSize();
        
        // Use the smaller of the two to ensure the grid fits
        currentCellSize = Math.min(widthBasedSize, heightBasedSize);
        
        // Clamp cell size between MIN_CELL_SIZE and MAX_CELL_SIZE
        currentCellSize = Math.min(Math.max(currentCellSize, MIN_CELL_SIZE), MAX_CELL_SIZE);
    }

    private void centerWindow() {
        // Get screen dimensions
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = screenSize.width;
        int screenHeight = screenSize.height;
        
        // Calculate window position
        int windowWidth = getWidth();
        int windowHeight = getHeight();
        int x = (screenWidth - windowWidth) / 2;
        int y = (screenHeight - windowHeight) / 2;
        
        // Set window location
        setLocation(x, y);
    }

    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 1, 0, 5)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(GRID_COLOR);
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), CORNER_RADIUS, CORNER_RADIUS));
            }
        };
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setOpaque(false);

        // Create styled labels
        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);
        Font valueFont = new Font("Segoe UI", Font.PLAIN, 16);
        
        levelLabel = createStyledLabel("Level: " + level.getCurrentLevel(), labelFont);
        clueLabel = createStyledLabel("Find the treasure!", valueFont);
        movesLabel = createStyledLabel("Moves: 0/" + level.getMaxMoves(), labelFont);
        scoreLabel = createStyledLabel("Score: 0", labelFont);
        highScoreLabel = createStyledLabel("High Score: 0", labelFont);
        
        panel.add(levelLabel);
        panel.add(clueLabel);
        panel.add(movesLabel);
        panel.add(scoreLabel);
        panel.add(highScoreLabel);
        
        // Add menu buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setOpaque(false);
        
        JButton rulesButton = createStyledButton("Rules");
        JButton restartButton = createStyledButton("Restart");
        JButton helpButton = createStyledButton("Help");
        fullScreenButton = createStyledButton("Full Screen");
        
        rulesButton.addActionListener(e -> showRules());
        restartButton.addActionListener(e -> restartGame());
        helpButton.addActionListener(e -> showHelp());
        fullScreenButton.addActionListener(e -> toggleFullScreen());
        
        buttonPanel.add(rulesButton);
        buttonPanel.add(restartButton);
        buttonPanel.add(helpButton);
        buttonPanel.add(fullScreenButton);
        
        panel.add(buttonPanel);
        return panel;
    }

    private JPanel createGamePanel() {
        // Create a container panel with GridBagLayout to center the game grid
        JPanel containerPanel = new JPanel(new GridBagLayout());
        containerPanel.setOpaque(false);
        
        // Create the actual game grid panel
        JPanel gridPanel = new JPanel(new GridLayout(grid.getGridSize(), grid.getGridSize(), GRID_LINE_WIDTH, GRID_LINE_WIDTH)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw background
                g2d.setColor(GRID_COLOR);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Draw grid lines
                g2d.setColor(GRID_LINE_COLOR);
                g2d.setStroke(new BasicStroke(GRID_LINE_WIDTH));
                
                // Draw vertical lines
                for (int i = 1; i < grid.getGridSize(); i++) {
                    int x = i * (currentCellSize + GRID_LINE_WIDTH);
                    g2d.drawLine(x, 0, x, getHeight());
                }
                
                // Draw horizontal lines
                for (int i = 1; i < grid.getGridSize(); i++) {
                    int y = i * (currentCellSize + GRID_LINE_WIDTH);
                    g2d.drawLine(0, y, getWidth(), y);
                }
            }
        };
        
        // Calculate the total size needed for the grid
        int totalSize = grid.getGridSize() * currentCellSize + (grid.getGridSize() - 1) * GRID_LINE_WIDTH;
        gridPanel.setPreferredSize(new Dimension(totalSize, totalSize));
        gridPanel.setBackground(GRID_COLOR);
        
        // Add cells to the grid
        cells = new JButton[grid.getGridSize()][grid.getGridSize()];
        for (int y = 0; y < grid.getGridSize(); y++) {
            for (int x = 0; x < grid.getGridSize(); x++) {
                JButton cell = createCellButton(x, y);
                cells[y][x] = cell;
                gridPanel.add(cell);
            }
        }
        
        // Add the grid panel to the container
        containerPanel.add(gridPanel);
        return containerPanel;
    }

    private JButton createCellButton(int x, int y) {
        JButton cell = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2d.setColor(getBackground().darker());
                } else {
                    g2d.setColor(getBackground());
                }
                
                // Draw cell background
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                if (player.getX() == x && player.getY() == y) {
                    g2d.setColor(PLAYER_COLOR);
                    int padding = 4;
                    g2d.fill(new RoundRectangle2D.Float(padding, padding, 
                        getWidth() - 2 * padding, getHeight() - 2 * padding, 
                        CORNER_RADIUS - padding, CORNER_RADIUS - padding));
                }
            }
        };
        
        // Set fixed size for the cell
        Dimension cellDimension = new Dimension(currentCellSize, currentCellSize);
        cell.setPreferredSize(cellDimension);
        cell.setMinimumSize(cellDimension);
        cell.setMaximumSize(cellDimension);
        
        cell.setBackground(GRID_COLOR);
        cell.setBorderPainted(false);
        cell.setFocusPainted(false);
        cell.setContentAreaFilled(false);
        cell.setOpaque(false);
        cell.setFocusable(false);
        
        // Add hover effect
        cell.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (cell.isEnabled()) {
                    cell.setBackground(GRID_COLOR.brighter());
                    cell.repaint();
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                if (cell.isEnabled()) {
                    cell.setBackground(GRID_COLOR);
                    cell.repaint();
                }
            }
            
            @Override
            public void mouseClicked(MouseEvent e) {
                requestFocusInWindow();
            }
        });
        
        return cell;
    }

    private JLabel createStyledLabel(String text, Font font) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(font);
        label.setForeground(new Color(51, 51, 51));
        return label;
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2d.setColor(PLAYER_COLOR.darker());
                } else if (getModel().isRollover()) {
                    g2d.setColor(PLAYER_COLOR.brighter());
                } else {
                    g2d.setColor(PLAYER_COLOR);
                }
                
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), CORNER_RADIUS, CORNER_RADIUS));
                
                g2d.setColor(Color.WHITE);
                FontMetrics fm = g2d.getFontMetrics();
                Rectangle2D r = fm.getStringBounds(getText(), g2d);
                int x = (getWidth() - (int) r.getWidth()) / 2;
                int y = (getHeight() - (int) r.getHeight()) / 2 + fm.getAscent();
                g2d.drawString(getText(), x, y);
            }
        };
        
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setPreferredSize(new Dimension(100, 35));
        
        return button;
    }

    private void setupKeyBindings() {
        // Add key listener for game controls
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_F11) {
                    toggleFullScreen();
                    return;
                }
                
                if (moves >= level.getMaxMoves()) {
                    handleGameOver();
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
                    updateGameState();
                }
            }
        });
    }

    private void updateGameState() {
        // Update player position with animation
        for (int y = 0; y < grid.getGridSize(); y++) {
            for (int x = 0; x < grid.getGridSize(); x++) {
                cells[y][x].repaint();
            }
        }
        
        // Update clue with color based on proximity
        String clue = grid.getClue(player.getX(), player.getY());
        clueLabel.setText(clue);
        
        if (clue.contains("hot")) {
            clueLabel.setForeground(HOT_COLOR);
        } else if (clue.contains("warm")) {
            clueLabel.setForeground(WARM_COLOR);
        } else if (clue.contains("cold")) {
            clueLabel.setForeground(COLD_COLOR);
        } else if (clue.contains("freezing")) {
            clueLabel.setForeground(FREEZING_COLOR);
        } else {
            clueLabel.setForeground(new Color(51, 51, 51));
        }
        
        checkWinCondition();
    }

    private void checkWinCondition() {
        if (grid.isTreasureFound(player.getX(), player.getY())) {
            // Play treasure found animation
            cells[player.getY()][player.getX()].setBackground(TREASURE_COLOR);
            cells[player.getY()][player.getX()].repaint();
            
            // Check if all treasures are found
            if (grid.allTreasuresFound()) {
                // Use SwingUtilities.invokeLater to ensure UI updates happen in the EDT
                SwingUtilities.invokeLater(() -> {
                    handleLevelComplete();
                });
            } else {
                // Reset moves for the next treasure
                moves = 0;
                movesLabel.setText("Moves: 0/" + level.getMaxMoves());
                updateGameState();
            }
        }
    }

    private void handleLevelComplete() {
        // Calculate score
        int levelBonus = level.getCurrentLevel() * 100;
        int moveBonus = (level.getMaxMoves() - moves) * 10;
        currentScore += levelBonus + moveBonus;
        
        if (currentScore > highScore) {
            highScore = currentScore;
            highScoreLabel.setText("High Score: " + highScore);
        }
        
        // Show level complete dialog
        JDialog dialog = new JDialog(this, "Level Complete!", true);
        dialog.setLayout(new BorderLayout(20, 20));
        
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        contentPanel.setBackground(GRID_COLOR);
        
        JLabel congratsLabel = new JLabel("Congratulations!", SwingConstants.CENTER);
        congratsLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        
        JLabel scoreLabel = new JLabel(String.format("""
            Level %d Complete!
            Level Bonus: %d points
            Move Bonus: %d points
            Total Score: %d points""",
            level.getCurrentLevel(), levelBonus, moveBonus, currentScore),
            SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        
        JButton nextButton = createStyledButton("Next Level");
        nextButton.addActionListener(e -> {
            dialog.dispose();
            level.incrementLevel();
            startNewLevel();
            requestFocusInWindow(); // Ensure window gets focus after dialog
        });
        
        contentPanel.add(congratsLabel, BorderLayout.NORTH);
        contentPanel.add(scoreLabel, BorderLayout.CENTER);
        contentPanel.add(nextButton, BorderLayout.SOUTH);
        
        dialog.add(contentPanel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void handleGameOver() {
        if (currentScore > highScore) {
            highScore = currentScore;
            highScoreLabel.setText("High Score: " + highScore);
        }
        
        JDialog dialog = new JDialog(this, "Game Over", true);
        dialog.setLayout(new BorderLayout(20, 20));
        
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        contentPanel.setBackground(GRID_COLOR);
        
        JLabel gameOverLabel = new JLabel("Game Over!", SwingConstants.CENTER);
        gameOverLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        
        JLabel scoreLabel = new JLabel(String.format("""
            Final Score: %d
            High Score: %d""",
            currentScore, highScore),
            SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        
        JButton restartButton = createStyledButton("Play Again");
        restartButton.addActionListener(e -> {
            dialog.dispose();
            restartGame();
        });
        
        contentPanel.add(gameOverLabel, BorderLayout.NORTH);
        contentPanel.add(scoreLabel, BorderLayout.CENTER);
        contentPanel.add(restartButton, BorderLayout.SOUTH);
        
        dialog.add(contentPanel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void startNewLevel() {
        // Update level label first
        levelLabel.setText("Level: " + level.getCurrentLevel());
        
        // Create new player and grid for the new level
        player = new Player(level.getGridSize());
        grid = new Grid(level.getGridSize(), level.getNumTreasures());
        
        // Reset moves for the new level
        moves = 0;
        movesLabel.setText("Moves: 0/" + level.getMaxMoves());
        
        if (!isFullScreen) {
            // Update minimum size for new grid in windowed mode
            int minWidth = (level.getGridSize() * MIN_CELL_SIZE) + 100;
            int minHeight = (level.getGridSize() * MIN_CELL_SIZE) + 200;
            setMinimumSize(new Dimension(minWidth, minHeight));
        }
        
        // Recreate the grid with new dimensions
        calculateCellSize();
        recreateGrid();
        
        if (!isFullScreen) {
            // Update window size and position in windowed mode
            pack();
            centerWindow();
        }
        
        // Update game state and ensure window has focus
        updateGameState();
        requestFocusInWindow();
    }

    private void restartGame() {
        level.reset();
        currentScore = 0;
        scoreLabel.setText("Score: 0");
        startNewLevel();
    }

    private void showRules() {
        new RulesWindow(this).setVisible(true);
    }

    private void showHelp() {
        JDialog dialog = new JDialog(this, "Help", true);
        dialog.setLayout(new BorderLayout(20, 20));
        
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        contentPanel.setBackground(GRID_COLOR);
        
        JTextArea helpText = new JTextArea("""
            How to Play:
            
            1. Use arrow keys to move the player (blue square)
            2. Find all treasures in each level
            3. Follow the clues:
               - Hot: Very close to treasure
               - Warm: Getting closer
               - Cold: Far from treasure
               - Freezing: Very far from treasure
            4. Complete levels to earn points:
               - Level completion bonus
               - Bonus for remaining moves
            5. Try to beat your high score!
            
            Tips:
            - Plan your moves carefully
            - Pay attention to the clues
            - Higher levels have more treasures
            - Don't run out of moves!""");
        
        helpText.setEditable(false);
        helpText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        helpText.setBackground(GRID_COLOR);
        
        JScrollPane scrollPane = new JScrollPane(helpText);
        scrollPane.setBorder(null);
        
        JButton closeButton = createStyledButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());
        
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(closeButton, BorderLayout.SOUTH);
        
        dialog.add(contentPanel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void recreateGrid() {
        // Clear existing grid
        gamePanel.removeAll();
        
        // Create new grid panel
        JPanel newGamePanel = createGamePanel();
        gamePanel.add(newGamePanel);
        
        // Force layout update
        gamePanel.revalidate();
        gamePanel.repaint();
        
        // Ensure the window has focus for keyboard input
        requestFocusInWindow();
    }

    private void toggleFullScreen() {
        if (!isFullScreen) {
            // Enter full-screen mode
            dispose(); // Hide the window
            setUndecorated(true); // Remove window decorations
            if (device.isFullScreenSupported()) {
                device.setFullScreenWindow(this);
            }
            isFullScreen = true;
            fullScreenButton.setText("Exit Full Screen");
            
            // Calculate new cell size for full screen
            calculateCellSize();
            recreateGrid();
        } else {
            // Exit full-screen mode
            if (device.isFullScreenSupported()) {
                device.setFullScreenWindow(null);
            }
            setUndecorated(false); // Restore window decorations
            isFullScreen = false;
            fullScreenButton.setText("Full Screen");
            
            // Calculate new cell size for windowed mode
            calculateCellSize();
            recreateGrid();
        }
        
        setVisible(true); // Show the window
        requestFocusInWindow();
    }
} 