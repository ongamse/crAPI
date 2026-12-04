# Generates a fresh self-signed key/cert pair and distributes it to the services.
# The private keys are intentionally not committed (see .gitignore); run this
# script before enabling TLS locally, or mount your own key and set TLS_KEY.
# Usage: ./gencert.sh <common-name>
mkdir -p certs
openssl req -x509 -newkey rsa:4096 -keyout certs/server.key -out certs/server.crt -sha256 -days 3650 -nodes -subj "/C=XX/ST=StateName/L=CityName/O=CompanyName/OU=CompanySectionName/CN=$1"
chmod 600 certs/server.key
mkdir -p workshop/certs identity/src/main/resources/certs chatbot/certs web/certs community/certs
cp -v certs/* workshop/certs
cp -v certs/* identity/src/main/resources/certs
cp -v certs/* chatbot/certs
cp -v certs/* web/certs
cp -v certs/* community/certs
cd ./identity/src/main/resources/certs/
./keystore.sh
