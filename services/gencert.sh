#!/bin/sh
# Generates a self-signed certificate and private key for local TLS.
# The private key (and the identity PKCS12 keystore) are NOT stored in git or
# baked into images: they are written to deploy/docker/tls (git-ignored) and
# provided to the containers at runtime (see TLS_DIR / TLS_KEY in
# deploy/docker/docker-compose.yml). Only the public certificate is copied
# into each service's certs directory.
# Usage: ./gencert.sh <common-name>
set -e
if [ -z "$1" ]; then
  echo "Usage: $0 <common-name>" >&2
  exit 1
fi
cd "$(dirname "$0")"
TLS_DIR="${TLS_DIR:-../deploy/docker/tls}"
: "${TLS_KEYSTORE_PASSWORD:=passw0rd}"
mkdir -p "$TLS_DIR"
umask 077
openssl req -x509 -newkey rsa:4096 -keyout "$TLS_DIR/server.key" -out "$TLS_DIR/server.crt" -sha256 -days 3650 -nodes -subj "/C=XX/ST=StateName/L=CityName/O=CompanyName/OU=CompanySectionName/CN=$1"
openssl pkcs12 -export -in "$TLS_DIR/server.crt" -inkey "$TLS_DIR/server.key" -out "$TLS_DIR/server.p12" -name identity -passout "pass:$TLS_KEYSTORE_PASSWORD"
chmod 644 "$TLS_DIR/server.crt"
# Readable by the (non-root) container users; keep the directory out of git.
chmod 644 "$TLS_DIR/server.key" "$TLS_DIR/server.p12"
for d in workshop/certs identity/src/main/resources/certs chatbot/certs web/certs community/certs; do
  cp -v "$TLS_DIR/server.crt" "$d/server.crt"
done
