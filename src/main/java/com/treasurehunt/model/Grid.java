package com.treasurehunt.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Grid {
    private int gridSize;
    private List<Point> treasures;
    private Random random;

    private static class Point {
        int x, y;
        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    public Grid(int size, int numTreasures) {
        this.gridSize = size;
        this.random = new Random();
        this.treasures = new ArrayList<>();
        placeTreasuresRandomly(numTreasures);
    }

    public int getGridSize() {
        return gridSize;
    }

    public void placeTreasuresRandomly(int numTreasures) {
        treasures.clear();
        while (treasures.size() < numTreasures) {
            int x = random.nextInt(gridSize);
            int y = random.nextInt(gridSize);
            boolean unique = true;
            for (Point p : treasures) {
                if (p.x == x && p.y == y) {
                    unique = false;
                    break;
                }
            }
            if (unique) {
                treasures.add(new Point(x, y));
            }
        }
    }

    public boolean isTreasureFound(int x, int y) {
        for (Point treasure : treasures) {
            if (treasure.x == x && treasure.y == y) {
                treasures.remove(treasure);
                return true;
            }
        }
        return false;
    }

    public boolean allTreasuresFound() {
        return treasures.isEmpty();
    }

    public String getClue(int x, int y) {
        int minDistance = Integer.MAX_VALUE;
        for (Point treasure : treasures) {
            int distance = Math.abs(x - treasure.x) + Math.abs(y - treasure.y);
            minDistance = Math.min(minDistance, distance);
        }
        
        if (minDistance > 6) return "You're freezing cold!";
        if (minDistance > 4) return "You're cold!";
        if (minDistance > 2) return "You're warm!";
        if (minDistance > 0) return "You're hot!";
        return "You found it!";
    }
}
