#!/bin/bash
# Creates the crapi-secrets Secret used by the crAPI workloads.
# Values are taken from the environment when set, otherwise random values are
# generated. Nothing is stored in the repository.
#
# Usage: ./create-secrets.sh [namespace]
#   Optional env: DB_PASSWORD MONGO_DB_PASSWORD SECRET_KEY API_GATEWAY_PASSWORD
set -euo pipefail

NAMESPACE="${1:-crapi}"
rand() { openssl rand -hex 16; }

DB_PASSWORD="${DB_PASSWORD:-$(rand)}"
MONGO_DB_PASSWORD="${MONGO_DB_PASSWORD:-$(rand)}"
SECRET_KEY="${SECRET_KEY:-$(rand)}"
API_GATEWAY_PASSWORD="${API_GATEWAY_PASSWORD:-$(rand)}"

kubectl create -n "${NAMESPACE}" secret generic crapi-secrets \
  --from-env-file=/dev/stdin <<SECRETS
DB_PASSWORD=${DB_PASSWORD}
POSTGRES_PASSWORD=${DB_PASSWORD}
MONGO_DB_PASSWORD=${MONGO_DB_PASSWORD}
MONGO_INITDB_ROOT_PASSWORD=${MONGO_DB_PASSWORD}
SECRET_KEY=${SECRET_KEY}
API_GATEWAY_PASSWORD=${API_GATEWAY_PASSWORD}
SECRETS
