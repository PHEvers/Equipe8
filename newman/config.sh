#!/bin/bash
set -euo pipefail

export POSTMAN_COLLECTION="${POSTMAN_COLLECTION:-gmud.postman_collection.json}"
export JWT_SECRET='Docker-K8S-Debian#2027!Ganhar)Muito_$$$!!!Loester-Lindo-TKD@@'

if [ -z "${POSTMAN_BASE_URL:-}" ]; then
  if [ -n "${GITHUB_ACTIONS:-}" ]; then
    export POSTMAN_BASE_URL="http://backend:8080"
  else
    export POSTMAN_BASE_URL="http://localhost:8080"
  fi
fi