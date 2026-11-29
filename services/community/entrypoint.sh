#!/bin/sh

# No TLS key material is shipped in the image. When TLS is enabled, the
# certificate and key are read from TLS_CERTIFICATE / TLS_KEY (mount them, for
# example from a Secret). If they are missing, an ephemeral self-signed pair is
# generated at start-up so the service still comes up.
if [ "$TLS_ENABLED" = "true" ] || [ "$TLS_ENABLED" = "1" ]; then
  CERT="${TLS_CERTIFICATE:-certs/server.crt}"
  KEY="${TLS_KEY:-certs/server.key}"
  if [ ! -s "$CERT" ] || [ ! -s "$KEY" ]; then
    echo "No TLS certificate supplied, generating an ephemeral self-signed certificate"
    mkdir -p "$(dirname "$CERT")" "$(dirname "$KEY")"
    ( umask 077 && openssl req -x509 -newkey rsa:2048 -nodes -sha256 -days 365 \
        -keyout "$KEY" -out "$CERT" \
        -subj "/CN=$(hostname)" -addext "subjectAltName=DNS:$(hostname),DNS:localhost" ) || exit 1
  fi
fi

exec /app/main
