mkdir -p certs
openssl req -x509 -newkey rsa:4096 -keyout certs/server.key -out certs/server.crt -sha256 -days 3650 -nodes -subj "/C=XX/ST=StateName/L=CityName/O=CompanyName/OU=CompanySectionName/CN=$1"
# Only the public certificate is distributed into the service directories.
# The private key stays in services/certs/ (git-ignored) and must be supplied to
# each service at runtime (mounted file / secret, see TLS_KEY), never committed.
chmod 600 certs/server.key
cp -v certs/server.crt workshop/certs
cp -v certs/server.crt identity/src/main/resources/certs
cp -v certs/server.crt chatbot/certs
cp -v certs/server.crt web/certs
cp -v certs/server.crt community/certs
KEY_FILE="$(pwd)/certs/server.key"
cd ./identity/src/main/resources/certs/
TLS_KEY_FILE="$KEY_FILE" ./keystore.sh
