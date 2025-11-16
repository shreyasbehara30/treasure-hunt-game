package com.treasurehunt.model;

public class Player {
    private int x;
    private int y;
    private int gridSize;

    public Player(int gridSize) {
        this.gridSize = gridSize;
        reset();
    }

    public boolean move(int dx, int dy) {
        int newX = x + dx;
        int newY = y + dy;
        if (newX >= 0 && newX < gridSize && newY >= 0 && newY < gridSize) {
            x = newX;
            y = newY;
            return true;
        }
        return false;
    }

    public void reset() {
        x = 0;
        y = 0;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
