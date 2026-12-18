#!/bin/sh
# Builds the identity PKCS12 keystore from a private key supplied at runtime.
#   usage: TLS_KEYSTORE_PASSWORD=<password> ./keystore.sh <server.key> <server.crt> <output-dir>
# The key and keystore must stay outside version control.
set -e
KEY_FILE="${1:?path to server.key required}"
CRT_FILE="${2:-server.crt}"
OUT_DIR="${3:-.}"
: "${TLS_KEYSTORE_PASSWORD:?Set TLS_KEYSTORE_PASSWORD}"
rm -f "$OUT_DIR/server.p12" "$OUT_DIR/server.keystore"
openssl pkcs12 -export -in "$CRT_FILE" -inkey "$KEY_FILE" -out "$OUT_DIR/server.p12" -name identity -passout env:TLS_KEYSTORE_PASSWORD
keytool -importkeystore -deststorepass:env TLS_KEYSTORE_PASSWORD -destkeypass:env TLS_KEYSTORE_PASSWORD -destkeystore "$OUT_DIR/server.keystore" -srckeystore "$OUT_DIR/server.p12" -srcstoretype PKCS12 -srcstorepass:env TLS_KEYSTORE_PASSWORD -alias identity
