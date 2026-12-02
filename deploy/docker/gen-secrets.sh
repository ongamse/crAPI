#!/bin/sh
# Prints `export` lines with freshly generated random secrets for the
# docker compose stack. Usage:  eval "$(./gen-secrets.sh)"
# Values are generated per invocation and are never stored in the repository.
# crAPI also uses these names for services/*/.env and the CI workflow.
gen() { openssl rand -hex 16; }
for name in DB_PASSWORD MONGO_DB_PASSWORD SECRET_KEY \
            API_GATEWAY_PASSWORD MECHANIC_SEED_PASSWORD; do
  printf 'export %s=%s\n' "$name" "$(gen)"
done
