#!/bin/sh
# Generates a local, self-signed TLS certificate and key for development.
# Usage: ./gencert.sh <hostname>
# The generated files are gitignored and must never be committed. The
# docker compose stack mounts ./certs into the web, community, workshop and
# chatbot containers at runtime (see deploy/docker/docker-compose.yml).
set -e
mkdir -p certs
openssl req -x509 -newkey rsa:4096 -keyout certs/server.key -out certs/server.crt -sha256 -days 3650 -nodes -subj "/C=XX/ST=StateName/L=CityName/O=CompanyName/OU=CompanySectionName/CN=$1"
chmod 600 certs/server.key
# The identity service builds its PKCS12 keystore from the same pair.
cp -v certs/server.crt certs/server.key identity/src/main/resources/certs
cd ./identity/src/main/resources/certs/
./keystore.sh
