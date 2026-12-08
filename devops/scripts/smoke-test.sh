#!/usr/bin/env bash
set -euo pipefail

repo_root="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/../.." && pwd)"
test -s "$repo_root/README.md"
test -s "$repo_root/front/.nvmrc"
test -s "$repo_root/back/.java-version"
test -s "$repo_root/devops/compose.yaml"
echo "Estrutura inicial validada."
