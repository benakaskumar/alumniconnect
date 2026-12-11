#!/bin/sh
set -eu

if [ -f "dist/AlumniNetworkingSystem.jar" ]; then
    java -jar dist/AlumniNetworkingSystem.jar
else
    mkdir -p out
    find src -name "*.java" > sources.txt
    javac -encoding UTF-8 -d out @sources.txt
    java -cp out app.Main
fi

