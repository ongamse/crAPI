#!/bin/sh
set -e

# The JWT signing key is never baked into the image. Provide it at runtime
# either as a mounted JWKS file (/app/keys/jwks.json) or as a base64 encoded
# JWKS in the JWKS environment variable. Generate one with
# deploy/docker/gen-jwks.sh.
if [ -f /app/keys/jwks.json ]; then
  echo "Loading JWKS key file /app/keys/jwks.json"
  JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
  export JWKS
elif [ -n "$JWKS" ]; then
  echo "Loading JWKS from the JWKS environment variable."
else
  echo "No JWKS signing key provided: mount /app/keys/jwks.json or set JWKS (see deploy/docker/gen-jwks.sh)." >&2
  exit 1
fi
java -jar /app/identity-service-1.0-SNAPSHOT.jar

exec "$@"
