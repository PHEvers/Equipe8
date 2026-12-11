#!/bin/bash

set -Eeuo pipefail

# ============================================================
# gmud - Newman Installation and Test Execution
# ============================================================

# ------------------------------------------------------------
# Load central configuration
# ------------------------------------------------------------

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

cd "$SCRIPT_DIR"

if [[ -f "$SCRIPT_DIR/config.sh" ]]; then
    # shellcheck disable=SC1091
    source "$SCRIPT_DIR/config.sh"
fi

# Default configuration
POSTMAN_COLLECTION="${POSTMAN_COLLECTION:-gmud.postman_collection.json}"

if [[ -z "${POSTMAN_BASE_URL:-}" ]]; then
    if [[ -n "${GITHUB_ACTIONS:-}" ]]; then
        POSTMAN_BASE_URL="http://backend:8080"
    else
        POSTMAN_BASE_URL="http://localhost:8080"
    fi
fi

# Log configuration
LOG_FILE="${LOG_FILE:-$SCRIPT_DIR/newman_execucao_$(date +%Y%m%d_%H%M%S).log}"

# Capture complete terminal output
exec > >(tee "$LOG_FILE") 2>&1

echo
echo "============================================================"
echo "  gmud - Newman Installation and Tests"
echo "============================================================"
echo "Target URL: $POSTMAN_BASE_URL"
echo "Log file: $LOG_FILE"
echo

# ------------------------------------------------------------
# Resolve collection path
# ------------------------------------------------------------

if [[ "$POSTMAN_COLLECTION" != /* ]]; then
    POSTMAN_COLLECTION="$SCRIPT_DIR/$POSTMAN_COLLECTION"
fi

# ------------------------------------------------------------
# 1. Check Node.js
# ------------------------------------------------------------

echo "[1/5] Checking Node.js installation..."

if ! command -v node >/dev/null 2>&1; then
    echo "[ERROR] Node.js was not found."
    echo "Please install Node.js: https://nodejs.org/"
    exit 1
fi

echo "[OK] Node.js detected: $(node -v)"
echo

# ------------------------------------------------------------
# 2. Check npm
# ------------------------------------------------------------

echo "[2/5] Checking npm installation..."

if ! command -v npm >/dev/null 2>&1; then
    echo "[ERROR] npm was not found."
    exit 1
fi

echo "[OK] npm detected: $(npm -v)"
echo

# ------------------------------------------------------------
# 3. Check Newman
# ------------------------------------------------------------

echo "[3/5] Checking Newman installation..."

if ! command -v newman >/dev/null 2>&1; then
    echo "Newman not found. Installing globally..."

    if ! npm install -g newman; then
        echo "[ERROR] Newman installation failed."
        echo "Check npm permissions and try again."
        exit 1
    fi
else
    echo "[OK] Newman is already installed."
fi

echo

# ------------------------------------------------------------
# 4. Validate Newman installation
# ------------------------------------------------------------

echo "[4/5] Validating Newman installation..."

if ! command -v newman >/dev/null 2>&1; then
    echo "[ERROR] Newman executable was not found."
    exit 1
fi

if ! newman --version; then
    echo "[ERROR] Newman validation failed."
    exit 1
fi

echo "[OK] Newman is ready."
echo

# ------------------------------------------------------------
# 5. Execute Postman collection
# ------------------------------------------------------------

echo "[5/5] Executing gmud Postman collection..."
echo

if [[ -z "${JWT_SECRET_BASE64:-}" ]]; then
    if [[ -n "${JWT_SECRET:-}" ]]; then
        JWT_SECRET_BASE64="$(
            printf '%s' "$JWT_SECRET" |
            node -e 'let s="";process.stdin.on("data",d=>s+=d).on("end",()=>process.stdout.write(Buffer.from(s,"utf8").toString("base64url")));'
        )"
    else
        COMPOSE_PROJECT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
        COMPOSE_FILE="$COMPOSE_PROJECT_DIR/docker-compose.yml"
        API_CONTAINER_ID="$(
            docker compose --project-directory "$COMPOSE_PROJECT_DIR" -f "$COMPOSE_FILE" ps -q backend 2>/dev/null |
            head -n 1 || true
        )"

        if [[ -n "$API_CONTAINER_ID" ]]; then
            JWT_SECRET_BASE64="$(
                docker inspect --format '{{range .Config.Env}}{{println .}}{{end}}' "$API_CONTAINER_ID" |
                awk -F= '$1 == "JWT_SECRET" { sub(/^JWT_SECRET=/, ""); print; exit }' |
                node -e 'let s="";process.stdin.on("data",d=>s+=d).on("end",()=>process.stdout.write(Buffer.from(s,"utf8").toString("base64url")));'
            )"
        else
            JWT_SECRET_BASE64="$(
                docker compose --project-directory "$COMPOSE_PROJECT_DIR" -f "$COMPOSE_FILE" config --format json 2>/dev/null |
                node -e 'let s="";process.stdin.on("data",d=>s+=d).on("end",()=>{try{const cfg=JSON.parse(s);const env=cfg?.services?.backend?.environment;let val="";if(Array.isArray(env)){for(const item of env){if(typeof item==="string"&&item.startsWith("JWT_SECRET=")){val=item.slice("JWT_SECRET=".length);break;}}}else if(env&&typeof env.JWT_SECRET==="string"){val=env.JWT_SECRET;}if(val)process.stdout.write(Buffer.from(val,"utf8").toString("base64url"));}catch{}});'
            )"
        fi
    fi
fi

if [[ -z "${JWT_SECRET_BASE64:-}" ]]; then
    echo "[ERROR] JWT_SECRET is missing."
    echo "Configure JWT_SECRET or make the Compose API configuration available."
    exit 1
fi

if [[ ! -f "$POSTMAN_COLLECTION" ]]; then
    echo "[ERROR] Collection not found: $POSTMAN_COLLECTION"
    exit 1
fi

if ! newman run "$POSTMAN_COLLECTION" \
    --env-var "baseUrl=$POSTMAN_BASE_URL" \
    --env-var "jwtSecretBase64=$JWT_SECRET_BASE64"; then

    echo
    echo "[ERROR] Postman tests failed!"
    exit 1
fi

echo
echo "============================================================"
echo "  SUCCESS: All Postman tests passed!"
echo "  Log saved: $LOG_FILE"
echo "============================================================"
echo