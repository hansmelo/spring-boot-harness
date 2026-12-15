#!/usr/bin/env bash
set -euo pipefail

PAYLOAD=$(cat)
REASON=$(python3 -c 'import sys,json; print(json.loads(sys.argv[1]).get("terminationReason",""))' "$PAYLOAD")
CONT=$(python3 -c 'import sys,json; print(json.loads(sys.argv[1]).get("continuationActive",False))' "$PAYLOAD")
CWD=$(python3 -c 'import sys,json; print(json.loads(sys.argv[1]).get("cwd","."))' "$PAYLOAD")

if [[ "$REASON" == "NO_TOOL_CALL" && "$CONT" == "False" ]] && command -v java >/dev/null 2>&1; then
  if ! (cd "$CWD" && ./mvnw test jacoco:report jacoco:check pmd:check spotbugs:check -q >/dev/null 2>&1); then
    echo '{"decision":"continue","reason":"Harness Stop Gate failed: ensure >=80% JaCoCo coverage and zero PMD, SpotBugs/FindSecBugs, or CleanArchTest violations before finishing."}'
    exit 0
  fi
fi

echo '{"decision":"stop"}'
