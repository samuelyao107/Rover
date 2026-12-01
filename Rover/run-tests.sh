#!/usr/bin/env bash
# Builds rover.jar, then runs the JUnit 5 tests.
#
# Usage (from the project folder):
#   ./run-tests.sh                             -> all tests
#   ./run-tests.sh --include-tag unit          -> unit tests only
#   ./run-tests.sh --include-tag integration   -> integration tests only
#   ./run-tests.sh --include-tag e2e           -> end-to-end tests only
set -euo pipefail
cd "$(dirname "$0")"

JUNIT_VERSION=1.11.4
JUNIT_JAR="lib/junit-platform-console-standalone-${JUNIT_VERSION}.jar"
JUNIT_URL="https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/${JUNIT_VERSION}/junit-platform-console-standalone-${JUNIT_VERSION}.jar"

# 1. Download JUnit the first time
if [ ! -f "$JUNIT_JAR" ]; then
  echo "Downloading JUnit (${JUNIT_VERSION})..."
  mkdir -p lib
  curl -fsSL -o "$JUNIT_JAR" "$JUNIT_URL"
fi

# 2. Compile the program and build rover.jar (used by the e2e tests)
rm -rf build
echo "Compiling the program and building rover.jar..."
javac -encoding UTF-8 --release 17 -d build/classes $(find src -name "*.java")
jar cfe rover.jar App -C build/classes .

# 3. Compile the tests
echo "Compiling the tests..."
javac -encoding UTF-8 --release 17 -d build/test-classes -cp "build/classes:${JUNIT_JAR}" \
  $(find test -name "*.java")

# 4. Run the tests
java -jar "$JUNIT_JAR" execute \
  --class-path "build/classes:build/test-classes" \
  --scan-class-path \
  "$@"