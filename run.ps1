$env:JAVA_HOME = "C:\Users\User\.jdks\openjdk-25"
$env:PATH = "$env:JAVA_HOME\bin;C:\Users\User\.maven\maven-3.9.15\bin;$env:PATH"

Write-Host "Java: $(java -version 2>&1 | Select-Object -First 1)"
Write-Host "Maven: $(mvn -version 2>&1 | Select-Object -First 1)"
Write-Host ""

Set-Location $PSScriptRoot
mvn clean javafx:run "-Djacoco.skip=true"
