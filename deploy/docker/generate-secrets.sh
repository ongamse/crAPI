#!/bin/bash
# Creates deploy/docker/.secrets.env (git-ignored, mode 600) holding randomly generated
# credentials required by docker-compose.yml. Existing values are preserved so that
# restarts keep working against already-initialised database volumes.
#
# Usage (from deploy/docker):
#   ./generate-secrets.sh
#   docker compose --env-file .env --env-file .secrets.env -f docker-compose.yml --compatibility up -d
cd "$(dirname "$0")" || exit 1
FILE=.secrets.env
umask 077
touch "$FILE"
for name in DB_PASSWORD MONGO_DB_PASSWORD SECRET_KEY API_GATEWAY_PASSWORD; do
  if ! grep -q "^${name}=" "$FILE"; then
    echo "${name}=$(openssl rand -hex 24)" >> "$FILE"
  fi
done
echo "Secrets are in $(pwd)/$FILE"
