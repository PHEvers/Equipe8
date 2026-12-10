#!/usr/bin/env bash
set -euo pipefail

if [[ $# -ne 4 ]]; then
  echo "Uso: bash $0 <dev|prod> <bucket> <distribuição> <região-s3>" >&2
  exit 1
fi

ambiente="$1"
bucket="$2"
distribuicao="$3"
regiao="$4"
build_args=()
case "$ambiente" in
  dev) build_args=(--configuration development --source-map=false) ;;
  prod) build_args=(--configuration production) ;;
  *) echo "Ambiente inválido. Use dev ou prod." >&2; exit 1 ;;
esac

# Confirma o destino antes de enviar qualquer arquivo.
origem="$(aws cloudfront get-distribution --id "$distribuicao" --query 'Distribution.DistributionConfig.Origins.Items[0].DomainName' --output text)"
if [[ "$origem" != "$bucket.s3.$regiao.amazonaws.com" && "$origem" != "$bucket.s3.amazonaws.com" ]]; then
  printf 'A primeira origem da distribuição não corresponde ao bucket informado. Origem encontrada: %s\n' "$origem" >&2
  exit 1
fi

raiz="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "$raiz/front"
npm ci
npm run build -- "${build_args[@]}"
saida="dist/radar/browser"
test -s "$saida/index.html"

# Envia os assets primeiro para que o HTML aponte para arquivos já disponíveis.
aws s3 sync "$saida/" "s3://$bucket/" --region "$regiao" --exclude "index.html" --only-show-errors
aws s3 cp "$saida/index.html" "s3://$bucket/index.html" --region "$regiao" --content-type "text/html; charset=utf-8" --cache-control "no-cache" --only-show-errors

# No Dev, main.js e styles.css mantêm o nome entre builds.
aws cloudfront create-invalidation --distribution-id "$distribuicao" --paths "/*" --query 'Invalidation.{Id:Id,Status:Status}' --output table
