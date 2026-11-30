#!/bin/sh
set -e

# The JWKS signing key is never baked into the image. Provide it either as a
# mounted file at /app/keys/jwks.json or as a base64 encoded JWKS in the JWKS
# environment variable. If neither is set, the service generates an ephemeral
# key at startup.
if [ -f /app/keys/jwks.json ]; then
  echo "Loading JWKS key file /app/keys/jwks.json"
  JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
  export JWKS
elif [ -n "${JWKS:-}" ]; then
  echo "Loading JWKS from the JWKS environment variable."
else
  echo "No JWKS provided; an ephemeral signing key will be generated."
fi
java -jar /app/identity-service-1.0-SNAPSHOT.jar

exec "$@"
