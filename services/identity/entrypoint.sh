#!/bin/sh
set -e

# The JWT signing key is never baked into the image. Supply it with either:
#   - a mounted /app/keys/jwks.json file, or
#   - the JWKS environment variable (base64 encoded JWKS JSON).
# When neither is provided, the identity service generates an ephemeral key at startup.
if [ -f /app/keys/jwks.json ]; then
  echo "Loading JWKS key file /app/keys/jwks.json"
  JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
  export JWKS
elif [ -n "${JWKS:-}" ]; then
  echo "Loading JWKS key from the JWKS environment variable."
else
  echo "No JWKS key supplied; the service will generate an ephemeral signing key."
fi
java -jar /app/identity-service-1.0-SNAPSHOT.jar

exec "$@"
