# Treasure Hunt Game

A JavaFX-based grid treasure hunt game where players navigate through a 10x10 grid to find hidden treasure.

## Features

- 10x10 grid-based gameplay
- Player movement using directional buttons
- Clues indicating treasure direction
- Animated player movement
- Victory popup when treasure is found
- Automatic game reset after winning

## Requirements

- Java 17 or higher
- Maven
- JavaFX SDK

## Building and Running

1. Clone the repository
2. Navigate to the project directory
3. Build the project:
   ```
   mvn clean package
   ```
4. Run the game:
   ```
   mvn javafx:run
   ```

## How to Play

1. The player (blue square) starts at the top-left corner
2. Use the arrow buttons to move the player
3. Follow the clues shown above the grid
4. Find the hidden treasure
5. When you find the treasure, a victory message will appear
6. Click OK to start a new game

## Controls

- ↑: Move Up
- ↓: Move Down
- ←: Move Left
- →: Move Right
