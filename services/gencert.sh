#!/bin/sh
# Generates the TLS certificate and private key at deploy/build time.
# The private key (server.key) is git-ignored and must never be committed.
# Usage: ./gencert.sh <common-name>
set -e
mkdir -p certs workshop/certs identity/src/main/resources/certs chatbot/certs web/certs community/certs
umask 077
openssl req -x509 -newkey rsa:4096 -keyout certs/server.key -out certs/server.crt -sha256 -days 3650 -nodes -subj "/C=XX/ST=StateName/L=CityName/O=CompanyName/OU=CompanySectionName/CN=$1"
chmod 644 certs/server.crt certs/server.key
cp -v certs/* workshop/certs
cp -v certs/* identity/src/main/resources/certs
cp -v certs/* chatbot/certs
cp -v certs/* web/certs
cp -v certs/* community/certs
cd ./identity/src/main/resources/certs/
./keystore.sh
