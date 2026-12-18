#!/bin/sh
set -e

# The signing key (JWKS with private key) is never stored in the image or git.
# Supply it at runtime by mounting /app/keys/jwks.json or setting JWKS (base64).
# If neither is provided the service generates an ephemeral RSA key at startup.
if [ -f /app/keys/jwks.json ]; then
  echo "Loading JWKS key file /app/keys/jwks.json"
  JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
elif [ -n "${JWKS:-}" ]; then
  echo "Using JWKS from environment."
else
  echo "No JWKS provided; an ephemeral signing key will be generated."
  JWKS=""
fi
export JWKS
java -jar /app/identity-service-1.0-SNAPSHOT.jar

exec "$@"
