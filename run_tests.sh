#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

# Usage:
#   ./run_tests.sh                      # Run all tests
#   ./run_tests.sh --model-only         # Run pure unit tests (no MySQL required)
#   ./run_tests.sh test.unit.UserDaoTest # Run specific test class(es)

if command -v mvn >/dev/null 2>&1 && [ "${1:-}" != "--model-only" ]; then
    if [ "$#" -eq 0 ]; then
        exec mvn test
    else
        TESTS="$(IFS=,; echo "$*")"
        exec mvn test -Dtest="$TESTS"
    fi
fi

if ! command -v javac >/dev/null 2>&1; then
    echo "[ERROR] Neither Maven nor javac was found in PATH. Please install JDK 17+." >&2
    exit 1
fi

mkdir -p target/classes target/test-classes

mapfile -t MAIN_SOURCES < <(find src -name '*.java' ! -path 'src/test/*')
mapfile -t TEST_SOURCES < <(find src/test -name '*.java')

javac --release 17 -encoding UTF-8 -d target/classes -cp "lib/*" "${MAIN_SOURCES[@]}"
javac --release 17 -encoding UTF-8 -d target/test-classes -cp "target/classes:lib/*" "${TEST_SOURCES[@]}"

if [ "${1:-}" = "--model-only" ]; then
    TEST_CLASSES=("test.unit.ModelCalculationTest" "test.unit.ServiceTest")
elif [ "$#" -gt 0 ]; then
    TEST_CLASSES=("$@")
else
    TEST_CLASSES=(
        "test.unit.ModelCalculationTest"
        "test.unit.UserDaoTest"
        "test.unit.RoomDaoTest"
        "test.unit.ClientDaoTest"
        "test.unit.BookingDaoTest"
        "test.unit.RoomStatDaoTest"
        "test.unit.BillDaoTest"
        "test.unit.ConnectionPoolTest"
        "test.unit.ServiceTest"
    )
fi

exec java -cp "target/test-classes:target/classes:resources:lib/*" org.junit.runner.JUnitCore "${TEST_CLASSES[@]}"
