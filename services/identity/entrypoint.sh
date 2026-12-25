#!/bin/sh
set -e

# The JWKS signing key is never committed to git. Supply it at runtime by mounting
# a jwks.json at /app/keys/jwks.json (or setting JWKS to its base64 encoding).
# When neither is provided the service generates an ephemeral key on startup.
if [ -f /app/keys/jwks.json ]; then
  echo "Loading JWKS key file /app/keys/jwks.json"
  JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
elif [ -f /.keys/jwks.json ]; then
  echo "Loading JWKS key file /.keys/jwks.json"
  JWKS=$(openssl base64 -in /.keys/jwks.json -A)
elif [ -n "$JWKS" ]; then
  echo "Loading JWKS from the JWKS environment variable."
else
  echo "No JWKS provided; an ephemeral signing key will be generated."
  JWKS=""
fi
export JWKS
java -jar /app/identity-service-1.0-SNAPSHOT.jar

exec "$@"
