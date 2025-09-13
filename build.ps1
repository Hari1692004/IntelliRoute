# Set the working directory
$workingDir = "d:\IntelliRoute AI-Powered Internal Support Ticket Router"

# Set environment variables
$env:MAVEN_OPTS = "-Xmx1024m"

# Change to the working directory
Set-Location -Path $workingDir

# Run Maven clean install
Write-Host "Starting Maven build..." -ForegroundColor Green
mvn clean install -DskipTests

# Check the result
if ($LASTEXITCODE -eq 0) {
    Write-Host "Build completed successfully!" -ForegroundColor Green
} else {
    Write-Host "Build failed with exit code: $LASTEXITCODE" -ForegroundColor Red
}

# Keep the window open
Write-Host "Press any key to continue..."
$null = $Host.UI.RawUI.ReadKey('NoEcho,IncludeKeyDown')
