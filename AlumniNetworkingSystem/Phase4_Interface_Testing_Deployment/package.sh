#!/bin/sh
set -eu

echo "[1/4] Compiling Java source files..."
mkdir -p out
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -d out @sources.txt

echo "[2/4] Preparing distribution directory..."
mkdir -p dist/data
cp -r data/* dist/data/ 2>/dev/null || true

echo "[3/4] Creating manifest and packaging executable JAR..."
cat << 'EOF' > dist/manifest.txt
Main-Class: app.Main
Class-Path: .
EOF

jar cfm dist/AlumniNetworkingSystem.jar dist/manifest.txt -C out .

echo "[4/4] Creating deployment launcher..."
cat << 'EOF' > dist/run-app.sh
#!/bin/sh
java -jar AlumniNetworkingSystem.jar
EOF
chmod +x dist/run-app.sh

echo "Build & Packaging Successful: dist/AlumniNetworkingSystem.jar"

