#!/bin/sh
set -e

if [ -f /app/keys/jwks.json ]; then
  echo "Loading JWKS key file /app/keys/jwks.json"
  JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
else
  echo "Loading default JWKS file."
  JWKS=$(openssl base64 -in /app/default_jwks.json -A)
fi

# No TLS key material is committed or baked into the image. When TLS is enabled,
# TLS_KEYSTORE must point at a file: PKCS12 keystore (mount it, for example from a
# Secret). If that file is missing, an ephemeral self-signed keystore is generated
# at start-up using TLS_KEYSTORE_PASSWORD / TLS_KEY_ALIAS.
if [ "$TLS_ENABLED" = "true" ] || [ "$TLS_ENABLED" = "1" ]; then
  case "$TLS_KEYSTORE" in
    ""|classpath:*) TLS_KEYSTORE="file:/app/certs/server.p12" ;;
  esac
  export TLS_KEYSTORE
  KEYSTORE_PATH="${TLS_KEYSTORE#file:}"
  if [ -z "$TLS_KEYSTORE_PASSWORD" ]; then
    echo "TLS_KEYSTORE_PASSWORD must be set when TLS is enabled" >&2
    exit 1
  fi
  if [ ! -s "$KEYSTORE_PATH" ]; then
    echo "No TLS keystore supplied, generating an ephemeral self-signed keystore"
    mkdir -p "$(dirname "$KEYSTORE_PATH")"
    ( umask 077 && keytool -genkeypair -alias "${TLS_KEY_ALIAS:-identity}" \
        -keyalg RSA -keysize 2048 -validity 365 -dname "CN=$(hostname)" \
        -ext "san=dns:$(hostname),dns:localhost" \
        -storetype PKCS12 -keystore "$KEYSTORE_PATH" \
        -storepass "$TLS_KEYSTORE_PASSWORD" -keypass "${TLS_KEY_PASSWORD:-$TLS_KEYSTORE_PASSWORD}" )
  fi
fi

java -jar /app/identity-service-1.0-SNAPSHOT.jar --app.jwksJson=$JWKS

exec "$@"
