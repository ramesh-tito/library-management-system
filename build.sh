#!/bin/sh
# Compile the console app and tests into ./out (the web package needs Spring, so Maven builds that part).
set -e
mkdir -p out
javac -d out $(find src -name "*.java" -not -path "*/web/*")
echo "Build OK"
