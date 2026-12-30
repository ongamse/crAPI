#!/bin/sh
set -e

# The JWKS signing key (RSA private key) is never committed. Supply it at runtime via the JWKS
# environment variable (base64 of the JWKS json) or by mounting a non-empty /app/keys/jwks.json.
# When neither is provided the identity service generates an ephemeral signing key at startup.
if [ -n "$JWKS" ]; then
  echo "Using JWKS from environment."
elif [ -s /app/keys/jwks.json ]; then
  echo "Loading JWKS key file /app/keys/jwks.json"
  JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
else
  echo "No JWKS supplied; an ephemeral signing key will be generated."
  JWKS=""
fi
java -jar /app/identity-service-1.0-SNAPSHOT.jar --app.jwksJson="$JWKS"

exec "$@"
