#!/bin/sh
# Generates a local self-signed TLS certificate and private key for the services.
# The private key is NOT stored in git (see .gitignore); run this script (or mount
# your own key via TLS_KEY / TLS_CERTIFICATE) before enabling TLS_ENABLED=true.
mkdir -p certs
openssl req -x509 -newkey rsa:4096 -keyout certs/server.key -out certs/server.crt -sha256 -days 3650 -nodes -subj "/C=XX/ST=StateName/L=CityName/O=CompanyName/OU=CompanySectionName/CN=$1"
for d in workshop/certs identity/src/main/resources/certs chatbot/certs web/certs community/certs; do
  mkdir -p "$d"
  cp -v certs/* "$d"
done
cd ./identity/src/main/resources/certs/
./keystore.sh
