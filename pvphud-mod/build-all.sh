#!/bin/bash
# Buduje mod dla wszystkich wersji z folderu versions/ (albo tych podanych jako argumenty).
# Przykład: ./build-all.sh            -> wszystkie wersje
#           ./build-all.sh 1.21.4     -> tylko 1.21.4
cd "$(dirname "$0")"
VERSIONS=("$@")
if [ ${#VERSIONS[@]} -eq 0 ]; then
  VERSIONS=($(ls versions | sed 's/\.properties$//' | sort -V))
fi
mkdir -p dist
for v in "${VERSIONS[@]}"; do
  echo "=== Minecraft $v ==="
  if ./gradlew build -Pmc="$v" $GRADLE_ARGS; then
    cp "build/libs/nonclient-$(grep '^mod_version=' gradle.properties | cut -d= -f2)+mc$v.jar" dist/
  else
    echo "!!! Nie udało się zbudować dla $v"
  fi
done
ls -la dist
