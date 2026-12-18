#!/bin/bash
# Buduje launcher (Java 8+): kompiluje źródła, dołącza mody z ../pvphud-mod/dist i tworzy pvphud-launcher.jar
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir -p out/classes out/res/mods
javac --release 8 -encoding UTF-8 -d out/classes $(find src -name '*.java')
cp resources/* out/res/ 2>/dev/null || true
: > out/res/versions.txt
for p in $(ls ../pvphud-mod/versions/*.properties | sort -V); do
  mc=$(grep '^minecraft_version=' "$p" | cut -d= -f2)
  api=$(grep '^fabric_version=' "$p" | cut -d= -f2)
  jar=$(ls ../pvphud-mod/dist/pvphud-*+mc$mc.jar 2>/dev/null | head -1)
  [ -z "$jar" ] && { echo "brak moda dla $mc (uruchom ../pvphud-mod/build-all.sh)"; continue; }
  cp "$jar" out/res/mods/
  echo "$mc;$api;$(basename "$jar")" >> out/res/versions.txt
done
printf 'Main-Class: pl.pvphud.launcher.Main\n' > out/manifest.txt
jar cfm pvphud-launcher.jar out/manifest.txt -C out/classes . -C out/res .
echo "Gotowe: $(pwd)/pvphud-launcher.jar ($(wc -l < out/res/versions.txt) wersji)"
