#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/.."
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT
src=extensions/extension/src/main/java/dev/filmcraft/extension/neofilm
tests=tests/color-lab
javac -d "$classes" "$src"/{ColorLab,NeoFilmPrefs,FilmCraftConfig}.java \
    "$tests"/android/{content,graphics}/*.java "$tests"/*Test.java
for suite in ColorLabTest PrefsTest; do
    java -ea -cp "$classes" "dev.filmcraft.extension.neofilm.$suite"
done
