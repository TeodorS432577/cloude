#!/bin/bash
# Buduje launcher (Java 8+): kompiluje źródła, dołącza mody z ../pvphud-mod/dist i tworzy nonclient-launcher.jar
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir -p out/classes out/res/mods
javac --release 8 -encoding UTF-8 -d out/classes $(find src -name '*.java')
cp resources/* out/res/ 2>/dev/null || true
: > out/res/versions.txt
for p in $(ls ../pvphud-mod/versions/*.properties | sort -V); do
  mc=$(grep '^minecraft_version=' "$p" | cut -d= -f2)
  api=$(grep '^fabric_version=' "$p" | cut -d= -f2)
  jar=$(ls ../pvphud-mod/dist/nonclient-*+mc$mc.jar 2>/dev/null | head -1)
  [ -z "$jar" ] && { echo "brak moda dla $mc (uruchom ../pvphud-mod/build-all.sh)"; continue; }
  cp "$jar" out/res/mods/
  echo "$mc;$api;$(basename "$jar")" >> out/res/versions.txt
done
printf 'Main-Class: pl.pvphud.launcher.Main\n' > out/manifest.txt
jar cfm nonclient-launcher.jar out/manifest.txt -C out/classes . -C out/res .
echo "Gotowe: $(pwd)/nonclient-launcher.jar ($(wc -l < out/res/versions.txt) wersji)"

# NonClient.exe dla Windowsa: mały program (exe/stub.c) + doklejony launcher JAR
if command -v x86_64-w64-mingw32-gcc >/dev/null; then
  (cd exe && x86_64-w64-mingw32-windres stub.rc -O coff -o stub.res \
     && x86_64-w64-mingw32-gcc -O2 -s -municode -mwindows -o stub.exe stub.c stub.res -lshell32)
fi
cat exe/stub.exe nonclient-launcher.jar > NonClient.exe
zip -q -A NonClient.exe
echo "Gotowe: $(pwd)/NonClient.exe"
