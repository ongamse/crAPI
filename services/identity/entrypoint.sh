#!/bin/sh
set -e

# The JWT signing key is not stored in the image or repository. Mount a JWKS file at
# /app/keys/jwks.json to use a fixed key; otherwise the service generates a key at startup.
if [ -s /app/keys/jwks.json ]; then
  echo "Loading JWKS key file /app/keys/jwks.json"
  JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
  export JWKS
else
  echo "No JWKS key file provided, a signing key will be generated at startup."
fi
java -jar /app/identity-service-1.0-SNAPSHOT.jar

exec "$@"
