#!/bin/sh
set -e

if [ -f /app/keys/jwks.json ]; then
  echo "Loading JWKS key file /app/keys/jwks.json"
  JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
elif [ -n "$JWKS" ]; then
  echo "Using JWKS key from the JWKS environment variable."
else
  echo "No JWKS key supplied; the identity service will generate an ephemeral signing key."
fi
java -jar /app/identity-service-1.0-SNAPSHOT.jar ${JWKS:+--app.jwksJson=$JWKS}

exec "$@"
