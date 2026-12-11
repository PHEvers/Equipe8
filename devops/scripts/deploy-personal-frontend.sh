#!/usr/bin/env bash
set -euo pipefail

if [[ $# -ne 1 ]]; then
  printf 'Uso: bash %s <radar|flutter|gmud>\n' "$0" >&2
  exit 1
fi

root="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/../.." && pwd)"
site="$root/devops/terraform/environments/personal"
profile="${AWS_PROFILE:-default}"

case "$1" in
  radar)
    build_dir="$root/front/dist/radar/browser"
    base_href="/"
    prefix=""
    ;;
  flutter)
    build_dir="$root/front/flutter/apps/radar_app/build/web"
    base_href="/flutter/"
    prefix="flutter/"
    ;;
  gmud)
    build_dir="$root/frontend/dist/frontend/browser"
    base_href="/gmud/"
    prefix="gmud/"
    ;;
  *) printf 'Componente desconhecido: %s\n' "$1" >&2; exit 1 ;;
esac

test -s "$build_dir/index.html"
grep -Fq "<base href=\"$base_href\"" "$build_dir/index.html"

account="$(aws --profile "$profile" sts get-caller-identity --query Account --output text)"
expected="$(terraform -chdir="$site" output -raw aws_account_id)"
if [[ "$account" != "$expected" || "$account" == '794196173640' ]]; then
  printf 'A sessão AWS não corresponde à conta pessoal do state.\n' >&2
  exit 1
fi

bucket="$(terraform -chdir="$site" output -raw site_bucket)"
distribution="$(terraform -chdir="$site" output -raw distribution_id)"
domain="$(aws --profile "$profile" cloudfront get-distribution --id "$distribution" \
  --query 'Distribution.DistributionConfig.Origins.Items[0].DomainName' --output text)"
if [[ "$bucket" != "equipe8-radar-pessoal-$expected" || "$domain" != "$bucket.s3.us-east-1.amazonaws.com" ]]; then
  printf 'A origem da distribuição não corresponde ao bucket pessoal.\n' >&2
  exit 1
fi

destination="s3://$bucket/$prefix"
aws --profile "$profile" --region us-east-1 s3 sync "$build_dir/" "$destination" \
  --exclude 'index.html' --no-follow-symlinks --only-show-errors
aws --profile "$profile" --region us-east-1 s3 cp "$build_dir/index.html" "${destination}index.html" \
  --content-type 'text/html; charset=utf-8' --cache-control 'no-cache' --only-show-errors
