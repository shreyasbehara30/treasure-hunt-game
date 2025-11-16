# Download JavaFX SDK if not present
if (-not (Test-Path "javafx-sdk-17.0.9")) {
    Write-Host "Downloading JavaFX SDK..."
    Invoke-WebRequest -Uri "https://download2.gluonhq.com/openjfx/17.0.9/openjfx-17.0.9_windows-x64_bin-sdk.zip" -OutFile "javafx-sdk.zip"
    Write-Host "Extracting JavaFX SDK..."
    Expand-Archive -Path "javafx-sdk.zip" -DestinationPath "."
    Remove-Item "javafx-sdk.zip"
}

$PATH_TO_FX = "javafx-sdk-17.0.9\lib"

# Create target directory
New-Item -ItemType Directory -Force -Path "target\classes" | Out-Null

# Compile
Write-Host "Compiling..."
$sourceFiles = Get-ChildItem -Path "src\main\java\com\treasurehunt" -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName
$sourceFiles | Out-File -FilePath "sources.txt"
javac --module-path "$PATH_TO_FX" --add-modules javafx.controls,javafx.fxml -d "target\classes" "@sources.txt"
Remove-Item "sources.txt"

# Copy resources
Write-Host "Copying resources..."
New-Item -ItemType Directory -Force -Path "target\classes\com\treasurehunt\ui" | Out-Null
Copy-Item "src\main\resources\com\treasurehunt\ui\*" -Destination "target\classes\com\treasurehunt\ui" -Force

# Run the game
Write-Host "Running the game..."
java --module-path "$PATH_TO_FX" --add-modules javafx.controls,javafx.fxml -cp "target\classes" com.treasurehunt.Main

Read-Host -Prompt "Press Enter to exit"
