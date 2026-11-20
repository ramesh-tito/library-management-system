#!/bin/sh
# Compile everything into ./out
set -e
mkdir -p out
javac -d out $(find src -name "*.java")
echo "Build OK"
