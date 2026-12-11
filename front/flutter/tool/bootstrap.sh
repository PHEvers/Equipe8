#!/usr/bin/env bash
# Instala as dependências dos três pacotes. Rode na raiz do projeto.
# macOS, Linux ou Git Bash. No PowerShell, rode os comandos do README.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"

echo "==> radar_core";  (cd "$ROOT/packages/radar_core" && dart pub get)
echo "==> radar_api";   (cd "$ROOT/apps/radar_api" && dart pub get)
echo "==> radar_app";   (cd "$ROOT/apps/radar_app" && flutter pub get)

[ -f "$ROOT/apps/radar_api/.env" ] || cp "$ROOT/apps/radar_api/.env.example" "$ROOT/apps/radar_api/.env"
echo
echo "Pronto. Veja o README para rodar e testar."
