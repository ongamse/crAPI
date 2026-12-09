#!/bin/sh
set -e

# The JWKS (signing key) is never stored in git or baked into the image. Provide it at
# runtime by mounting a jwks.json at /app/keys/jwks.json (or by exporting JWKS as
# base64 of the JSON). When neither is supplied, the identity service generates an
# ephemeral RSA key at startup.
if [ -f /app/keys/jwks.json ]; then
  echo "Loading JWKS key file /app/keys/jwks.json"
  JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
  export JWKS
elif [ -n "$JWKS" ]; then
  echo "Using JWKS from environment."
else
  echo "No JWKS provided; identity will generate an ephemeral signing key."
fi
java -jar /app/identity-service-1.0-SNAPSHOT.jar

exec "$@"
