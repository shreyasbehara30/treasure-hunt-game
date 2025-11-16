@echo off
echo Creating directories...
mkdir target\classes 2>nul

echo Compiling...
dir /s /B src\main\java\com\treasurehunt\*.java > sources.txt
javac -d target\classes @sources.txt
del sources.txt

echo Copying resources...
mkdir target\classes\com\treasurehunt\ui 2>nul
copy src\main\resources\com\treasurehunt\ui\* target\classes\com\treasurehunt\ui\

echo Running the game...
java -cp target\classes com.treasurehunt.Main

pause
