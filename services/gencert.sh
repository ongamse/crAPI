# Generates a fresh self-signed key pair. The private key is never committed to git
# (see .gitignore); generate it locally or supply your own at runtime.
mkdir -p certs
openssl req -x509 -newkey rsa:4096 -keyout certs/server.key -out certs/server.crt -sha256 -days 3650 -nodes -subj "/C=XX/ST=StateName/L=CityName/O=CompanyName/OU=CompanySectionName/CN=$1"
cp -v certs/* workshop/certs
cp -v certs/* identity/src/main/resources/certs
cp -v certs/* chatbot/certs
cp -v certs/* web/certs
cp -v certs/* community/certs
cd ./identity/src/main/resources/certs/
./keystore.sh
cd -
# Runtime key/cert directory mounted by deploy/docker/docker-compose.yml (TLS_CERTS_DIR, default ./tls)
mkdir -p ../deploy/docker/tls
cp -v certs/server.crt certs/server.key identity/src/main/resources/certs/server.p12 ../deploy/docker/tls/
