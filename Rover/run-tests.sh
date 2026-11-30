#!/usr/bin/env bash
# Construit rover.jar puis lance les tests JUnit 5.
#
# Utilisation (depuis le dossier du projet) :
#   ./run-tests.sh                             -> tous les tests
#   ./run-tests.sh --include-tag unit          -> seulement les tests unitaires
#   ./run-tests.sh --include-tag integration   -> seulement les tests d'intégration
#   ./run-tests.sh --include-tag e2e           -> seulement les tests de bout en bout
set -euo pipefail
cd "$(dirname "$0")"

JUNIT_VERSION=1.11.4
JUNIT_JAR="lib/junit-platform-console-standalone-${JUNIT_VERSION}.jar"
JUNIT_URL="https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/${JUNIT_VERSION}/junit-platform-console-standalone-${JUNIT_VERSION}.jar"

# 1. Récupère JUnit la première fois
if [ ! -f "$JUNIT_JAR" ]; then
  echo "Téléchargement de JUnit (${JUNIT_VERSION})..."
  mkdir -p lib
  curl -fsSL -o "$JUNIT_JAR" "$JUNIT_URL"
fi

# 2. Compile le programme et construit rover.jar (utilisé par les tests e2e)
rm -rf build
echo "Compilation du programme et création de rover.jar..."
javac --release 17 -d build/classes src/*.java
jar cfe rover.jar App -C build/classes .

# 3. Compile les tests
echo "Compilation des tests..."
javac --release 17 -d build/test-classes -cp "build/classes:${JUNIT_JAR}" \
  test/unit/*.java test/integration/*.java test/e2e/*.java

# 4. Lance les tests
java -jar "$JUNIT_JAR" execute \
  --class-path "build/classes:build/test-classes" \
  --scan-class-path \
  "$@"