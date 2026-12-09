#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

if ! command -v java >/dev/null 2>&1; then
    echo "[ERROR] java not found. Please install JDK 17+ and ensure it is in PATH." >&2
    exit 1
fi

if [ ! -f "target/classes/view/user/LoginFrm.class" ] || [ "${1:-}" = "--rebuild" ]; then
    echo "Compiling project..."
    if command -v mvn >/dev/null 2>&1; then
        mvn -q compile
    else
        mkdir -p target/classes
        mapfile -t MAIN_SOURCES < <(find src -name '*.java' ! -path 'src/test/*')
        javac --release 17 -encoding UTF-8 -d target/classes -cp "lib/*" "${MAIN_SOURCES[@]}"
    fi
fi

echo "Launching Hotel Management System (LoginFrm)..."
exec java -cp "target/classes:lib/mysql-connector-j-8.4.0.jar" view.user.LoginFrm
