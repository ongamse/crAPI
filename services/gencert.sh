mkdir -p certs
openssl req -x509 -newkey rsa:4096 -keyout certs/server.key -out certs/server.crt -sha256 -days 3650 -nodes -subj "/C=XX/ST=StateName/L=CityName/O=CompanyName/OU=CompanySectionName/CN=$1"
# Only the public certificate is distributed into the service trees. The private
# key stays in services/certs (git-ignored) and must be mounted at runtime
# (see TLS_KEY_DIR in deploy/docker/docker-compose.yml, or tlsKeySecret in the helm chart).
for d in workshop chatbot web community identity/src/main/resources; do
  mkdir -p "$d/certs"
  cp -v certs/server.crt "$d/certs/"
done
mkdir -p ../deploy/docker/tls
cp -v certs/server.key ../deploy/docker/tls/server.key
# Build the identity PKCS12 keystore from a temporary copy of the key.
cd ./identity/src/main/resources/certs/
cp ../../../../../certs/server.key server.key
./keystore.sh
rm -f server.key
