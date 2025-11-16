@echo off
setlocal

echo Checking for JavaFX SDK...
if not exist "javafx-sdk-17.0.9" (
    echo Downloading JavaFX SDK...
    curl -L -o openjfx-17.0.9_windows-x64_bin-sdk.zip "https://download2.gluonhq.com/openjfx/17.0.9/openjfx-17.0.9_windows-x64_bin-sdk.zip"
    echo Extracting JavaFX SDK...
    tar -xf openjfx-17.0.9_windows-x64_bin-sdk.zip
    del openjfx-17.0.9_windows-x64_bin-sdk.zip
)

set PATH_TO_FX=javafx-sdk-17.0.9\lib

echo Creating directories...
mkdir target\classes 2>nul

echo Compiling...
dir /s /B "src\main\java\com\treasurehunt\*.java" > sources.txt
javac --module-path "%PATH_TO_FX%" --add-modules javafx.controls,javafx.fxml -d target\classes @sources.txt
del sources.txt

echo Copying resources...
mkdir target\classes\com\treasurehunt\ui 2>nul
copy "src\main\resources\com\treasurehunt\ui\*" "target\classes\com\treasurehunt\ui\"

echo Running the game...
java --module-path "%PATH_TO_FX%" --add-modules javafx.controls,javafx.fxml -cp target\classes com.treasurehunt.Main

pause
