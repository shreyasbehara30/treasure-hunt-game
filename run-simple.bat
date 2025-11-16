@echo off
echo Make sure you have extracted the JavaFX SDK to this directory!

set PATH_TO_FX=javafx-sdk-17.0.9\lib

echo Compiling...
javac --module-path "%PATH_TO_FX%" --add-modules javafx.controls,javafx.fxml -d target/classes src/main/java/com/treasurehunt/Main.java src/main/java/com/treasurehunt/controller/GameController.java src/main/java/com/treasurehunt/model/Grid.java src/main/java/com/treasurehunt/model/Player.java

echo Copying resources...
mkdir target\classes\com\treasurehunt\ui 2>nul
copy src\main\resources\com\treasurehunt\ui\* target\classes\com\treasurehunt\ui\

echo Running the game...
java --module-path "%PATH_TO_FX%" --add-modules javafx.controls,javafx.fxml -cp target/classes com.treasurehunt.Main

pause
