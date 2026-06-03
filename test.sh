#!/bin/bash

# Find Maven
if command -v mvn &> /dev/null; then
    MVN_PATH="mvn"
elif [ -f "/Applications/IntelliJ IDEA.app/Contents/plugins/maven/lib/maven3/bin/mvn" ]; then
    MVN_PATH="/Applications/IntelliJ IDEA.app/Contents/plugins/maven/lib/maven3/bin/mvn"
elif [ -f "$HOME/Applications/IntelliJ IDEA.app/Contents/plugins/maven/lib/maven3/bin/mvn" ]; then
    MVN_PATH="$HOME/Applications/IntelliJ IDEA.app/Contents/plugins/maven/lib/maven3/bin/mvn"
elif [ -f "/Applications/IntelliJ IDEA Community Edition.app/Contents/plugins/maven/lib/maven3/bin/mvn" ]; then
    MVN_PATH="/Applications/IntelliJ IDEA Community Edition.app/Contents/plugins/maven/lib/maven3/bin/mvn"
elif [ -f "$HOME/Applications/IntelliJ IDEA Community Edition.app/Contents/plugins/maven/lib/maven3/bin/mvn" ]; then
    MVN_PATH="$HOME/Applications/IntelliJ IDEA Community Edition.app/Contents/plugins/maven/lib/maven3/bin/mvn"
else
    echo "Error: Maven (mvn) not found in PATH or IntelliJ installations."
    echo "Please install Maven or add it to your PATH."
    exit 1
fi

echo "Using Maven: $MVN_PATH"
"$MVN_PATH" clean test "-DargLine=-javaagent:$HOME/.m2/repository/org/jacoco/org.jacoco.agent/0.8.13/org.jacoco.agent-0.8.13-runtime.jar=destfile=target/jacoco.exec -Dnet.bytebuddy.experimental=true" "$@"
