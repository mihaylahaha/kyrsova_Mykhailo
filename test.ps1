$env:JAVA_HOME = "C:\Users\User\.jdks\openjdk-25"
$env:PATH = "$env:JAVA_HOME\bin;C:\Users\User\.maven\maven-3.9.15\bin;$env:PATH"

Set-Location $PSScriptRoot
mvn clean test "-DargLine=-javaagent:C:\Users\User\.m2\repository\org\jacoco\org.jacoco.agent\0.8.13\org.jacoco.agent-0.8.13-runtime.jar=destfile=target\jacoco.exec -Dnet.bytebuddy.experimental=true"
