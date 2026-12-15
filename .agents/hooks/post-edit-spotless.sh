#!/usr/bin/env bash
set -euo pipefail

PAYLOAD=$(cat)
CWD=$(python3 -c 'import sys,json; print(json.loads(sys.argv[1]).get("cwd","."))' "$PAYLOAD")
FILE_PATH=$(python3 -c 'import sys,json; print(json.loads(sys.argv[1]).get("toolCall",{}).get("args",{}).get("Path",""))' "$PAYLOAD")

if [[ "$FILE_PATH" == *.java ]] && command -v java >/dev/null 2>&1; then
  (cd "$CWD" && ./mvnw spotless:apply -q >/dev/null 2>&1 || true)
fi

echo '{}'
