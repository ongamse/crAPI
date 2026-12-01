#!/bin/sh
set -e

# The RS256 signing key (JWKS with private parameters) is never baked into the image.
# Mount it at /app/keys/jwks.json (or /.keys/jwks.json for Kubernetes secrets).
if [ -f /app/keys/jwks.json ]; then
  echo "Loading JWKS key file /app/keys/jwks.json"
  JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
elif [ -f /.keys/jwks.json ]; then
  echo "Loading JWKS key file /.keys/jwks.json"
  JWKS=$(openssl base64 -in /.keys/jwks.json -A)
else
  echo "No JWKS key file found. Mount jwks.json at /app/keys/jwks.json." >&2
  exit 1
fi
java -jar /app/identity-service-1.0-SNAPSHOT.jar --app.jwksJson=$JWKS

exec "$@"
