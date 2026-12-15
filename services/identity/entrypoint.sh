#!/bin/sh
set -e

# The signing key is never stored in the image or repository. Supply it at runtime by mounting
# a JWKS file at /app/keys/jwks.json or by exporting JWKS (base64 of the JWKS json). When neither
# is provided the identity service generates an ephemeral RSA key at startup.
if [ -s /app/keys/jwks.json ]; then
  echo "Loading JWKS key file /app/keys/jwks.json"
  JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
  export JWKS
elif [ -z "${JWKS:-}" ]; then
  echo "No JWKS provided; an ephemeral signing key will be generated."
fi
java -jar /app/identity-service-1.0-SNAPSHOT.jar

exec "$@"
