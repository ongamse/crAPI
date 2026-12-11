mkdir -p certs
openssl req -x509 -newkey rsa:4096 -keyout certs/server.key -out certs/server.crt -sha256 -days 3650 -nodes -subj "/C=XX/ST=StateName/L=CityName/O=CompanyName/OU=CompanySectionName/CN=$1"
# server.key files are git-ignored and must never be committed. This script is only for local (non-container) runs;
# container images generate their own throwaway key pair at build time (or take TLS_CERTIFICATE / TLS_KEY at runtime).
mkdir -p workshop/certs identity/src/main/resources/certs chatbot/certs web/certs community/certs
cp -v certs/* workshop/certs
cp -v certs/* identity/src/main/resources/certs
cp -v certs/* chatbot/certs
cp -v certs/* web/certs
cp -v certs/* community/certs
cd ./identity/src/main/resources/certs/
./keystore.sh
