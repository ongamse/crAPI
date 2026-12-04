#!/bin/sh
set -e

# The signing key (JWKS with private RSA components) is never baked into the image.
# Supply it either as a base64 encoded JWKS in the JWKS environment variable, or as a
# mounted file (docker: ./keys:/app/keys, kubernetes/helm: secret mounted at /.keys).
if [ -n "$JWKS" ]; then
  echo "Loading JWKS from the JWKS environment variable."
elif [ -f /app/keys/jwks.json ]; then
  echo "Loading JWKS key file /app/keys/jwks.json"
  JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
elif [ -f /.keys/jwks.json ]; then
  echo "Loading JWKS key file /.keys/jwks.json"
  JWKS=$(openssl base64 -in /.keys/jwks.json -A)
else
  echo "No JWKS key provided. Mount a jwks.json file or set the JWKS environment variable." >&2
  exit 1
fi
export JWKS
java -jar /app/identity-service-1.0-SNAPSHOT.jar

exec "$@"
