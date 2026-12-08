#!/bin/sh
set -e

# The JWKS signing key (RSA private JWK) is never baked into the image or committed.
# Supply it either as a mounted file at /app/keys/jwks.json or as a base64 encoded
# JWKS in the JWKS environment variable. Fail closed when neither is provided.
if [ -f /app/keys/jwks.json ]; then
  echo "Loading JWKS key file /app/keys/jwks.json"
  JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
elif [ -n "${JWKS:-}" ]; then
  echo "Loading JWKS key from the JWKS environment variable."
else
  echo "ERROR: no JWKS signing key supplied. Mount a jwks.json file at /app/keys/jwks.json or set JWKS (base64 of jwks.json)." >&2
  exit 1
fi
export JWKS
java -jar /app/identity-service-1.0-SNAPSHOT.jar

exec "$@"
