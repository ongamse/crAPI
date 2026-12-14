#!/bin/sh
# Generates a self-signed TLS certificate and private key for crAPI.
#
# Usage: ./gencert.sh <hostname>
#
# The public certificate (server.crt) is copied into each service. The private
# key (server.key) is NEVER copied into a service directory or committed: it
# stays in services/certs/ (git-ignored) and must be supplied to the
# containers at run time, e.g. TLS_KEY_FILE=$PWD/certs/server.key with docker
# compose, or --from-file=server.key=... for a Kubernetes Secret.
set -e
mkdir -p certs
openssl req -x509 -newkey rsa:4096 -keyout certs/server.key -out certs/server.crt -sha256 -days 3650 -nodes -subj "/C=XX/ST=StateName/L=CityName/O=CompanyName/OU=CompanySectionName/CN=$1"
chmod 600 certs/server.key
KEY_PATH="$(pwd)/certs/server.key"
cp -v certs/server.crt workshop/certs
cp -v certs/server.crt identity/src/main/resources/certs
cp -v certs/server.crt chatbot/certs
cp -v certs/server.crt web/certs
cp -v certs/server.crt community/certs
cd ./identity/src/main/resources/certs/
./keystore.sh "$KEY_PATH"
echo "Private key written to $KEY_PATH (do not commit it)"
