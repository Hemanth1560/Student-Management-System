#!/bin/bash
cd "$(dirname "$0")"
mkdir -p bin
javac -d bin src/com/edutrack/models/*.java src/com/edutrack/data/*.java src/com/edutrack/utils/*.java src/com/edutrack/ui/*.java src/com/edutrack/App.java
echo "Compilation complete. Run with: java -cp bin com.edutrack.App"
