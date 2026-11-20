#!/usr/bin/env bash
set -e

rm -rf out
mkdir -p out
javac -d out $(find src -name "*.java")

HARITA="${1:-harita.txt}"
KOMUTLAR="${2:-komutlar.txt}"

java -cp out engine.Main "$HARITA" "$KOMUTLAR" ${3:+"$3"}
