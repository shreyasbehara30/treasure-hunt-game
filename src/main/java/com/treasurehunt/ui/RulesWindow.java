package com.treasurehunt.ui;

import javax.swing.*;
import java.awt.*;

public class RulesWindow extends JFrame {
    private final JFrame parentFrame;
    public RulesWindow(JFrame parentFrame) {
        this.parentFrame = parentFrame;
        setTitle("Treasure Hunt - Game Rules");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        setResizable(false);

        JTextArea rulesText = new JTextArea();
        rulesText.setEditable(false);
        rulesText.setWrapStyleWord(true);
        rulesText.setLineWrap(true);
        rulesText.setFont(new Font("Arial", Font.PLAIN, 14));
        rulesText.setMargin(new Insets(10, 10, 10, 10));
        
        String rules = """
            Welcome to Treasure Hunt!
            
            Game Rules:
            1. Navigate through the grid using arrow keys to find hidden treasures.
            2. Each level has one or more treasures to find.
            3. Follow the clues that appear - they tell you how close you are to a treasure.
            4. You have limited moves per level - use them wisely!
            5. Score points by:
               - Completing levels (Level × 100 points)
               - Using fewer moves (Remaining moves × 10 points)
            6. If you run out of moves, the game resets to level 1.
            7. Try to beat your high score!
            
            Controls:
            - ↑ Up Arrow: Move up
            - ↓ Down Arrow: Move down
            - ← Left Arrow: Move left
            - → Right Arrow: Move right
            
            Tips:
            - Plan your moves carefully
            - Pay attention to the clues
            - Try to find the most efficient path
            - Higher levels have more treasures and bigger grids
            """;
        
        rulesText.setText(rules);
        
        JScrollPane scrollPane = new JScrollPane(rulesText);
        add(scrollPane, BorderLayout.CENTER);
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> {
            dispose();
            parentFrame.requestFocus();
        });
        
        // Also handle window closing via X button
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                parentFrame.requestFocus();
            }
        });
        closeButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(closeButton);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        add(buttonPanel, BorderLayout.SOUTH);
        
        setSize(500, 600);
        setLocationRelativeTo(null);
    }
}
