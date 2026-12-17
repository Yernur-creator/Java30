#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
mkdir -p out
if command -v javac >/dev/null 2>&1; then
  javac -encoding UTF-8 --release 17 -d out src/*.java tests/*.java
else
  java --module jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -source 17 -target 17 -d out src/*.java tests/*.java
fi
exec java -Dfile.encoding=UTF-8 -cp out WebServer "$@"
