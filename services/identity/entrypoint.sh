#!/bin/sh
set -e

# JWKS (RSA signing key) is never committed. Order of precedence:
#   1. a non-empty mounted /app/keys/jwks.json
#   2. a base64 encoded JWKS supplied in the JWKS environment variable
#   3. otherwise the identity service generates an ephemeral key at startup
if [ -s /app/keys/jwks.json ]; then
  echo "Loading JWKS key file /app/keys/jwks.json"
  JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
elif [ -n "${JWKS:-}" ]; then
  echo "Loading JWKS from the JWKS environment variable."
else
  echo "No JWKS supplied; the identity service will generate an ephemeral key."
  JWKS=""
fi
java -jar /app/identity-service-1.0-SNAPSHOT.jar --app.jwksJson="$JWKS"

exec "$@"
