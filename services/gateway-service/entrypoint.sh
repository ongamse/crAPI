#!/bin/sh
set -e

# No TLS key material is committed or baked into the image. Supply a PEM
# certificate and key at TLS_CERTIFICATE / TLS_KEY (for example from a mounted
# Secret). If they are missing, an ephemeral self-signed pair is generated at
# start-up for the gateway host names.
CERT="${TLS_CERTIFICATE:-/app/server.crt}"
KEY="${TLS_KEY:-/app/server.key}"

if [ ! -s "$CERT" ] || [ ! -s "$KEY" ]; then
  echo "No TLS certificate supplied, generating an ephemeral self-signed certificate"
  mkdir -p "$(dirname "$CERT")" "$(dirname "$KEY")"
  ( umask 077 && openssl req -x509 -newkey rsa:2048 -nodes -sha256 -days 365 \
      -keyout "$KEY" -out "$CERT" \
      -subj "/CN=gateway-service" \
      -addext "subjectAltName=IP:127.0.0.1,DNS:gateway-service,DNS:api.mypremiumdealership.com,DNS:mypremiumdealership.com" )
fi

exec /app/server -tls-cert "$CERT" -tls-key "$KEY" "$@"
