#!/bin/sh
# Generates a self-signed certificate for the services.
#   usage: TLS_KEYSTORE_PASSWORD=<password> ./gencert.sh <common-name>
# The public certificate is copied into each service's certs/ directory.
# The private key (and the identity PKCS12 keystore) are written ONLY to ./tls
# (git-ignored) and must be mounted into the containers at /app/tls
# (see TLS_KEY_DIR in deploy/docker/docker-compose.yml). Never commit them.
set -e
mkdir -p certs tls
openssl req -x509 -newkey rsa:4096 -keyout tls/server.key -out certs/server.crt -sha256 -days 3650 -nodes -subj "/C=XX/ST=StateName/L=CityName/O=CompanyName/OU=CompanySectionName/CN=$1"
chmod 600 tls/server.key
cp -v certs/server.crt workshop/certs
cp -v certs/server.crt identity/src/main/resources/certs
cp -v certs/server.crt chatbot/certs
cp -v certs/server.crt web/certs
cp -v certs/server.crt community/certs
cd ./identity/src/main/resources/certs/
./keystore.sh ../../../../../tls/server.key server.crt ../../../../../tls
