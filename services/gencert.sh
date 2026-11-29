#!/bin/sh
# Optional local helper: generate a self-signed certificate and key for running a
# service outside Docker. The generated files are git-ignored and must never be
# committed. Container images generate or receive their own key at runtime.
# Usage: ./gencert.sh <common-name> [keystore-password]
set -e
CN="${1:?Usage: gencert.sh <common-name> [keystore-password]}"
STOREPASS="${2:-${TLS_KEYSTORE_PASSWORD:?Pass a keystore password or set TLS_KEYSTORE_PASSWORD}}"

mkdir -p certs
( umask 077 && openssl req -x509 -newkey rsa:4096 -keyout certs/server.key -out certs/server.crt -sha256 -days 365 -nodes -subj "/CN=$CN" )

for d in workshop/certs identity/src/main/resources/certs chatbot/certs web/certs community/certs; do
  mkdir -p "$d"
  cp -v certs/server.crt certs/server.key "$d"
done

cd ./identity/src/main/resources/certs/
rm -f server.p12
openssl pkcs12 -export -in server.crt -inkey server.key -out server.p12 -name identity -passout "pass:$STOREPASS"
