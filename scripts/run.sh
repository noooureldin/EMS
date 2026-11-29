#!/usr/bin/env bash
set -e
mkdir -p out
javac --release 11 -d out $(find src -name "*.java")
java -cp out ems.gui.Main
