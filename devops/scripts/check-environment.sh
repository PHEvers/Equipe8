#!/usr/bin/env bash
set -euo pipefail

for command_name in java javac node npm; do
  if ! command -v "$command_name" >/dev/null 2>&1; then
    printf 'Comando ausente: %s. Consulte a seção de ambiente do README.\n' "$command_name" >&2
    exit 1
  fi
done

repo_root="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/../.." && pwd)"
java_major="$(< "$repo_root/backend/.java-version")"
java_version="$(java -version 2>&1)"
javac_version="$(javac -version 2>&1)"
java_pattern="version \"${java_major}(\.|\+|-|\")"
javac_pattern="^javac ${java_major}(\.|\+|-|$)"
if [[ ! "$java_version" =~ $java_pattern || ! "$javac_version" =~ $javac_pattern ]]; then
  printf 'Use o JDK %s para java e javac.\n%s\n%s\n' "$java_major" "$java_version" "$javac_version" >&2
  exit 1
fi

node -e '
  const [major, minor] = process.versions.node.split(".").map(Number);
  if (major !== 24 || minor < 15) {
    console.error("Use Node.js 24.15.0 ou superior na série 24. Encontrado: " + process.version);
    process.exit(1);
  }
'

printf 'Ambiente validado: %s, Node.js %s, npm %s.\n' "$javac_version" "$(node --version)" "$(npm --version)"
