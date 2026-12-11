#!/bin/sh
# Usage: ./run.sh [test]    default starts the website at http://localhost:8080
mkdir -p out && find src -name "*.java" > sources.txt && javac -encoding UTF-8 -d out @sources.txt || exit 1
if [ "$1" = "test" ]; then java -cp out app.TestRunner; else java -cp out app.Main 8080; fi
