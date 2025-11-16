package com.treasurehunt.model;

public class Level {
    private int currentLevel;
    private int gridSize;
    private int numTreasures;
    private int maxMoves;

    public Level() {
        this.currentLevel = 1;
        updateLevelParameters();
    }

    public void incrementLevel() {
        currentLevel++;
        updateLevelParameters();
    }

    private void updateLevelParameters() {
        // Adjust grid size and number of treasures based on level
        gridSize = Math.min(8 + currentLevel, 15); // Max grid size of 15x15
        numTreasures = Math.min(1 + (currentLevel / 2), 5); // Max 5 treasures
        maxMoves = 20 + (currentLevel * 5); // Increasing moves per level
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public int getGridSize() {
        return gridSize;
    }

    public int getNumTreasures() {
        return numTreasures;
    }

    public int getMaxMoves() {
        return maxMoves;
    }

    public void reset() {
        currentLevel = 1;
        updateLevelParameters();
    }
}
