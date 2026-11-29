#!/bin/sh
set -e

if [ -f /app/keys/jwks.json ]; then
  echo "Loading JWKS key file /app/keys/jwks.json"
  JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
elif [ -z "$JWKS" ]; then
  # No signing key is committed or baked into the image. The identity service
  # generates an ephemeral RSA key at start-up; mount /app/keys/jwks.json (or set
  # JWKS to the base64 encoded JWKS json) to use a persistent key.
  echo "No JWKS key supplied, an ephemeral signing key will be generated."
  JWKS=""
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
  if [ ! -s "$KEYSTORE_PATH" ]; then
    echo "No TLS keystore supplied, generating an ephemeral self-signed keystore"
    if [ -z "$TLS_KEYSTORE_PASSWORD" ]; then
      TLS_KEYSTORE_PASSWORD=$(openssl rand -hex 16)
      export TLS_KEYSTORE_PASSWORD
    fi
    mkdir -p "$(dirname "$KEYSTORE_PATH")"
    ( umask 077 && keytool -genkeypair -alias "${TLS_KEY_ALIAS:-identity}" \
        -keyalg RSA -keysize 2048 -validity 365 -dname "CN=$(hostname)" \
        -ext "san=dns:$(hostname),dns:localhost" \
        -storetype PKCS12 -keystore "$KEYSTORE_PATH" \
        -storepass "$TLS_KEYSTORE_PASSWORD" -keypass "${TLS_KEY_PASSWORD:-$TLS_KEYSTORE_PASSWORD}" )
  fi
  if [ -z "$TLS_KEYSTORE_PASSWORD" ]; then
    echo "TLS_KEYSTORE_PASSWORD must be set when TLS is enabled with a supplied keystore" >&2
    exit 1
  fi
  TLS_KEY_PASSWORD="${TLS_KEY_PASSWORD:-$TLS_KEYSTORE_PASSWORD}"
  export TLS_KEY_PASSWORD
fi

java -jar /app/identity-service-1.0-SNAPSHOT.jar "--app.jwksJson=$JWKS"

exec "$@"
