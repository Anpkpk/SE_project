#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

DATASET="${1:-junit}"
case "$DATASET" in
    junit)
        DATA_FILE="sql/hotel_data_junit.sql"
        ;;
    blackbox)
        DATA_FILE="sql/hotel_data_blackbox.sql"
        ;;
    *)
        echo "Usage: $0 [junit|blackbox]" >&2
        exit 1
        ;;
esac

if ! command -v mysql >/dev/null 2>&1; then
    echo "[ERROR] mysql client not found. Please install MySQL client." >&2
    exit 1
fi

MYSQL_USER="${MYSQL_USER:-root}"
MYSQL_HOST="${MYSQL_HOST:-127.0.0.1}"
MYSQL_PORT="${MYSQL_PORT:-3306}"

MYSQL_ARGS=(-h "$MYSQL_HOST" -P "$MYSQL_PORT" -u "$MYSQL_USER" --default-character-set=utf8mb4)
if [ -n "${MYSQL_PASSWORD:-}" ]; then
    MYSQL_ARGS+=(-p"$MYSQL_PASSWORD")
fi

echo "Importing schema and ${DATASET} dataset into MySQL (${MYSQL_HOST}:${MYSQL_PORT})..."
mysql "${MYSQL_ARGS[@]}" < "sql/hotel_schema.sql"
mysql "${MYSQL_ARGS[@]}" < "$DATA_FILE"
echo "Done! Database is ready for ${DATASET} testing."
