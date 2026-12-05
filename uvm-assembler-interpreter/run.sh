#!/usr/bin/env bash
set -euo pipefail

if [ "$#" -lt 1 ]; then
  echo "Usage: ./run.sh <test|asm|run> [args...]"
  exit 1
fi

if [ -f "./gradle/wrapper/gradle-wrapper.jar" ]; then
  GRADLE_CMD="./gradlew"
else
  GRADLE_CMD="gradle"
fi

COMMAND="$1"
shift

case "$COMMAND" in
  test)
    "$GRADLE_CMD" test --info
    ;;
  asm)
    "$GRADLE_CMD" run --quiet --args="asm $*"
    ;;
  run)
    "$GRADLE_CMD" run --quiet --args="run $*"
    ;;
  *)
    echo "Unknown command: $COMMAND"
    exit 1
    ;;
esac