#!/bin/sh
set -eu

JAVA_BIN=""
if command -v java >/dev/null 2>&1; then
  JAVA_BIN="$(dirname "$(command -v java)")"
elif [ -d "$HOME/.vscode/extensions" ]; then
  VS_CODE_JAVA_DIR="$(find "$HOME/.vscode/extensions" -maxdepth 3 -type d -name 'redhat.java-*' 2>/dev/null | head -n 1)"
  if [ -n "$VS_CODE_JAVA_DIR" ]; then
    JRE_BIN="$(find "$VS_CODE_JAVA_DIR" -path '*/bin/java' -type f 2>/dev/null | head -n 1)"
    if [ -n "$JRE_BIN" ]; then
      JAVA_BIN="$(dirname "$JRE_BIN")"
    fi
  fi
fi

if [ -z "$JAVA_BIN" ]; then
  echo "Java JDK not found. Install OpenJDK 17 or ensure Java is on PATH."
  exit 1
fi

mkdir -p out
find src -name "*.java" > sources.txt
"$JAVA_BIN/javac" -d out @sources.txt
"$JAVA_BIN/java" -cp out app.Main
